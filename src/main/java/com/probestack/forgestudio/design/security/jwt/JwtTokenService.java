package com.probestack.forgestudio.design.security.jwt;

import com.probestack.forgestudio.design.config.security.JwtSecurityProperties;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.nio.charset.StandardCharsets;

/**
 * Issues and validates JWT bearer tokens for generated services.
 *
 * <p>The default mode is self-contained local development. For shared
 * environments, configure {@code STATIC_CONFIG} with RSA PEM keys so tokens
 * survive restarts.</p>
 */
@Service
public class JwtTokenService {

    private static final Logger log = LoggerFactory.getLogger(JwtTokenService.class);

    private final JwtSecurityProperties properties;
    private RSAKey rsaKey;

    public JwtTokenService(JwtSecurityProperties properties) {
        this.properties = properties;
    }

    /**
     * Initializes the RSA key material from generated or configured keys.
     */
    @PostConstruct
    public void initialize() {
        try {
            this.rsaKey = switch (properties.getKeyStrategy()) {
                case GENERATED_ON_STARTUP -> generateRsaKey();
                case STATIC_CONFIG -> loadConfiguredRsaKey();
                case EXTERNAL -> throw new IllegalStateException("EXTERNAL key strategy is reserved for a future key source");
            };
        } catch (Exception e) {
            throw new IllegalStateException("Failed to initialize JWT key material", e);
        }
    }

    /**
     * Issues an RSA-signed JWT for a validated client.
     */
    public TokenResponse issueToken(String clientId, String requestedScope) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(properties.getTokenTtlSeconds());
        String scope = normalizeScope(requestedScope);

        try {
            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                    .issuer(properties.getIssuer())
                    .subject(clientId)
                    .audience(properties.getAudience())
                    .issueTime(Date.from(now))
                    .expirationTime(Date.from(expiresAt))
                    .jwtID(UUID.randomUUID().toString())
                    .claim("scope", scope)
                    .build();

            SignedJWT jwt = new SignedJWT(
                    new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(properties.getRsa().getKeyId()).build(),
                    claims
            );
            jwt.sign(new RSASSASigner(rsaKey.toPrivateKey()));
            log.info("Security token issued. eventType=SECURITY_TOKEN_ISSUED, clientId={}, audience={}, issuer={}, expiresAt={}, keyStrategy={}",
                    clientId,
                    properties.getAudience(),
                    properties.getIssuer(),
                    expiresAt,
                    properties.getKeyStrategy());
            return new TokenResponse(jwt.serialize(), properties.getTokenTtlSeconds(), scope);
        } catch (JOSEException e) {
            log.error("Security token issuance failed. eventType=SECURITY_TOKEN_ISSUE_FAILED, clientId={}, reason={}, exceptionType={}",
                    clientId,
                    safeFailureReason(e),
                    e.getClass().getName(),
                    e);
            throw new IllegalStateException("Failed to issue JWT", e);
        }
    }

    /**
     * Validates signature, expiration, issuer, and audience for a Bearer JWT.
     */
    public TokenValidationResult validateToken(String token) {
        try {
            SignedJWT jwt = SignedJWT.parse(token);
            boolean signatureValid = jwt.verify(new RSASSAVerifier(rsaKey.toRSAPublicKey()));
            JWTClaimsSet claims = jwt.getJWTClaimsSet();
            Instant expiresAt = claims.getExpirationTime().toInstant();
            if (!signatureValid) {
                return invalid("JWT signature verification failed", claims, expiresAt, null);
            }
            if (!expiresAt.isAfter(Instant.now())) {
                return invalid("JWT is expired", claims, expiresAt, null);
            }
            if (!properties.getIssuer().equals(claims.getIssuer())) {
                return invalid("JWT issuer mismatch. expected=" + properties.getIssuer() + ", actual=" + claims.getIssuer(),
                        claims, expiresAt, null);
            }
            if (!claims.getAudience().contains(properties.getAudience())) {
                return invalid("JWT audience mismatch. expected=" + properties.getAudience() + ", actual=" + claims.getAudience(),
                        claims, expiresAt, null);
            }

            List<String> scopes = scopes(claims.getStringClaim("scope"));
            log.info("Security token validated. eventType=SECURITY_TOKEN_VALIDATED, subject={}, issuer={}, audience={}, expiresAt={}, scopes={}",
                    claims.getSubject(),
                    claims.getIssuer(),
                    claims.getAudience(),
                    expiresAt,
                    scopes);
            return new TokenValidationResult(true, claims.getSubject(), claims.getIssuer(), claims.getAudience(),
                    expiresAt.toString(), scopes, null, null);
        } catch (Exception e) {
            log.warn("Security token validation failed. eventType=SECURITY_TOKEN_VALIDATION_FAILED, reason={}, exceptionType={}",
                    safeFailureReason(e),
                    e.getClass().getName(),
                    e);
            return TokenValidationResult.invalid(safeFailureReason(e), e.getClass().getName());
        }
    }

    /**
     * Validates configured client credentials before issuing a local/dev token.
     */
    public boolean isValidClient(String clientId, String clientSecret) {
        boolean valid = constantTimeEquals(properties.getClientId(), clientId)
                && constantTimeEquals(properties.getClientSecret(), clientSecret);
        if (!valid) {
            log.warn("JWT client authentication failed. eventType=SECURITY_CLIENT_AUTH_FAILED, clientId={}, reason={}",
                    clientId,
                    "Client credentials are missing or invalid");
        }
        return valid;
    }

    private TokenValidationResult invalid(String reason, JWTClaimsSet claims, Instant expiresAt, Exception exception) {
        String exceptionType = exception == null ? null : exception.getClass().getName();
        log.warn("Security token validation failed. eventType=SECURITY_TOKEN_VALIDATION_FAILED, reason={}, exceptionType={}, subject={}, issuer={}, audience={}, expiresAt={}",
                reason,
                exceptionType,
                claims == null ? null : claims.getSubject(),
                claims == null ? null : claims.getIssuer(),
                claims == null ? List.of() : claims.getAudience(),
                expiresAt,
                exception);
        return new TokenValidationResult(
                false,
                claims == null ? null : claims.getSubject(),
                claims == null ? null : claims.getIssuer(),
                claims == null ? List.of() : claims.getAudience(),
                expiresAt == null ? null : expiresAt.toString(),
                safeScopes(claims),
                reason,
                exceptionType
        );
    }

    private List<String> safeScopes(JWTClaimsSet claims) {
        if (claims == null) {
            return List.of();
        }
        try {
            return scopes(claims.getStringClaim("scope"));
        } catch (Exception e) {
            log.warn("Unable to read JWT scope claim. eventType=SECURITY_SCOPE_PARSE_FAILED, reason={}, exceptionType={}",
                    safeFailureReason(e),
                    e.getClass().getName());
            return List.of();
        }
    }

    private RSAKey generateRsaKey() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair keyPair = generator.generateKeyPair();
        return new RSAKey.Builder((RSAPublicKey) keyPair.getPublic())
                .privateKey((RSAPrivateKey) keyPair.getPrivate())
                .keyID(properties.getRsa().getKeyId())
                .build();
    }

    private RSAKey loadConfiguredRsaKey() throws Exception {
        RSAPublicKey publicKey = parsePublicKey(properties.getRsa().getPublicKeyPem());
        RSAPrivateKey privateKey = parsePrivateKey(properties.getRsa().getPrivateKeyPem());
        return new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .keyID(properties.getRsa().getKeyId())
                .build();
    }

    private RSAPublicKey parsePublicKey(String pem) throws Exception {
        byte[] content = decodePem(pem, "PUBLIC KEY");
        return (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(content));
    }

    private RSAPrivateKey parsePrivateKey(String pem) throws Exception {
        byte[] content = decodePem(pem, "PRIVATE KEY");
        return (RSAPrivateKey) KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(content));
    }

    private byte[] decodePem(String pem, String marker) {
        if (pem == null || pem.isBlank()) {
            throw new IllegalArgumentException("Missing RSA " + marker + " PEM");
        }
        String normalized = pem
                .replace("-----BEGIN " + marker + "-----", "")
                .replace("-----END " + marker + "-----", "")
                .replaceAll("\\s", "");
        return Base64.getDecoder().decode(normalized);
    }

    private String normalizeScope(String requestedScope) {
        return requestedScope == null || requestedScope.isBlank()
                ? properties.getDefaultScopes().replace(",", " ")
                : requestedScope.trim();
    }

    private List<String> scopes(String scope) {
        if (scope == null || scope.isBlank()) {
            return List.of();
        }
        return Arrays.stream(scope.split("[,\\s]+"))
                .filter(value -> !value.isBlank())
                .toList();
    }

    private boolean constantTimeEquals(String expected, String actual) {
        if (expected == null || actual == null) {
            return false;
        }
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), actual.getBytes(StandardCharsets.UTF_8));
    }

    private String safeFailureReason(Exception exception) {
        if (exception == null || exception.getMessage() == null || exception.getMessage().isBlank()) {
            return "No exception detail available";
        }
        return exception.getMessage()
                .replaceAll("(?i)Bearer\\s+[A-Za-z0-9._~+/=-]+", "Bearer ***")
                .replaceAll("(?i)(access_token=)[^&\\s]+", "$1***")
                .replaceAll("(?i)(client_secret=)[^&\\s]+", "$1***");
    }

    public record TokenResponse(String accessToken, long expiresIn, String scope) {
    }

    public record TokenValidationResult(
            boolean valid,
            String subject,
            String issuer,
            List<String> audience,
            String expiresAt,
            List<String> scopes,
            String failureReason,
            String exceptionType
    ) {
        static TokenValidationResult invalid() {
            return invalid("Bearer token is missing or invalid", null);
        }

        static TokenValidationResult invalid(String failureReason, String exceptionType) {
            return new TokenValidationResult(false, null, null, List.of(), null, List.of(), failureReason, exceptionType);
        }
    }
}
