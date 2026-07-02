package com.codinghome;

import com.codinghome.dto.UserCreateDTO;
import com.codinghome.mapper.UserMapper;
import com.codinghome.service.UserService;
import com.codinghome.vo.UserVO;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CodingHomeApplicationTests {

    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;

    private static Long testUserId;

    @Test
    @Order(1)
    @DisplayName("Spring 容器启动验证")
    void contextLoads() {
        assertNotNull(userService);
        assertNotNull(userMapper);
    }

    @Test
    @Order(2)
    @DisplayName("创建用户")
    void testCreateUser() {
        UserCreateDTO dto = new UserCreateDTO();
        dto.setUsername("test_user_" + System.currentTimeMillis());
        dto.setPassword("123456");
        dto.setEmail("test@codinghome.com");

        UserVO vo = userService.createUser(dto);
        assertNotNull(vo);
        assertNotNull(vo.getId());
        assertEquals(dto.getUsername(), vo.getUsername());

        testUserId = vo.getId();
    }

    @Test
    @Order(3)
    @DisplayName("根据 ID 查询用户")
    void testGetUserById() {
        assertNotNull(testUserId);
        UserVO vo = userService.getUserById(testUserId);
        assertNotNull(vo);
        assertEquals(testUserId, vo.getId());
    }

    @Test
    @Order(4)
    @DisplayName("分页查询用户")
    void testListUsers() {
        var page = userService.listUsers(1, 5);
        assertNotNull(page);
        assertTrue(page.getTotal() > 0);
    }

    @Test
    @Order(5)
    @DisplayName("删除用户（逻辑删除）")
    void testDeleteUser() {
        assertNotNull(testUserId);
        userService.deleteUser(testUserId);
    }
}