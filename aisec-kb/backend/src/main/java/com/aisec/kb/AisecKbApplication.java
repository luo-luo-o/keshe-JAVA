package com.aisec.kb;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 人工智能安全知识库与风险查询平台 - 后端启动类
 */
@SpringBootApplication
@MapperScan("com.aisec.kb.mapper")
@EnableScheduling
public class AisecKbApplication {

    public static void main(String[] args) {
        SpringApplication.run(AisecKbApplication.class, args);
    }
}
