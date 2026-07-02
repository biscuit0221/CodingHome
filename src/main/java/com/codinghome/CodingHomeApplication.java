package com.codinghome;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.codinghome.mapper")
public class CodingHomeApplication {

    public static void main(String[] args) {
        SpringApplication.run(CodingHomeApplication.class, args);
    }
}