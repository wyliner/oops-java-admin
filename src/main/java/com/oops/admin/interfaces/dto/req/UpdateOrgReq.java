package com.oops.admin.interfaces.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 更新组织请求 */
@Data
@Schema(description = "更新组织请求")
public class UpdateOrgReq {

    @Size(max = 128, message = "Name must not exceed 128 characters")
    @Schema(description = "组织名称")
    private String name;

    @Schema(description = "Logo地址")
    private String logoUrl;

    @Schema(description = "组织简介")
    private String description;

    @Email(message = "Contact email format is invalid")
    @Schema(description = "联系邮箱")
    private String contactEmail;

    @Schema(description = "状态：0=禁用，1=启用")
    private Integer status;
}

