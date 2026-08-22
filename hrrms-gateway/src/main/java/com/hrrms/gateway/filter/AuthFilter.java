package com.hrrms.gateway.filter;

import com.hrrms.common.constant.SystemConstants;
import com.hrrms.common.result.ResultCode;
import com.hrrms.common.utils.AuthTokenUtil;
import com.hrrms.gateway.dto.TokenValidationRequest;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Validates signed auth tokens and rewrites user identity headers.
 */
@Component
public class AuthFilter implements GlobalFilter, Ordered {

    private final WebClient userServiceWebClient;

    public AuthFilter(WebClient.Builder loadBalancedWebClientBuilder) {
        this.userServiceWebClient = loadBalancedWebClientBuilder.baseUrl("http://hrrms-user").build();
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();

        if (isBlockedInternalPath(path)) {
            return reject(exchange, HttpStatus.NOT_FOUND, ResultCode.NOT_FOUND, "资源不存在");
        }

        if (HttpMethod.OPTIONS.equals(request.getMethod()) || isPublicPath(path)) {
            return chain.filter(rewriteIdentityHeaders(exchange, null, null));
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return unauthorized(exchange, "未登录或登录已过期");
        }

        try {
            AuthTokenUtil.TokenClaims claims = AuthTokenUtil.parseAndValidate(authHeader.substring(7));
            return validateTokenState(claims)
                    .flatMap(valid -> {
                        if (!valid) {
                            return unauthorized(exchange, "未登录或登录已过期");
                        }
                        return chain.filter(rewriteIdentityHeaders(
                                exchange,
                                claims.getUserId().toString(),
                                claims.getUserType().toString()));
                    })
                    .onErrorResume(e -> unauthorized(exchange, "未登录或登录已过期"));
        } catch (RuntimeException e) {
            return unauthorized(exchange, "未登录或登录已过期");
        }
    }

    @Override
    public int getOrder() {
        return -100;
    }

    private boolean isPublicPath(String path) {
        return "/api/auth/login".equals(path) || "/api/auth/register".equals(path);
    }

    private boolean isBlockedInternalPath(String path) {
        return "/api/interviews/by-resume".equals(path)
                || path.startsWith("/api/interviews/by-resume/")
                || "/api/applications/by-candidate-job".equals(path)
                || path.startsWith("/api/applications/by-candidate-job/")
                || "/api/auth/token/validate".equals(path)
                || "/auth/token/validate".equals(path)
                || "/interviews/by-resume".equals(path)
                || path.startsWith("/interviews/by-resume/")
                || "/applications/by-candidate-job".equals(path)
                || path.startsWith("/applications/by-candidate-job/");
    }

    private Mono<Boolean> validateTokenState(AuthTokenUtil.TokenClaims claims) {
        TokenValidationRequest request = new TokenValidationRequest(
                claims.getUserId(),
                claims.getUserType(),
                claims.getUsername(),
                claims.getTokenVersion());

        return userServiceWebClient.post()
                .uri("/auth/token/validate")
                .headers(headers -> {
                    headers.set(SystemConstants.Headers.USER_ID, claims.getUserId().toString());
                    headers.set(SystemConstants.Headers.USER_TYPE, claims.getUserType().toString());
                    headers.setContentType(MediaType.APPLICATION_JSON);
                })
                .bodyValue(request)
                .retrieve()
                .bodyToMono(Map.class)
                .map(body -> Integer.valueOf(ResultCode.SUCCESS.getCode()).equals(body.get("code"))
                        && Boolean.TRUE.equals(body.get("data")))
                .defaultIfEmpty(false);
    }

    private ServerWebExchange rewriteIdentityHeaders(ServerWebExchange exchange,
                                                     String userId,
                                                     String userType) {
        ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                .headers(headers -> {
                    headers.remove(SystemConstants.Headers.USER_ID);
                    headers.remove(SystemConstants.Headers.USER_TYPE);
                    if (userId != null) {
                        headers.set(SystemConstants.Headers.USER_ID, userId);
                    }
                    if (userType != null) {
                        headers.set(SystemConstants.Headers.USER_TYPE, userType);
                    }
                })
                .build();

        return exchange.mutate()
                .request(mutatedRequest)
                .build();
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        return reject(exchange, HttpStatus.UNAUTHORIZED, ResultCode.UNAUTHORIZED, message);
    }

    private Mono<Void> reject(ServerWebExchange exchange, HttpStatus status, ResultCode resultCode, String message) {
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String body = "{\"code\":" + resultCode.getCode() + ",\"message\":\"" + message + "\"}";
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        return exchange.getResponse().writeWith(
                Mono.just(exchange.getResponse().bufferFactory().wrap(bytes))
        );
    }
}
