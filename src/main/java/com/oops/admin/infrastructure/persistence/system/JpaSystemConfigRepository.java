package com.oops.admin.infrastructure.persistence.system;

import com.oops.admin.domain.system.model.SystemConfig;
import com.oops.admin.domain.system.repository.SystemConfigRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 系统配置 JPA 仓储实现
 *
 * <p>同时实现 {@link SystemConfigRepository} 领域仓储接口（端口），
 * Spring Data JPA 自动提供所有方法的实现。
 */
@Repository
public interface JpaSystemConfigRepository extends JpaRepository<SystemConfig, Long>, SystemConfigRepository {

    Optional<SystemConfig> findByConfigKey(String configKey);

    boolean existsByConfigKey(String configKey);

    Page<SystemConfig> findAll(Pageable pageable);
}

