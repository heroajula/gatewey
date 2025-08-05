package com.backend.core.gateway.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity.FormLoginSpec;
import org.springframework.security.config.web.server.ServerHttpSecurity.HttpBasicSpec;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;

import com.backend.core.gateway.infrastructure.filters.GatewayAuthorizationFilter;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {
    
    private final GatewayAuthorizationFilter gatewayAuthorizationFilter;

    public SecurityConfig(GatewayAuthorizationFilter gatewayAuthorizationFilter) {
        this.gatewayAuthorizationFilter = gatewayAuthorizationFilter;
    }

    @Bean
    SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
            .csrf(ServerHttpSecurity.CsrfSpec::disable)
            .securityContextRepository( NoOpServerSecurityContextRepository.getInstance() )
            .authorizeExchange( authz -> 
                
                authz.pathMatchers(HttpMethod.POST, "/users/auth/login").permitAll()
                .anyExchange().authenticated()
            )
            .httpBasic( HttpBasicSpec::disable )
            .formLogin( FormLoginSpec::disable )
            .addFilterBefore(gatewayAuthorizationFilter, SecurityWebFiltersOrder.AUTHENTICATION)
            .build();

    }



    

}
