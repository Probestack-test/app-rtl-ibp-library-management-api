package com.probestack.forgestudio.design.security.jwt;

import com.probestack.forgestudio.design.config.security.JwtSecurityProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles generated JWT token endpoints and protects generated business APIs.
 *
 * <p>The filter keeps the scaffold self-contained. The token endpoint is public
 * at the route level but still requires client credentials. Business endpoints
 * require a valid {@code Authorization: Bearer <jwt>} header by default.</p>
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private static final String TOKEN_ENDPOINT = "/auth/jwt/token";
    private static final String VALIDATE_ENDPOINT = "/auth/jwt/validate";

    private final JwtSecurityProperties properties;
    private final JwtTokenService tokenService;
    private final ObjectMapper objectMapper;

    public JwtAuthenticationFilter(
            JwtSecurityProperties properties,
            JwtTokenService tokenService,
            ObjectMapper objectMapper
    ) {
        this.properties = properties;
        this.tokenService = tokenService;
        this.objectMapper = objectMapper;
    }

    /**
     * Routes JWT token operations first, permits platform documentation/health
     * endpoints, and enforces Bearer JWT validation for generated APIs.
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        if (!properties.isEnabled()) {
            filterChain.doFilter(request, response);
            return;
        }

        String path = normalizedPath(request);
        if (TOKEN_ENDPOINT.equals(path)) {
            handleTokenRequest(request, response);
            return;
        }
        if (VALIDATE_ENDPOINT.equals(path)) {
            handleValidateRequest(request, response);
            return;
        }
        if (!properties.isProtectApiEndpoints() || isPublicPath(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = bearerToken(request);
        JwtTokenService.TokenValidationResult result = token == null
                ? JwtTokenService.TokenValidationResult.invalid("Bearer Authorization header is missing", null)
                : tokenService.validateToken(token);
        if (!result.valid()) {
            log.warn("Security request rejected. eventType=SECURITY_REQUEST_REJECTED, code={}, status={}, method={}, path={}, reason={}, exceptionType={}",
                    "invalid_access_token",
                    HttpServletResponse.SC_UNAUTHORIZED,
                    request.getMethod(),
                    request.getRequestURI(),
                    result.failureReason(),
                    result.exceptionType());
            writeJson(response, HttpServletResponse.SC_UNAUTHORIZED, securityError(
                    "invalid_access_token",
                    "Access Token is invalid",
                    systemMessage("Access Token is invalid", result.failureReason())
            ));
            return;
        }

        SecurityContextHolder.getContext().setAuthentication(authentication(result));
        try {
            filterChain.doFilter(request, response);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    /**
     * Issues a local/dev JWT when client credentials are valid.
     */
    private void handleTokenRequest(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!properties.isTokenEndpointEnabled() || properties.getMode() != JwtSecurityProperties.Mode.SELF_CONTAINED) {
            writeJson(response, HttpServletResponse.SC_NOT_FOUND, securityError(
                    "token_endpoint_disabled",
                    "Token endpoint is disabled",
                    "JWT token endpoint is disabled by configuration"
            ));
            return;
        }

        ClientCredentials credentials = clientCredentials(request);
        if (credentials == null || !tokenService.isValidClient(credentials.clientId(), credentials.clientSecret())) {
            log.warn("JWT token request rejected. eventType=SECURITY_TOKEN_REQUEST_REJECTED, code={}, status={}, reason={}",
                    "invalid_client",
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Client credentials are missing or invalid");
            writeJson(response, HttpServletResponse.SC_UNAUTHORIZED, securityError(
                    "invalid_client",
                    "Client credentials are invalid",
                    "Client credentials are missing or invalid"
            ));
            return;
        }

        JwtTokenService.TokenResponse token = tokenService.issueToken(credentials.clientId(), request.getParameter("scope"));
        writeJson(response, HttpServletResponse.SC_OK, Map.of(
                "access_token", token.accessToken(),
                "token_type", "Bearer",
                "expires_in", token.expiresIn(),
                "scope", token.scope()
        ));
    }

    /**
     * Validates a Bearer JWT and returns safe token metadata for diagnostics.
     */
    private void handleValidateRequest(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!properties.isValidateEndpointEnabled()) {
            writeJson(response, HttpServletResponse.SC_NOT_FOUND, securityError(
                    "validate_endpoint_disabled",
                    "Token validation endpoint is disabled",
                    "JWT validation endpoint is disabled by configuration"
            ));
            return;
        }

        String token = bearerToken(request);
        JwtTokenService.TokenValidationResult result = token == null
                ? JwtTokenService.TokenValidationResult.invalid("Bearer Authorization header is missing", null)
                : tokenService.validateToken(token);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("valid", result.valid());
        body.put("subject", result.subject());
        body.put("issuer", result.issuer());
        body.put("audience", result.audience());
        body.put("expiresAt", result.expiresAt());
        body.put("scopes", result.scopes());
        body.put("failureReason", result.failureReason());
        body.put("exceptionType", result.exceptionType());
        writeJson(response, result.valid() ? HttpServletResponse.SC_OK : HttpServletResponse.SC_UNAUTHORIZED, body);
    }

    private Map<String, Object> securityError(String code, String userMessage, String systemMessage) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("code", code);
        body.put("userMessage", userMessage);
        body.put("systemMessage", systemMessage);
        return body;
    }

    private String systemMessage(String fallback, String failureReason) {
        return failureReason == null || failureReason.isBlank() ? fallback : failureReason;
    }

    private UsernamePasswordAuthenticationToken authentication(JwtTokenService.TokenValidationResult result) {
        List<SimpleGrantedAuthority> authorities = result.scopes().stream()
                .map(scope -> new SimpleGrantedAuthority("SCOPE_" + scope))
                .toList();
        return new UsernamePasswordAuthenticationToken(result.subject(), null, authorities);
    }

    private boolean isPublicPath(String path) {
        return path.startsWith("/actuator/health")
                || path.startsWith("/actuator/info")
                || path.startsWith("/actuator/metrics")
                || path.startsWith("/actuator/prometheus")
                || path.startsWith("/actuator/loggers")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/v3/api-docs");
    }

    private ClientCredentials clientCredentials(HttpServletRequest request) {
        ClientCredentials basic = basicClientCredentials(request);
        if (basic != null) {
            return basic;
        }
        String clientId = request.getParameter("client_id");
        String clientSecret = request.getParameter("client_secret");
        return clientId == null || clientSecret == null ? null : new ClientCredentials(clientId, clientSecret);
    }

    private ClientCredentials basicClientCredentials(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith("Basic ")) {
            return null;
        }
        String decoded = new String(Base64.getDecoder().decode(authorization.substring(6)), StandardCharsets.UTF_8);
        int separator = decoded.indexOf(':');
        if (separator < 0) {
            return null;
        }
        return new ClientCredentials(decoded.substring(0, separator), decoded.substring(separator + 1));
    }

    private String bearerToken(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return null;
        }
        return authorization.substring(7).trim();
    }

    private String normalizedPath(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String context = request.getContextPath();
        return context == null || context.isBlank() ? uri : uri.substring(context.length());
    }

    private void writeJson(HttpServletResponse response, int status, Map<String, Object> body) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }

    private record ClientCredentials(String clientId, String clientSecret) {
    }
}
