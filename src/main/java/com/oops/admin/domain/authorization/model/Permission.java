package com.oops.admin.domain.authorization.model;

import com.oops.admin.domain.shared.base.BaseAuditEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 权限实体
 *
 * <p>每个资源节点对应一组权限，权限具体到操作动词（action）级别。
 * 权限码（permission_code）即 Casbin Policy 中的 {@code obj} 字段。
 * {@code created_at} / {@code updated_at} 由 JPA Auditing 自动管理。
 */
@Getter
@Setter
@Entity
@Table(name = "permission")
public class Permission extends BaseAuditEntity {

    @Column(name = "resource_id", nullable = false)
    private Long resourceId;

    @Column(name = "permission_code", nullable = false, unique = true, length = 192)
    private String permissionCode;

    /** 操作类型：access/read/create/update/delete/export/import/use/view/manage */
    @Column(nullable = false, length = 32)
    private String action;

    @Column(name = "name_i18n_key", nullable = false, length = 128)
    private String nameI18nKey;

    @Column(name = "description_i18n_key", length = 128)
    private String descriptionI18nKey;

    /** 状态：0=禁用，1=启用 */
    @Column(nullable = false)
    private Integer status = 1;

    /** 是否系统内置：0=否，1=是 */
    @Column(name = "is_system", nullable = false)
    private Integer isSystem = 1;
}

