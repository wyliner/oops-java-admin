package com.oops.admin.application.system;

import com.oops.admin.common.exception.BusinessException;
import com.oops.admin.common.page.PageQuery;
import com.oops.admin.common.page.PageResult;
import com.oops.admin.common.response.ResponseCode;
import com.oops.admin.domain.system.model.SystemConfig;
import com.oops.admin.domain.system.repository.SystemConfigRepository;
import com.oops.admin.interfaces.dto.req.UpdateSystemConfigReq;
import com.oops.admin.interfaces.dto.resp.SystemConfigResp;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 系统配置应用服务
 *
 * <p>系统（system）限界上下文的系统配置管理应用层入口。
 * 仅超级管理员可操作，在 Casbin 中以 dom=* 的全局策略控制。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SystemConfigAppService {

    private final SystemConfigRepository systemConfigRepository;

    /**
     * 分页查询系统配置列表
     *
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    public PageResult<SystemConfigResp> listConfigs(final PageQuery pageQuery) {
        final Page<SystemConfig> page = this.systemConfigRepository.findAll(pageQuery.toPageable());
        return PageResult.of(page, SystemConfigResp::from);
    }

    /**
     * 根据配置键查询配置
     *
     * @param configKey 配置键
     * @return 配置响应 DTO
     */
    public SystemConfigResp getByKey(final String configKey) {
        final SystemConfig config = this.systemConfigRepository.findByConfigKey(configKey)
                .orElseThrow(() -> BusinessException.of(ResponseCode.CONFIG_NOT_EXISTS));
        return SystemConfigResp.from(config);
    }

    /**
     * 更新系统配置
     *
     * @param configKey 配置键
     * @param req       更新请求
     * @return 配置响应 DTO
     */
    @Transactional
    public SystemConfigResp updateConfig(final String configKey, final UpdateSystemConfigReq req) {
        final SystemConfig config = this.systemConfigRepository.findByConfigKey(configKey)
                .orElseThrow(() -> BusinessException.of(ResponseCode.CONFIG_NOT_EXISTS));
        config.setConfigValue(req.getConfigValue());
        return SystemConfigResp.from(this.systemConfigRepository.save(config));
    }
}

