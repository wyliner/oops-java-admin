package com.oops.admin.interfaces.dto.resp;

import com.oops.admin.domain.authorization.model.Permission;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 权限响应 DTO */
@Data
@Schema(description = "权限信息")
public class PermissionResp {

    @Schema(description = "权限ID")
    private Long id;
    @Schema(description = "关联资源ID")
    private Long resourceId;
    @Schema(description = "权限码，如 sys:user:create")
    private String permissionCode;
    @Schema(description = "操作类型：access/read/create/update/delete/export/import/use/view/manage")
    private String action;
    @Schema(description = "显示名称i18n Key")
    private String nameI18nKey;
    @Schema(description = "状态：0=禁用，1=启用")
    private Integer status;
    @Schema(description = "是否系统内置")
    private Integer isSystem;

    /**
     * 从领域实体转换为响应 DTO
     *
     * @param permission 权限实体
     * @return 权限响应 DTO
     */
    public static PermissionResp from(final Permission permission) {
        final PermissionResp resp = new PermissionResp();
        resp.id = permission.getId();
        resp.resourceId = permission.getResourceId();
        resp.permissionCode = permission.getPermissionCode();
        resp.action = permission.getAction();
        resp.nameI18nKey = permission.getNameI18nKey();
        resp.status = permission.getStatus();
        resp.isSystem = permission.getIsSystem();
        return resp;
    }
}

