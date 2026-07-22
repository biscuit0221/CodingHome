package com.codinghome.service;

import com.codinghome.dto.LoginRequest;
import com.codinghome.dto.RegisterRequest;
import com.codinghome.entity.User;
import com.codinghome.exception.BusinessException;
import com.codinghome.mapper.UserMapper;
import com.codinghome.service.impl.AuthServiceImpl;
import com.codinghome.vo.LoginVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserMapper userMapper;

    private PasswordEncoder passwordEncoder;
    private AuthServiceImpl authService;

    private static final String RAW_PASSWORD = "admin123";
    private static final String ENCODED_PASSWORD =
            "$2a$10$9tkgVSOVzR/hlkhPloW9cuGh/6SEdcBhXS0hT3m50KPcVD3Fb0nBi";

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder(10);
        authService = new AuthServiceImpl(userMapper, passwordEncoder);
    }

    @Nested
    @DisplayName("登录")
    class LoginTests {

        @Test
        @DisplayName("密码正确，登录成功")
        void loginSuccess() {
            User user = new User();
            user.setId(1001L);
            user.setUsername("admin");
            user.setPassword(ENCODED_PASSWORD);

            when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(user);

            LoginRequest request = new LoginRequest();
            request.setUsername("admin");
            request.setPassword(RAW_PASSWORD);

            LoginVO vo = authService.login(request);

            assertEquals(1001L, vo.getUserId());
            assertEquals("admin", vo.getUsername());
        }

        @Test
        @DisplayName("用户不存在，抛出异常")
        void loginUserNotFound() {
            when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

            LoginRequest request = new LoginRequest();
            request.setUsername("nobody");
            request.setPassword("any");

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> authService.login(request));
            assertEquals("用户名或密码错误", ex.getMessage());
        }

        @Test
        @DisplayName("密码错误，抛出异常（不泄露是用户名错还是密码错）")
        void loginWrongPassword() {
            User user = new User();
            user.setId(1001L);
            user.setUsername("admin");
            user.setPassword(ENCODED_PASSWORD);

            when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(user);

            LoginRequest request = new LoginRequest();
            request.setUsername("admin");
            request.setPassword("wrongpassword");

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> authService.login(request));
            assertEquals("用户名或密码错误", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("注册")
    class RegisterTests {

        @Test
        @DisplayName("用户名未占用，注册成功，密码加密存储")
        void registerSuccess() {
            when(userMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
            when(userMapper.insert(any(User.class))).thenAnswer(inv -> {
                User u = inv.getArgument(0);
                u.setId(2001L);
                return 1;
            });

            RegisterRequest request = new RegisterRequest();
            request.setUsername("newuser");
            request.setPassword("pass123");
            request.setEmail("new@codinghome.com");

            LoginVO vo = authService.register(request);

            assertEquals(2001L, vo.getUserId());
            assertEquals("newuser", vo.getUsername());

            ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
            verify(userMapper).insert(captor.capture());
            String storedHash = captor.getValue().getPassword();
            assertTrue(passwordEncoder.matches("pass123", storedHash));
        }

        @Test
        @DisplayName("用户名已占用，抛出异常")
        void registerUsernameTaken() {
            when(userMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

            RegisterRequest request = new RegisterRequest();
            request.setUsername("admin");
            request.setPassword("pass123");

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> authService.register(request));
            assertEquals("用户名已存在", ex.getMessage());
            verify(userMapper, never()).insert(any(User.class));
        }

        @Test
        @DisplayName("同一明文每次加密结果不同，但都能验证通过")
        void bcryptDeterministic() {
            String pass = "testPass99";
            String hash1 = passwordEncoder.encode(pass);
            String hash2 = passwordEncoder.encode(pass);

            assertNotEquals(hash1, hash2);
            assertTrue(passwordEncoder.matches(pass, hash1));
            assertTrue(passwordEncoder.matches(pass, hash2));
            assertFalse(passwordEncoder.matches("wrong", hash1));
        }
    }
}
