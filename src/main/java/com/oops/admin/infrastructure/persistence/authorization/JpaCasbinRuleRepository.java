package com.oops.admin.infrastructure.persistence.authorization;

import com.oops.admin.domain.authorization.model.CasbinRule;
import com.oops.admin.domain.authorization.repository.CasbinRuleRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Casbin 规则 JPA 仓储实现
 *
 * <p>同时实现 {@link CasbinRuleRepository} 领域仓储接口（端口），
 * Spring Data JPA 自动提供所有方法的实现。
 * 此仓储是权限引擎的数据基础，是接入其他系统授权能力的核心扩展点。
 */
@Repository
public interface JpaCasbinRuleRepository extends JpaRepository<CasbinRule, Long>, CasbinRuleRepository {

    List<CasbinRule> findByPtype(String ptype);

    List<CasbinRule> findByPtypeAndV0(String ptype, String v0);

    List<CasbinRule> findByPtypeAndV1(String ptype, String v1);

    void deleteByPtypeAndV0AndV1(String ptype, String v0, String v1);
}

