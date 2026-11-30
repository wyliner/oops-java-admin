package com.oops.admin.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * JPA 基础设施配置
 *
 * <p>开启 JPA Auditing 后，实体基类中标注了
 * {@link org.springframework.data.annotation.CreatedDate} /
 * {@link org.springframework.data.annotation.LastModifiedDate} 的字段
 * 将由 Spring Data 自动填充毫秒时间戳，无需手写 {@code @PrePersist} / {@code @PreUpdate}。
 *
 * <p>JPA 仓储扫描指向基础设施层的 persistence 子包，
 * 与领域层的仓储端口接口（纯 Java 接口）完全隔离。
 */
@Configuration
@EnableJpaAuditing
@EnableJpaRepositories(basePackages = "com.oops.admin.infrastructure.persistence")
public class JpaConfig {
}

