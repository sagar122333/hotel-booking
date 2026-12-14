package com.example.hotelbooking.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI hotelBookingOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Hotel Booking API")
                .version("v1")
                .description("Property onboarding, discovery, booking, payment and cancellation"));
    }
}
