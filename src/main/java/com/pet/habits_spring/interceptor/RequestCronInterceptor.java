package com.pet.habits_spring.interceptor;

import com.pet.habits_spring.service.UserCronService;
import com.pet.habits_spring.util.JWTUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.*;


@Component
@RequiredArgsConstructor
public class RequestCronInterceptor implements HandlerInterceptor {

    private final UserCronService userCronService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String authHeader = request.getHeader("authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            userCronService.processCronIfNeeded(JWTUtil.getUsername(authHeader));
        }

        return true;
    }
}
