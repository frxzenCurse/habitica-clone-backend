package com.pet.habits_spring.service;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.pet.habits_spring.dto.LoginRequest;
import com.pet.habits_spring.dto.RegisterRequest;
import com.pet.habits_spring.dto.TokenResponse;
import com.pet.habits_spring.exceptions.InvalidDataException;
import com.pet.habits_spring.exceptions.UserAuthException;
import com.pet.habits_spring.util.JWTUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final TagService tagService;
    private final BCryptPasswordEncoder passwordEncoder;

    public ResponseEntity<TokenResponse> login(LoginRequest request) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

            UserDetails user = User.builder()
                    .username(request.getUsername())
                    .password(request.getPassword())
                    .authorities(List.of(new SimpleGrantedAuthority("role_user")))
                    .build();

            String accessToken = JWTUtil.createAccessToken(user);
            String refreshToken = JWTUtil.createRefreshToken(user);

            ResponseCookie refreshCookie = createResponseCookie(refreshToken);

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
                    .body(new TokenResponse(accessToken));
        } catch (BadCredentialsException e) {
            throw new UserAuthException("Неправильный логин или пароль");
        }
    }

    public ResponseEntity<TokenResponse> register(RegisterRequest request) {
        if (userService.isUsernameTaken(request.getUsername())) {
            throw new InvalidDataException("Имя пользователя: " + request.getUsername() + " занято");
        }
        if (!request.getPassword().equals(request.getConfirm())) {
            throw new InvalidDataException("Пароли не совпадают");
        }
        com.pet.habits_spring.model.User newUser = com.pet.habits_spring.model.User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .timezone(request.getTimezone())
                .lastCron(Instant.now())
                .build();

        com.pet.habits_spring.model.User user = userService.saveUser(newUser);
        user.setTags(tagService.createDefaultTags(user));


        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        UserDetails userDetails = User.builder()
                .username(request.getUsername())
                .password(request.getPassword())
                .authorities(List.of(new SimpleGrantedAuthority("role_user")))
                .build();

        String accessToken = JWTUtil.createAccessToken(userDetails);
        String refreshToken = JWTUtil.createRefreshToken(userDetails);

        ResponseCookie refreshCookie = createResponseCookie(refreshToken);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
                .body(new TokenResponse(accessToken));
    }

    public ResponseEntity<TokenResponse> refresh(String token) {
        try {
            DecodedJWT decodedJWT = JWTUtil.verifyToken(token);
            String username = decodedJWT.getSubject();
            com.pet.habits_spring.model.User user = userService.findByUsername(username);

            String accessToken = JWTUtil.createAccessToken(user);
            String refreshToken = JWTUtil.createRefreshToken(user);

            ResponseCookie refreshCookie = createResponseCookie(refreshToken);

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
                    .body(new TokenResponse(accessToken));
        } catch (Exception e) {
            throw new UserAuthException("Неправильный refresh token");
        }
    }

    public void removeToken(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            returnInvalidRequest(response);
            return;
        }

        Cookie tokenCookie = Arrays.stream(cookies)
                .filter(cookie -> cookie.getName().equals("refreshToken"))
                .findAny()
                .orElse(null);

        if (tokenCookie == null) {
            returnInvalidRequest(response);
            return;
        }

        tokenCookie.setMaxAge(0);
        tokenCookie.setPath("/api/auth/refresh");
        response.addCookie(tokenCookie);
    }

    private ResponseCookie createResponseCookie(String token) {
        // Время жизни куки в секундах (1 час)
        long cookieExpirySeconds = 60 * 60;
        return ResponseCookie.from("refreshToken", token)
                .httpOnly(true)
                .path("/api/auth/refresh")
                .maxAge(cookieExpirySeconds)
                .sameSite("Strict")     // Защита от CSRF
                .build();
    }

    private void returnInvalidRequest(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        Map<String, String> error = new HashMap<>();
        error.put("error_message", "Invalid request");

        response.setContentType(APPLICATION_JSON_VALUE);
        new ObjectMapper().writeValue(response.getOutputStream(), error);
    }
}
