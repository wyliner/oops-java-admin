package com.oops.admin.domain.authorization.repository;

import com.oops.admin.domain.authorization.model.RolePermission;

import java.util.List;

/**
 * 角色权限关联仓储端口（Repository Port）
 *
 * <p>定义授权上下文对角色权限关联数据的访问契约，由基础设施层实现。
 */
public interface RolePermissionRepository {

    /**
     * 查询角色拥有的所有权限关联记录
     *
     * @param roleId 角色 ID
     * @return 角色权限关联列表
     */
    List<RolePermission> findByRoleId(Long roleId);

    /**
     * 查询组织内的所有角色权限关联记录
     *
     * @param orgId 组织 ID
     * @return 角色权限关联列表
     */
    List<RolePermission> findByOrgId(Long orgId);

    /**
     * 判断角色是否已绑定指定权限
     *
     * @param roleId       角色 ID
     * @param permissionId 权限 ID
     * @return 是否存在
     */
    boolean existsByRoleIdAndPermissionId(Long roleId, Long permissionId);

    /**
     * 删除角色与权限的关联
     *
     * @param roleId       角色 ID
     * @param permissionId 权限 ID
     */
    void deleteByRoleIdAndPermissionId(Long roleId, Long permissionId);

    /**
     * 保存角色权限关联
     *
     * @param rolePermission 角色权限关联实体
     * @return 保存后的实体
     */
    RolePermission save(RolePermission rolePermission);
}

