package com.codinghome.id;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 生成 BCrypt 哈希用于 init.sql。
 * 运行后在标准输出中复制哈希值。
 */
public class BCryptHashTest {

    @Test
    void generateHashes() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(10);

        var users = new String[][] {
            {"admin", "admin123"},
            {"testuser1", "test123"},
            {"testuser2", "test123"},
            {"developer1", "dev123"},
            {"developer2", "dev123"},
        };

        for (String[] u : users) {
            String hash = encoder.encode(u[1]);
            System.out.println(u[1] + " -> " + hash);
            assertTrue(encoder.matches(u[1], hash));
        }
    }
}
