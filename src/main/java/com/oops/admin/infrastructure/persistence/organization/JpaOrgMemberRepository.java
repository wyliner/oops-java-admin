package com.oops.admin.infrastructure.persistence.organization;

import com.oops.admin.domain.organization.model.OrgMember;
import com.oops.admin.domain.organization.repository.OrgMemberRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 组织成员 JPA 仓储实现
 *
 * <p>同时实现 {@link OrgMemberRepository} 领域仓储接口（端口），
 * Spring Data JPA 自动提供所有方法的实现。
 */
@Repository
public interface JpaOrgMemberRepository extends JpaRepository<OrgMember, Long>, OrgMemberRepository {

    Optional<OrgMember> findByOrgIdAndUserId(Long orgId, Long userId);

    List<OrgMember> findByOrgId(Long orgId);

    List<OrgMember> findByUserId(Long userId);

    Page<OrgMember> findByOrgIdAndJoinStatus(Long orgId, Integer joinStatus, Pageable pageable);

    boolean existsByOrgIdAndUserId(Long orgId, Long userId);
}

