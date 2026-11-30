package com.oops.admin.interfaces.dto.resp;

import com.oops.admin.domain.system.model.SystemConfig;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 系统配置响应 DTO */
@Data
@Schema(description = "系统配置信息")
public class SystemConfigResp {

    @Schema(description = "ID")
    private Long id;
    @Schema(description = "配置键")
    private String configKey;
    @Schema(description = "配置值（加密配置显示为***）")
    private String configValue;
    @Schema(description = "值类型")
    private String valueType;
    @Schema(description = "描述")
    private String description;
    @Schema(description = "是否加密存储")
    private Integer isEncrypted;
    @Schema(description = "更新时间")
    private Long updatedAt;

    /**
     * 从领域实体转换为响应 DTO
     *
     * @param config 系统配置实体
     * @return 系统配置响应 DTO
     */
    public static SystemConfigResp from(final SystemConfig config) {
        final SystemConfigResp resp = new SystemConfigResp();
        resp.id = config.getId();
        resp.configKey = config.getConfigKey();
        resp.configValue = config.getIsEncrypted() == 1 ? "***" : config.getConfigValue();
        resp.valueType = config.getValueType();
        resp.description = config.getDescription();
        resp.isEncrypted = config.getIsEncrypted();
        resp.updatedAt = config.getUpdatedAt();
        return resp;
    }
}

