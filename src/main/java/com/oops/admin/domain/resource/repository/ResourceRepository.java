package com.oops.admin.domain.resource.repository;

import com.oops.admin.domain.resource.model.Resource;

import java.util.List;
import java.util.Optional;

/**
 * 资源仓储端口（Repository Port）
 *
 * <p>定义资源上下文对资源数据的访问契约，由基础设施层实现。
 */
public interface ResourceRepository {

    /**
     * 根据 ID 查询资源
     *
     * @param id 资源 ID
     * @return 资源实体（Optional 包装）
     */
    Optional<Resource> findById(Long id);

    /**
     * 查询指定父资源下的子资源列表（按排序权重升序）
     *
     * @param parentId 父资源 ID
     * @return 子资源列表
     */
    List<Resource> findByParentIdOrderBySortOrderAsc(Long parentId);

    /**
     * 根据资源标识查询资源
     *
     * @param resourceKey 资源标识
     * @return 资源实体（Optional 包装）
     */
    Optional<Resource> findByResourceKey(String resourceKey);

    /**
     * 根据资源类型查询资源列表（按排序权重升序）
     *
     * @param resourceType 资源类型
     * @return 资源列表
     */
    List<Resource> findByResourceTypeOrderBySortOrderAsc(String resourceType);

    /**
     * 查询所有资源（按排序权重升序）
     *
     * @return 资源列表
     */
    List<Resource> findAllByOrderBySortOrderAsc();

    /**
     * 判断资源标识是否已存在
     *
     * @param resourceKey 资源标识
     * @return 是否存在
     */
    boolean existsByResourceKey(String resourceKey);

    /**
     * 保存资源
     *
     * @param resource 资源实体
     * @return 保存后的资源实体
     */
    Resource save(Resource resource);

    /**
     * 根据 ID 删除资源
     *
     * @param id 资源 ID
     */
    void deleteById(Long id);
}

