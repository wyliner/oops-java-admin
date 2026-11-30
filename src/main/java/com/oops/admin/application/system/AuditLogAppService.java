package com.oops.admin.application.system;

import com.oops.admin.common.page.PageQuery;
import com.oops.admin.common.page.PageResult;
import com.oops.admin.domain.system.model.AuditLog;
import com.oops.admin.domain.system.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 审计日志应用服务
 *
 * <p>系统（system）限界上下文的审计日志管理应用层入口。
 * 审计日志只追加不修改，记录所有关键写操作的前后数据快照。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogAppService {

    private final AuditLogRepository auditLogRepository;

    /**
     * 分页查询所有审计日志
     *
     * @param pageQuery 分页参数
     * @return 审计日志分页结果
     */
    public PageResult<AuditLog> listLogs(final PageQuery pageQuery) {
        final Page<AuditLog> page = this.auditLogRepository.findAll(pageQuery.toPageable());
        return PageResult.of(page);
    }

    /**
     * 根据操作人分页查询审计日志
     *
     * @param operatorId 操作人 ID
     * @param pageQuery  分页参数
     * @return 审计日志分页结果
     */
    public PageResult<AuditLog> listByOperator(final Long operatorId, final PageQuery pageQuery) {
        final Page<AuditLog> page = this.auditLogRepository.findByOperatorId(operatorId, pageQuery.toPageable());
        return PageResult.of(page);
    }

    /**
     * 根据组织分页查询审计日志
     *
     * @param orgId     组织 ID
     * @param pageQuery 分页参数
     * @return 审计日志分页结果
     */
    public PageResult<AuditLog> listByOrg(final Long orgId, final PageQuery pageQuery) {
        final Page<AuditLog> page = this.auditLogRepository.findByOrgId(orgId, pageQuery.toPageable());
        return PageResult.of(page);
    }

    /**
     * 保存审计日志
     *
     * @param log 审计日志实体
     */
    @Transactional
    public void saveLog(final AuditLog log) {
        this.auditLogRepository.save(log);
    }
}

