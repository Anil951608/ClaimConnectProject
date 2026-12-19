package com.gateway.filter;

import java.nio.charset.StandardCharsets;

import org.jspecify.annotations.Nullable;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.gateway.utils.JwtUtils;

import reactor.core.publisher.Mono;

@Component
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

	private final RouteValidator routeValidator;
	private final JwtUtils jwtUtils;

	public AuthenticationFilter(RouteValidator routeValidator, JwtUtils jwtUtils) {
		super(Config.class);
		this.routeValidator = routeValidator;
		this.jwtUtils = jwtUtils;
	}

	public static class Config {

	}

	@Override
	public GatewayFilter apply(Config config) {
		return (exchange, chain) -> {
			ServerHttpRequest serverHttpRequest = null;
			if (routeValidator.isSecured.test(exchange.getRequest())
					&& exchange.getRequest().getMethod() != HttpMethod.OPTIONS) {
				if (!exchange.getRequest().getHeaders().containsHeader(HttpHeaders.AUTHORIZATION)) {
					return handleUnauthorized(exchange, "Missing authorization header");
				}

				@Nullable
				String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
				if (authHeader != null && authHeader.startsWith("Bearer ")) {
					authHeader = authHeader.substring(7);
				}
				try {

					Long userId = jwtUtils.extractUserId(authHeader);
					String role = jwtUtils.extractRolesFromToken(authHeader);
					String requestedPath = exchange.getRequest().getPath().toString();
					String method = exchange.getRequest().getMethod().name();

					if (!isAuthorized(role, requestedPath, method)) {
						return handleUnauthorized(exchange, "Unauthorized access");

					}
					serverHttpRequest = exchange.getRequest().mutate().header("userId", String.valueOf(userId)).build();

				} catch (Exception e) {
					return handleUnauthorized(exchange, "Invalid token");
				}
			}
			return chain.filter(exchange.mutate().request(serverHttpRequest).build());

		};
	}

	private boolean isAuthorized(String role, String requestedPath, String method) {
		if ("Hospital".equalsIgnoreCase(role)) {
			return hospitalAccess(requestedPath, method);
		} else if ("Patient".equalsIgnoreCase(role)) {
			return patientAccess(requestedPath, method);
		} else if ("Insurance".equalsIgnoreCase(role)) {
			return insuranceAccess(requestedPath, method);
		}
		return false;
	}

	private boolean insuranceAccess(String requestedPath, String method) {
		return requestedPath.startsWith("/api/insuranceComp") || requestedPath.startsWith("/api/claims");
	}

	private boolean patientAccess(String requestedPath, String method) {
		return requestedPath.startsWith("/api/patient") || requestedPath.startsWith("/api/claims");
	}

	private boolean hospitalAccess(String requestedPath, String method) {
		return requestedPath.startsWith("/api/hospital") || requestedPath.startsWith("/api/claims")
				|| requestedPath.startsWith("/api/patient/getPatientById") && method.equalsIgnoreCase("GET");
	}

	private Mono<Void> handleUnauthorized(ServerWebExchange exchange, String message) {

		ServerHttpResponse response = exchange.getResponse();
		response.setStatusCode(HttpStatus.FORBIDDEN);
		response.getHeaders().add(HttpHeaders.CONTENT_TYPE, "application/json");

		String jsonResponse = "{\"error\": \"" + message + "\"}";
		DataBuffer buffer = response.bufferFactory().wrap(jsonResponse.getBytes(StandardCharsets.UTF_8));

		return response.writeWith(Mono.just(buffer));
	}

}
