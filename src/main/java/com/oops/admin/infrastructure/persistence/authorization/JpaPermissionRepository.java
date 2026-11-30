package com.oops.admin.infrastructure.persistence.authorization;

import com.oops.admin.domain.authorization.model.Permission;
import com.oops.admin.domain.authorization.repository.PermissionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 权限 JPA 仓储实现
 *
 * <p>同时实现 {@link PermissionRepository} 领域仓储接口（端口），
 * Spring Data JPA 自动提供所有方法的实现。
 */
@Repository
public interface JpaPermissionRepository extends JpaRepository<Permission, Long>, PermissionRepository {

    List<Permission> findByResourceId(Long resourceId);

    Optional<Permission> findByPermissionCode(String permissionCode);

    boolean existsByPermissionCode(String permissionCode);

    List<Permission> findByAction(String action);

    Page<Permission> findByStatus(Integer status, Pageable pageable);
}

