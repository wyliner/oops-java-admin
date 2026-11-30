package com.oops.admin.interfaces.dto.resp;

import com.oops.admin.domain.identity.model.User;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 用户响应 DTO */
@Data
@Schema(description = "用户信息")
public class UserResp {

    @Schema(description = "用户ID")
    private Long id;
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "邮箱")
    private String email;
    @Schema(description = "手机号")
    private String phone;
    @Schema(description = "状态：0=禁用，1=启用")
    private Integer status;
    @Schema(description = "是否超级管理员")
    private Integer isSuperAdmin;
    @Schema(description = "是否开启2FA")
    private Integer mfaEnabled;
    @Schema(description = "最后登录时间（毫秒）")
    private Long lastLoginAt;
    @Schema(description = "创建时间（毫秒）")
    private Long createdAt;
    @Schema(description = "更新时间（毫秒）")
    private Long updatedAt;

    /**
     * 从领域实体转换为响应 DTO
     *
     * @param user 用户实体
     * @return 用户响应 DTO
     */
    public static UserResp from(final User user) {
        final UserResp resp = new UserResp();
        resp.id = user.getId();
        resp.username = user.getUsername();
        resp.email = user.getEmail();
        resp.phone = user.getPhone();
        resp.status = user.getStatus();
        resp.isSuperAdmin = user.getIsSuperAdmin();
        resp.mfaEnabled = user.getMfaEnabled();
        resp.lastLoginAt = user.getLastLoginAt();
        resp.createdAt = user.getCreatedAt();
        resp.updatedAt = user.getUpdatedAt();
        return resp;
    }
}

