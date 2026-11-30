package com.oops.admin.application.authorization;

import com.oops.admin.common.exception.BusinessException;
import com.oops.admin.common.page.PageQuery;
import com.oops.admin.common.page.PageResult;
import com.oops.admin.common.response.ResponseCode;
import com.oops.admin.domain.authorization.model.Role;
import com.oops.admin.domain.authorization.model.UserRole;
import com.oops.admin.domain.authorization.repository.RoleRepository;
import com.oops.admin.domain.authorization.repository.UserRoleRepository;
import com.oops.admin.domain.authorization.service.AuthorizationDomainService;
import com.oops.admin.interfaces.dto.req.CreateRoleReq;
import com.oops.admin.interfaces.dto.resp.RoleResp;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 角色应用服务
 *
 * <p>授权（authorization）限界上下文的角色管理应用层入口，负责编排角色管理用例：
 * 创建、删除角色，以及用户角色的分配与回收。
 * 角色分配/回收操作会同步维护 Casbin 规则表。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleAppService {

    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final AuthorizationDomainService authorizationDomainService;

    /**
     * 分页查询组织内角色列表
     *
     * @param orgId     组织 ID
     * @param pageQuery 分页参数
     * @return 角色分页结果
     */
    public PageResult<RoleResp> listRoles(final Long orgId, final PageQuery pageQuery) {
        final Page<Role> page = this.roleRepository.findByOrgIdAndStatus(orgId, 1, pageQuery.toPageable());
        return PageResult.of(page, RoleResp::from);
    }

    /**
     * 根据 ID 查询角色
     *
     * @param id 角色 ID
     * @return 角色响应 DTO
     */
    public RoleResp getRoleById(final Long id) {
        final Role role = this.roleRepository.findById(id)
                .orElseThrow(() -> BusinessException.of(ResponseCode.ROLE_NOT_EXISTS));
        return RoleResp.from(role);
    }

    /**
     * 创建角色
     *
     * @param req 创建请求
     * @return 角色响应 DTO
     */
    @Transactional
    public RoleResp createRole(final CreateRoleReq req) {
        if (this.roleRepository.existsByOrgIdAndRoleKey(req.getOrgId(), req.getRoleKey())) {
            throw BusinessException.of(ResponseCode.ROLE_KEY_EXISTS);
        }
        final Role role = new Role();
        role.setOrgId(req.getOrgId());
        role.setRoleKey(req.getRoleKey());
        role.setName(req.getName());
        role.setDescription(req.getDescription());
        return RoleResp.from(this.roleRepository.save(role));
    }

    /**
     * 删除角色（系统内置角色不可删除）
     *
     * @param id 角色 ID
     */
    @Transactional
    public void deleteRole(final Long id) {
        final Role role = this.roleRepository.findById(id)
                .orElseThrow(() -> BusinessException.of(ResponseCode.ROLE_NOT_EXISTS));
        if (role.getIsSystem() == 1) {
            throw BusinessException.of(ResponseCode.SYSTEM_ROLE_CANNOT_DELETE);
        }
        this.roleRepository.deleteById(id);
    }

    /**
     * 为用户分配角色，并同步写入 Casbin 规则
     *
     * @param orgId  组织 ID
     * @param userId 用户 ID
     * @param roleId 角色 ID
     */
    @Transactional
    public void assignRole(final Long orgId, final Long userId, final Long roleId) {
        if (!this.roleRepository.existsById(roleId)) {
            throw BusinessException.of(ResponseCode.ROLE_NOT_EXISTS);
        }
        if (this.userRoleRepository.existsByOrgIdAndUserIdAndRoleId(orgId, userId, roleId)) {
            return; // 已存在，幂等处理
        }
        final UserRole userRole = new UserRole();
        userRole.setOrgId(orgId);
        userRole.setUserId(userId);
        userRole.setRoleId(roleId);
        this.userRoleRepository.save(userRole);
        // 同步写入 Casbin g 规则
        this.authorizationDomainService.addUserRoleCasbinRule(userId, orgId, roleId);
    }

    /**
     * 取消用户角色，并同步清理 Casbin 规则
     *
     * @param orgId  组织 ID
     * @param userId 用户 ID
     * @param roleId 角色 ID
     */
    @Transactional
    public void revokeRole(final Long orgId, final Long userId, final Long roleId) {
        this.userRoleRepository.deleteByOrgIdAndUserIdAndRoleId(orgId, userId, roleId);
        this.authorizationDomainService.removeUserCasbinRules(userId, orgId);
    }
}

