package com.oops.admin.infrastructure.persistence.authorization;

import com.oops.admin.domain.authorization.model.UserRole;
import com.oops.admin.domain.authorization.repository.UserRoleRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 用户角色关联 JPA 仓储实现
 *
 * <p>同时实现 {@link UserRoleRepository} 领域仓储接口（端口），
 * Spring Data JPA 自动提供所有方法的实现。
 */
@Repository
public interface JpaUserRoleRepository extends JpaRepository<UserRole, Long>, UserRoleRepository {

    List<UserRole> findByOrgIdAndUserId(Long orgId, Long userId);

    List<UserRole> findByUserId(Long userId);

    List<UserRole> findByRoleId(Long roleId);

    boolean existsByOrgIdAndUserIdAndRoleId(Long orgId, Long userId, Long roleId);

    void deleteByOrgIdAndUserIdAndRoleId(Long orgId, Long userId, Long roleId);
}

