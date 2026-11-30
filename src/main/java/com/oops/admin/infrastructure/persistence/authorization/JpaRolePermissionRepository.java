package com.oops.admin.infrastructure.persistence.authorization;

import com.oops.admin.domain.authorization.model.RolePermission;
import com.oops.admin.domain.authorization.repository.RolePermissionRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 角色权限关联 JPA 仓储实现
 *
 * <p>同时实现 {@link RolePermissionRepository} 领域仓储接口（端口），
 * Spring Data JPA 自动提供所有方法的实现。
 */
@Repository
public interface JpaRolePermissionRepository extends JpaRepository<RolePermission, Long>, RolePermissionRepository {

    List<RolePermission> findByRoleId(Long roleId);

    List<RolePermission> findByPermissionId(Long permissionId);

    List<RolePermission> findByOrgId(Long orgId);

    boolean existsByRoleIdAndPermissionId(Long roleId, Long permissionId);

    void deleteByRoleIdAndPermissionId(Long roleId, Long permissionId);
}

