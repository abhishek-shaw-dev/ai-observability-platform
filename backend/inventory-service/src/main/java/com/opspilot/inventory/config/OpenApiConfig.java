
package com.opspilot.inventory.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI inventoryOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("OpsPilot Inventory Service API")
                        .description(
                                "Product catalogue and inventory reservation APIs"
                        )
                        .version("v1"));
    }
}
