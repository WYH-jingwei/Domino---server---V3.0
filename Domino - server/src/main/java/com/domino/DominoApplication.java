package com.domino;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
//
/*
 * Domino英语音标批量查询程序主应用类
 * Spring Boot应用程序的入口点
 */
@SpringBootApplication
@EnableAsync // 启用异步处理
@EnableScheduling // 启用定时任务
public class DominoApplication {

    public static void main(String[] args) {
        org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder encoder = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
        System.out.println(encoder.encode("admin123"));
        SpringApplication.run(DominoApplication.class, args);
        System.out.println("Domino英语音标批量查询程序启动成功！");
    }
}
