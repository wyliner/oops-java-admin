package com.oops.admin.interfaces.web;

import com.oops.admin.application.authorization.RoleAppService;
import com.oops.admin.common.page.PageQuery;
import com.oops.admin.common.page.PageResult;
import com.oops.admin.common.response.R;
import com.oops.admin.interfaces.dto.req.CreateRoleReq;
import com.oops.admin.interfaces.dto.resp.RoleResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 角色管理接口
 *
 * <p>接口层（interfaces）的 HTTP 控制器，委托 {@link RoleAppService} 处理业务逻辑。
 */
@Tag(name = "角色管理")
@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleAppService roleAppService;

    /**
     * 分页查询指定组织内的角色列表
     *
     * @param orgId     组织 ID
     * @param pageQuery 分页查询参数
     * @return 角色列表分页信息
     */
    @Operation(summary = "分页查询组织角色列表")
    @GetMapping
    public R<PageResult<RoleResp>> listRoles(
            @Parameter(description = "组织ID") @RequestParam final Long orgId,
            @Valid final PageQuery pageQuery) {
        return R.ok(this.roleAppService.listRoles(orgId, pageQuery));
    }

    /**
     * 根据 ID 查询角色详情
     *
     * @param id 角色 ID
     * @return 角色信息
     */
    @Operation(summary = "根据ID查询角色")
    @GetMapping("/{id}")
    public R<RoleResp> getRoleById(@Parameter(description = "角色ID") @PathVariable final Long id) {
        return R.ok(this.roleAppService.getRoleById(id));
    }

    /**
     * 创建角色
     *
     * @param req 创建角色请求
     * @return 创建成功的角色信息
     */
    @Operation(summary = "创建角色")
    @PostMapping
    public R<RoleResp> createRole(@Valid @RequestBody final CreateRoleReq req) {
        return R.ok(this.roleAppService.createRole(req));
    }

    /**
     * 删除角色（系统内置角色不可删除）
     *
     * @param id 角色 ID
     * @return 操作结果
     */
    @Operation(summary = "删除角色")
    @DeleteMapping("/{id}")
    public R<Void> deleteRole(@Parameter(description = "角色ID") @PathVariable final Long id) {
        this.roleAppService.deleteRole(id);
        return R.ok();
    }

    /**
     * 为用户分配角色，同步写入 Casbin 规则
     *
     * @param orgId  组织 ID
     * @param userId 用户 ID
     * @param roleId 角色 ID
     * @return 操作结果
     */
    @Operation(summary = "为用户分配角色")
    @PostMapping("/assign")
    public R<Void> assignRole(
            @Parameter(description = "组织ID") @RequestParam final Long orgId,
            @Parameter(description = "用户ID") @RequestParam final Long userId,
            @Parameter(description = "角色ID") @RequestParam final Long roleId) {
        this.roleAppService.assignRole(orgId, userId, roleId);
        return R.ok();
    }

    /**
     * 取消用户的角色，同步清理 Casbin 规则
     *
     * @param orgId  组织 ID
     * @param userId 用户 ID
     * @param roleId 角色 ID
     * @return 操作结果
     */
    @Operation(summary = "取消用户角色")
    @DeleteMapping("/revoke")
    public R<Void> revokeRole(
            @Parameter(description = "组织ID") @RequestParam final Long orgId,
            @Parameter(description = "用户ID") @RequestParam final Long userId,
            @Parameter(description = "角色ID") @RequestParam final Long roleId) {
        this.roleAppService.revokeRole(orgId, userId, roleId);
        return R.ok();
    }
}
