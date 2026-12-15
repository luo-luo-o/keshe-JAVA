package com.aisec.kb.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Knife4j / OpenAPI 3 接口文档基本信息配置
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI aisecOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("人工智能安全知识库与风险查询平台 API")
                        .description("提供 AI 安全知识库检索、风险卡片查询、安全文档下载、评论审核及后台管理审计接口")
                        .version("v1.0.0"));
    }
}
