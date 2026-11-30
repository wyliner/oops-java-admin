package com.oops.admin.interfaces.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 创建角色请求 */
@Data
@Schema(description = "创建角色请求")
public class CreateRoleReq {

    @NotNull(message = "Org ID must not be null")
    @Schema(description = "组织ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long orgId;

    @NotBlank(message = "Role key must not be blank")
    @Size(max = 64, message = "Role key must not exceed 64 characters")
    @Schema(description = "角色标识码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String roleKey;

    @Size(max = 64, message = "Name must not exceed 64 characters")
    @Schema(description = "角色显示名称")
    private String name;

    @Size(max = 256, message = "Description must not exceed 256 characters")
    @Schema(description = "角色描述")
    private String description;
}

