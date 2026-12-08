package com.pet.habits_spring.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.pet.habits_spring.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class JWTUtil {

    private static final Algorithm algorithm = Algorithm.HMAC256("secret".getBytes());
    private static final long accessLifetime = 5 * 60 * 1000;    // (5 мин)
    private static final long refreshLifetime = 60 * 60 * 1000;  // (1 час)

    public static String createAccessToken(UserDetails user) {
        return JWT.create()
                .withSubject(user.getUsername())
                .withExpiresAt(new Date(System.currentTimeMillis() + accessLifetime))
                .withClaim("roles", user.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toList()))
                .sign(algorithm);
    }

    public static String createAccessToken(User user) {
        return JWT.create()
                .withSubject(user.getUsername())
                .withExpiresAt(new Date(System.currentTimeMillis() + accessLifetime))
                .withClaim("roles", List.of("ROLE_USER"))
                .sign(algorithm);
    }

    public static String createRefreshToken(UserDetails user) {
        return JWT.create()
                .withSubject(user.getUsername())
                .withExpiresAt(new Date(System.currentTimeMillis() + refreshLifetime))
                .sign(algorithm);
    }

    public static String createRefreshToken(User user) {
        return JWT.create()
                .withSubject(user.getUsername())
                .withExpiresAt(new Date(System.currentTimeMillis() + refreshLifetime))
                .sign(algorithm);
    }

    public static String getUsername(String authHeader) {
        String token = authHeader.substring("Bearer ".length());
        DecodedJWT decodedJWT = JWTUtil.verifyToken(token);
        return decodedJWT.getSubject();
    }

    public static DecodedJWT verifyToken(String token) {
        JWTVerifier verifier = JWT.require(algorithm).build();
        return verifier.verify(token);
    }
}
