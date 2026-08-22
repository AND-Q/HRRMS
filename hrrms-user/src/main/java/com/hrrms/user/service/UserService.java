package com.hrrms.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hrrms.common.dto.PageRequest;
import com.hrrms.common.dto.PageResponse;
import com.hrrms.user.dto.LoginRequest;
import com.hrrms.user.dto.RegisterRequest;
import com.hrrms.user.dto.UserCreateRequest;
import com.hrrms.user.dto.UserUpdateRequest;
import com.hrrms.user.dto.UserVO;
import com.hrrms.user.entity.User;

import java.util.List;

/**
 * 用户服务接口
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
public interface UserService extends IService<User> {

    /**
     * 用户登录
     *
     * @param loginRequest 登录请求
     * @return 用户信息
     */
    UserVO login(LoginRequest loginRequest);

    /**
     * 用户注册（仅应聘者）
     *
     * @param registerRequest 注册请求
     * @return 用户信息
     */
    UserVO register(RegisterRequest registerRequest);

    /**
     * 根据用户名获取用户信息
     *
     * @param username 用户名
     * @return 用户信息
     */
    User getUserByUsername(String username);

    /**
     * 根据ID获取用户信息
     *
     * @param id 用户ID
     * @return 用户信息VO
     */
    UserVO getUserById(Long id);

    /**
     * 分页查询用户列表
     *
     * @param pageRequest 分页请求
     * @return 用户列表
     */
    PageResponse<UserVO> getUserList(PageRequest pageRequest);

    /**
     * 创建用户（仅HR可操作）
     *
     * @param request 创建用户请求
     * @return 用户信息VO
     */
    UserVO createUser(UserCreateRequest request);

    /**
     * 更新用户信息
     *
     * @param id 用户ID
     * @param request 更新用户请求
     * @return 用户信息VO
     */
    UserVO updateUser(Long id, UserUpdateRequest request);

    /**
     * 删除用户
     *
     * @param id 用户ID
     */
    void deleteUser(Long id);

    /**
     * 重置用户密码
     *
     * @param id 用户ID
     */
    String resetPassword(Long id);

    /**
     * 使指定用户当前所有Token失效
     *
     * @param id 用户ID
     */
    void invalidateUserTokens(Long id);

    /**
     * 校验网关解析出的Token身份是否仍然有效
     *
     * @param userId 用户ID
     * @param userType Token中的用户类型
     * @param username Token中的用户名
     * @param tokenVersion Token中的版本
     * @return 是否有效
     */
    boolean validateToken(Long userId, Integer userType, String username, Integer tokenVersion);

    /**
     * 转换为VO对象
     *
     * @param user 用户实体
     * @return 用户VO
     */
    UserVO convertToVO(User user);

    /**
     * 获取HR用户列表（用于下拉选择）
     *
     * @return HR用户列表
     */
    List<UserVO> getHRUserList();

    /**
     * 分页查询应聘者列表（用于HR上传简历时选择关联的应聘者）
     *
     * @param pageRequest 分页请求
     * @param name 应聘者姓名（可选）
     * @param phone 应聘者电话（可选）
     * @return 应聘者列表
     */
    PageResponse<UserVO> getCandidateList(PageRequest pageRequest, String name, String phone);
}
