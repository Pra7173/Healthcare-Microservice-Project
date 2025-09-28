package com.gateway.filter;

import com.gateway.config.JwtUtil;
import com.gateway.config.RouterValidator;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@RefreshScope // Allows dynamic reloading of properties for this component
@Component // Marks this filter as a Spring-managed component
public class AuthenticationFilter implements GatewayFilter {

    private final RouterValidator routerValidator;
    private final JwtUtil jwtUtil;

    @Autowired // Constructor-based dependency injection
    public AuthenticationFilter(RouterValidator routerValidator, JwtUtil jwtUtil) {
        this.routerValidator = routerValidator;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Filters incoming requests, validating JWT tokens for secured routes.
     *
     * @param exchange the current server exchange containing request and response.
     * @param chain    the filter chain to forward requests after processing.
     * @return a Mono<Void> indicating filter completion.
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        System.out.println(request);
        // Check if the request path requires authentication
        if (routerValidator.isSecured.test(request)) {
            if (isAuthMissing(request)) {
                return onError(exchange, HttpStatus.UNAUTHORIZED, "Authorization header is missing.");
            }

            final String token = getAuthHeader(request);

            if (jwtUtil.isInvalid(token)) {
                return onError(exchange, HttpStatus.FORBIDDEN, "Invalid or expired token.");
            }

            Claims claims= jwtUtil.getAllClaimsFromToken(token);
            String role = claims.get("role", String.class);
            String path = request.getURI().getPath();

            if (path.startsWith("/api/v1/doctor")) {
                boolean isDoctorOrAdmin= "ROLE_DOCTOR".equals(role) || "ROLE_ADMIN".equals(role);
                if (!isDoctorOrAdmin) {
                    System.out.println("Role check failed for Doctor Service. User Role: " + role);
                    return onError(exchange, HttpStatus.FORBIDDEN, "Access Denied: Only users with ROLE_DOCTOR or ROLE_ADMIN can access this service.");
                }
            }
            else if (path.startsWith("/api/v1/patient")) {
                boolean isPatientOrAdmin= "ROLE_PATIENT".equals(role) || "ROLE_ADMIN".equals(role);
                if (!isPatientOrAdmin) {
                    System.out.println("Role check failed for Patient Service. User Role: " + role);
                    return onError(exchange, HttpStatus.FORBIDDEN, "Access Denied: Only users with ROLE_PATIENT or ROLE_ADMIN can access this service.");
                }
            }
            else if (path.startsWith("/api/v1/appointments")) {
                boolean isDoctorOrPatientOrAdmin = "ROLE_DOCTOR".equals(role) || "ROLE_PATIENT".equals(role) || "ROLE_ADMIN".equals(role);
                if (!isDoctorOrPatientOrAdmin) {
                    System.out.println("Role check failed for Appointment Service. User Role: " + role);
                    return onError(exchange, HttpStatus.FORBIDDEN, "Access Denied: Only users with ROLE_DOCTOR or ROLE_PATIENT or ROLE_ADMIN can access this service.");
                }
            }

            updateRequest(exchange, token);
        }

        System.out.println("forwarding the request");
        return chain.filter(exchange); // Forward the request if valid
    }

    /**
     * Sends an error response with the specified HTTP status and message.
     *
     * @param exchange   the server exchange containing the response.
     * @param httpStatus the HTTP status to set.
     * @param message    the error message to include.
     * @return a Mono<Void> indicating error handling completion.
     */
    private Mono<Void> onError(ServerWebExchange exchange, HttpStatus httpStatus, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(httpStatus);
        response.getHeaders().add("Error-Message", message);
        return response.setComplete();
    }

    /**
     * Retrieves the JWT token by extracting it from the "Bearer " prefix
     * and trimming any surrounding whitespace.
     *
     * @param request the incoming request.
     * @return the JWT token as a clean string.
     */
    private String getAuthHeader(ServerHttpRequest request) {
        // 1. Get the entire Authorization header value
        String authHeader = request.getHeaders().getOrEmpty("Authorization").stream()
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Missing Authorization header"));

        // 2. Trim leading/trailing whitespace from the full header value
        String trimmedHeader = authHeader.trim();

        final String BEARER_PREFIX = "Bearer ";

        if (trimmedHeader.startsWith(BEARER_PREFIX)) {
            // 3. Extract the token substring and trim it again for safety
            String token = trimmedHeader.substring(BEARER_PREFIX.length()).trim();

            if (token.isEmpty()) {
                throw new IllegalArgumentException("Token is empty after removing 'Bearer' prefix.");
            }
            return token;
        }

        // If the prefix is missing, we assume the whole string is the token (not standard, but robust)
        // This will only work if the client is not using 'Bearer' at all.
        return trimmedHeader;
    }

    /**
     * Checks if the Authorization header is missing.
     *
     * @param request the incoming request.
     * @return true if the Authorization header is missing, false otherwise.
     */
    private boolean isAuthMissing(ServerHttpRequest request) {
        return !request.getHeaders().containsKey("Authorization");
    }

    /**
     * Updates the request with additional headers extracted from the token.
     *
     * @param exchange the current server exchange.
     * @param token    the JWT token.
     */
    private void updateRequest(ServerWebExchange exchange, String token) {
        String email = jwtUtil.getAllClaimsFromToken(token).get("email", String.class);
        exchange.getRequest().mutate()
                .header("email", email) // Add the email claim to the request headers
                .build();
    }
}
