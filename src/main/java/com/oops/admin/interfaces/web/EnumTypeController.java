package com.oops.admin.interfaces.web;

import com.oops.admin.application.system.EnumTypeAppService;
import com.oops.admin.common.response.R;
import com.oops.admin.interfaces.dto.req.CreateEnumTypeReq;
import com.oops.admin.interfaces.dto.resp.EnumTypeResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 枚举类型接口
 *
 * <p>接口层（interfaces）的 HTTP 控制器，委托 {@link EnumTypeAppService} 处理业务逻辑。
 */
@Tag(name = "枚举类型")
@RestController
@RequestMapping("/api/v1/enum-types")
@RequiredArgsConstructor
public class EnumTypeController {

    private final EnumTypeAppService enumTypeAppService;

    /**
     * 根据分组码查询枚举类型列表（按排序权重升序）
     *
     * @param groupCode 枚举分组码，如 user_status
     * @return 枚举类型列表
     */
    @Operation(summary = "根据分组码查询枚举列表")
    @GetMapping("/{groupCode}")
    public R<List<EnumTypeResp>> listByGroupCode(
            @Parameter(description = "枚举分组码") @PathVariable final String groupCode) {
        return R.ok(this.enumTypeAppService.listByGroupCode(groupCode));
    }

    /**
     * 创建枚举类型
     *
     * @param req 创建枚举类型请求
     * @return 创建成功的枚举类型信息
     */
    @Operation(summary = "创建枚举类型")
    @PostMapping
    public R<EnumTypeResp> createEnumType(@Valid @RequestBody final CreateEnumTypeReq req) {
        return R.ok(this.enumTypeAppService.createEnumType(req));
    }

    /**
     * 删除枚举类型（系统内置枚举不可删除）
     *
     * @param id 枚举类型 ID
     * @return 操作结果
     */
    @Operation(summary = "删除枚举类型")
    @DeleteMapping("/{id}")
    public R<Void> deleteEnumType(@Parameter(description = "枚举类型ID") @PathVariable final Long id) {
        this.enumTypeAppService.deleteEnumType(id);
        return R.ok();
    }
}
