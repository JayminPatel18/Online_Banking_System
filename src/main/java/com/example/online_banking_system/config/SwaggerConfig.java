package com.example.online_banking_system.config;

// 22. Swager + JWT Authorization UI
//  ✅ Backend configuration
//  ✅ Auto-generated API documentation
//  ✅ Interactive API testing
//  ❌ Not React / Angular / HTML
//  ❌ No frontend coding

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Online Banking System API",
                version = "1.0",
                description = "JWT secured APIs for Online Banking System"
        ),
        security = @SecurityRequirement(name = "bearerAuth")
)

@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)

public class SwaggerConfig {
}
