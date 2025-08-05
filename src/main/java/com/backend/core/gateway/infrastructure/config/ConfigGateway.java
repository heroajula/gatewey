package com.backend.core.gateway.infrastructure.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class ConfigGateway {

    @Bean
    @LoadBalanced
    WebClient.Builder loadBalancedWebClientBuilder() {
        return WebClient.builder();
    }
    
    @Bean
    RouteLocator routeLocator(RouteLocatorBuilder builder) {

        return builder
            .routes()
            .route(route -> 
                route.
                path("/users/**").
                uri("lb://users")
            )
            .route(route -> 
                route.
                path("/square/**").
                uri("lb://square")
            )
            .build();

    }

}
