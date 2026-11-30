package com.oops.admin.infrastructure.persistence.resource;

import com.oops.admin.domain.resource.model.Resource;
import com.oops.admin.domain.resource.repository.ResourceRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 资源 JPA 仓储实现
 *
 * <p>同时实现 {@link ResourceRepository} 领域仓储接口（端口），
 * Spring Data JPA 自动提供所有方法的实现。
 */
@Repository
public interface JpaResourceRepository extends JpaRepository<Resource, Long>, ResourceRepository {

    List<Resource> findByParentIdOrderBySortOrderAsc(Long parentId);

    Optional<Resource> findByResourceKey(String resourceKey);

    boolean existsByResourceKey(String resourceKey);

    List<Resource> findByResourceTypeOrderBySortOrderAsc(String resourceType);

    List<Resource> findAllByOrderBySortOrderAsc();
}

