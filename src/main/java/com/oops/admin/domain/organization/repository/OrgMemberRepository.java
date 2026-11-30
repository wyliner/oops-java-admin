package com.oops.admin.domain.organization.repository;

import com.oops.admin.domain.organization.model.OrgMember;

import java.util.List;
import java.util.Optional;

/**
 * 组织成员仓储端口（Repository Port）
 *
 * <p>定义组织上下文对成员数据的访问契约，由基础设施层实现。
 */
public interface OrgMemberRepository {

    /**
     * 根据组织 ID 和用户 ID 查询成员记录
     *
     * @param orgId  组织 ID
     * @param userId 用户 ID
     * @return 成员记录（Optional 包装）
     */
    Optional<OrgMember> findByOrgIdAndUserId(Long orgId, Long userId);

    /**
     * 查询组织内所有成员
     *
     * @param orgId 组织 ID
     * @return 成员列表
     */
    List<OrgMember> findByOrgId(Long orgId);

    /**
     * 查询用户所在的所有组织成员记录
     *
     * @param userId 用户 ID
     * @return 成员记录列表
     */
    List<OrgMember> findByUserId(Long userId);

    /**
     * 判断用户是否已在组织中
     *
     * @param orgId  组织 ID
     * @param userId 用户 ID
     * @return 是否存在
     */
    boolean existsByOrgIdAndUserId(Long orgId, Long userId);

    /**
     * 保存成员记录
     *
     * @param orgMember 成员实体
     * @return 保存后的成员实体
     */
    OrgMember save(OrgMember orgMember);
}

