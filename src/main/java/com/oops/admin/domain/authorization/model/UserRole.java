package com.oops.admin.domain.authorization.model;

import com.oops.admin.domain.shared.base.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户角色关联实体
 *
 * <p>记录用户在某个组织内被分配的角色，写入时同步至 {@code casbin_rule} 表（ptype=g）。
 * {@code assigned_at} 是业务字段（记录角色分配时间），非通用审计时间戳，
 * 因此继承 {@link BaseEntity} 并在 {@code @PrePersist} 中手动赋值。
 */
@Getter
@Setter
@Entity
@Table(name = "user_role")
public class UserRole extends BaseEntity {

    @Column(name = "org_id", nullable = false)
    private Long orgId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "role_id", nullable = false)
    private Long roleId;

    @Column(name = "assigned_by")
    private Long assignedBy;

    /** 角色分配时间（毫秒），插入时自动填充 */
    @Column(name = "assigned_at", nullable = false)
    private Long assignedAt;

    @Column(name = "expires_at")
    private Long expiresAt;

    @PrePersist
    public void prePersist() {
        if (this.assignedAt == null) {
            this.assignedAt = System.currentTimeMillis();
        }
    }
}

