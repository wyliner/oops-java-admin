package com.oops.admin.domain.organization.model;

import com.oops.admin.domain.shared.base.BaseAuditEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 组织成员实体
 *
 * <p>记录用户与组织的多对多关系及加入方式。
 * {@code created_at} / {@code updated_at} 由 JPA Auditing 自动管理。
 */
@Getter
@Setter
@Entity
@Table(name = "org_member")
public class OrgMember extends BaseAuditEntity {

    @Column(name = "org_id", nullable = false)
    private Long orgId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** 加入方式：0=申请，1=邀请，2=系统创建 */
    @Column(name = "join_type", nullable = false)
    private Integer joinType = 0;

    /** 加入状态：0=待审批，1=已加入，2=已拒绝，3=已退出 */
    @Column(name = "join_status", nullable = false)
    private Integer joinStatus = 0;

    @Column(name = "invited_by")
    private Long invitedBy;

    @Column(name = "approved_by")
    private Long approvedBy;

    /** 实际加入时间（毫秒） */
    @Column(name = "joined_at")
    private Long joinedAt;

    /** 退出时间（毫秒） */
    @Column(name = "left_at")
    private Long leftAt;
}

