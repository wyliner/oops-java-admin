package com.oops.admin.domain.shared.base;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * 仅带创建时间戳的实体基类
 *
 * <p>适用于只有 {@code created_at}、没有 {@code updated_at} 的追加型表
 * （如审计日志、Casbin 规则、角色权限关联等）。
 */
@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseCreateEntity extends BaseEntity {

    /** 创建时间（毫秒），仅插入时写入，之后不可更新 */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Long createdAt;
}

