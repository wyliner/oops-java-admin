package com.oops.admin.domain.identity.model;

import com.oops.admin.domain.shared.base.BaseAuditEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户聚合根
 *
 * <p>身份（identity）限界上下文的核心实体，负责管理用户的基本信息与认证状态。
 * {@code created_at} / {@code updated_at} 由 JPA Auditing 自动管理。
 */
@Getter
@Setter
@Entity
@Table(name = "user")
public class User extends BaseAuditEntity {

    @Column(nullable = false, unique = true, length = 64)
    private String username;

    @Column(nullable = false, unique = true, length = 128)
    private String email;

    @Column(length = 20)
    private String phone;

    @Column(name = "password_hash", length = 256)
    private String passwordHash;

    /** 状态：0=禁用，1=启用 */
    @Column(nullable = false)
    private Integer status = 1;

    /** 是否开启二次认证 */
    @Column(name = "mfa_enabled", nullable = false)
    private Integer mfaEnabled = 0;

    /** 上次 2FA 方式：email/sms/totp */
    @Column(name = "mfa_last_type", length = 16)
    private String mfaLastType;

    /** TOTP 密钥（AES 加密存储） */
    @Column(name = "totp_secret", length = 64)
    private String totpSecret;

    /** 是否超级管理员 */
    @Column(name = "is_super_admin", nullable = false)
    private Integer isSuperAdmin = 0;

    /** 最后登录时间（毫秒） */
    @Column(name = "last_login_at")
    private Long lastLoginAt;
}

