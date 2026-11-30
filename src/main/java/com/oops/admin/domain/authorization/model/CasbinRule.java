package com.oops.admin.domain.authorization.model;

import com.oops.admin.domain.shared.base.BaseCreateEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Casbin 策略规则实体
 *
 * <p>作为 Casbin 的数据库 Adapter，是整个权限系统的核心执行表。
 * 规则一旦写入不会被修改（只新增/删除），因此继承 {@link BaseCreateEntity}。
 * {@code created_at} 由 JPA Auditing 自动填充。
 *
 * <p>行格式说明：
 * <ul>
 *   <li>p 行（策略规则）：v0=sub, v1=dom, v2=obj, v3=act, v4=eft(allow/deny), v5=condition(ABAC)</li>
 *   <li>g 行（角色归属）：v0=user/role, v1=dom, v2=role</li>
 * </ul>
 */
@Getter
@Setter
@Entity
@Table(name = "casbin_rule")
public class CasbinRule extends BaseCreateEntity {

    /** p=策略规则，g=角色归属/继承 */
    @Column(nullable = false, length = 8)
    private String ptype;

    @Column(length = 256)
    private String v0;

    @Column(length = 256)
    private String v1;

    @Column(length = 256)
    private String v2;

    @Column(length = 256)
    private String v3;

    @Column(length = 256)
    private String v4;

    /** ABAC condition 表达式（空=纯 RBAC） */
    @Column(length = 512)
    private String v5;
}

