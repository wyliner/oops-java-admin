package com.oops.admin.application.resource;

import com.oops.admin.common.exception.BusinessException;
import com.oops.admin.common.response.ResponseCode;
import com.oops.admin.domain.resource.model.Resource;
import com.oops.admin.domain.resource.repository.ResourceRepository;
import com.oops.admin.interfaces.dto.req.CreateResourceReq;
import com.oops.admin.interfaces.dto.resp.ResourceResp;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 资源应用服务
 *
 * <p>资源（resource）限界上下文的应用层入口，负责编排资源管理用例：
 * 创建、删除、查询资源（菜单/按钮/元素等）。
 * 资源树驱动前端动态路由生成。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResourceAppService {

    private final ResourceRepository resourceRepository;

    /**
     * 查询所有资源列表（按排序权重升序）
     *
     * @return 资源响应 DTO 列表
     */
    public List<ResourceResp> listAllResources() {
        return this.resourceRepository.findAllByOrderBySortOrderAsc()
                .stream().map(ResourceResp::from).collect(Collectors.toList());
    }

    /**
     * 根据 ID 查询资源
     *
     * @param id 资源 ID
     * @return 资源响应 DTO
     */
    public ResourceResp getResourceById(final Long id) {
        final Resource resource = this.resourceRepository.findById(id)
                .orElseThrow(() -> BusinessException.of(ResponseCode.RESOURCE_NOT_EXISTS));
        return ResourceResp.from(resource);
    }

    /**
     * 创建资源
     *
     * @param req 创建请求
     * @return 资源响应 DTO
     */
    @Transactional
    public ResourceResp createResource(final CreateResourceReq req) {
        if (this.resourceRepository.existsByResourceKey(req.getResourceKey())) {
            throw BusinessException.of(ResponseCode.RESOURCE_KEY_EXISTS);
        }
        final Resource resource = new Resource();
        resource.setParentId(req.getParentId());
        resource.setResourceKey(req.getResourceKey());
        resource.setResourceType(req.getResourceType());
        resource.setNameI18nKey(req.getNameI18nKey());
        resource.setIcon(req.getIcon());
        resource.setRoutePath(req.getRoutePath());
        resource.setRouteName(req.getRouteName());
        resource.setComponentPath(req.getComponentPath());
        resource.setRedirect(req.getRedirect());
        resource.setHidden(req.getHidden() != null ? req.getHidden() : 0);
        resource.setSortOrder(req.getSortOrder() != null ? req.getSortOrder() : 0);
        resource.setMetaJson(req.getMetaJson());
        resource.setIsSystem(0); // 用户创建的资源默认非系统内置
        return ResourceResp.from(this.resourceRepository.save(resource));
    }

    /**
     * 删除资源（系统内置资源不可删除）
     *
     * @param id 资源 ID
     */
    @Transactional
    public void deleteResource(final Long id) {
        final Resource resource = this.resourceRepository.findById(id)
                .orElseThrow(() -> BusinessException.of(ResponseCode.RESOURCE_NOT_EXISTS));
        if (resource.getIsSystem() == 1) {
            throw BusinessException.of(ResponseCode.SYSTEM_RESOURCE_CANNOT_DELETE);
        }
        this.resourceRepository.deleteById(id);
    }
}

