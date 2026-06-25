package com.example.controller;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.common.Result;
import com.example.dao.User;
import com.example.service.UserService;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class LoginController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<?> login(@RequestParam String username,
                           @RequestParam String password,
                           HttpServletRequest request) {
        HttpSession session = request.getSession();
        System.out.println("登录 Session ID: " + session.getId());
        Result<?> result = userService.login(username, password, session);
        
        // 打印登录后的用户信息
        if (result.getCode() == 200) {
            User user = (User) result.getData();
            System.out.println("登录用户: " + user.getRealName());
            System.out.println("Session 中用户: " + session.getAttribute("loginUser"));
        }
        return result;
    }

    @PostMapping("/logout")
    public Result<?> logout(HttpSession session) {
        return userService.logout(session);
    }
}