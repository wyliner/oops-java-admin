package com.oops.admin.domain.system.model;

import com.oops.admin.domain.shared.base.BaseCreateEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 审计日志实体
 *
 * <p>只追加、不更新，因此仅继承 {@link BaseCreateEntity}（只有 {@code created_at}）。
 * {@code created_at} 由 JPA Auditing 自动填充。
 */
@Getter
@Setter
@Entity
@Table(name = "audit_log")
public class AuditLog extends BaseCreateEntity {

    /** 操作人 ID */
    @Column(name = "operator_id")
    private Long operatorId;

    /** 操作所在组织 ID */
    @Column(name = "org_id")
    private Long orgId;

    /** 所属模块，如 user/role/resource */
    @Column(nullable = false, length = 64)
    private String module;

    /** 操作类型：create/update/delete/assign */
    @Column(nullable = false, length = 32)
    private String action;

    /** 操作目标 ID */
    @Column(name = "target_id", length = 64)
    private String targetId;

    /** 操作目标类型 */
    @Column(name = "target_type", length = 64)
    private String targetType;

    /** 操作前数据快照（JSON） */
    @Column(name = "before_json", columnDefinition = "LONGTEXT")
    private String beforeJson;

    /** 操作后数据快照（JSON） */
    @Column(name = "after_json", columnDefinition = "LONGTEXT")
    private String afterJson;

    /** 操作 IP */
    @Column(length = 64)
    private String ip;

    @Column(name = "user_agent", length = 512)
    private String userAgent;

    @Column(length = 256)
    private String remark;
}

