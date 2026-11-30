package com.oops.admin.interfaces.web;

import com.oops.admin.application.authorization.AuthorizationQueryService;
import com.oops.admin.common.response.R;
import com.oops.admin.interfaces.dto.resp.PermissionResp;
import com.oops.admin.interfaces.dto.resp.RoleResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 授权查询接口
 *
 * <p>这是接入其他内部系统用户授权的核心 REST 入口。其他系统可通过此接口：
 * <ul>
 *   <li>检查用户是否拥有某个权限（POST /auth/check）</li>
 *   <li>查询用户在组织内的角色列表（GET /auth/users/{userId}/roles）</li>
 *   <li>查询用户在组织内的权限列表（GET /auth/users/{userId}/permissions）</li>
 *   <li>查询用户所属的所有组织（GET /auth/users/{userId}/orgs）</li>
 *   <li>查询用户所有权限码（GET /auth/users/{userId}/permission-codes）</li>
 * </ul>
 *
 * <p>与其他系统集成时，建议通过内部网关认证（如 Service Token），
 * 确保授权查询接口不对外暴露。
 */
@Tag(name = "授权查询（内部系统接入）")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthorizationController {

    private final AuthorizationQueryService authorizationQueryService;

    /**
     * 检查用户在指定组织内是否拥有某个权限
     *
     * <p>这是其他系统做权限校验的最常用接口，性能敏感场景建议缓存结果。
     */
    @Operation(summary = "检查用户权限（供其他系统接入鉴权使用）")
    @GetMapping("/check")
    public R<Boolean> checkPermission(
            @Parameter(description = "用户ID") @RequestParam final Long userId,
            @Parameter(description = "组织ID") @RequestParam final Long orgId,
            @Parameter(description = "权限码，如 sys:user:create") @RequestParam final String permissionCode) {
        return R.ok(this.authorizationQueryService.hasPermission(userId, orgId, permissionCode));
    }

    /**
     * 查询用户在指定组织内的有效角色列表
     */
    @Operation(summary = "查询用户在组织内的角色列表")
    @GetMapping("/users/{userId}/roles")
    public R<List<RoleResp>> getUserRoles(
            @Parameter(description = "用户ID") @PathVariable final Long userId,
            @Parameter(description = "组织ID") @RequestParam final Long orgId) {
        return R.ok(this.authorizationQueryService.getUserRoles(userId, orgId));
    }

    /**
     * 查询用户在指定组织内的所有有效权限列表
     */
    @Operation(summary = "查询用户在组织内的权限列表")
    @GetMapping("/users/{userId}/permissions")
    public R<List<PermissionResp>> getUserPermissions(
            @Parameter(description = "用户ID") @PathVariable final Long userId,
            @Parameter(description = "组织ID") @RequestParam final Long orgId) {
        return R.ok(this.authorizationQueryService.getUserPermissions(userId, orgId));
    }

    /**
     * 查询用户所属的所有组织 ID 列表
     */
    @Operation(summary = "查询用户所属的组织列表")
    @GetMapping("/users/{userId}/orgs")
    public R<List<Long>> listUserOrgIds(
            @Parameter(description = "用户ID") @PathVariable final Long userId) {
        return R.ok(this.authorizationQueryService.listUserOrgIds(userId));
    }

    /**
     * 查询用户在指定组织内所有有效权限码列表（快速鉴权用）
     */
    @Operation(summary = "查询用户权限码列表（快速鉴权）")
    @GetMapping("/users/{userId}/permission-codes")
    public R<List<String>> getUserPermissionCodes(
            @Parameter(description = "用户ID") @PathVariable final Long userId,
            @Parameter(description = "组织ID") @RequestParam final Long orgId) {
        return R.ok(this.authorizationQueryService.getUserPermissionCodes(userId, orgId));
    }
}

