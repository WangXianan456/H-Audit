package com.example.vocustdemo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("酒店客服会话智能质检系统 API")
                        .version("1.0.0")
                        .description("基于责任链+策略模式的华客科技业务贴合度项目"));
    }
}

