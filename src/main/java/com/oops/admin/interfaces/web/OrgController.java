package com.oops.admin.interfaces.web;

import com.oops.admin.application.organization.OrgAppService;
import com.oops.admin.common.page.PageQuery;
import com.oops.admin.common.page.PageResult;
import com.oops.admin.common.response.R;
import com.oops.admin.interfaces.dto.req.CreateOrgReq;
import com.oops.admin.interfaces.dto.req.UpdateOrgReq;
import com.oops.admin.interfaces.dto.resp.OrgResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 组织管理接口
 *
 * <p>接口层（interfaces）的 HTTP 控制器，委托 {@link OrgAppService} 处理业务逻辑。
 */
@Tag(name = "组织管理")
@RestController
@RequestMapping("/api/v1/orgs")
@RequiredArgsConstructor
public class OrgController {

    private final OrgAppService orgAppService;

    /**
     * 分页查询组织列表
     *
     * @param pageQuery 分页查询参数
     * @return 组织列表分页信息
     */
    @Operation(summary = "分页查询组织列表")
    @GetMapping
    public R<PageResult<OrgResp>> listOrgs(@Valid final PageQuery pageQuery) {
        return R.ok(this.orgAppService.listOrgs(pageQuery));
    }

    /**
     * 根据 ID 查询组织详情
     *
     * @param id 组织 ID
     * @return 组织信息
     */
    @Operation(summary = "根据ID查询组织")
    @GetMapping("/{id}")
    public R<OrgResp> getOrgById(@Parameter(description = "组织ID") @PathVariable final Long id) {
        return R.ok(this.orgAppService.getOrgById(id));
    }

    /**
     * 创建组织
     *
     * @param req 创建组织请求
     * @return 创建成功的组织信息
     */
    @Operation(summary = "创建组织")
    @PostMapping
    public R<OrgResp> createOrg(@Valid @RequestBody final CreateOrgReq req) {
        return R.ok(this.orgAppService.createOrg(req));
    }

    /**
     * 更新组织信息
     *
     * @param id  组织 ID
     * @param req 更新组织请求
     * @return 更新后的组织信息
     */
    @Operation(summary = "更新组织")
    @PutMapping("/{id}")
    public R<OrgResp> updateOrg(@Parameter(description = "组织ID") @PathVariable final Long id,
                                 @Valid @RequestBody final UpdateOrgReq req) {
        return R.ok(this.orgAppService.updateOrg(id, req));
    }

    /**
     * 根据 ID 删除组织
     *
     * @param id 组织 ID
     * @return 操作结果
     */
    @Operation(summary = "删除组织")
    @DeleteMapping("/{id}")
    public R<Void> deleteOrg(@Parameter(description = "组织ID") @PathVariable final Long id) {
        this.orgAppService.deleteOrg(id);
        return R.ok();
    }

    /**
     * 向组织添加成员
     *
     * @param orgId  组织 ID
     * @param userId 用户 ID
     * @return 操作结果
     */
    @Operation(summary = "添加组织成员")
    @PostMapping("/{orgId}/members/{userId}")
    public R<Void> addMember(@Parameter(description = "组织ID") @PathVariable final Long orgId,
                              @Parameter(description = "用户ID") @PathVariable final Long userId) {
        this.orgAppService.addMember(orgId, userId);
        return R.ok();
    }

    /**
     * 从组织移除成员（软删除，状态标记为已退出）
     *
     * @param orgId  组织 ID
     * @param userId 用户 ID
     * @return 操作结果
     */
    @Operation(summary = "移除组织成员")
    @DeleteMapping("/{orgId}/members/{userId}")
    public R<Void> removeMember(@Parameter(description = "组织ID") @PathVariable final Long orgId,
                                 @Parameter(description = "用户ID") @PathVariable final Long userId) {
        this.orgAppService.removeMember(orgId, userId);
        return R.ok();
    }
}
