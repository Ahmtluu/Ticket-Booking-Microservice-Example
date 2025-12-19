package com.ahmtmtlu.apigateway.config;

import io.swagger.v3.oas.models.OpenAPI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiGatewayApi(){
        return new OpenAPI()
                .info(new io.swagger.v3.oas.models.info.Info()
                        .title("Api Gateway Service Api")
                        .description("API Gateway Service API for Ahmtmtlu")
                        .version("v1.0.0")
                );
    }
}
