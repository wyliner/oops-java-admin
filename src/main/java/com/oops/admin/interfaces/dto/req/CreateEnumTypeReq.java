package com.oops.admin.interfaces.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** 创建枚举类型请求 */
@Data
@Schema(description = "创建枚举类型请求")
public class CreateEnumTypeReq {

    @NotBlank(message = "Group code must not be blank")
    @Schema(description = "枚举分组码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String groupCode;

    @NotBlank(message = "Item value must not be blank")
    @Schema(description = "枚举值", requiredMode = Schema.RequiredMode.REQUIRED)
    private String itemValue;

    @NotBlank(message = "Value type must not be blank")
    @Schema(description = "值类型：int/bool/string", requiredMode = Schema.RequiredMode.REQUIRED)
    private String valueType;

    @NotBlank(message = "Name i18n key must not be blank")
    @Schema(description = "显示名称i18n Key", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nameI18nKey;

    @Schema(description = "描述i18n Key")
    private String descriptionI18nKey;

    @Schema(description = "排序权重")
    private Integer sortOrder;
}

