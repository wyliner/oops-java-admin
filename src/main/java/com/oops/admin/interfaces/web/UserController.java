package com.oops.admin.interfaces.web;

import com.oops.admin.application.identity.UserAppService;
import com.oops.admin.common.page.PageQuery;
import com.oops.admin.common.page.PageResult;
import com.oops.admin.common.response.R;
import com.oops.admin.interfaces.dto.req.CreateUserReq;
import com.oops.admin.interfaces.dto.req.UpdateUserReq;
import com.oops.admin.interfaces.dto.resp.UserResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理接口
 *
 * <p>接口层（interfaces）的 HTTP 控制器，委托 {@link UserAppService} 处理业务逻辑。
 */
@Tag(name = "用户管理")
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserAppService userAppService;

    /**
     * 分页查询用户列表
     *
     * @param pageQuery 分页查询参数
     * @return 用户列表分页信息
     */
    @Operation(summary = "分页查询用户列表")
    @GetMapping
    public R<PageResult<UserResp>> listUsers(@Valid final PageQuery pageQuery) {
        return R.ok(this.userAppService.listUsers(pageQuery));
    }

    /**
     * 根据 ID 查询用户详情
     *
     * @param id 用户 ID
     * @return 用户信息
     */
    @Operation(summary = "根据ID查询用户")
    @GetMapping("/{id}")
    public R<UserResp> getUserById(@Parameter(description = "用户ID") @PathVariable final Long id) {
        return R.ok(this.userAppService.getUserById(id));
    }

    /**
     * 创建新用户
     *
     * @param req 创建用户请求
     * @return 创建成功的用户信息
     */
    @Operation(summary = "创建用户")
    @PostMapping
    public R<UserResp> createUser(@Valid @RequestBody final CreateUserReq req) {
        return R.ok(this.userAppService.createUser(req));
    }

    /**
     * 更新用户信息
     *
     * @param id  用户 ID
     * @param req 更新用户请求
     * @return 更新后的用户信息
     */
    @Operation(summary = "更新用户")
    @PutMapping("/{id}")
    public R<UserResp> updateUser(@Parameter(description = "用户ID") @PathVariable final Long id,
                                   @Valid @RequestBody final UpdateUserReq req) {
        return R.ok(this.userAppService.updateUser(id, req));
    }

    /**
     * 根据 ID 删除用户
     *
     * @param id 用户 ID
     * @return 操作结果
     */
    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    public R<Void> deleteUser(@Parameter(description = "用户ID") @PathVariable final Long id) {
        this.userAppService.deleteUser(id);
        return R.ok();
    }

    /**
     * 启用指定用户
     *
     * @param id 用户 ID
     * @return 操作结果
     */
    @Operation(summary = "启用用户")
    @PutMapping("/{id}/enable")
    public R<Void> enableUser(@Parameter(description = "用户ID") @PathVariable final Long id) {
        this.userAppService.changeUserStatus(id, 1);
        return R.ok();
    }

    /**
     * 禁用指定用户
     *
     * @param id 用户 ID
     * @return 操作结果
     */
    @Operation(summary = "禁用用户")
    @PutMapping("/{id}/disable")
    public R<Void> disableUser(@Parameter(description = "用户ID") @PathVariable final Long id) {
        this.userAppService.changeUserStatus(id, 0);
        return R.ok();
    }
}
