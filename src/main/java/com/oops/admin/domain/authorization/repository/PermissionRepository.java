package com.oops.admin.domain.authorization.repository;

import com.oops.admin.domain.authorization.model.Permission;

import java.util.List;
import java.util.Optional;

/**
 * 权限仓储端口（Repository Port）
 *
 * <p>定义授权上下文对权限数据的访问契约，由基础设施层实现。
 */
public interface PermissionRepository {

    /**
     * 根据 ID 查询权限
     *
     * @param id 权限 ID
     * @return 权限实体（Optional 包装）
     */
    Optional<Permission> findById(Long id);

    /**
     * 根据资源 ID 查询权限列表
     *
     * @param resourceId 资源 ID
     * @return 权限列表
     */
    List<Permission> findByResourceId(Long resourceId);

    /**
     * 根据权限码查询权限
     *
     * @param permissionCode 权限码
     * @return 权限实体（Optional 包装）
     */
    Optional<Permission> findByPermissionCode(String permissionCode);

    /**
     * 根据 ID 列表批量查询权限
     *
     * @param ids 权限 ID 列表
     * @return 权限列表
     */
    List<Permission> findAllById(Iterable<Long> ids);

    /**
     * 判断权限码是否已存在
     *
     * @param permissionCode 权限码
     * @return 是否存在
     */
    boolean existsByPermissionCode(String permissionCode);

    /**
     * 保存权限
     *
     * @param permission 权限实体
     * @return 保存后的权限实体
     */
    Permission save(Permission permission);
}

