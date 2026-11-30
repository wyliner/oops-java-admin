package com.oops.admin.domain.system.model;

import com.oops.admin.domain.shared.base.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 枚举类型实体
 *
 * <p>数据库表无时间戳字段，直接继承 {@link BaseEntity}。
 */
@Getter
@Setter
@Entity
@Table(name = "enum_type")
public class EnumType extends BaseEntity {

    /** 枚举分组码，如 user_status */
    @Column(name = "group_code", nullable = false, length = 64)
    private String groupCode;

    @Column(name = "item_value", nullable = false, length = 64)
    private String itemValue;

    /** 值类型：int/bool/string */
    @Column(name = "value_type", nullable = false, length = 8)
    private String valueType = "string";

    @Column(name = "name_i18n_key", nullable = false, length = 128)
    private String nameI18nKey;

    @Column(name = "description_i18n_key", length = 128)
    private String descriptionI18nKey;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;

    /** 状态：0=禁用，1=启用 */
    @Column(nullable = false)
    private Integer status = 1;

    /** 是否系统内置（不可删除） */
    @Column(name = "is_system", nullable = false)
    private Integer isSystem = 1;
}

