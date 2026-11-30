package com.oops.admin.domain.identity.repository;

import com.oops.admin.domain.identity.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * 用户仓储端口（Repository Port）
 *
 * <p>定义身份上下文对用户数据的访问契约，由基础设施层实现。
 * 依赖此接口的应用层和领域层对 Spring Data JPA 零依赖。
 */
public interface UserRepository {

    /**
     * 根据 ID 查询用户
     *
     * @param id 用户 ID
     * @return 用户实体（Optional 包装）
     */
    Optional<User> findById(Long id);

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户实体（Optional 包装）
     */
    Optional<User> findByUsername(String username);

    /**
     * 根据邮箱查询用户
     *
     * @param email 邮箱
     * @return 用户实体（Optional 包装）
     */
    Optional<User> findByEmail(String email);

    /**
     * 分页查询所有用户
     *
     * @param pageable 分页参数
     * @return 用户分页结果
     */
    Page<User> findAll(Pageable pageable);

    /**
     * 判断用户名是否已存在
     *
     * @param username 用户名
     * @return 是否存在
     */
    boolean existsByUsername(String username);

    /**
     * 判断邮箱是否已存在
     *
     * @param email 邮箱
     * @return 是否存在
     */
    boolean existsByEmail(String email);

    /**
     * 判断用户 ID 是否存在
     *
     * @param id 用户 ID
     * @return 是否存在
     */
    boolean existsById(Long id);

    /**
     * 保存用户
     *
     * @param user 用户实体
     * @return 保存后的用户实体
     */
    User save(User user);

    /**
     * 根据 ID 删除用户
     *
     * @param id 用户 ID
     */
    void deleteById(Long id);
}

