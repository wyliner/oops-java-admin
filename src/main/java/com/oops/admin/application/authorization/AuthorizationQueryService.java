package com.oops.admin.application.authorization;

import com.oops.admin.domain.authorization.model.Permission;
import com.oops.admin.domain.authorization.model.Role;
import com.oops.admin.domain.authorization.repository.PermissionRepository;
import com.oops.admin.domain.authorization.repository.RolePermissionRepository;
import com.oops.admin.domain.authorization.service.AuthorizationDomainService;
import com.oops.admin.domain.organization.model.OrgMember;
import com.oops.admin.domain.organization.repository.OrgMemberRepository;
import com.oops.admin.interfaces.dto.resp.OrgResp;
import com.oops.admin.interfaces.dto.resp.PermissionResp;
import com.oops.admin.interfaces.dto.resp.RoleResp;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 授权查询应用服务（对内部系统的授权能力开放门面）
 *
 * <p>这是接入其他内部系统用户授权的核心扩展点。外部系统可以：
 * <ul>
 *   <li>通过 Spring Bean 直接注入此服务（同 JVM 内调用）</li>
 *   <li>通过 {@code /api/v1/auth/} REST 接口进行跨服务调用</li>
 *   <li>未来也可以抽取为 gRPC 接口或 SDK jar</li>
 * </ul>
 *
 * <p>提供的核心能力：
 * <ul>
 *   <li>权限检查（hasPermission）</li>
 *   <li>用户角色查询（getUserRoles）</li>
 *   <li>用户权限码查询（getUserPermissions）</li>
 *   <li>用户组织列表查询（listUserOrganizations）</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthorizationQueryService {

    private final AuthorizationDomainService authorizationDomainService;
    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final OrgMemberRepository orgMemberRepository;

    /**
     * 检查用户在指定组织内是否拥有某个权限
     *
     * <p>这是其他系统接入授权的最常用接口。
     *
     * @param userId         用户 ID
     * @param orgId          组织 ID（Casbin domain）
     * @param permissionCode 权限码，如 {@code sys:user:create}
     * @return true=有权限，false=无权限
     */
    public boolean hasPermission(final Long userId, final Long orgId, final String permissionCode) {
        return this.authorizationDomainService.checkPermission(userId, orgId, permissionCode);
    }

    /**
     * 查询用户在指定组织内的有效角色列表
     *
     * @param userId 用户 ID
     * @param orgId  组织 ID
     * @return 角色响应 DTO 列表
     */
    public List<RoleResp> getUserRoles(final Long userId, final Long orgId) {
        final List<Role> roles = this.authorizationDomainService.getUserEffectiveRoles(userId, orgId);
        return roles.stream().map(RoleResp::from).collect(Collectors.toList());
    }

    /**
     * 查询用户在指定组织内所有有效权限列表
     *
     * @param userId 用户 ID
     * @param orgId  组织 ID
     * @return 权限响应 DTO 列表
     */
    public List<PermissionResp> getUserPermissions(final Long userId, final Long orgId) {
        final List<Role> roles = this.authorizationDomainService.getUserEffectiveRoles(userId, orgId);
        return roles.stream()
                .flatMap(role -> this.rolePermissionRepository.findByRoleId(role.getId()).stream())
                .map(rp -> this.permissionRepository.findById(rp.getPermissionId()).orElse(null))
                .filter(perm -> perm != null && perm.getStatus() == 1)
                .distinct()
                .map(PermissionResp::from)
                .collect(Collectors.toList());
    }

    /**
     * 查询用户所属的所有组织列表
     *
     * <p>返回用户已加入（joinStatus=1）的所有组织 ID 和基础信息。
     *
     * @param userId 用户 ID
     * @return 用户所属组织 ID 列表
     */
    public List<Long> listUserOrgIds(final Long userId) {
        return this.orgMemberRepository.findByUserId(userId).stream()
                .filter(m -> m.getJoinStatus() == 1) // 已加入
                .map(OrgMember::getOrgId)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 查询用户所有有效权限码列表（快速鉴权用）
     *
     * @param userId 用户 ID
     * @param orgId  组织 ID
     * @return 权限码列表，如 ["sys:user:read", "sys:role:create"]
     */
    public List<String> getUserPermissionCodes(final Long userId, final Long orgId) {
        return this.authorizationDomainService.getUserPermissionCodes(userId, orgId);
    }
}

