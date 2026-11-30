package com.oops.admin.interfaces.dto.resp;

import com.oops.admin.domain.organization.model.Organization;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 组织响应 DTO
 */
@Data
@Schema(description = "组织信息")
public class OrgResp {

    @Schema(description = "组织ID")
    private Long id;
    @Schema(description = "父组织ID")
    private Long parentId;
    @Schema(description = "组织名称")
    private String name;
    @Schema(description = "URL友好标识")
    private String slug;
    @Schema(description = "Logo地址")
    private String logoUrl;
    @Schema(description = "组织简介")
    private String description;
    @Schema(description = "联系邮箱")
    private String contactEmail;
    @Schema(description = "状态")
    private Integer status;
    @Schema(description = "所有者用户ID")
    private Long ownerUserId;
    @Schema(description = "创建时间（毫秒）")
    private Long createdAt;
    @Schema(description = "更新时间（毫秒）")
    private Long updatedAt;

    /**
     * 从领域实体转换为响应 DTO
     *
     * @param org 组织实体
     * @return 组织响应 DTO
     */
    public static OrgResp from(final Organization org) {
        final OrgResp resp = new OrgResp();
        resp.id = org.getId();
        resp.parentId = org.getParentId();
        resp.name = org.getName();
        resp.slug = org.getSlug();
        resp.logoUrl = org.getLogoUrl();
        resp.description = org.getDescription();
        resp.contactEmail = org.getContactEmail();
        resp.status = org.getStatus();
        resp.ownerUserId = org.getOwnerUserId();
        resp.createdAt = org.getCreatedAt();
        resp.updatedAt = org.getUpdatedAt();
        return resp;
    }
}

