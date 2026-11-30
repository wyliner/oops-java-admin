package com.oops.admin.interfaces.dto.resp;

import com.oops.admin.domain.authorization.model.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 角色响应 DTO */
@Data
@Schema(description = "角色信息")
public class RoleResp {

    @Schema(description = "角色ID")
    private Long id;
    @Schema(description = "组织ID")
    private Long orgId;
    @Schema(description = "角色标识码")
    private String roleKey;
    @Schema(description = "角色名称")
    private String name;
    @Schema(description = "角色描述")
    private String description;
    @Schema(description = "是否系统内置")
    private Integer isSystem;
    @Schema(description = "状态")
    private Integer status;
    @Schema(description = "创建时间")
    private Long createdAt;
    @Schema(description = "更新时间")
    private Long updatedAt;

    /**
     * 从领域实体转换为响应 DTO
     *
     * @param role 角色实体
     * @return 角色响应 DTO
     */
    public static RoleResp from(final Role role) {
        final RoleResp resp = new RoleResp();
        resp.id = role.getId();
        resp.orgId = role.getOrgId();
        resp.roleKey = role.getRoleKey();
        resp.name = role.getName();
        resp.description = role.getDescription();
        resp.isSystem = role.getIsSystem();
        resp.status = role.getStatus();
        resp.createdAt = role.getCreatedAt();
        resp.updatedAt = role.getUpdatedAt();
        return resp;
    }
}
