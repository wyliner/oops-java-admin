package com.oops.admin.infrastructure.persistence.authorization;

import com.oops.admin.domain.authorization.model.Role;
import com.oops.admin.domain.authorization.repository.RoleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 角色 JPA 仓储实现
 *
 * <p>同时实现 {@link RoleRepository} 领域仓储接口（端口），
 * Spring Data JPA 自动提供所有方法的实现。
 */
@Repository
public interface JpaRoleRepository extends JpaRepository<Role, Long>, RoleRepository {

    List<Role> findByOrgId(Long orgId);

    Optional<Role> findByOrgIdAndRoleKey(Long orgId, String roleKey);

    boolean existsByOrgIdAndRoleKey(Long orgId, String roleKey);

    Page<Role> findByOrgIdAndStatus(Long orgId, Integer status, Pageable pageable);
}

