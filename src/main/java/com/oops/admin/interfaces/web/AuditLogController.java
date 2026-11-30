package com.oops.admin.interfaces.web;

import com.oops.admin.application.system.AuditLogAppService;
import com.oops.admin.common.page.PageQuery;
import com.oops.admin.common.page.PageResult;
import com.oops.admin.common.response.R;
import com.oops.admin.domain.system.model.AuditLog;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 审计日志接口
 *
 * <p>接口层（interfaces）的 HTTP 控制器，委托 {@link AuditLogAppService} 处理业务逻辑。
 */
@Tag(name = "审计日志")
@RestController
@RequestMapping("/api/v1/audit-logs")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditLogAppService auditLogAppService;

    /**
     * 分页查询所有审计日志
     *
     * @param pageQuery 分页查询参数
     * @return 审计日志列表分页信息
     */
    @Operation(summary = "分页查询所有审计日志")
    @GetMapping
    public R<PageResult<AuditLog>> listLogs(@Valid final PageQuery pageQuery) {
        return R.ok(this.auditLogAppService.listLogs(pageQuery));
    }

    /**
     * 根据操作人分页查询审计日志
     *
     * @param operatorId 操作人 ID
     * @param pageQuery  分页查询参数
     * @return 该操作人的审计日志分页信息
     */
    @Operation(summary = "根据操作人分页查询审计日志")
    @GetMapping("/operator/{operatorId}")
    public R<PageResult<AuditLog>> listByOperator(
            @Parameter(description = "操作人ID") @PathVariable final Long operatorId,
            @Valid final PageQuery pageQuery) {
        return R.ok(this.auditLogAppService.listByOperator(operatorId, pageQuery));
    }

    /**
     * 根据组织分页查询审计日志
     *
     * @param orgId     组织 ID
     * @param pageQuery 分页查询参数
     * @return 该组织的审计日志分页信息
     */
    @Operation(summary = "根据组织分页查询审计日志")
    @GetMapping("/org/{orgId}")
    public R<PageResult<AuditLog>> listByOrg(
            @Parameter(description = "组织ID") @PathVariable final Long orgId,
            @Valid final PageQuery pageQuery) {
        return R.ok(this.auditLogAppService.listByOrg(orgId, pageQuery));
    }
}
