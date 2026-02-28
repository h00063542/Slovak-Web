package com.spionsvet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * SpionSvet 应用程序主入口类
 *
 * 斯洛伐克电商网站 SpionSvet.sk 产品爬取与采购清单系统
 * 功能：用户认证、产品爬取、购物清单管理、采购请求提交、管理员后台
 *
 * @author SpionSvet Team
 * @version 1.0.0
 * @since 2025-02-03
 */
@SpringBootApplication
public class SpionSvetApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpionSvetApplication.class, args);
        System.out.println("===============================================");
        System.out.println("  SpionSvet 应用程序启动成功！");
        System.out.println("  访问地址: http://localhost:8080");
        System.out.println("===============================================");
    }
}
