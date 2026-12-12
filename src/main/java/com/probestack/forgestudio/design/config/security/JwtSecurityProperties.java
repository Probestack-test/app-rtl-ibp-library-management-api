package com.probestack.forgestudio.design.config.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for generated JWT bearer-token security.
 *
 * <p>All runtime behavior is controlled through {@code app.security.jwt.*}
 * properties so teams can enable, disable, or harden the generated scaffold
 * without changing source code.</p>
 */
@ConfigurationProperties(prefix = "app.security.jwt")
public class JwtSecurityProperties {

    private boolean enabled = true;
    private Mode mode = Mode.SELF_CONTAINED;
    private String issuer = "http://localhost:8080";
    private String audience = "";
    private String clientId = "generated-service-client";
    private String clientSecret = "change-me";
    private String defaultScopes = "api.read,api.write";
    private long tokenTtlSeconds = 3600;
    private boolean tokenEndpointEnabled = true;
    private boolean validateEndpointEnabled = true;
    private boolean protectApiEndpoints = true;
    private KeyStrategy keyStrategy = KeyStrategy.GENERATED_ON_STARTUP;
    private Rsa rsa = new Rsa();

    public enum Mode {
        SELF_CONTAINED,
        EXTERNAL
    }

    public enum KeyStrategy {
        GENERATED_ON_STARTUP,
        STATIC_CONFIG,
        EXTERNAL
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Mode getMode() {
        return mode;
    }

    public void setMode(Mode mode) {
        this.mode = mode;
    }

    public String getIssuer() {
        return issuer;
    }

    public void setIssuer(String issuer) {
        this.issuer = issuer;
    }

    public String getAudience() {
        return audience;
    }

    public void setAudience(String audience) {
        this.audience = audience;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getClientSecret() {
        return clientSecret;
    }

    public void setClientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
    }

    public String getDefaultScopes() {
        return defaultScopes;
    }

    public void setDefaultScopes(String defaultScopes) {
        this.defaultScopes = defaultScopes;
    }

    public long getTokenTtlSeconds() {
        return tokenTtlSeconds;
    }

    public void setTokenTtlSeconds(long tokenTtlSeconds) {
        this.tokenTtlSeconds = tokenTtlSeconds;
    }

    public boolean isTokenEndpointEnabled() {
        return tokenEndpointEnabled;
    }

    public void setTokenEndpointEnabled(boolean tokenEndpointEnabled) {
        this.tokenEndpointEnabled = tokenEndpointEnabled;
    }

    public boolean isValidateEndpointEnabled() {
        return validateEndpointEnabled;
    }

    public void setValidateEndpointEnabled(boolean validateEndpointEnabled) {
        this.validateEndpointEnabled = validateEndpointEnabled;
    }

    public boolean isProtectApiEndpoints() {
        return protectApiEndpoints;
    }

    public void setProtectApiEndpoints(boolean protectApiEndpoints) {
        this.protectApiEndpoints = protectApiEndpoints;
    }

    public KeyStrategy getKeyStrategy() {
        return keyStrategy;
    }

    public void setKeyStrategy(KeyStrategy keyStrategy) {
        this.keyStrategy = keyStrategy;
    }

    public Rsa getRsa() {
        return rsa;
    }

    public void setRsa(Rsa rsa) {
        this.rsa = rsa;
    }

    public static class Rsa {
        private String privateKeyPem = "";
        private String publicKeyPem = "";
        private String keyId = "generated-dev-key";

        public String getPrivateKeyPem() {
            return privateKeyPem;
        }

        public void setPrivateKeyPem(String privateKeyPem) {
            this.privateKeyPem = privateKeyPem;
        }

        public String getPublicKeyPem() {
            return publicKeyPem;
        }

        public void setPublicKeyPem(String publicKeyPem) {
            this.publicKeyPem = publicKeyPem;
        }

        public String getKeyId() {
            return keyId;
        }

        public void setKeyId(String keyId) {
            this.keyId = keyId;
        }
    }
}
