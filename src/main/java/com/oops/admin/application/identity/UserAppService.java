package com.oops.admin.application.identity;

import com.oops.admin.common.exception.BusinessException;
import com.oops.admin.common.page.PageQuery;
import com.oops.admin.common.page.PageResult;
import com.oops.admin.common.response.ResponseCode;
import com.oops.admin.domain.identity.model.User;
import com.oops.admin.domain.identity.repository.UserRepository;
import com.oops.admin.interfaces.dto.req.CreateUserReq;
import com.oops.admin.interfaces.dto.req.UpdateUserReq;
import com.oops.admin.interfaces.dto.resp.UserResp;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户应用服务
 *
 * <p>身份（identity）限界上下文的应用层入口，负责编排用户管理用例：
 * 创建、更新、删除、查询、状态变更。
 * 所有对外的调用（HTTP 接口或其他应用直接注入）均通过此类。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserAppService {

    private final UserRepository userRepository;

    /**
     * 分页查询用户列表
     *
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    public PageResult<UserResp> listUsers(final PageQuery pageQuery) {
        final Page<User> page = this.userRepository.findAll(pageQuery.toPageable());
        return PageResult.of(page, UserResp::from);
    }

    /**
     * 根据 ID 查询用户
     *
     * @param id 用户 ID
     * @return 用户响应 DTO
     */
    public UserResp getUserById(final Long id) {
        final User user = this.userRepository.findById(id)
                .orElseThrow(() -> BusinessException.of(ResponseCode.USER_NOT_EXISTS));
        return UserResp.from(user);
    }

    /**
     * 创建用户
     *
     * @param req 创建请求
     * @return 用户响应 DTO
     */
    @Transactional
    public UserResp createUser(final CreateUserReq req) {
        if (this.userRepository.existsByUsername(req.getUsername())) {
            throw BusinessException.of(ResponseCode.USERNAME_ALREADY_EXISTS);
        }
        if (this.userRepository.existsByEmail(req.getEmail())) {
            throw BusinessException.of(ResponseCode.EMAIL_ALREADY_EXISTS);
        }
        final User user = new User();
        user.setUsername(req.getUsername());
        user.setEmail(req.getEmail());
        user.setPhone(req.getPhone());
        // 实际项目中密码需要加密处理
        user.setPasswordHash(req.getPassword());
        return UserResp.from(this.userRepository.save(user));
    }

    /**
     * 更新用户信息
     *
     * @param id  用户 ID
     * @param req 更新请求
     * @return 用户响应 DTO
     */
    @Transactional
    public UserResp updateUser(final Long id, final UpdateUserReq req) {
        final User user = this.userRepository.findById(id)
                .orElseThrow(() -> BusinessException.of(ResponseCode.USER_NOT_EXISTS));
        if (req.getEmail() != null && !req.getEmail().equals(user.getEmail())) {
            if (this.userRepository.existsByEmail(req.getEmail())) {
                throw BusinessException.of(ResponseCode.EMAIL_ALREADY_EXISTS);
            }
            user.setEmail(req.getEmail());
        }
        if (req.getPhone() != null) {
            user.setPhone(req.getPhone());
        }
        if (req.getStatus() != null) {
            user.setStatus(req.getStatus());
        }
        return UserResp.from(this.userRepository.save(user));
    }

    /**
     * 删除用户
     *
     * @param id 用户 ID
     */
    @Transactional
    public void deleteUser(final Long id) {
        if (!this.userRepository.existsById(id)) {
            throw BusinessException.of(ResponseCode.USER_NOT_EXISTS);
        }
        this.userRepository.deleteById(id);
    }

    /**
     * 启用/禁用用户
     *
     * @param id     用户 ID
     * @param status 状态：0=禁用，1=启用
     */
    @Transactional
    public void changeUserStatus(final Long id, final Integer status) {
        final User user = this.userRepository.findById(id)
                .orElseThrow(() -> BusinessException.of(ResponseCode.USER_NOT_EXISTS));
        user.setStatus(status);
        this.userRepository.save(user);
    }
}

