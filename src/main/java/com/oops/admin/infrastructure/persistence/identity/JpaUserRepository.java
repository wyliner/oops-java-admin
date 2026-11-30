package com.oops.admin.infrastructure.persistence.identity;

import com.oops.admin.domain.identity.model.User;
import com.oops.admin.domain.identity.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户 JPA 仓储实现
 *
 * <p>同时继承 {@link JpaRepository} 获得 Spring Data 的自动实现能力，
 * 并实现 {@link UserRepository} 领域仓储接口（端口），
 * 使应用层和领域层对 Spring Data 零依赖。
 */
@Repository
public interface JpaUserRepository extends JpaRepository<User, Long>, UserRepository {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Page<User> findByStatus(Integer status, Pageable pageable);
}

