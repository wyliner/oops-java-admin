package com.oops.admin.domain.authorization.repository;

import com.oops.admin.domain.authorization.model.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * 角色仓储端口（Repository Port）
 *
 * <p>定义授权上下文对角色数据的访问契约，由基础设施层实现。
 */
public interface RoleRepository {

    /**
     * 根据 ID 查询角色
     *
     * @param id 角色 ID
     * @return 角色实体（Optional 包装）
     */
    Optional<Role> findById(Long id);

    /**
     * 查询组织内所有角色
     *
     * @param orgId 组织 ID
     * @return 角色列表
     */
    List<Role> findByOrgId(Long orgId);

    /**
     * 根据组织 ID 和角色标识码查询角色
     *
     * @param orgId   组织 ID
     * @param roleKey 角色标识码
     * @return 角色实体（Optional 包装）
     */
    Optional<Role> findByOrgIdAndRoleKey(Long orgId, String roleKey);

    /**
     * 分页查询组织内指定状态的角色
     *
     * @param orgId    组织 ID
     * @param status   状态
     * @param pageable 分页参数
     * @return 角色分页结果
     */
    Page<Role> findByOrgIdAndStatus(Long orgId, Integer status, Pageable pageable);

    /**
     * 判断角色 ID 是否存在
     *
     * @param id 角色 ID
     * @return 是否存在
     */
    boolean existsById(Long id);

    /**
     * 判断组织内的角色标识码是否已存在
     *
     * @param orgId   组织 ID
     * @param roleKey 角色标识码
     * @return 是否存在
     */
    boolean existsByOrgIdAndRoleKey(Long orgId, String roleKey);

    /**
     * 保存角色
     *
     * @param role 角色实体
     * @return 保存后的角色实体
     */
    Role save(Role role);

    /**
     * 根据 ID 删除角色
     *
     * @param id 角色 ID
     */
    void deleteById(Long id);
}

