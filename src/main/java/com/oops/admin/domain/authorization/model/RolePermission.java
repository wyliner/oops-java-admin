package com.oops.admin.domain.authorization.model;

import com.oops.admin.domain.shared.base.BaseCreateEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 角色权限关联实体
 *
 * <p>记录角色与权限的多对多关系，写入时同步至 {@code casbin_rule} 表（ptype=p）。
 * 关联关系只新增/删除，因此继承 {@link BaseCreateEntity}。
 */
@Getter
@Setter
@Entity
@Table(name = "role_permission")
public class RolePermission extends BaseCreateEntity {

    @Column(name = "org_id", nullable = false)
    private Long orgId;

    @Column(name = "role_id", nullable = false)
    private Long roleId;

    @Column(name = "permission_id", nullable = false)
    private Long permissionId;

    @Column(name = "granted_by")
    private Long grantedBy;

    /** ABAC 条件表达式，为空表示纯 RBAC */
    @Column(columnDefinition = "TEXT")
    private String condition;
}

