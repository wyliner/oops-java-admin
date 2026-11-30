package com.oops.admin.interfaces.web;

import com.oops.admin.application.system.SystemConfigAppService;
import com.oops.admin.common.page.PageQuery;
import com.oops.admin.common.page.PageResult;
import com.oops.admin.common.response.R;
import com.oops.admin.interfaces.dto.req.UpdateSystemConfigReq;
import com.oops.admin.interfaces.dto.resp.SystemConfigResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 系统配置接口
 *
 * <p>接口层（interfaces）的 HTTP 控制器，委托 {@link SystemConfigAppService} 处理业务逻辑。
 */
@Tag(name = "系统配置")
@RestController
@RequestMapping("/api/v1/system/configs")
@RequiredArgsConstructor
public class SystemConfigController {

    private final SystemConfigAppService systemConfigAppService;

    /**
     * 分页查询系统配置列表
     *
     * @param pageQuery 分页查询参数
     * @return 系统配置列表分页信息
     */
    @Operation(summary = "分页查询系统配置列表")
    @GetMapping
    public R<PageResult<SystemConfigResp>> listConfigs(@Valid final PageQuery pageQuery) {
        return R.ok(this.systemConfigAppService.listConfigs(pageQuery));
    }

    /**
     * 根据配置键查询系统配置
     *
     * @param configKey 配置键，如 auth.mfa.enabled
     * @return 系统配置信息
     */
    @Operation(summary = "根据配置键查询配置")
    @GetMapping("/{configKey}")
    public R<SystemConfigResp> getByKey(
            @Parameter(description = "配置键") @PathVariable final String configKey) {
        return R.ok(this.systemConfigAppService.getByKey(configKey));
    }

    /**
     * 更新系统配置值
     *
     * @param configKey 配置键
     * @param req       更新请求
     * @return 更新后的系统配置信息
     */
    @Operation(summary = "更新系统配置")
    @PutMapping("/{configKey}")
    public R<SystemConfigResp> updateConfig(
            @Parameter(description = "配置键") @PathVariable final String configKey,
            @Valid @RequestBody final UpdateSystemConfigReq req) {
        return R.ok(this.systemConfigAppService.updateConfig(configKey, req));
    }
}
