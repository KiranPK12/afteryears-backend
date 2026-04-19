package com.lifedashboard.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

  private static final String BEARER_JWT = "bearer-jwt";

  @Bean
  OpenAPI lifeDashboardOpenAPI() {
    return new OpenAPI().info(new Info().title("Life Dashboard API").description(
                "Event-based life logging. Use **Authorize** with a valid Auth0 access token "
                    + "(Bearer JWT).")
            .version("v1")).components(new Components().addSecuritySchemes(BEARER_JWT,
            new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")
                .description("Auth0-issued access token for this API")))
        .addSecurityItem(new SecurityRequirement().addList(BEARER_JWT));
  }
}
