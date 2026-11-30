package com.oops.admin.domain.system.repository;

import com.oops.admin.domain.system.model.EnumType;

import java.util.List;
import java.util.Optional;

/**
 * 枚举类型仓储端口（Repository Port）
 *
 * <p>定义系统上下文对枚举类型数据的访问契约，由基础设施层实现。
 */
public interface EnumTypeRepository {

    /**
     * 根据分组码查询枚举列表（按排序权重升序）
     *
     * @param groupCode 分组码
     * @return 枚举列表
     */
    List<EnumType> findByGroupCodeOrderBySortOrderAsc(String groupCode);

    /**
     * 根据分组码和枚举值查询枚举项
     *
     * @param groupCode 分组码
     * @param itemValue 枚举值
     * @return 枚举项（Optional 包装）
     */
    Optional<EnumType> findByGroupCodeAndItemValue(String groupCode, String itemValue);

    /**
     * 根据 ID 查询枚举项
     *
     * @param id 枚举项 ID
     * @return 枚举项（Optional 包装）
     */
    Optional<EnumType> findById(Long id);

    /**
     * 判断分组码+枚举值是否已存在
     *
     * @param groupCode 分组码
     * @param itemValue 枚举值
     * @return 是否存在
     */
    boolean existsByGroupCodeAndItemValue(String groupCode, String itemValue);

    /**
     * 保存枚举项
     *
     * @param enumType 枚举项实体
     * @return 保存后的实体
     */
    EnumType save(EnumType enumType);

    /**
     * 根据 ID 删除枚举项
     *
     * @param id 枚举项 ID
     */
    void deleteById(Long id);
}

