package com.sky.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

public class JwtUtil {
    /**
     * Generate jwt
     * Uses the HS256 algorithm, the private key is a fixed secret
     *
     * @param secretKey jwt secret
     * @param ttlMillis jwt expiration time (ms)
     * @param claims    claims to set
     * @return
     */
    public static String createJWT(String secretKey, long ttlMillis, Map<String, Object> claims) {
        // Signature algorithm used for signing, i.e. the header part
        SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HS256;

        // Time the JWT is issued
        long expMillis = System.currentTimeMillis() + ttlMillis;
        Date exp = new Date(expMillis);

        // Set the JWT body
        JwtBuilder builder = Jwts.builder()
                // Private claims must be set first: this assigns the builder claims, and setting them after the standard claims would overwrite those standard claims
                .setClaims(claims)
                // Set the signature algorithm and the signing secret
                .signWith(signatureAlgorithm, secretKey.getBytes(StandardCharsets.UTF_8))
                // Set the expiration time
                .setExpiration(exp);

        return builder.compact();
    }

    /**
     * Token decoding
     *
     * @param secretKey jwt secret. Keep this secret on the server only, never expose it, otherwise signatures can be forged, when serving multiple clients, use separate secrets
     * @param token     encoded token
     * @return
     */
    public static Claims parseJWT(String secretKey, String token) {
        // Get a DefaultJwtParser
        Claims claims = Jwts.parser()
                // Set the signing secret
                .setSigningKey(secretKey.getBytes(StandardCharsets.UTF_8))
                // Set the JWT to parse jwt
                .parseClaimsJws(token).getBody();
        return claims;
    }

}
