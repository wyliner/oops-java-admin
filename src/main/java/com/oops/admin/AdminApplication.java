package com.oops.admin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 应用程序入口
 *
 * <p>开发平台管理后台的 Spring Boot 启动类。
 * 采用 DDD（领域驱动设计）五层架构：interfaces / application / domain / infrastructure / common。
 */
@SpringBootApplication
public class AdminApplication {

    /**
     * 应用程序启动入口
     *
     * @param args 命令行参数
     */
    public static void main(final String[] args) {
        SpringApplication.run(AdminApplication.class, args);
    }

}
