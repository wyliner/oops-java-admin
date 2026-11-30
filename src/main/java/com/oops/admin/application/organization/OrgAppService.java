package com.oops.admin.application.organization;

import com.oops.admin.common.exception.BusinessException;
import com.oops.admin.common.page.PageQuery;
import com.oops.admin.common.page.PageResult;
import com.oops.admin.common.response.ResponseCode;
import com.oops.admin.domain.organization.model.OrgMember;
import com.oops.admin.domain.organization.model.Organization;
import com.oops.admin.domain.organization.repository.OrgMemberRepository;
import com.oops.admin.domain.organization.repository.OrganizationRepository;
import com.oops.admin.interfaces.dto.req.CreateOrgReq;
import com.oops.admin.interfaces.dto.req.UpdateOrgReq;
import com.oops.admin.interfaces.dto.resp.OrgResp;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 组织应用服务
 *
 * <p>组织（organization）限界上下文的应用层入口，负责编排组织管理用例：
 * 创建、更新、删除、查询组织，以及成员的加入/退出管理。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrgAppService {

    private final OrganizationRepository organizationRepository;
    private final OrgMemberRepository orgMemberRepository;

    /**
     * 分页查询组织列表
     *
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    public PageResult<OrgResp> listOrgs(final PageQuery pageQuery) {
        final Page<Organization> page = this.organizationRepository.findAll(pageQuery.toPageable());
        return PageResult.of(page, OrgResp::from);
    }

    /**
     * 根据 ID 查询组织
     *
     * @param id 组织 ID
     * @return 组织响应 DTO
     */
    public OrgResp getOrgById(final Long id) {
        final Organization org = this.organizationRepository.findById(id)
                .orElseThrow(() -> BusinessException.of(ResponseCode.ORG_NOT_EXISTS));
        return OrgResp.from(org);
    }

    /**
     * 创建组织
     *
     * @param req 创建请求
     * @return 组织响应 DTO
     */
    @Transactional
    public OrgResp createOrg(final CreateOrgReq req) {
        if (this.organizationRepository.existsBySlug(req.getSlug())) {
            throw BusinessException.of(ResponseCode.ORG_SLUG_EXISTS);
        }
        final Organization org = new Organization();
        org.setName(req.getName());
        org.setSlug(req.getSlug());
        org.setLogoUrl(req.getLogoUrl());
        org.setDescription(req.getDescription());
        org.setContactEmail(req.getContactEmail());
        org.setOwnerUserId(req.getOwnerUserId());
        org.setParentId(req.getParentId());
        return OrgResp.from(this.organizationRepository.save(org));
    }

    /**
     * 更新组织信息
     *
     * @param id  组织 ID
     * @param req 更新请求
     * @return 组织响应 DTO
     */
    @Transactional
    public OrgResp updateOrg(final Long id, final UpdateOrgReq req) {
        final Organization org = this.organizationRepository.findById(id)
                .orElseThrow(() -> BusinessException.of(ResponseCode.ORG_NOT_EXISTS));
        if (req.getName() != null) org.setName(req.getName());
        if (req.getLogoUrl() != null) org.setLogoUrl(req.getLogoUrl());
        if (req.getDescription() != null) org.setDescription(req.getDescription());
        if (req.getContactEmail() != null) org.setContactEmail(req.getContactEmail());
        if (req.getStatus() != null) org.setStatus(req.getStatus());
        return OrgResp.from(this.organizationRepository.save(org));
    }

    /**
     * 删除组织
     *
     * @param id 组织 ID
     */
    @Transactional
    public void deleteOrg(final Long id) {
        if (!this.organizationRepository.existsById(id)) {
            throw BusinessException.of(ResponseCode.ORG_NOT_EXISTS);
        }
        this.organizationRepository.deleteById(id);
    }

    /**
     * 向组织添加成员
     *
     * @param orgId  组织 ID
     * @param userId 用户 ID
     */
    @Transactional
    public void addMember(final Long orgId, final Long userId) {
        if (!this.organizationRepository.existsById(orgId)) {
            throw BusinessException.of(ResponseCode.ORG_NOT_EXISTS);
        }
        if (this.orgMemberRepository.existsByOrgIdAndUserId(orgId, userId)) {
            throw BusinessException.of(ResponseCode.USER_ALREADY_IN_ORG);
        }
        final OrgMember member = new OrgMember();
        member.setOrgId(orgId);
        member.setUserId(userId);
        member.setJoinType(2);   // 系统创建
        member.setJoinStatus(1); // 已加入
        member.setJoinedAt(System.currentTimeMillis());
        this.orgMemberRepository.save(member);
    }

    /**
     * 从组织移除成员（软删除，状态标记为已退出）
     *
     * @param orgId  组织 ID
     * @param userId 用户 ID
     */
    @Transactional
    public void removeMember(final Long orgId, final Long userId) {
        final OrgMember member = this.orgMemberRepository.findByOrgIdAndUserId(orgId, userId)
                .orElseThrow(() -> BusinessException.of(ResponseCode.MEMBER_NOT_IN_ORG));
        member.setJoinStatus(3); // 已退出
        member.setLeftAt(System.currentTimeMillis());
        this.orgMemberRepository.save(member);
    }
}

