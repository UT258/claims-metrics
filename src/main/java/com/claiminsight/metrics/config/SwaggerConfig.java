package com.claiminsight.metrics.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("ClaimInsight360 - Claims Metrics Engine")
                        .description("Module 3: Claims Metrics Engine API. " +
                                "Computes and stores KPIs: TAT, Cycle Time, Severity, Frequency, Loss Ratio, Settlement Time, Reopen Rate, Days Open.")
                        .version("1.0.0"));
    }
}
