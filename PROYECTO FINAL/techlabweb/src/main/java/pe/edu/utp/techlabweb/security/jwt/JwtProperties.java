package pe.edu.utp.techlabweb.security.jwt;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(
        String secretB64,
        String issuer,
        String audience,
        long ttlSeconds
) {
    public JwtProperties {
        if (issuer == null || issuer.isBlank()) {
            issuer = "techlab-api";
        }
        if (audience == null || audience.isBlank()) {
            audience = "techlab-clients";
        }
        if (ttlSeconds <= 0) {
            ttlSeconds = 900;
        }
    }
}
