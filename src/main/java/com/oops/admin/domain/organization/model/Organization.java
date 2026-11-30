package com.oops.admin.domain.organization.model;

import com.oops.admin.domain.shared.base.BaseAuditEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 组织聚合根
 *
 * <p>组织（organization）限界上下文的核心实体，是 Casbin 的多租户域（domain）。
 * 用户在组织内分配角色，组织间权限完全隔离。
 * {@code created_at} / {@code updated_at} 由 JPA Auditing 自动管理。
 */
@Getter
@Setter
@Entity
@Table(name = "organization")
public class Organization extends BaseAuditEntity {

    /** 父组织 ID，顶级为 NULL */
    @Column(name = "parent_id")
    private Long parentId;

    @Column(nullable = false, length = 128)
    private String name;

    /** URL 友好标识，全局唯一 */
    @Column(nullable = false, unique = true, length = 64)
    private String slug;

    @Column(name = "logo_url", length = 256)
    private String logoUrl;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "contact_email", length = 128)
    private String contactEmail;

    /** 状态：0=禁用，1=启用 */
    @Column(nullable = false)
    private Integer status = 1;

    /** 当前所有者用户 ID */
    @Column(name = "owner_user_id", nullable = false)
    private Long ownerUserId;
}

