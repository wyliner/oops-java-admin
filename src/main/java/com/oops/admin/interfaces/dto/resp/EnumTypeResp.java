package com.oops.admin.interfaces.dto.resp;

import com.oops.admin.domain.system.model.EnumType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 枚举类型响应 DTO */
@Data
@Schema(description = "枚举类型信息")
public class EnumTypeResp {

    @Schema(description = "ID")
    private Long id;
    @Schema(description = "分组码")
    private String groupCode;
    @Schema(description = "枚举值")
    private String itemValue;
    @Schema(description = "值类型")
    private String valueType;
    @Schema(description = "显示名称i18n Key")
    private String nameI18nKey;
    @Schema(description = "描述i18n Key")
    private String descriptionI18nKey;
    @Schema(description = "排序权重")
    private Integer sortOrder;
    @Schema(description = "状态")
    private Integer status;
    @Schema(description = "是否系统内置")
    private Integer isSystem;

    /**
     * 从领域实体转换为响应 DTO
     *
     * @param enumType 枚举类型实体
     * @return 枚举类型响应 DTO
     */
    public static EnumTypeResp from(final EnumType enumType) {
        final EnumTypeResp resp = new EnumTypeResp();
        resp.id = enumType.getId();
        resp.groupCode = enumType.getGroupCode();
        resp.itemValue = enumType.getItemValue();
        resp.valueType = enumType.getValueType();
        resp.nameI18nKey = enumType.getNameI18nKey();
        resp.descriptionI18nKey = enumType.getDescriptionI18nKey();
        resp.sortOrder = enumType.getSortOrder();
        resp.status = enumType.getStatus();
        resp.isSystem = enumType.getIsSystem();
        return resp;
    }
}

