package com.oops.admin.domain.authorization.repository;

import com.oops.admin.domain.authorization.model.CasbinRule;

import java.util.List;

/**
 * Casbin 规则仓储端口（Repository Port）
 *
 * <p>定义授权上下文对 Casbin 策略规则数据的访问契约，由基础设施层实现。
 * 该仓储是权限引擎的数据基础，是接入其他系统授权能力的核心扩展点。
 */
public interface CasbinRuleRepository {

    /**
     * 根据策略类型查询规则列表
     *
     * @param ptype 策略类型（p=策略规则，g=角色归属）
     * @return Casbin 规则列表
     */
    List<CasbinRule> findByPtype(String ptype);

    /**
     * 根据策略类型和 subject 查询规则
     *
     * @param ptype 策略类型
     * @param v0    subject（如 role:{id} 或 user:{id}）
     * @return Casbin 规则列表
     */
    List<CasbinRule> findByPtypeAndV0(String ptype, String v0);

    /**
     * 根据策略类型和 domain 查询规则
     *
     * @param ptype 策略类型
     * @param v1    domain（如 org:{id}）
     * @return Casbin 规则列表
     */
    List<CasbinRule> findByPtypeAndV1(String ptype, String v1);

    /**
     * 删除指定 ptype/v0/v1 的规则
     *
     * @param ptype 策略类型
     * @param v0    subject
     * @param v1    domain
     */
    void deleteByPtypeAndV0AndV1(String ptype, String v0, String v1);

    /**
     * 保存 Casbin 规则
     *
     * @param casbinRule 规则实体
     * @return 保存后的规则实体
     */
    CasbinRule save(CasbinRule casbinRule);
}

