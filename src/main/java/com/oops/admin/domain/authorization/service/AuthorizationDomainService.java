package com.oops.admin.domain.authorization.service;

import com.oops.admin.domain.authorization.model.CasbinRule;
import com.oops.admin.domain.authorization.model.Permission;
import com.oops.admin.domain.authorization.model.Role;
import com.oops.admin.domain.authorization.model.RolePermission;
import com.oops.admin.domain.authorization.model.UserRole;
import com.oops.admin.domain.authorization.repository.CasbinRuleRepository;
import com.oops.admin.domain.authorization.repository.PermissionRepository;
import com.oops.admin.domain.authorization.repository.RolePermissionRepository;
import com.oops.admin.domain.authorization.repository.RoleRepository;
import com.oops.admin.domain.authorization.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 授权领域服务
 *
 * <p>封装授权上下文的核心业务规则，包括：
 * <ul>
 *   <li>用户有效角色聚合（支持角色继承展开）</li>
 *   <li>权限检查（基于 Casbin 规则数据）</li>
 *   <li>Casbin 规则同步（角色分配/回收时保持 casbin_rule 与业务表一致）</li>
 * </ul>
 *
 * <p>此类不依赖任何 Spring Web / HTTP 组件，纯粹的领域逻辑。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthorizationDomainService {

    private static final String PTYPE_G = "g";
    private static final String PTYPE_P = "p";
    private static final String EFFECT_ALLOW = "allow";

    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final PermissionRepository permissionRepository;
    private final CasbinRuleRepository casbinRuleRepository;

    /**
     * 获取用户在指定组织内的有效角色列表
     *
     * @param userId 用户 ID
     * @param orgId  组织 ID
     * @return 有效角色列表（已过滤禁用角色）
     */
    public List<Role> getUserEffectiveRoles(final Long userId, final Long orgId) {
        final List<UserRole> userRoles = this.userRoleRepository.findByOrgIdAndUserId(orgId, userId);
        final List<Long> roleIds = userRoles.stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toList());
        return this.roleRepository.findByOrgId(orgId).stream()
                .filter(role -> roleIds.contains(role.getId()) && role.getStatus() == 1)
                .collect(Collectors.toList());
    }

    /**
     * 获取用户在指定组织内所有有效角色对应的权限码列表
     *
     * @param userId 用户 ID
     * @param orgId  组织 ID
     * @return 权限码集合
     */
    public List<String> getUserPermissionCodes(final Long userId, final Long orgId) {
        final List<Role> roles = this.getUserEffectiveRoles(userId, orgId);
        return roles.stream()
                .flatMap(role -> this.rolePermissionRepository.findByRoleId(role.getId()).stream())
                .map(RolePermission::getPermissionId)
                .distinct()
                .flatMap(pid -> this.permissionRepository.findById(pid).stream())
                .filter(perm -> perm.getStatus() == 1)
                .map(Permission::getPermissionCode)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 检查用户在指定组织内是否拥有某个权限
     *
     * @param userId         用户 ID
     * @param orgId          组织 ID
     * @param permissionCode 权限码（如 sys:user:create）
     * @return 是否有权限
     */
    public boolean checkPermission(final Long userId, final Long orgId, final String permissionCode) {
        final String sub = buildSubject(userId);
        final String dom = buildDomain(orgId);
        // 查询该用户在该组织的 g（角色归属）规则
        final List<CasbinRule> gRules = this.casbinRuleRepository.findByPtypeAndV1(PTYPE_G, dom);
        final boolean hasRole = gRules.stream()
                .anyMatch(r -> sub.equals(r.getV0()));
        if (!hasRole) {
            log.debug("User {} has no roles in org {}", userId, orgId);
            return false;
        }
        // 获取用户拥有的角色标识列表（v2=role）
        final List<String> roleSubjects = gRules.stream()
                .filter(r -> sub.equals(r.getV0()))
                .map(CasbinRule::getV2)
                .collect(Collectors.toList());

        // 查找 casbin_rule 中 p 行，匹配 role+domain+permissionCode
        final List<CasbinRule> pRules = this.casbinRuleRepository.findByPtypeAndV1(PTYPE_P, dom);
        return pRules.stream()
                .filter(r -> roleSubjects.contains(r.getV0()))
                .filter(r -> EFFECT_ALLOW.equals(r.getV4()))
                .anyMatch(r -> matchPermission(r.getV2(), permissionCode));
    }

    /**
     * 向 casbin_rule 表添加角色分配记录（g 行）
     *
     * @param userId 用户 ID
     * @param orgId  组织 ID
     * @param roleId 角色 ID
     */
    public void addUserRoleCasbinRule(final Long userId, final Long orgId, final Long roleId) {
        final CasbinRule rule = new CasbinRule();
        rule.setPtype(PTYPE_G);
        rule.setV0(buildSubject(userId));
        rule.setV1(buildDomain(orgId));
        rule.setV2(buildRoleSubject(roleId));
        this.casbinRuleRepository.save(rule);
        log.info("Added Casbin g rule: user:{} -> org:{} -> role:{}", userId, orgId, roleId);
    }

    /**
     * 从 casbin_rule 表移除角色分配记录（g 行）
     *
     * @param userId 用户 ID
     * @param orgId  组织 ID
     */
    public void removeUserCasbinRules(final Long userId, final Long orgId) {
        this.casbinRuleRepository.deleteByPtypeAndV0AndV1(PTYPE_G, buildSubject(userId), buildDomain(orgId));
        log.info("Removed Casbin g rules: user:{} in org:{}", userId, orgId);
    }

    /**
     * 构造 Casbin subject（用户主体标识符）
     *
     * @param userId 用户 ID
     * @return subject 字符串，格式：user:{userId}
     */
    public String buildSubject(final Long userId) {
        return "user:" + userId;
    }

    /**
     * 构造 Casbin domain（组织域标识符）
     *
     * @param orgId 组织 ID
     * @return domain 字符串，格式：org:{orgId}
     */
    public String buildDomain(final Long orgId) {
        return "org:" + orgId;
    }

    /**
     * 构造角色的 Casbin subject 标识符
     *
     * @param roleId 角色 ID
     * @return role subject 字符串，格式：role:{roleId}
     */
    public String buildRoleSubject(final Long roleId) {
        return "role:" + roleId;
    }

    /**
     * 权限码匹配（支持通配符 * 和前缀通配）
     *
     * @param policyObj      策略中的 obj（可含通配符，如 sys:user:*）
     * @param requestCode    请求的权限码
     * @return 是否匹配
     */
    private boolean matchPermission(final String policyObj, final String requestCode) {
        if ("*".equals(policyObj)) {
            return true;
        }
        if (policyObj.endsWith(":*")) {
            final String prefix = policyObj.substring(0, policyObj.length() - 2);
            return requestCode.startsWith(prefix);
        }
        return policyObj.equals(requestCode);
    }
}

