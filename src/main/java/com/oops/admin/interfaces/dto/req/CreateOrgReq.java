package com.oops.admin.interfaces.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 创建组织请求 */
@Data
@Schema(description = "创建组织请求")
public class CreateOrgReq {

    @NotBlank(message = "Name must not be blank")
    @Size(max = 128, message = "Name must not exceed 128 characters")
    @Schema(description = "组织名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @NotBlank(message = "Slug must not be blank")
    @Size(max = 64, message = "Slug must not exceed 64 characters")
    @Schema(description = "URL友好标识", requiredMode = Schema.RequiredMode.REQUIRED)
    private String slug;

    @Schema(description = "Logo地址")
    private String logoUrl;

    @Schema(description = "组织简介")
    private String description;

    @Email(message = "Contact email format is invalid")
    @Schema(description = "联系邮箱")
    private String contactEmail;

    @NotNull(message = "Owner user ID must not be null")
    @Schema(description = "所有者用户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long ownerUserId;

    @Schema(description = "父组织ID")
    private Long parentId;
}

