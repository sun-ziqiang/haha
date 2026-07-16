package com.linxian;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 邻鲜优选后端服务启动类。
 * 单体应用，统一承载 C 端（/api/c/**）与 B 端（/api/b/**）API。
 */
@SpringBootApplication
public class LinxianApplication {

    public static void main(String[] args) {
        SpringApplication.run(LinxianApplication.class, args);
    }
}
