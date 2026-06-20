package com.relatosdepapel.orders.auth;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

@Component
public class JwtUtil {

    private static final String ALGORITHM = "HmacSHA256";
    private final String secret;
    private final ObjectMapper objectMapper;

    public JwtUtil(@Value("${auth.jwt.secret:relatos-gateway-secret-2026}") String secret) {
        this.secret = secret;
        this.objectMapper = new ObjectMapper();
    }

    public JwtData verifyToken(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Invalid JWT token");
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid JWT token format");
        }
        String signature = sign(parts[0] + "." + parts[1]);
        if (!signature.equals(parts[2])) {
            throw new IllegalArgumentException("Invalid JWT signature");
        }

        try {
            byte[] payloadBytes = base64UrlDecode(parts[1]);
            Map<String, Object> payload = objectMapper.readValue(payloadBytes, Map.class);
            long now = Instant.now().getEpochSecond();
            Number exp = (Number) payload.get("exp");
            if (exp == null || now > exp.longValue()) {
                throw new IllegalArgumentException("JWT token expired");
            }
            return new JwtData(
                    payload.get("sub").toString(),
                    payload.get("email").toString(),
                    payload.get("name").toString(),
                    payload.get("username").toString()
            );
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid JWT payload", e);
        }
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), ALGORITHM));
            byte[] signatureBytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return base64UrlEncode(signatureBytes);
        } catch (Exception e) {
            throw new RuntimeException("Unable to sign JWT token", e);
        }
    }

    private String base64UrlEncode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private byte[] base64UrlDecode(String data) {
        return Base64.getUrlDecoder().decode(data);
    }

    public static record JwtData(String subject, String email, String name, String username) {
    }
}
