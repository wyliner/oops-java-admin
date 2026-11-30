package com.oops.admin.interfaces.dto.resp;

import com.oops.admin.domain.resource.model.Resource;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 资源响应 DTO */
@Data
@Schema(description = "资源信息")
public class ResourceResp {

    @Schema(description = "资源ID")
    private Long id;
    @Schema(description = "父资源ID")
    private Long parentId;
    @Schema(description = "资源标识键")
    private String resourceKey;
    @Schema(description = "资源类型")
    private String resourceType;
    @Schema(description = "显示名称i18n Key")
    private String nameI18nKey;
    @Schema(description = "图标")
    private String icon;
    @Schema(description = "路由路径")
    private String routePath;
    @Schema(description = "路由命名")
    private String routeName;
    @Schema(description = "组件路径")
    private String componentPath;
    @Schema(description = "是否隐藏")
    private Integer hidden;
    @Schema(description = "排序权重")
    private Integer sortOrder;
    @Schema(description = "是否系统内置")
    private Integer isSystem;
    @Schema(description = "状态")
    private Integer status;
    @Schema(description = "创建时间")
    private Long createdAt;

    /**
     * 从领域实体转换为响应 DTO
     *
     * @param resource 资源实体
     * @return 资源响应 DTO
     */
    public static ResourceResp from(final Resource resource) {
        final ResourceResp resp = new ResourceResp();
        resp.id = resource.getId();
        resp.parentId = resource.getParentId();
        resp.resourceKey = resource.getResourceKey();
        resp.resourceType = resource.getResourceType();
        resp.nameI18nKey = resource.getNameI18nKey();
        resp.icon = resource.getIcon();
        resp.routePath = resource.getRoutePath();
        resp.routeName = resource.getRouteName();
        resp.componentPath = resource.getComponentPath();
        resp.hidden = resource.getHidden();
        resp.sortOrder = resource.getSortOrder();
        resp.isSystem = resource.getIsSystem();
        resp.status = resource.getStatus();
        resp.createdAt = resource.getCreatedAt();
        return resp;
    }
}

