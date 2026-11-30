-- ============================================================
-- 开发平台数据库初始化脚本
-- 版本: v1  文档参考: docs/design/v2.md
-- 适用: MySQL 8.0+  字符集: utf8mb4
-- ============================================================
-- 执行顺序: DDL → 枚举 → 资源/权限 → 角色 → Casbin 规则 → 系统配置 → 超管用户
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;
SET @now = (UNIX_TIMESTAMP(NOW(3)) * 1000); -- 毫秒时间戳

-- ============================================================
-- DDL
-- ============================================================

-- ------------------------------------------------------------
-- 1. 用户表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`
(
    `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户 ID',
    `username`       VARCHAR(64)  NOT NULL COMMENT '用户名，全局唯一',
    `email`          VARCHAR(128) NOT NULL COMMENT '邮箱，全局唯一',
    `phone`          VARCHAR(20)           COMMENT '手机号（可空）',
    `password_hash`  VARCHAR(256)          COMMENT '密码哈希（OAuth 登录可为空）',
    `status`         TINYINT      NOT NULL DEFAULT 1 COMMENT '0=禁用 1=启用',
    `mfa_enabled`    TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否开启二次认证',
    `mfa_last_type`  VARCHAR(16)           COMMENT '上次 2FA 方式: email/sms/totp',
    `totp_secret`    VARCHAR(64)           COMMENT 'TOTP 密钥（AES 加密存储）',
    `is_super_admin` TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '超级管理员标志',
    `last_login_at`  BIGINT                COMMENT '最后登录时间（毫秒）',
    `created_at`     BIGINT       NOT NULL COMMENT '创建时间（毫秒）',
    `updated_at`     BIGINT       NOT NULL COMMENT '更新时间（毫秒）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_email` (`email`),
    KEY `idx_phone` (`phone`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT '用户表';

-- ------------------------------------------------------------
-- 2. 组织表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `organization`;
CREATE TABLE `organization`
(
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '组织 ID',
    `parent_id`     BIGINT                COMMENT '父组织 ID，顶级为 NULL',
    `name`          VARCHAR(128) NOT NULL COMMENT '组织名称（普通文本）',
    `slug`          VARCHAR(64)  NOT NULL COMMENT 'URL 友好标识，全局唯一',
    `logo_url`      VARCHAR(256)          COMMENT 'Logo 地址',
    `description`   TEXT                  COMMENT '组织简介',
    `contact_email` VARCHAR(128)          COMMENT '联系邮箱',
    `status`        TINYINT      NOT NULL DEFAULT 1 COMMENT '0=禁用 1=启用',
    `owner_user_id` BIGINT       NOT NULL COMMENT '当前所有者用户 ID',
    `created_at`    BIGINT       NOT NULL COMMENT '创建时间（毫秒）',
    `updated_at`    BIGINT       NOT NULL COMMENT '更新时间（毫秒）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_slug` (`slug`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_owner_user_id` (`owner_user_id`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT '组织表';

-- ------------------------------------------------------------
-- 3. 组织成员表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `org_member`;
CREATE TABLE `org_member`
(
    `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    `org_id`      BIGINT   NOT NULL COMMENT '组织 ID',
    `user_id`     BIGINT   NOT NULL COMMENT '用户 ID',
    `join_type`   TINYINT  NOT NULL DEFAULT 0 COMMENT '0=申请 1=邀请 2=系统创建',
    `join_status` TINYINT  NOT NULL DEFAULT 0 COMMENT '0=待审批 1=已加入 2=已拒绝 3=已退出',
    `invited_by`  BIGINT            COMMENT '邀请人用户 ID',
    `approved_by` BIGINT            COMMENT '审批人用户 ID',
    `joined_at`   BIGINT            COMMENT '实际加入时间（毫秒）',
    `left_at`     BIGINT            COMMENT '退出时间（毫秒，软删除）',
    `created_at`  BIGINT   NOT NULL COMMENT '创建时间（毫秒）',
    `updated_at`  BIGINT   NOT NULL COMMENT '更新时间（毫秒）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_org_user` (`org_id`, `user_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_org_status` (`org_id`, `join_status`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT '组织成员表';

-- ------------------------------------------------------------
-- 4. 角色表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role`
(
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '角色 ID',
    `org_id`      BIGINT                COMMENT '所属组织 ID（NULL=系统内置角色）',
    `role_key`    VARCHAR(64)  NOT NULL COMMENT '角色标识码，系统角色前端以此为 i18n key',
    `name`        VARCHAR(64)           COMMENT '自建角色显示名称（普通文本）；系统内置角色留空，前端走 i18n',
    `description` VARCHAR(256)          COMMENT '角色描述（普通文本）',
    `is_system`   TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '1=系统内置不可删除 0=用户自建',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '0=禁用 1=启用',
    `created_by`  BIGINT                COMMENT '创建人 ID',
    `created_at`  BIGINT       NOT NULL COMMENT '创建时间（毫秒）',
    `updated_at`  BIGINT       NOT NULL COMMENT '更新时间（毫秒）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_org_role_key` (`org_id`, `role_key`),
    KEY `idx_org_id` (`org_id`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT '角色表';

-- ------------------------------------------------------------
-- 5. 用户角色关联表（同步写入 casbin_rule g 行）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `user_role`;
CREATE TABLE `user_role`
(
    `id`          BIGINT  NOT NULL AUTO_INCREMENT COMMENT '主键',
    `org_id`      BIGINT  NOT NULL COMMENT '组织 ID',
    `user_id`     BIGINT  NOT NULL COMMENT '用户 ID',
    `role_id`     BIGINT  NOT NULL COMMENT '角色 ID',
    `assigned_by` BIGINT           COMMENT '分配人 ID',
    `assigned_at` BIGINT  NOT NULL COMMENT '分配时间（毫秒）',
    `expires_at`  BIGINT           COMMENT '到期时间（毫秒，NULL=永不过期）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_org_user_role` (`org_id`, `user_id`, `role_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_role_id` (`role_id`),
    KEY `idx_expires_at` (`expires_at`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT '用户角色关联表';

-- ------------------------------------------------------------
-- 6. 资源表（菜单/页面/按钮/元素）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `resource`;
CREATE TABLE `resource`
(
    `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '资源 ID',
    `parent_id`      BIGINT                COMMENT '父资源 ID（顶级为 NULL）',
    `resource_key`   VARCHAR(128) NOT NULL COMMENT '全局唯一资源标识，用作 Casbin obj，如 sys:user',
    `resource_type`  VARCHAR(16)  NOT NULL COMMENT 'DIRECTORY / MENU / BUTTON / ELEMENT',
    `name_i18n_key`  VARCHAR(128) NOT NULL COMMENT '显示名称 i18n Key（系统内置资源专用）',
    `icon`           VARCHAR(64)           COMMENT '图标标识符（前端图标库 key）',
    `route_path`     VARCHAR(255)          COMMENT '前端路由路径，如 /system/user（仅 MENU）',
    `route_name`     VARCHAR(128)          COMMENT '前端路由命名，如 SystemUser（仅 MENU）',
    `component_path` VARCHAR(255)          COMMENT '前端组件路径，如 system/user/index（仅 MENU）',
    `redirect`       VARCHAR(255)          COMMENT '默认重定向路径（DIRECTORY 跳转首个子路由）',
    `hidden`         TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否在菜单中隐藏（如详情页）',
    `sort_order`     INT          NOT NULL DEFAULT 0 COMMENT '排序权重，越小越靠前',
    `meta_json`      TEXT                  COMMENT '扩展元数据 JSON，如 {"keepAlive":true}',
    `status`         TINYINT      NOT NULL DEFAULT 1 COMMENT '0=禁用 1=启用',
    `is_system`      TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '1=系统内置不可删除',
    `created_by`     BIGINT                COMMENT '创建人 ID',
    `created_at`     BIGINT       NOT NULL COMMENT '创建时间（毫秒）',
    `updated_at`     BIGINT       NOT NULL COMMENT '更新时间（毫秒）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_resource_key` (`resource_key`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_resource_type` (`resource_type`),
    KEY `idx_sort_order` (`parent_id`, `sort_order`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT '资源表（菜单/页面/按钮/元素）';

-- ------------------------------------------------------------
-- 7. 权限表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `permission`;
CREATE TABLE `permission`
(
    `id`                   BIGINT       NOT NULL AUTO_INCREMENT COMMENT '权限 ID',
    `resource_id`          BIGINT       NOT NULL COMMENT '关联资源 ID',
    `permission_code`      VARCHAR(192) NOT NULL COMMENT '权限码，全局唯一，如 sys:user:create',
    `action`               VARCHAR(32)  NOT NULL COMMENT '操作类型: access/read/create/update/delete/export/import/use/view/manage',
    `name_i18n_key`        VARCHAR(128) NOT NULL COMMENT '显示名 i18n Key',
    `description_i18n_key` VARCHAR(128)          COMMENT '描述 i18n Key',
    `status`               TINYINT      NOT NULL DEFAULT 1 COMMENT '0=禁用（Casbin 强制拒绝） 1=启用',
    `is_system`            TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '系统内置',
    `created_at`           BIGINT       NOT NULL COMMENT '创建时间（毫秒）',
    `updated_at`           BIGINT       NOT NULL COMMENT '更新时间（毫秒）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_permission_code` (`permission_code`),
    KEY `idx_resource_id` (`resource_id`),
    KEY `idx_action` (`action`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT '权限表';

-- ------------------------------------------------------------
-- 8. 角色权限关联表（同步写入 casbin_rule p 行）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `role_permission`;
CREATE TABLE `role_permission`
(
    `id`            BIGINT  NOT NULL AUTO_INCREMENT COMMENT '主键',
    `org_id`        BIGINT  NOT NULL COMMENT '所属组织 ID',
    `role_id`       BIGINT  NOT NULL COMMENT '角色 ID',
    `permission_id` BIGINT  NOT NULL COMMENT '权限 ID',
    `granted_by`    BIGINT           COMMENT '授权人 ID',
    `condition`     TEXT             COMMENT 'ABAC 条件表达式（为空=纯 RBAC）',
    `created_at`    BIGINT  NOT NULL COMMENT '创建时间（毫秒）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`),
    KEY `idx_org_id` (`org_id`),
    KEY `idx_permission_id` (`permission_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT '角色权限关联表';

-- ------------------------------------------------------------
-- 9. Casbin 策略规则表（权限引擎核心执行表）
-- p 行: v0=sub(role:N) v1=dom(org:N|*) v2=obj v3=act v4=eft v5=condition
-- g 行: v0=user:N|role:N  v1=dom(org:N|*) v2=role:N(上级角色)
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `casbin_rule`;
CREATE TABLE `casbin_rule`
(
    `id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `ptype`      VARCHAR(8)   NOT NULL COMMENT 'p=策略规则 g=角色归属/继承',
    `v0`         VARCHAR(256)          COMMENT 'p: sub(role:N) | g: user:N 或 role:N',
    `v1`         VARCHAR(256)          COMMENT 'p/g: dom(org:N 或 *)',
    `v2`         VARCHAR(256)          COMMENT 'p: obj(权限码) | g: 父角色(role:N)',
    `v3`         VARCHAR(256)          COMMENT 'p: act(操作动词 或 *)',
    `v4`         VARCHAR(256)          COMMENT 'p: eft(allow/deny)',
    `v5`         VARCHAR(512)          COMMENT 'p: ABAC condition 表达式（空=纯 RBAC）',
    `created_at` BIGINT       NOT NULL COMMENT '创建时间（毫秒）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_rule` (`ptype`, `v0`, `v1`, `v2`, `v3`, `v4`),
    KEY `idx_ptype_v0_v1` (`ptype`, `v0`(64), `v1`(64)),
    KEY `idx_ptype_v1_v2` (`ptype`, `v1`(64), `v2`(128))
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT 'Casbin 策略规则表';

-- ------------------------------------------------------------
-- 10. 系统配置表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `system_config`;
CREATE TABLE `system_config`
(
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `config_key`   VARCHAR(128) NOT NULL COMMENT '配置键，唯一，如 auth.mfa.enabled',
    `config_value` TEXT                  COMMENT '配置值',
    `value_type`   VARCHAR(16)  NOT NULL DEFAULT 'string' COMMENT 'string/int/bool/json',
    `description`  TEXT                  COMMENT '配置说明',
    `is_encrypted` TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否加密存储',
    `updated_by`   BIGINT                COMMENT '最后修改人 ID',
    `updated_at`   BIGINT       NOT NULL COMMENT '更新时间（毫秒）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT '系统配置表';

-- ------------------------------------------------------------
-- 11. 枚举类型表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `enum_type`;
CREATE TABLE `enum_type`
(
    `id`                   BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `group_code`           VARCHAR(64) NOT NULL COMMENT '枚举分组码，如 user_status',
    `item_value`           VARCHAR(64) NOT NULL COMMENT '枚举值',
    `value_type`           VARCHAR(8)  NOT NULL DEFAULT 'string' COMMENT 'int/bool/string',
    `name_i18n_key`        VARCHAR(128) NOT NULL COMMENT '显示名 i18n Key',
    `description_i18n_key` VARCHAR(128)          COMMENT '描述 i18n Key',
    `sort_order`           INT         NOT NULL DEFAULT 0 COMMENT '排序',
    `status`               TINYINT     NOT NULL DEFAULT 1 COMMENT '0=禁用 1=启用',
    `is_system`            TINYINT(1)  NOT NULL DEFAULT 1 COMMENT '系统内置，不可删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_group_value` (`group_code`, `item_value`),
    KEY `idx_group_code` (`group_code`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT '枚举类型表';

-- ------------------------------------------------------------
-- 12. 审计日志表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `audit_log`;
CREATE TABLE `audit_log`
(
    `id`           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `operator_id`  BIGINT                 COMMENT '操作人 ID',
    `org_id`       BIGINT                 COMMENT '操作所在组织 ID',
    `module`       VARCHAR(64)   NOT NULL COMMENT '所属模块，如 user/role/resource',
    `action`       VARCHAR(32)   NOT NULL COMMENT '操作类型: create/update/delete/assign',
    `target_id`    VARCHAR(64)            COMMENT '操作目标 ID',
    `target_type`  VARCHAR(64)            COMMENT '操作目标类型',
    `before_json`  LONGTEXT               COMMENT '操作前数据快照（JSON）',
    `after_json`   LONGTEXT               COMMENT '操作后数据快照（JSON）',
    `ip`           VARCHAR(64)            COMMENT '操作 IP',
    `user_agent`   VARCHAR(512)           COMMENT 'User-Agent',
    `remark`       VARCHAR(256)           COMMENT '备注',
    `created_at`   BIGINT        NOT NULL COMMENT '操作时间（毫秒）',
    PRIMARY KEY (`id`),
    KEY `idx_operator_id` (`operator_id`),
    KEY `idx_org_id` (`org_id`),
    KEY `idx_module_action` (`module`, `action`),
    KEY `idx_created_at` (`created_at`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT '审计日志表';

SET FOREIGN_KEY_CHECKS = 1;


-- ============================================================
-- 初始数据
-- ============================================================

-- ------------------------------------------------------------
-- 枚举类型初始数据
-- ------------------------------------------------------------
INSERT INTO `enum_type` (`group_code`, `item_value`, `value_type`, `name_i18n_key`, `sort_order`, `status`,
                         `is_system`)
VALUES
-- 用户状态
('user_status', '0', 'int', 'enum.user_status.disabled', 0, 1, 1),
('user_status', '1', 'int', 'enum.user_status.enabled', 1, 1, 1),
-- 组织状态
('org_status', '0', 'int', 'enum.org_status.disabled', 0, 1, 1),
('org_status', '1', 'int', 'enum.org_status.enabled', 1, 1, 1),
-- 加入方式
('join_type', '0', 'int', 'enum.join_type.apply', 0, 1, 1),
('join_type', '1', 'int', 'enum.join_type.invite', 1, 1, 1),
('join_type', '2', 'int', 'enum.join_type.system', 2, 1, 1),
-- 加入状态
('join_status', '0', 'int', 'enum.join_status.pending', 0, 1, 1),
('join_status', '1', 'int', 'enum.join_status.joined', 1, 1, 1),
('join_status', '2', 'int', 'enum.join_status.rejected', 2, 1, 1),
('join_status', '3', 'int', 'enum.join_status.left', 3, 1, 1),
-- 资源类型
('resource_type', 'DIRECTORY', 'string', 'enum.resource_type.directory', 0, 1, 1),
('resource_type', 'MENU', 'string', 'enum.resource_type.menu', 1, 1, 1),
('resource_type', 'BUTTON', 'string', 'enum.resource_type.button', 2, 1, 1),
('resource_type', 'ELEMENT', 'string', 'enum.resource_type.element', 3, 1, 1),
-- 权限操作类型
('permission_action', 'access', 'string', 'enum.permission_action.access', 0, 1, 1),
('permission_action', 'read', 'string', 'enum.permission_action.read', 1, 1, 1),
('permission_action', 'create', 'string', 'enum.permission_action.create', 2, 1, 1),
('permission_action', 'update', 'string', 'enum.permission_action.update', 3, 1, 1),
('permission_action', 'delete', 'string', 'enum.permission_action.delete', 4, 1, 1),
('permission_action', 'export', 'string', 'enum.permission_action.export', 5, 1, 1),
('permission_action', 'import', 'string', 'enum.permission_action.import', 6, 1, 1),
('permission_action', 'use', 'string', 'enum.permission_action.use', 7, 1, 1),
('permission_action', 'view', 'string', 'enum.permission_action.view', 8, 1, 1),
('permission_action', 'manage', 'string', 'enum.permission_action.manage', 9, 1, 1),
-- 2FA 方式
('mfa_type', 'email', 'string', 'enum.mfa_type.email', 0, 1, 1),
('mfa_type', 'sms', 'string', 'enum.mfa_type.sms', 1, 1, 1),
('mfa_type', 'totp', 'string', 'enum.mfa_type.totp', 2, 1, 1),
-- 配置值类型
('config_value_type', 'string', 'string', 'enum.config_value_type.string', 0, 1, 1),
('config_value_type', 'int', 'string', 'enum.config_value_type.int', 1, 1, 1),
('config_value_type', 'bool', 'string', 'enum.config_value_type.bool', 2, 1, 1),
('config_value_type', 'json', 'string', 'enum.config_value_type.json', 3, 1, 1);

-- ------------------------------------------------------------
-- 系统内置角色（org_id=NULL 表示平台级角色）
-- id: 1=super_admin  2=org_owner  3=org_admin  4=org_member
-- ------------------------------------------------------------
INSERT INTO `role` (`id`, `org_id`, `role_key`, `name`, `description`, `is_system`, `status`, `created_at`, `updated_at`)
VALUES
(1, NULL, 'super_admin', NULL, '超级管理员，跨所有组织拥有全部权限', 1, 1, @now, @now),
(2, NULL, 'org_owner',   NULL, '组织所有者，继承 org_admin，可移交/解散组织', 1, 1, @now, @now),
(3, NULL, 'org_admin',   NULL, '组织管理员，管理组织内用户、角色和资源配置', 1, 1, @now, @now),
(4, NULL, 'org_member',  NULL, '普通成员，仅拥有基础菜单访问权限', 1, 1, @now, @now);

-- ------------------------------------------------------------
-- 资源树（系统内置）
-- 层级: DIRECTORY → MENU → BUTTON/ELEMENT
-- ------------------------------------------------------------
INSERT INTO `resource` (`id`, `parent_id`, `resource_key`, `resource_type`, `name_i18n_key`, `icon`,
                        `route_path`, `route_name`, `component_path`, `redirect`,
                        `hidden`, `sort_order`, `meta_json`, `status`, `is_system`, `created_at`, `updated_at`)
VALUES
-- ── 系统管理目录
(1,  NULL, 'sys',                    'DIRECTORY', 'menu.sys',                    'SettingOutlined',    NULL,                NULL,                   NULL,                            '/sys/user', 0, 1,  NULL,                  1, 1, @now, @now),

-- ── 用户管理菜单
(2,  1,    'sys:user',               'MENU',      'menu.sys.user',               'UserOutlined',       '/sys/user',         'SysUser',              'system/user/index',             NULL,        0, 1,  '{"keepAlive":true}',  1, 1, @now, @now),
(3,  2,    'sys:user:btn:create',    'BUTTON',    'btn.create',                  NULL,                 NULL,                NULL,                   NULL,                            NULL,        0, 1,  NULL,                  1, 1, @now, @now),
(4,  2,    'sys:user:btn:update',    'BUTTON',    'btn.update',                  NULL,                 NULL,                NULL,                   NULL,                            NULL,        0, 2,  NULL,                  1, 1, @now, @now),
(5,  2,    'sys:user:btn:delete',    'BUTTON',    'btn.delete',                  NULL,                 NULL,                NULL,                   NULL,                            NULL,        0, 3,  NULL,                  1, 1, @now, @now),
(6,  2,    'sys:user:btn:export',    'BUTTON',    'btn.export',                  NULL,                 NULL,                NULL,                   NULL,                            NULL,        0, 4,  NULL,                  1, 1, @now, @now),
(7,  2,    'sys:user:btn:import',    'BUTTON',    'btn.import',                  NULL,                 NULL,                NULL,                   NULL,                            NULL,        0, 5,  NULL,                  1, 1, @now, @now),
(8,  2,    'sys:user:btn:reset_pwd', 'BUTTON',    'btn.reset_pwd',               NULL,                 NULL,                NULL,                   NULL,                            NULL,        0, 6,  NULL,                  1, 1, @now, @now),
(9,  2,    'sys:user:elem:phone',    'ELEMENT',   'field.phone',                 NULL,                 NULL,                NULL,                   NULL,                            NULL,        0, 1,  NULL,                  1, 1, @now, @now),

-- ── 组织管理菜单
(10, 1,    'sys:org',                'MENU',      'menu.sys.org',                'ClusterOutlined',    '/sys/org',          'SysOrg',               'system/org/index',              NULL,        0, 2,  '{"keepAlive":true}',  1, 1, @now, @now),
(11, 10,   'sys:org:btn:create',     'BUTTON',    'btn.create',                  NULL,                 NULL,                NULL,                   NULL,                            NULL,        0, 1,  NULL,                  1, 1, @now, @now),
(12, 10,   'sys:org:btn:update',     'BUTTON',    'btn.update',                  NULL,                 NULL,                NULL,                   NULL,                            NULL,        0, 2,  NULL,                  1, 1, @now, @now),
(13, 10,   'sys:org:btn:delete',     'BUTTON',    'btn.delete',                  NULL,                 NULL,                NULL,                   NULL,                            NULL,        0, 3,  NULL,                  1, 1, @now, @now),
(14, 10,   'sys:org:btn:disable',    'BUTTON',    'btn.disable',                 NULL,                 NULL,                NULL,                   NULL,                            NULL,        0, 4,  NULL,                  1, 1, @now, @now),

-- ── 角色管理菜单
(15, 1,    'sys:role',               'MENU',      'menu.sys.role',               'TeamOutlined',       '/sys/role',         'SysRole',              'system/role/index',             NULL,        0, 3,  '{"keepAlive":true}',  1, 1, @now, @now),
(16, 15,   'sys:role:btn:create',    'BUTTON',    'btn.create',                  NULL,                 NULL,                NULL,                   NULL,                            NULL,        0, 1,  NULL,                  1, 1, @now, @now),
(17, 15,   'sys:role:btn:update',    'BUTTON',    'btn.update',                  NULL,                 NULL,                NULL,                   NULL,                            NULL,        0, 2,  NULL,                  1, 1, @now, @now),
(18, 15,   'sys:role:btn:delete',    'BUTTON',    'btn.delete',                  NULL,                 NULL,                NULL,                   NULL,                            NULL,        0, 3,  NULL,                  1, 1, @now, @now),
(19, 15,   'sys:role:btn:assign',    'BUTTON',    'btn.assign_permission',       NULL,                 NULL,                NULL,                   NULL,                            NULL,        0, 4,  NULL,                  1, 1, @now, @now),

-- ── 资源管理菜单（仅超管可见）
(20, 1,    'sys:resource',           'MENU',      'menu.sys.resource',           'AppstoreOutlined',   '/sys/resource',     'SysResource',          'system/resource/index',         NULL,        0, 4,  '{"keepAlive":true}',  1, 1, @now, @now),
(21, 20,   'sys:resource:btn:create','BUTTON',    'btn.create',                  NULL,                 NULL,                NULL,                   NULL,                            NULL,        0, 1,  NULL,                  1, 1, @now, @now),
(22, 20,   'sys:resource:btn:update','BUTTON',    'btn.update',                  NULL,                 NULL,                NULL,                   NULL,                            NULL,        0, 2,  NULL,                  1, 1, @now, @now),
(23, 20,   'sys:resource:btn:delete','BUTTON',    'btn.delete',                  NULL,                 NULL,                NULL,                   NULL,                            NULL,        0, 3,  NULL,                  1, 1, @now, @now),

-- ── 权限管理菜单（仅超管可见）
(24, 1,    'sys:permission',         'MENU',      'menu.sys.permission',         'SafetyOutlined',     '/sys/permission',   'SysPermission',        'system/permission/index',       NULL,        0, 5,  '{"keepAlive":true}',  1, 1, @now, @now),

-- ── 系统配置菜单（仅超管可见）
(25, 1,    'sys:config',             'MENU',      'menu.sys.config',             'ToolOutlined',       '/sys/config',       'SysConfig',            'system/config/index',           NULL,        0, 6,  '{"keepAlive":true}',  1, 1, @now, @now),
(26, 25,   'sys:config:btn:update',  'BUTTON',    'btn.update',                  NULL,                 NULL,                NULL,                   NULL,                            NULL,        0, 1,  NULL,                  1, 1, @now, @now),

-- ── 枚举管理菜单（仅超管可见）
(27, 1,    'sys:enum',               'MENU',      'menu.sys.enum',               'UnorderedListOutlined','/sys/enum',       'SysEnum',              'system/enum/index',             NULL,        0, 7,  '{"keepAlive":true}',  1, 1, @now, @now),
(28, 27,   'sys:enum:btn:create',    'BUTTON',    'btn.create',                  NULL,                 NULL,                NULL,                   NULL,                            NULL,        0, 1,  NULL,                  1, 1, @now, @now),
(29, 27,   'sys:enum:btn:update',    'BUTTON',    'btn.update',                  NULL,                 NULL,                NULL,                   NULL,                            NULL,        0, 2,  NULL,                  1, 1, @now, @now),
(30, 27,   'sys:enum:btn:delete',    'BUTTON',    'btn.delete',                  NULL,                 NULL,                NULL,                   NULL,                            NULL,        0, 3,  NULL,                  1, 1, @now, @now),

-- ── 审计日志菜单（仅超管/org_admin 可见）
(31, 1,    'sys:audit',              'MENU',      'menu.sys.audit',              'AuditOutlined',      '/sys/audit',        'SysAudit',             'system/audit/index',            NULL,        0, 8,  '{"keepAlive":true}',  1, 1, @now, @now);

-- ------------------------------------------------------------
-- 权限数据（与资源一一对应，按 {resource_key}:{action} 命名）
-- ------------------------------------------------------------
INSERT INTO `permission` (`id`, `resource_id`, `permission_code`, `action`, `name_i18n_key`, `status`, `is_system`, `created_at`, `updated_at`)
VALUES
-- sys 目录
(1,   1,  'sys:access',                   'access', 'perm.sys.access',                    1, 1, @now, @now),

-- sys:user 菜单
(2,   2,  'sys:user:access',              'access', 'perm.sys.user.access',               1, 1, @now, @now),
(3,   2,  'sys:user:read',                'read',   'perm.sys.user.read',                 1, 1, @now, @now),
(4,   2,  'sys:user:create',              'create', 'perm.sys.user.create',               1, 1, @now, @now),
(5,   2,  'sys:user:update',              'update', 'perm.sys.user.update',               1, 1, @now, @now),
(6,   2,  'sys:user:delete',              'delete', 'perm.sys.user.delete',               1, 1, @now, @now),
(7,   2,  'sys:user:export',              'export', 'perm.sys.user.export',               1, 1, @now, @now),
(8,   2,  'sys:user:import',              'import', 'perm.sys.user.import',               1, 1, @now, @now),
(9,   2,  'sys:user:manage',              'manage', 'perm.sys.user.manage',               1, 1, @now, @now),
-- sys:user 按钮
(10,  3,  'sys:user:btn:create:use',      'use',    'perm.sys.user.btn.create',           1, 1, @now, @now),
(11,  4,  'sys:user:btn:update:use',      'use',    'perm.sys.user.btn.update',           1, 1, @now, @now),
(12,  5,  'sys:user:btn:delete:use',      'use',    'perm.sys.user.btn.delete',           1, 1, @now, @now),
(13,  6,  'sys:user:btn:export:use',      'use',    'perm.sys.user.btn.export',           1, 1, @now, @now),
(14,  7,  'sys:user:btn:import:use',      'use',    'perm.sys.user.btn.import',           1, 1, @now, @now),
(15,  8,  'sys:user:btn:reset_pwd:use',   'use',    'perm.sys.user.btn.reset_pwd',        1, 1, @now, @now),
-- sys:user 元素
(16,  9,  'sys:user:elem:phone:view',     'view',   'perm.sys.user.elem.phone',           1, 1, @now, @now),

-- sys:org 菜单
(17, 10,  'sys:org:access',               'access', 'perm.sys.org.access',                1, 1, @now, @now),
(18, 10,  'sys:org:read',                 'read',   'perm.sys.org.read',                  1, 1, @now, @now),
(19, 10,  'sys:org:create',               'create', 'perm.sys.org.create',                1, 1, @now, @now),
(20, 10,  'sys:org:update',               'update', 'perm.sys.org.update',                1, 1, @now, @now),
(21, 10,  'sys:org:delete',               'delete', 'perm.sys.org.delete',                1, 1, @now, @now),
(22, 10,  'sys:org:manage',               'manage', 'perm.sys.org.manage',                1, 1, @now, @now),
-- sys:org 按钮
(23, 11,  'sys:org:btn:create:use',       'use',    'perm.sys.org.btn.create',            1, 1, @now, @now),
(24, 12,  'sys:org:btn:update:use',       'use',    'perm.sys.org.btn.update',            1, 1, @now, @now),
(25, 13,  'sys:org:btn:delete:use',       'use',    'perm.sys.org.btn.delete',            1, 1, @now, @now),
(26, 14,  'sys:org:btn:disable:use',      'use',    'perm.sys.org.btn.disable',           1, 1, @now, @now),

-- sys:role 菜单
(27, 15,  'sys:role:access',              'access', 'perm.sys.role.access',               1, 1, @now, @now),
(28, 15,  'sys:role:read',                'read',   'perm.sys.role.read',                 1, 1, @now, @now),
(29, 15,  'sys:role:create',              'create', 'perm.sys.role.create',               1, 1, @now, @now),
(30, 15,  'sys:role:update',              'update', 'perm.sys.role.update',               1, 1, @now, @now),
(31, 15,  'sys:role:delete',              'delete', 'perm.sys.role.delete',               1, 1, @now, @now),
(32, 15,  'sys:role:manage',              'manage', 'perm.sys.role.manage',               1, 1, @now, @now),
-- sys:role 按钮
(33, 16,  'sys:role:btn:create:use',      'use',    'perm.sys.role.btn.create',           1, 1, @now, @now),
(34, 17,  'sys:role:btn:update:use',      'use',    'perm.sys.role.btn.update',           1, 1, @now, @now),
(35, 18,  'sys:role:btn:delete:use',      'use',    'perm.sys.role.btn.delete',           1, 1, @now, @now),
(36, 19,  'sys:role:btn:assign:use',      'use',    'perm.sys.role.btn.assign',           1, 1, @now, @now),

-- sys:resource 菜单
(37, 20,  'sys:resource:access',          'access', 'perm.sys.resource.access',           1, 1, @now, @now),
(38, 20,  'sys:resource:read',            'read',   'perm.sys.resource.read',             1, 1, @now, @now),
(39, 20,  'sys:resource:create',          'create', 'perm.sys.resource.create',           1, 1, @now, @now),
(40, 20,  'sys:resource:update',          'update', 'perm.sys.resource.update',           1, 1, @now, @now),
(41, 20,  'sys:resource:delete',          'delete', 'perm.sys.resource.delete',           1, 1, @now, @now),
(42, 20,  'sys:resource:manage',          'manage', 'perm.sys.resource.manage',           1, 1, @now, @now),
-- sys:resource 按钮
(43, 21,  'sys:resource:btn:create:use',  'use',    'perm.sys.resource.btn.create',       1, 1, @now, @now),
(44, 22,  'sys:resource:btn:update:use',  'use',    'perm.sys.resource.btn.update',       1, 1, @now, @now),
(45, 23,  'sys:resource:btn:delete:use',  'use',    'perm.sys.resource.btn.delete',       1, 1, @now, @now),

-- sys:permission 菜单
(46, 24,  'sys:permission:access',        'access', 'perm.sys.permission.access',         1, 1, @now, @now),
(47, 24,  'sys:permission:read',          'read',   'perm.sys.permission.read',           1, 1, @now, @now),
(48, 24,  'sys:permission:update',        'update', 'perm.sys.permission.update',         1, 1, @now, @now),
(49, 24,  'sys:permission:manage',        'manage', 'perm.sys.permission.manage',         1, 1, @now, @now),

-- sys:config 菜单
(50, 25,  'sys:config:access',            'access', 'perm.sys.config.access',             1, 1, @now, @now),
(51, 25,  'sys:config:read',              'read',   'perm.sys.config.read',               1, 1, @now, @now),
(52, 25,  'sys:config:update',            'update', 'perm.sys.config.update',             1, 1, @now, @now),
(53, 25,  'sys:config:manage',            'manage', 'perm.sys.config.manage',             1, 1, @now, @now),
(54, 26,  'sys:config:btn:update:use',    'use',    'perm.sys.config.btn.update',         1, 1, @now, @now),

-- sys:enum 菜单
(55, 27,  'sys:enum:access',              'access', 'perm.sys.enum.access',               1, 1, @now, @now),
(56, 27,  'sys:enum:read',                'read',   'perm.sys.enum.read',                 1, 1, @now, @now),
(57, 27,  'sys:enum:create',              'create', 'perm.sys.enum.create',               1, 1, @now, @now),
(58, 27,  'sys:enum:update',              'update', 'perm.sys.enum.update',               1, 1, @now, @now),
(59, 27,  'sys:enum:delete',              'delete', 'perm.sys.enum.delete',               1, 1, @now, @now),
(60, 27,  'sys:enum:manage',              'manage', 'perm.sys.enum.manage',               1, 1, @now, @now),
(61, 28,  'sys:enum:btn:create:use',      'use',    'perm.sys.enum.btn.create',           1, 1, @now, @now),
(62, 29,  'sys:enum:btn:update:use',      'use',    'perm.sys.enum.btn.update',           1, 1, @now, @now),
(63, 30,  'sys:enum:btn:delete:use',      'use',    'perm.sys.enum.btn.delete',           1, 1, @now, @now),

-- sys:audit 菜单
(64, 31,  'sys:audit:access',             'access', 'perm.sys.audit.access',              1, 1, @now, @now),
(65, 31,  'sys:audit:read',               'read',   'perm.sys.audit.read',                1, 1, @now, @now),
(66, 31,  'sys:audit:export',             'export', 'perm.sys.audit.export',              1, 1, @now, @now);

-- ------------------------------------------------------------
-- Casbin 规则初始化
-- ------------------------------------------------------------

-- 1. super_admin 全域全资源全操作（* 匹配所有 domain/obj/act）
INSERT INTO `casbin_rule` (`ptype`, `v0`, `v1`, `v2`, `v3`, `v4`, `v5`, `created_at`)
VALUES ('p', 'role:1', '*', '*', '*', 'allow', '', @now);

-- 2. org_owner 继承 org_admin（在任意 domain 内）
INSERT INTO `casbin_rule` (`ptype`, `v0`, `v1`, `v2`, `v3`, `v4`, `v5`, `created_at`)
VALUES ('g', 'role:2', '*', 'role:3', NULL, NULL, NULL, @now);

-- 3. org_admin 组织内权限（sys:user / sys:org / sys:role 管理权限）
INSERT INTO `casbin_rule` (`ptype`, `v0`, `v1`, `v2`, `v3`, `v4`, `v5`, `created_at`)
VALUES
('p', 'role:3', '*', 'sys:access',         'access', 'allow', '', @now),
('p', 'role:3', '*', 'sys:user:manage',    'manage', 'allow', '', @now),
('p', 'role:3', '*', 'sys:org:manage',     'manage', 'allow', '', @now),
('p', 'role:3', '*', 'sys:role:manage',    'manage', 'allow', '', @now),
('p', 'role:3', '*', 'sys:audit:access',   'access', 'allow', '', @now),
('p', 'role:3', '*', 'sys:audit:read',     'read',   'allow', '', @now);

-- 4. org_member 基础访问权限（仅能看到 sys 目录及用户列表）
INSERT INTO `casbin_rule` (`ptype`, `v0`, `v1`, `v2`, `v3`, `v4`, `v5`, `created_at`)
VALUES
('p', 'role:4', '*', 'sys:access',      'access', 'allow', '', @now),
('p', 'role:4', '*', 'sys:user:access', 'access', 'allow', '', @now),
('p', 'role:4', '*', 'sys:user:read',   'read',   'allow', '', @now);

-- 5. 初始超级管理员用户（id=1）拥有 super_admin 角色（全域）
INSERT INTO `casbin_rule` (`ptype`, `v0`, `v1`, `v2`, `v3`, `v4`, `v5`, `created_at`)
VALUES ('g', 'user:1', '*', 'role:1', NULL, NULL, NULL, @now);

-- ------------------------------------------------------------
-- 初始超级管理员用户
-- 账号: admin  邮箱: admin@example.com
-- 密码: 请在首次启动后通过后台修改（password_hash 留空）
-- ------------------------------------------------------------
INSERT INTO `user` (`id`, `username`, `email`, `password_hash`, `status`, `is_super_admin`, `created_at`, `updated_at`)
VALUES (1, 'admin', 'admin@example.com', NULL, 1, 1, @now, @now);

-- ------------------------------------------------------------
-- 系统配置初始值
-- ------------------------------------------------------------
INSERT INTO `system_config` (`config_key`, `config_value`, `value_type`, `description`, `is_encrypted`, `updated_at`)
VALUES
('auth.jwt.secret',             '',       'string', 'JWT 签名密钥（生产环境必须修改）',            1, @now),
('auth.jwt.expire_seconds',     '86400',  'int',    'JWT 有效期（秒），默认 24 小时',              0, @now),
('auth.mfa.enabled',            'false',  'bool',   '是否启用二次认证',                           0, @now),
('auth.mfa.totp_issuer',        'OopsAdmin','string','TOTP 应用显示名称',                         0, @now),
('auth.register.enabled',       'true',   'bool',   '是否开放邮箱注册',                           0, @now),
('auth.oauth.github.enabled',   'false',  'bool',   '是否启用 GitHub OAuth2 登录',                0, @now),
('auth.oauth.google.enabled',   'false',  'bool',   '是否启用 Google OAuth2 登录',                0, @now),
('email.smtp.host',             '',       'string', 'SMTP 服务器地址',                            0, @now),
('email.smtp.port',             '465',    'int',    'SMTP 端口',                                  0, @now),
('email.smtp.username',         '',       'string', 'SMTP 账号',                                  0, @now),
('email.smtp.password',         '',       'string', 'SMTP 密码',                                  1, @now),
('email.smtp.from',             '',       'string', '发件人地址',                                  0, @now),
('email.code.expire_seconds',   '300',    'int',    '邮箱验证码有效期（秒），默认 5 分钟',          0, @now),
('org.max_per_user',            '10',     'int',    '单用户最多创建组织数',                         0, @now),
('upload.max_size_mb',          '10',     'int',    '上传文件大小限制（MB）',                       0, @now);

