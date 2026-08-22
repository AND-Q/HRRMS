package com.hrrms.user.service.impl;

import com.hrrms.common.constant.SystemConstants;
import com.hrrms.common.utils.PasswordUtil;
import com.hrrms.user.dto.UserCreateRequest;
import com.hrrms.user.dto.UserUpdateRequest;
import com.hrrms.user.entity.User;
import com.hrrms.user.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserMapper userMapper;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl();
        ReflectionTestUtils.setField(userService, "baseMapper", userMapper);
    }

    @Test
    void shouldCreateUserFromWhitelistedFieldsWithHashedPassword() {
        UserCreateRequest request = new UserCreateRequest();
        request.setUsername("alice");
        request.setPassword("secret123");
        request.setName("Alice");
        request.setEmail("alice@example.com");
        request.setPhone("13800138000");
        request.setUserType(SystemConstants.UserType.HR);
        when(userMapper.insert(any(User.class))).thenReturn(1);

        userService.createUser(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(captor.capture());
        User created = captor.getValue();
        assertNull(created.getId());
        assertEquals("alice", created.getUsername());
        assertEquals("Alice", created.getName());
        assertEquals("alice@example.com", created.getEmail());
        assertEquals("13800138000", created.getPhone());
        assertEquals(SystemConstants.UserType.HR, created.getUserType());
        assertEquals(0, created.getTokenVersion());
        assertNotEquals("secret123", created.getPassword());
        assertTrue(PasswordUtil.matches("secret123", created.getPassword()));
        assertNull(created.getAvatarUrl());
        assertNull(created.getCreateTime());
        assertNull(created.getUpdateTime());
    }

    @Test
    void shouldNotOverwritePasswordWhenUpdatePasswordIsBlank() {
        User existing = user(10L, "alice", "old-hash");
        User updated = user(10L, "alice", "old-hash");
        updated.setName("Alice Updated");
        when(userMapper.selectById(10L)).thenReturn(existing, updated);
        when(userMapper.update(isNull(), any())).thenReturn(1);

        UserUpdateRequest request = new UserUpdateRequest();
        request.setUsername("alice");
        request.setPassword("");
        request.setName("Alice Updated");
        request.setEmail("new@example.com");
        request.setPhone("13900139000");
        request.setUserType(SystemConstants.UserType.CANDIDATE);

        userService.updateUser(10L, request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(captor.capture());
        User update = captor.getValue();
        assertEquals(10L, update.getId());
        assertEquals("alice", update.getUsername());
        assertEquals("Alice Updated", update.getName());
        assertEquals("new@example.com", update.getEmail());
        assertEquals("13900139000", update.getPhone());
        assertEquals(SystemConstants.UserType.CANDIDATE, update.getUserType());
        assertNull(update.getPassword());
        assertNull(update.getAvatarUrl());
        assertNull(update.getCreateTime());
        assertNull(update.getUpdateTime());
        verify(userMapper).update(isNull(), any());
    }

    @Test
    void shouldHashPasswordWhenUpdatePasswordIsProvided() {
        User existing = user(10L, "alice", "old-hash");
        when(userMapper.selectById(10L)).thenReturn(existing, existing);
        when(userMapper.update(isNull(), any())).thenReturn(1);

        UserUpdateRequest request = new UserUpdateRequest();
        request.setUsername("alice");
        request.setPassword("newSecret123");
        request.setName("Alice");
        request.setEmail("alice@example.com");
        request.setPhone("13800138000");
        request.setUserType(SystemConstants.UserType.CANDIDATE);

        userService.updateUser(10L, request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(captor.capture());
        User update = captor.getValue();
        assertNotEquals("newSecret123", update.getPassword());
        assertTrue(PasswordUtil.matches("newSecret123", update.getPassword()));
    }

    private User user(Long id, String username, String password) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setPassword(password);
        user.setName("Alice");
        user.setEmail("alice@example.com");
        user.setPhone("13800138000");
        user.setUserType(SystemConstants.UserType.CANDIDATE);
        user.setTokenVersion(0);
        return user;
    }
}
