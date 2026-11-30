package com.oops.admin.infrastructure.persistence.system;

import com.oops.admin.domain.system.model.AuditLog;
import com.oops.admin.domain.system.repository.AuditLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * 审计日志 JPA 仓储实现
 *
 * <p>同时实现 {@link AuditLogRepository} 领域仓储接口（端口），
 * Spring Data JPA 自动提供所有方法的实现。
 */
@Repository
public interface JpaAuditLogRepository extends JpaRepository<AuditLog, Long>, AuditLogRepository {

    Page<AuditLog> findByOperatorId(Long operatorId, Pageable pageable);

    Page<AuditLog> findByOrgId(Long orgId, Pageable pageable);

    Page<AuditLog> findByModule(String module, Pageable pageable);

    Page<AuditLog> findByModuleAndAction(String module, String action, Pageable pageable);
}

