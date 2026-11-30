package com.oops.admin.interfaces.web;

import com.oops.admin.application.resource.ResourceAppService;
import com.oops.admin.common.response.R;
import com.oops.admin.interfaces.dto.req.CreateResourceReq;
import com.oops.admin.interfaces.dto.resp.ResourceResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 资源管理接口
 *
 * <p>接口层（interfaces）的 HTTP 控制器，委托 {@link ResourceAppService} 处理业务逻辑。
 */
@Tag(name = "资源管理")
@RestController
@RequestMapping("/api/v1/resources")
@RequiredArgsConstructor
public class ResourceController {

    private final ResourceAppService resourceAppService;

    /**
     * 查询所有资源列表（按排序权重升序），用于构建资源树
     *
     * @return 资源列表
     */
    @Operation(summary = "查询所有资源列表")
    @GetMapping
    public R<List<ResourceResp>> listAllResources() {
        return R.ok(this.resourceAppService.listAllResources());
    }

    /**
     * 根据 ID 查询资源详情
     *
     * @param id 资源 ID
     * @return 资源信息
     */
    @Operation(summary = "根据ID查询资源")
    @GetMapping("/{id}")
    public R<ResourceResp> getResourceById(@Parameter(description = "资源ID") @PathVariable final Long id) {
        return R.ok(this.resourceAppService.getResourceById(id));
    }

    /**
     * 创建资源（菜单/按钮/元素等）
     *
     * @param req 创建资源请求
     * @return 创建成功的资源信息
     */
    @Operation(summary = "创建资源")
    @PostMapping
    public R<ResourceResp> createResource(@Valid @RequestBody final CreateResourceReq req) {
        return R.ok(this.resourceAppService.createResource(req));
    }

    /**
     * 删除资源（系统内置资源不可删除）
     *
     * @param id 资源 ID
     * @return 操作结果
     */
    @Operation(summary = "删除资源")
    @DeleteMapping("/{id}")
    public R<Void> deleteResource(@Parameter(description = "资源ID") @PathVariable final Long id) {
        this.resourceAppService.deleteResource(id);
        return R.ok();
    }
}
