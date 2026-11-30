package com.oops.admin.common.page;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

/** 分页查询请求基类 */
@Data
@Schema(description = "分页查询参数")
public class PageQuery {

    @Min(value = 1, message = "Page number must be at least 1")
    @Schema(description = "页码（从1开始）", defaultValue = "1")
    private int page = 1;

    @Min(value = 1, message = "Page size must be at least 1")
    @Max(value = 200, message = "Page size must not exceed 200")
    @Schema(description = "每页数量", defaultValue = "20")
    private int size = 20;

    /**
     * 转换为 Spring Data Pageable
     *
     * @return Pageable 对象
     */
    public Pageable toPageable() {
        return PageRequest.of(this.page - 1, this.size);
    }
}
