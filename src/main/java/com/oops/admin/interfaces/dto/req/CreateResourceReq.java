package com.oops.admin.interfaces.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** 创建资源请求 */
@Data
@Schema(description = "创建资源请求")
public class CreateResourceReq {

    @Schema(description = "父资源ID")
    private Long parentId;

    @NotBlank(message = "Resource key must not be blank")
    @Schema(description = "资源标识键", requiredMode = Schema.RequiredMode.REQUIRED)
    private String resourceKey;

    @NotBlank(message = "Resource type must not be blank")
    @Schema(description = "资源类型：DIRECTORY/MENU/BUTTON/ELEMENT", requiredMode = Schema.RequiredMode.REQUIRED)
    private String resourceType;

    @NotBlank(message = "Name i18n key must not be blank")
    @Schema(description = "显示名称i18n Key", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nameI18nKey;

    @Schema(description = "图标")
    private String icon;
    @Schema(description = "前端路由路径")
    private String routePath;
    @Schema(description = "前端路由命名")
    private String routeName;
    @Schema(description = "前端组件路径")
    private String componentPath;
    @Schema(description = "重定向路径")
    private String redirect;
    @Schema(description = "是否隐藏：0=否，1=是")
    private Integer hidden;
    @Schema(description = "排序权重")
    private Integer sortOrder;
    @Schema(description = "扩展元数据JSON")
    private String metaJson;
}

