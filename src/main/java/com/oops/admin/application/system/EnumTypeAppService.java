package com.oops.admin.application.system;

import com.oops.admin.common.exception.BusinessException;
import com.oops.admin.common.response.ResponseCode;
import com.oops.admin.domain.system.model.EnumType;
import com.oops.admin.domain.system.repository.EnumTypeRepository;
import com.oops.admin.interfaces.dto.req.CreateEnumTypeReq;
import com.oops.admin.interfaces.dto.resp.EnumTypeResp;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 枚举类型应用服务
 *
 * <p>系统（system）限界上下文的枚举类型管理应用层入口。
 * 枚举类型用于前端下拉选项和数据字典的统一管理。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EnumTypeAppService {

    private final EnumTypeRepository enumTypeRepository;

    /**
     * 根据分组码查询枚举列表
     *
     * @param groupCode 分组码，如 user_status
     * @return 枚举响应 DTO 列表
     */
    public List<EnumTypeResp> listByGroupCode(final String groupCode) {
        return this.enumTypeRepository.findByGroupCodeOrderBySortOrderAsc(groupCode)
                .stream().map(EnumTypeResp::from).collect(Collectors.toList());
    }

    /**
     * 创建枚举类型
     *
     * @param req 创建请求
     * @return 枚举响应 DTO
     */
    @Transactional
    public EnumTypeResp createEnumType(final CreateEnumTypeReq req) {
        if (this.enumTypeRepository.existsByGroupCodeAndItemValue(req.getGroupCode(), req.getItemValue())) {
            throw BusinessException.of(ResponseCode.ENUM_ALREADY_EXISTS);
        }
        final EnumType enumType = new EnumType();
        enumType.setGroupCode(req.getGroupCode());
        enumType.setItemValue(req.getItemValue());
        enumType.setValueType(req.getValueType());
        enumType.setNameI18nKey(req.getNameI18nKey());
        enumType.setDescriptionI18nKey(req.getDescriptionI18nKey());
        enumType.setSortOrder(req.getSortOrder() != null ? req.getSortOrder() : 0);
        enumType.setIsSystem(0);
        return EnumTypeResp.from(this.enumTypeRepository.save(enumType));
    }

    /**
     * 删除枚举类型（系统内置枚举不可删除）
     *
     * @param id 枚举类型 ID
     */
    @Transactional
    public void deleteEnumType(final Long id) {
        final EnumType enumType = this.enumTypeRepository.findById(id)
                .orElseThrow(() -> BusinessException.of(ResponseCode.ENUM_NOT_EXISTS));
        if (enumType.getIsSystem() == 1) {
            throw BusinessException.of(ResponseCode.SYSTEM_ENUM_CANNOT_DELETE);
        }
        this.enumTypeRepository.deleteById(id);
    }
}

