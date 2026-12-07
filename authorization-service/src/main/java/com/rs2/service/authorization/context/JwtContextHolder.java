package com.rs2.service.authorization.context;

import com.rs2.service.authorization.configuration.properties.JwtProperties;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 07-12-2026
 * @since 1.0.0
 */

public final class JwtContextHolder {

    private static JwtProperties properties;

    private static SecretKey secretKey;

    public static void setProperties(JwtProperties properties) {
        var decodedSecret = Decoders.BASE64.decode(properties.secret());
        JwtContextHolder.secretKey = Keys.hmacShaKeyFor(decodedSecret);

        JwtContextHolder.properties = properties;
    }

    public static JwtProperties getProperties() {
        return JwtContextHolder.getProperties();
    }

    public static SecretKey getSecretKey() {
        return secretKey;
    }

    public static int getAccessTokenValidityInSeconds() {
        return properties.accessTokenValidityInSeconds();
    }

    public static int getRefreshTokenValidityInSeconds() {
        return properties.refreshTokenValidityInSeconds();
    }

    public static String getTokenVerifyUrl() {
        return properties.tokenVerifyUrl();
    }
}
