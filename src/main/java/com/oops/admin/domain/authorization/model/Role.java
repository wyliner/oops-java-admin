package com.oops.admin.domain.authorization.model;

import com.oops.admin.domain.shared.base.BaseAuditEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 角色实体
 *
 * <p>授权（authorization）限界上下文的核心实体。
 * 角色是权限的载体，在 Casbin 中以 {@code role:{role_id}} 作为 subject 标识。
 * {@code created_at} / {@code updated_at} 由 JPA Auditing 自动管理。
 */
@Getter
@Setter
@Entity
@Table(name = "role")
public class Role extends BaseAuditEntity {

    /** 所属组织 ID，NULL 表示系统内置角色 */
    @Column(name = "org_id")
    private Long orgId;

    /** 角色标识码 */
    @Column(name = "role_key", nullable = false, length = 64)
    private String roleKey;

    /** 自建角色的显示名称，系统内置角色留空（前端走 i18n） */
    @Column(length = 64)
    private String name;

    @Column(length = 256)
    private String description;

    /** 是否系统内置（不可删除）：0=否，1=是 */
    @Column(name = "is_system", nullable = false)
    private Integer isSystem = 0;

    /** 状态：0=禁用，1=启用 */
    @Column(nullable = false)
    private Integer status = 1;

    /** 创建人 ID */
    @Column(name = "created_by")
    private Long createdBy;
}

