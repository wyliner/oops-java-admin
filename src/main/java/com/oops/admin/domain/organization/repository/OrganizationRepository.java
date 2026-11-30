package com.oops.admin.domain.organization.repository;

import com.oops.admin.domain.organization.model.Organization;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * 组织仓储端口（Repository Port）
 *
 * <p>定义组织上下文对组织数据的访问契约，由基础设施层实现。
 */
public interface OrganizationRepository {

    /**
     * 根据 ID 查询组织
     *
     * @param id 组织 ID
     * @return 组织实体（Optional 包装）
     */
    Optional<Organization> findById(Long id);

    /**
     * 根据 slug 查询组织
     *
     * @param slug URL 友好标识
     * @return 组织实体（Optional 包装）
     */
    Optional<Organization> findBySlug(String slug);

    /**
     * 分页查询所有组织
     *
     * @param pageable 分页参数
     * @return 组织分页结果
     */
    Page<Organization> findAll(Pageable pageable);

    /**
     * 查询指定父组织的子组织列表
     *
     * @param parentId 父组织 ID
     * @return 子组织列表
     */
    List<Organization> findByParentId(Long parentId);

    /**
     * 判断组织 ID 是否存在
     *
     * @param id 组织 ID
     * @return 是否存在
     */
    boolean existsById(Long id);

    /**
     * 判断 slug 是否已存在
     *
     * @param slug URL 友好标识
     * @return 是否存在
     */
    boolean existsBySlug(String slug);

    /**
     * 保存组织
     *
     * @param organization 组织实体
     * @return 保存后的组织实体
     */
    Organization save(Organization organization);

    /**
     * 根据 ID 删除组织
     *
     * @param id 组织 ID
     */
    void deleteById(Long id);
}

