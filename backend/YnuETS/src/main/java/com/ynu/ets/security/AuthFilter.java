package com.ynu.ets.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ynu.ets.common.Result;
import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;


@Slf4j
public class AuthFilter implements Filter {

    private final JwtUtils jwtUtils;

    private static final List<String> WHITE_LIST = Arrays.asList(
            "/api/auth/login",
            "/api/file/upload",
             "/error"
    );

    public AuthFilter(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String path = req.getRequestURI();

        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            chain.doFilter(request, response);
            return;
        }

        if (isWhiteList(path)) {
            chain.doFilter(request, response);
            return;
        }

        String authHeader = req.getHeader("Authorization");
        if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            if (jwtUtils.validateToken(token)) {

                Claims claims = jwtUtils.parseToken(token);
                req.setAttribute("currentUserId", claims.get("userId", Long.class));
                req.setAttribute("currentRole", claims.get("role", String.class));

                chain.doFilter(request, response);
                return;
            }
        }


        response401(res);
    }

    private boolean isWhiteList(String path) {
        for (String url : WHITE_LIST) {
            if (path.startsWith(url)) {
                return true;
            }
        }
        return false;
    }

    private void response401(HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getWriter().write(new ObjectMapper().writeValueAsString(Result.error(401, "未登录或Token已过期")));
    }
}