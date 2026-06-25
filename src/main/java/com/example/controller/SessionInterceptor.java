package com.example.controller;

import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.example.common.Result;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


@Component
public class SessionInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        System.out.println("拦截请求: " + uri);
        
        if (uri.contains("/login") || uri.contains("/logout")) {
            return true;
        }
        
        HttpSession session = request.getSession(false);
        System.out.println("Session ID: " + (session != null ? session.getId() : "null"));
        
        if (session != null) {
            Object loginUser = session.getAttribute("loginUser");
            System.out.println("loginUser: " + loginUser);
            if (loginUser != null) {
                return true;
            }
        }
        
        System.out.println("拦截: 未登录");
        response.setStatus(401);
        response.setContentType("application/json;charset=UTF-8");
        Result<?> error = Result.error(401, "未登录或会话已过期");
        ObjectMapper mapper = new ObjectMapper();
        response.getWriter().write(mapper.writeValueAsString(error));
        return false;
    }
}
