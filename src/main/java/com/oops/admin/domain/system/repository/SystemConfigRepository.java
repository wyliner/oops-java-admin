package com.oops.admin.domain.system.repository;

import com.oops.admin.domain.system.model.SystemConfig;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * 系统配置仓储端口（Repository Port）
 *
 * <p>定义系统上下文对系统配置数据的访问契约，由基础设施层实现。
 */
public interface SystemConfigRepository {

    /**
     * 分页查询所有配置
     *
     * @param pageable 分页参数
     * @return 配置分页结果
     */
    Page<SystemConfig> findAll(Pageable pageable);

    /**
     * 根据配置键查询配置
     *
     * @param configKey 配置键
     * @return 配置实体（Optional 包装）
     */
    Optional<SystemConfig> findByConfigKey(String configKey);

    /**
     * 判断配置键是否存在
     *
     * @param configKey 配置键
     * @return 是否存在
     */
    boolean existsByConfigKey(String configKey);

    /**
     * 保存配置
     *
     * @param systemConfig 配置实体
     * @return 保存后的配置实体
     */
    SystemConfig save(SystemConfig systemConfig);
}

