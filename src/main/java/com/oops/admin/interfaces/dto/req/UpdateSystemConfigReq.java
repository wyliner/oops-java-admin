package com.oops.admin.interfaces.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** 更新系统配置请求 */
@Data
@Schema(description = "更新系统配置请求")
public class UpdateSystemConfigReq {

    @NotBlank(message = "Config value must not be blank")
    @Schema(description = "配置值", requiredMode = Schema.RequiredMode.REQUIRED)
    private String configValue;
}

