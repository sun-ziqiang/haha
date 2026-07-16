package com.linxian.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI 文档配置。
 * 访问地址：
 *   - Swagger UI: http://localhost:8080/swagger-ui.html
 *   - OpenAPI JSON: http://localhost:8080/v3/api-docs
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI linxianOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("邻鲜优选 API")
                        .description("邻鲜优选后端接口文档（C 端 /api/c/**，B 端 /api/b/**）")
                        .version("v1.0.0"));
    }
}
