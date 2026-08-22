package com.hrrms.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hrrms.common.constant.SystemConstants;
import com.hrrms.common.dto.PageRequest;
import com.hrrms.common.dto.PageResponse;
import com.hrrms.common.exception.BusinessException;
import com.hrrms.common.result.ResultCode;
import com.hrrms.common.utils.CommonUtil;
import com.hrrms.common.utils.AuthTokenUtil;
import com.hrrms.common.utils.PasswordUtil;
import com.hrrms.user.dto.LoginRequest;
import com.hrrms.user.dto.RegisterRequest;
import com.hrrms.user.dto.UserCreateRequest;
import com.hrrms.user.dto.UserUpdateRequest;
import com.hrrms.user.dto.UserVO;
import com.hrrms.user.entity.User;
import com.hrrms.user.mapper.UserMapper;
import com.hrrms.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 * 
 * @author Zhengyang
 * @since 2025-7-7
 */
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final String TEMP_PASSWORD_CHARS =
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789@#$%";
    private static final int TEMP_PASSWORD_LENGTH = 12;

    @Override
    public UserVO login(LoginRequest loginRequest) {
        // 根据用户名查询用户
        User user = getUserByUsername(loginRequest.getUsername());
        if (user == null) {
            throw new BusinessException(ResultCode.LOGIN_FAILED);
        }

        // 验证密码；兼容旧明文数据，登录成功后自动升级为哈希
        if (!PasswordUtil.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }

        if (PasswordUtil.needsUpgrade(user.getPassword())) {
            User passwordUpdate = new User();
            passwordUpdate.setId(user.getId());
            passwordUpdate.setPassword(PasswordUtil.hash(loginRequest.getPassword()));
            baseMapper.updateById(passwordUpdate);
        }

        log.info("用户登录成功: {}", user.getUsername());
        return convertToLoginVO(user);
    }

    @Override
    public UserVO register(RegisterRequest registerRequest) {
        // 检查用户名是否已存在
        if (getUserByUsername(registerRequest.getUsername()) != null) {
            throw new BusinessException(ResultCode.USERNAME_EXISTS);
        }

        // 检查邮箱是否已存在
        if (StrUtil.isNotBlank(registerRequest.getEmail())) {
            LambdaQueryWrapper<User> emailQuery = new LambdaQueryWrapper<>();
            emailQuery.eq(User::getEmail, registerRequest.getEmail());//mp反射分析getEmail()方法
            if (baseMapper.selectOne(emailQuery) != null) {
                throw new BusinessException(ResultCode.EMAIL_EXISTS);
            }
        }

        // 检查手机号是否已存在
        if (StrUtil.isNotBlank(registerRequest.getPhone())) {
            LambdaQueryWrapper<User> phoneQuery = new LambdaQueryWrapper<>();
            phoneQuery.eq(User::getPhone, registerRequest.getPhone());
            if (baseMapper.selectOne(phoneQuery) != null) {
                throw new BusinessException(ResultCode.PHONE_EXISTS);
            }
        }

        // 创建用户
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPassword(PasswordUtil.hash(registerRequest.getPassword()));
        user.setName(registerRequest.getName());
        user.setEmail(registerRequest.getEmail());
        user.setPhone(registerRequest.getPhone());
        user.setUserType(SystemConstants.UserType.CANDIDATE); // 注册用户默认为应聘者
        user.setTokenVersion(0);

        baseMapper.insert(user);
        log.info("用户注册成功: {}", user.getUsername());
        return convertToLoginVO(user);
    }

    @Override
    public User getUserByUsername(String username) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public UserVO getUserById(Long id) {
        User user = baseMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        return convertToVO(user);
    }

    @Override
    public PageResponse<UserVO> getUserList(PageRequest pageRequest) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        
        // 关键词搜索
        if (StrUtil.isNotBlank(pageRequest.getKeyword())) {
            queryWrapper.and(wrapper -> wrapper
                .like(User::getUsername, pageRequest.getKeyword())
                .or().like(User::getName, pageRequest.getKeyword())
                .or().like(User::getEmail, pageRequest.getKeyword())
                .or().like(User::getPhone, pageRequest.getKeyword())
            );
        }

        // 排序
        if (StrUtil.isNotBlank(pageRequest.getOrderBy())) {
            if ("desc".equalsIgnoreCase(pageRequest.getOrderDirection())) {
                queryWrapper.orderByDesc(User::getId);
            } else {
                queryWrapper.orderByAsc(User::getId);
            }
        } else {
            // 默认按ID正序排列
            queryWrapper.orderByAsc(User::getId);
        }

        // 分页查询
        Page<User> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());
        IPage<User> userPage = baseMapper.selectPage(page, queryWrapper);

        // 转换为VO
        List<UserVO> userVOList = userPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResponse.of(
                pageRequest.getPageNum(),
                pageRequest.getPageSize(),
                userPage.getTotal(),
                userVOList
        );
    }

    @Override
    public UserVO createUser(UserCreateRequest request) {
        // 检查用户名是否已存在
        if (getUserByUsername(request.getUsername()) != null) {
            throw new BusinessException(ResultCode.USERNAME_EXISTS);
        }

        // 检查邮箱是否已存在
        if (StrUtil.isNotBlank(request.getEmail())) {
            LambdaQueryWrapper<User> emailQuery = new LambdaQueryWrapper<>();
            emailQuery.eq(User::getEmail, request.getEmail());
            if (baseMapper.selectOne(emailQuery) != null) {
                throw new BusinessException(ResultCode.EMAIL_EXISTS);
            }
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(PasswordUtil.hash(request.getPassword()));
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setUserType(request.getUserType());
        user.setTokenVersion(0);

        baseMapper.insert(user);
        log.info("创建用户成功: {}", user.getUsername());
        return convertToVO(user);
    }

    @Override
    public UserVO updateUser(Long id, UserUpdateRequest request) {
        User existingUser = baseMapper.selectById(id);
        if (existingUser == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        // 如果修改了用户名，检查是否重复
        if (!existingUser.getUsername().equals(request.getUsername())) {
            if (getUserByUsername(request.getUsername()) != null) {
                throw new BusinessException(ResultCode.USERNAME_EXISTS);
            }
        }

        User user = new User();
        user.setId(id);
        user.setUsername(request.getUsername());
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setUserType(request.getUserType());
        if (StrUtil.isNotBlank(request.getPassword())) {
            user.setPassword(PasswordUtil.hash(request.getPassword()));
        }

        baseMapper.updateById(user);
        invalidateUserTokens(id);
        log.info("更新用户成功: {}", user.getUsername());
        User updatedUser = baseMapper.selectById(id);
        return convertToVO(updatedUser);
    }

    @Override
    public void deleteUser(Long id) {
        User user = baseMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        Long referenceCount = baseMapper.countRecruitmentReferences(id);
        if (referenceCount != null && referenceCount > 0) {
            throw new BusinessException(ResultCode.OPERATION_NOT_ALLOWED.getCode(),
                    "用户已被招聘历史引用，禁止物理删除");
        }

        invalidateUserTokens(id);
        baseMapper.deleteById(id);
        log.info("删除用户成功: {}", user.getUsername());
    }

    @Override
    public String resetPassword(Long id) {
        User user = baseMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        String temporaryPassword = generateTemporaryPassword();
        user.setPassword(PasswordUtil.hash(temporaryPassword));
        baseMapper.updateById(user);
        invalidateUserTokens(id);
        log.info("重置用户密码成功: {}", user.getUsername());
        return temporaryPassword;
    }

    @Override
    public void invalidateUserTokens(Long id) {
        if (id == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "用户ID不能为空");
        }

        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getId, id)
                .setSql("token_version = token_version + 1");
        int result = baseMapper.update(null, updateWrapper);
        if (result <= 0) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
    }

    @Override
    public boolean validateToken(Long userId, Integer userType, String username, Integer tokenVersion) {
        if (userId == null || userType == null || StrUtil.isBlank(username) || tokenVersion == null) {
            return false;
        }

        User user = baseMapper.selectById(userId);
        if (user == null) {
            return false;
        }

        Integer currentTokenVersion = user.getTokenVersion() == null ? 0 : user.getTokenVersion();
        return userType.equals(user.getUserType())
                && username.equals(user.getUsername())
                && tokenVersion.equals(currentTokenVersion);
    }

    @Override
    public UserVO convertToVO(User user) {
        UserVO userVO = BeanUtil.copyProperties(user, UserVO.class);
        userVO.setUserTypeDesc(CommonUtil.getUserTypeDesc(user.getUserType()));
        return userVO;
    }

    private UserVO convertToLoginVO(User user) {
        UserVO userVO = convertToVO(user);
        Integer tokenVersion = user.getTokenVersion() == null ? 0 : user.getTokenVersion();
        userVO.setToken(AuthTokenUtil.createToken(user.getId(), user.getUserType(), user.getUsername(), tokenVersion));
        return userVO;
    }

    private String generateTemporaryPassword() {
        StringBuilder password = new StringBuilder(TEMP_PASSWORD_LENGTH);
        for (int i = 0; i < TEMP_PASSWORD_LENGTH; i++) {
            int index = SECURE_RANDOM.nextInt(TEMP_PASSWORD_CHARS.length());
            password.append(TEMP_PASSWORD_CHARS.charAt(index));
        }
        return password.toString();
    }

    @Override
    public List<UserVO> getHRUserList() {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        // 只查询HR用户（userType = 0）
        queryWrapper.eq(User::getUserType, SystemConstants.UserType.HR);
        // 按姓名排序
        queryWrapper.orderByAsc(User::getName);

        List<User> hrUsers = baseMapper.selectList(queryWrapper);

        return hrUsers.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public PageResponse<UserVO> getCandidateList(PageRequest pageRequest, String name, String phone) {
        // 创建分页对象
        Page<User> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        // 只查询应聘者用户（userType = 1）
        queryWrapper.eq(User::getUserType, SystemConstants.UserType.CANDIDATE);

        // 按姓名模糊查询
        if (StrUtil.isNotBlank(name)) {
            queryWrapper.like(User::getName, name);
        }

        // 按电话模糊查询
        if (StrUtil.isNotBlank(phone)) {
            queryWrapper.like(User::getPhone, phone);
        }

        // 按创建时间倒序排列
        queryWrapper.orderByDesc(User::getCreateTime);

        // 执行分页查询
        IPage<User> userPage = baseMapper.selectPage(page, queryWrapper);

        // 转换为VO对象
        List<UserVO> userVOList = userPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        // 构建分页响应
        PageResponse<UserVO> pageResponse = new PageResponse<>();
        pageResponse.setRecords(userVOList);
        pageResponse.setTotal(userPage.getTotal());
        pageResponse.setPageNum(pageRequest.getPageNum());
        pageResponse.setPageSize(pageRequest.getPageSize());

        log.info("查询应聘者列表完成，共{}条记录", userPage.getTotal());
        return pageResponse;
    }
}
