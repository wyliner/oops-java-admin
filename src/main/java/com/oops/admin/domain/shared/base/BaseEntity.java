package com.oops.admin.domain.shared.base;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

/**
 * 实体基类 — 主键
 *
 * <p>所有实体的顶层父类，统一定义自增主键。
 */
@Getter
@Setter
@MappedSuperclass
public abstract class BaseEntity {

    /** 主键，数据库自增 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
}

