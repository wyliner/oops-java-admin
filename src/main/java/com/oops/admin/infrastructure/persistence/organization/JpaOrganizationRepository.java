package com.oops.admin.infrastructure.persistence.organization;

import com.oops.admin.domain.organization.model.Organization;
import com.oops.admin.domain.organization.repository.OrganizationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 组织 JPA 仓储实现
 *
 * <p>同时实现 {@link OrganizationRepository} 领域仓储接口（端口），
 * Spring Data JPA 自动提供所有方法的实现。
 */
@Repository
public interface JpaOrganizationRepository extends JpaRepository<Organization, Long>, OrganizationRepository {

    Optional<Organization> findBySlug(String slug);

    boolean existsBySlug(String slug);

    Page<Organization> findByStatus(Integer status, Pageable pageable);

    List<Organization> findByParentId(Long parentId);
}

