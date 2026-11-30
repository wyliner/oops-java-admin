package com.oops.admin.interfaces.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 更新用户请求 */
@Data
@Schema(description = "更新用户请求")
public class UpdateUserReq {

    @Email(message = "Email format is invalid")
    @Size(max = 128, message = "Email must not exceed 128 characters")
    @Schema(description = "邮箱")
    private String email;

    @Size(max = 20, message = "Phone must not exceed 20 characters")
    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "状态：0=禁用，1=启用")
    private Integer status;
}

