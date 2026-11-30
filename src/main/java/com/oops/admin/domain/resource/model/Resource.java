package com.oops.admin.domain.resource.model;

import com.oops.admin.domain.shared.base.BaseAuditEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 资源实体（菜单/页面/按钮/元素）
 *
 * <p>资源（resource）限界上下文的核心实体，驱动前端菜单和路由动态生成。
 * 资源分四种类型，形成严格的父子层级：DIRECTORY → MENU → BUTTON/ELEMENT。
 * {@code created_at} / {@code updated_at} 由 JPA Auditing 自动管理。
 */
@Getter
@Setter
@Entity
@Table(name = "resource")
public class Resource extends BaseAuditEntity {

    @Column(name = "parent_id")
    private Long parentId;

    /** 全局唯一资源标识，用作 Casbin obj */
    @Column(name = "resource_key", nullable = false, unique = true, length = 128)
    private String resourceKey;

    /** 资源类型：DIRECTORY / MENU / BUTTON / ELEMENT */
    @Column(name = "resource_type", nullable = false, length = 16)
    private String resourceType;

    @Column(name = "name_i18n_key", nullable = false, length = 128)
    private String nameI18nKey;

    @Column(length = 64)
    private String icon;

    @Column(name = "route_path", length = 255)
    private String routePath;

    @Column(name = "route_name", length = 128)
    private String routeName;

    @Column(name = "component_path", length = 255)
    private String componentPath;

    @Column(length = 255)
    private String redirect;

    /** 是否在菜单中隐藏：0=否，1=是 */
    @Column(nullable = false)
    private Integer hidden = 0;

    /** 排序权重，越小越靠前 */
    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;

    @Column(name = "meta_json", columnDefinition = "TEXT")
    private String metaJson;

    /** 状态：0=禁用，1=启用 */
    @Column(nullable = false)
    private Integer status = 1;

    /** 是否系统内置（不可删除）：0=否，1=是 */
    @Column(name = "is_system", nullable = false)
    private Integer isSystem = 1;

    @Column(name = "created_by")
    private Long createdBy;
}

