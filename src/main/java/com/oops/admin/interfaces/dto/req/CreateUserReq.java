package com.oops.admin.interfaces.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 创建用户请求 */
@Data
@Schema(description = "创建用户请求")
public class CreateUserReq {

    @NotBlank(message = "Username must not be blank")
    @Size(max = 64, message = "Username must not exceed 64 characters")
    @Schema(description = "用户名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @NotBlank(message = "Email must not be blank")
    @Email(message = "Email format is invalid")
    @Size(max = 128, message = "Email must not exceed 128 characters")
    @Schema(description = "邮箱", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @Size(max = 20, message = "Phone must not exceed 20 characters")
    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "初始密码（可选）")
    private String password;
}

