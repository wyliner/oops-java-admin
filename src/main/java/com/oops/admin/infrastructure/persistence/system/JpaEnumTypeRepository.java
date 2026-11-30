package com.oops.admin.infrastructure.persistence.system;

import com.oops.admin.domain.system.model.EnumType;
import com.oops.admin.domain.system.repository.EnumTypeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 枚举类型 JPA 仓储实现
 *
 * <p>同时实现 {@link EnumTypeRepository} 领域仓储接口（端口），
 * Spring Data JPA 自动提供所有方法的实现。
 */
@Repository
public interface JpaEnumTypeRepository extends JpaRepository<EnumType, Long>, EnumTypeRepository {

    List<EnumType> findByGroupCodeOrderBySortOrderAsc(String groupCode);

    Optional<EnumType> findByGroupCodeAndItemValue(String groupCode, String itemValue);

    boolean existsByGroupCodeAndItemValue(String groupCode, String itemValue);

    Page<EnumType> findByGroupCode(String groupCode, Pageable pageable);
}

