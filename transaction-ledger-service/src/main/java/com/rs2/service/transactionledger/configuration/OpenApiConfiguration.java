package com.rs2.service.transactionledger.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import io.swagger.v3.core.jackson.ModelResolver;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 03-12-2026
 * @since 1.0.0
 */

@Profile("dev")
@Configuration
class OpenApiConfiguration {

    @Bean
    @Primary
    ModelResolver modelResolver() {
        return new ModelResolver(new ObjectMapper() {{
            setPropertyNamingStrategy(new PropertyNamingStrategies.SnakeCaseStrategy());
        }});
    }

    @Bean
    OpenAPI openAPI() {
        String securitySchemeName = "bearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("RS2 Transaction Ledger Service API")
                        .description("REST API documentation for transaction ledger service")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("API Support")
                                .email("support@rs2.com")
                                .url("https://api.rs2.com")
                        )
                        .license(new License()
                                .name("RS2")
                                .url("https://www.rs2.org/licenses/license-2.0")
                        )
                ).components(
                        new Components().addSecuritySchemes(
                                securitySchemeName,
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                        )
                )
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName));
    }
}
