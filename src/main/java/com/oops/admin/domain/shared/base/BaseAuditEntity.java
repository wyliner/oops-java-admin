package com.oops.admin.domain.shared.base;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * 带创建/更新时间戳的实体基类
 *
 * <p>适用于同时拥有 {@code created_at} 和 {@code updated_at} 字段的表。
 * 时间戳由 JPA Auditing 自动填充（毫秒 Unix 时间戳），无需手动赋值。
 */
@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseAuditEntity extends BaseEntity {

    /** 创建时间（毫秒），仅插入时写入，之后不可更新 */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Long createdAt;

    /** 最后更新时间（毫秒），每次 UPDATE 自动刷新 */
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Long updatedAt;
}

