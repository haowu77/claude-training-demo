package com.manager.web;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 经理人看板后端应用启动类
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.manager")
@MapperScan("com.manager.dao.mapper")
public class ManagerDashboardApplication {

    public static void main(String[] args) {
        SpringApplication.run(ManagerDashboardApplication.class, args);
    }
}
