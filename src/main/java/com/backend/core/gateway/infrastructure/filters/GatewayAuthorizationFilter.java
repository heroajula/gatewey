package com.backend.core.gateway.infrastructure.filters;

import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import com.backend.core.gateway.infrastructure.responses.ErrorResponse;
import com.backend.core.gateway.infrastructure.responses.UserAuthResponse;

import reactor.core.publisher.Mono;

@Component
public class GatewayAuthorizationFilter implements WebFilter {

    private final WebClient.Builder webClient;

    public GatewayAuthorizationFilter( 
        WebClient.Builder webClient
    ) {
        this.webClient = webClient;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        
        final String bearerToken = exchange.getRequest().getHeaders().getFirst("Authorization");

        if( bearerToken != null ) {
            
            return webClient.build()
                .get()
                .uri("http://users/users/auth/validate")
                .header("Authorization", bearerToken)
                .retrieve()
                .onStatus( statusCode -> statusCode.is4xxClientError(), res -> 
                    res.bodyToMono(ErrorResponse.class)
                    .flatMap( e ->  {
                        return Mono.error( new RuntimeException( e.getError() ) );
                    })
                )
                .bodyToMono(UserAuthResponse.class)
                .flatMap( u -> {
                    UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                        u, null, u.getAuthorities());
                        
                        SecurityContext context = SecurityContextHolder.getContext();
                        context.setAuthentication(authenticationToken); 
                        
                        ServerHttpRequest requestModified = exchange.getRequest().mutate()
                            .header("Authorization", bearerToken).build();

                        ServerWebExchange modifiedExchange = exchange.mutate()
                            .request(requestModified)
                            .build();

                    return chain.filter(modifiedExchange).contextWrite(
                            ReactiveSecurityContextHolder.withSecurityContext(Mono.just(context)));
                }).onErrorResume( RuntimeException.class, ex ->  {
                    return unauthorized(exchange, ex.getMessage());
                });
        }

        return chain.filter(exchange);
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }
    
}
