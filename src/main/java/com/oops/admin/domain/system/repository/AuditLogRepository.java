package com.oops.admin.domain.system.repository;

import com.oops.admin.domain.system.model.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * 审计日志仓储端口（Repository Port）
 *
 * <p>定义系统上下文对审计日志数据的访问契约，由基础设施层实现。
 */
public interface AuditLogRepository {

    /**
     * 分页查询所有审计日志
     *
     * @param pageable 分页参数
     * @return 审计日志分页结果
     */
    Page<AuditLog> findAll(Pageable pageable);

    /**
     * 根据操作人分页查询审计日志
     *
     * @param operatorId 操作人 ID
     * @param pageable   分页参数
     * @return 审计日志分页结果
     */
    Page<AuditLog> findByOperatorId(Long operatorId, Pageable pageable);

    /**
     * 根据组织分页查询审计日志
     *
     * @param orgId    组织 ID
     * @param pageable 分页参数
     * @return 审计日志分页结果
     */
    Page<AuditLog> findByOrgId(Long orgId, Pageable pageable);

    /**
     * 保存审计日志
     *
     * @param auditLog 审计日志实体
     * @return 保存后的实体
     */
    AuditLog save(AuditLog auditLog);
}

