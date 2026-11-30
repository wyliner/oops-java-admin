package com.oops.admin.common.response;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 业务响应码枚举
 *
 * <p>码段规划：
 * <ul>
 *   <li>0      - 成功</li>
 *   <li>1xxx   - 通用/HTTP 协议错误</li>
 *   <li>2xxx   - 用户模块</li>
 *   <li>3xxx   - 组织模块</li>
 *   <li>4xxx   - 角色模块</li>
 *   <li>5xxx   - 资源模块</li>
 *   <li>6xxx   - 权限模块</li>
 *   <li>7xxx   - 系统配置模块</li>
 *   <li>8xxx   - 枚举模块</li>
 *   <li>9xxx   - 系统级错误（非业务）</li>
 * </ul>
 */
@Getter
public enum ResponseCode implements Code<Integer> {

    // ── 成功
    /** 请求成功 */
    SUCCESS(0, "Success", HttpStatus.OK),

    // ── 通用 HTTP 协议错误（1xxx）
    /** 请求参数无效 */
    INVALID_PARAMETER(1001, "Invalid parameter", HttpStatus.BAD_REQUEST),
    /** 请求方法不支持 */
    HTTP_METHOD_ERROR(1002, "HTTP method not supported", HttpStatus.METHOD_NOT_ALLOWED),
    /** 请求内容类型错误 */
    HTTP_CONTENT_TYPE_ERROR(1003, "Content type not supported", HttpStatus.UNSUPPORTED_MEDIA_TYPE),
    /** 缺少请求参数 */
    MISSING_PARAMETER(1004, "Missing request parameter", HttpStatus.BAD_REQUEST),
    /** 路由不存在（HTTP 404） */
    ROUTE_NOT_FOUND(1005, "Route not found", HttpStatus.NOT_FOUND),
    /** 业务数据不存在（返回 400，区别于路由 404） */
    DATA_NOT_EXISTS(1006, "Data not exists", HttpStatus.BAD_REQUEST),
    /** 数据已存在 */
    DATA_ALREADY_EXISTS(1007, "Data already exists", HttpStatus.CONFLICT),
    /** 未认证 */
    UNAUTHORIZED(1008, "Unauthorized", HttpStatus.UNAUTHORIZED),
    /** 无权限 */
    FORBIDDEN(1009, "Forbidden", HttpStatus.FORBIDDEN),
    // ── 用户模块（2xxx）
    /** 用户名或密码错误 */
    USERNAME_OR_PASSWORD_ERROR(2001, "Username or password error", HttpStatus.BAD_REQUEST),
    /** 用户已被禁用 */
    USER_DISABLED(2002, "User is disabled", HttpStatus.FORBIDDEN),
    /** 用户不存在 */
    USER_NOT_EXISTS(2003, "User does not exist", HttpStatus.BAD_REQUEST),
    /** 用户名已存在 */
    USERNAME_ALREADY_EXISTS(2004, "Username already exists", HttpStatus.CONFLICT),
    /** 邮箱已存在 */
    EMAIL_ALREADY_EXISTS(2005, "Email already exists", HttpStatus.CONFLICT),

    // ── 组织模块（3xxx）
    /** 组织不存在 */
    ORG_NOT_EXISTS(3001, "Organization does not exist", HttpStatus.BAD_REQUEST),
    /** 组织标识已存在 */
    ORG_SLUG_EXISTS(3002, "Organization slug already exists", HttpStatus.CONFLICT),
    /** 用户已在组织中 */
    USER_ALREADY_IN_ORG(3003, "User already in organization", HttpStatus.CONFLICT),
    /** 成员不在组织中 */
    MEMBER_NOT_IN_ORG(3004, "Member not in organization", HttpStatus.BAD_REQUEST),

    // ── 角色模块（4xxx）
    /** 角色不存在 */
    ROLE_NOT_EXISTS(4001, "Role does not exist", HttpStatus.BAD_REQUEST),
    /** 系统内置角色不可删除 */
    SYSTEM_ROLE_CANNOT_DELETE(4002, "System role cannot be deleted", HttpStatus.FORBIDDEN),
    /** 角色标识已存在 */
    ROLE_KEY_EXISTS(4003, "Role key already exists", HttpStatus.CONFLICT),

    // ── 资源模块（5xxx）
    /** 资源不存在 */
    RESOURCE_NOT_EXISTS(5001, "Resource does not exist", HttpStatus.BAD_REQUEST),
    /** 系统内置资源不可删除 */
    SYSTEM_RESOURCE_CANNOT_DELETE(5002, "System resource cannot be deleted", HttpStatus.FORBIDDEN),
    /** 资源标识已存在 */
    RESOURCE_KEY_EXISTS(5003, "Resource key already exists", HttpStatus.CONFLICT),

    // ── 权限模块（6xxx）
    /** 权限不存在 */
    PERMISSION_NOT_EXISTS(6001, "Permission does not exist", HttpStatus.BAD_REQUEST),
    /** 权限码已存在 */
    PERMISSION_CODE_EXISTS(6002, "Permission code already exists", HttpStatus.CONFLICT),

    // ── 系统配置模块（7xxx）
    /** 配置键不存在 */
    CONFIG_NOT_EXISTS(7001, "Config key does not exist", HttpStatus.BAD_REQUEST),
    /** 配置键已存在 */
    CONFIG_KEY_EXISTS(7002, "Config key already exists", HttpStatus.CONFLICT),

    // ── 枚举模块（8xxx）
    /** 枚举项不存在 */
    ENUM_NOT_EXISTS(8001, "Enum item does not exist", HttpStatus.BAD_REQUEST),
    /** 枚举项已存在 */
    ENUM_ALREADY_EXISTS(8002, "Enum item already exists", HttpStatus.CONFLICT),
    /** 系统内置枚举不可删除 */
    SYSTEM_ENUM_CANNOT_DELETE(8003, "System enum item cannot be deleted", HttpStatus.FORBIDDEN),

    // ── 系统级错误（9xxx）——非业务错误，不应被 BusinessException 使用
    /** 服务器内部错误 */
    INTERNAL_SERVER_ERROR(9000, "Internal server error", HttpStatus.INTERNAL_SERVER_ERROR);

    private final Integer code;
    private final String message;
    private final HttpStatus httpStatus;

    ResponseCode(final Integer code, final String message, final HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}
