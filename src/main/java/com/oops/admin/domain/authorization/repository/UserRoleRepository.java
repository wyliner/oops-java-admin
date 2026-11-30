package com.oops.admin.domain.authorization.repository;

import com.oops.admin.domain.authorization.model.UserRole;

import java.util.List;

/**
 * 用户角色关联仓储端口（Repository Port）
 *
 * <p>定义授权上下文对用户角色关联数据的访问契约，由基础设施层实现。
 */
public interface UserRoleRepository {

    /**
     * 查询用户在指定组织内所有角色关联记录
     *
     * @param orgId  组织 ID
     * @param userId 用户 ID
     * @return 用户角色关联列表
     */
    List<UserRole> findByOrgIdAndUserId(Long orgId, Long userId);

    /**
     * 查询用户所有角色关联记录（跨组织）
     *
     * @param userId 用户 ID
     * @return 用户角色关联列表
     */
    List<UserRole> findByUserId(Long userId);

    /**
     * 查询角色关联的所有用户记录
     *
     * @param roleId 角色 ID
     * @return 用户角色关联列表
     */
    List<UserRole> findByRoleId(Long roleId);

    /**
     * 判断用户在组织内是否已被分配指定角色
     *
     * @param orgId  组织 ID
     * @param userId 用户 ID
     * @param roleId 角色 ID
     * @return 是否存在
     */
    boolean existsByOrgIdAndUserIdAndRoleId(Long orgId, Long userId, Long roleId);

    /**
     * 删除用户在组织内的指定角色关联
     *
     * @param orgId  组织 ID
     * @param userId 用户 ID
     * @param roleId 角色 ID
     */
    void deleteByOrgIdAndUserIdAndRoleId(Long orgId, Long userId, Long roleId);

    /**
     * 保存用户角色关联
     *
     * @param userRole 用户角色关联实体
     * @return 保存后的实体
     */
    UserRole save(UserRole userRole);
}

