package com.fitness.gateway;

import com.fitness.gateway.user.RegisterRequest;
import com.fitness.gateway.user.UserService;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.text.ParseException;

@Component
@Slf4j
@RequiredArgsConstructor
public class KeycloakUserSyncFilter implements WebFilter {

    private final UserService userService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {

        String userIdHeader = exchange.getRequest().getHeaders().getFirst("X-User-ID");
        String token = exchange.getRequest().getHeaders().getFirst("Authorization");

        RegisterRequest registerRequest;

        // ✅ Safely extract user details
        if (token != null) {
            registerRequest = getUserDetails(token);
        } else {
            registerRequest = null;
        }

        // ✅ Compute final userId (effectively final)
        String finalUserId = (userIdHeader != null)
                ? userIdHeader
                : (registerRequest != null ? registerRequest.getKeycloakId() : null);

        // ✅ If no userId or token → continue filter chain
        if (finalUserId == null || token == null) {
            return chain.filter(exchange);
        }

        return userService.validateUser(finalUserId)
                .flatMap(exists -> {

                    if (!exists) {
                        log.info("Registering new user: {}", finalUserId);
                        return userService.registerUser(registerRequest);
                    }

                    log.info("User already exists: {}", finalUserId);
                    return Mono.empty();
                })
                .then(Mono.defer(() -> {

                    // ✅ Mutate request with userId header
                    ServerHttpRequest mutatedRequest = exchange.getRequest()
                            .mutate()
                            .header("X-User-ID", finalUserId)
                            .build();

                    return chain.filter(exchange.mutate()
                            .request(mutatedRequest)
                            .build());
                }));
    }

    private RegisterRequest getUserDetails(String token) {
        try {
            String tokenWithoutBearer = token.replace("Bearer ", "").trim();

            SignedJWT signedJWT = SignedJWT.parse(tokenWithoutBearer);
            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();

            RegisterRequest request = new RegisterRequest();
            request.setEmail(claims.getStringClaim("email"));
            request.setKeycloakId(claims.getStringClaim("sub"));
            request.setFirstname(claims.getStringClaim("given_name"));
            request.setLastname(claims.getStringClaim("family_name"));
            request.setPassword("dummy@123");

            return request;

        } catch (ParseException e) {
            log.error("Failed to parse JWT token", e);
            throw new RuntimeException("Invalid JWT token", e);
        }
    }
}