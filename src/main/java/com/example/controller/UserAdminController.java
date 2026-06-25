package com.example.controller;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.example.common.Result;
import com.example.dao.User;
import com.example.service.UserService;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class UserAdminController {

    @Autowired
    private UserService userService;

    // ========== 从 Session 获取当前用户 ==========
    private User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            return (User) session.getAttribute("loginUser");
        }
        return null;
    }

    // ========== 原有接口 ==========
    @GetMapping("/users")
    public Result<?> listUsers(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        User current = getCurrentUser(request);
        if (current == null || !"admin".equals(current.getRole())) {
            return Result.error(403, "无权限访问");
        }
        return userService.listUsers(username,realName, userId,role, status, page, size);
    }

    // ========== 新增接口：前端用 /user/add，适配前端 ==========
    @PostMapping("/user/add")
    public Result<?> addUser(@RequestBody User user,
                             @RequestParam String plainPassword,
                             HttpServletRequest request) {
        User current = getCurrentUser(request);
        if (current == null || !"admin".equals(current.getRole())) {
            return Result.error(403, "无权限");
        }
        return userService.addUser(user, plainPassword);
    }

    // ========== 新增接口：前端用 /user/update，适配前端 ==========
    @PutMapping("/user/update")
    public Result<?> updateUser(@RequestBody User user, HttpServletRequest request) {
        User current = getCurrentUser(request);
        if (current == null || !"admin".equals(current.getRole())) {
            return Result.error(403, "无权限");
        }
        return userService.updateUser(user);
    }

    // ========== 原有接口保持不变 ==========
    @PostMapping("/user")
    public Result<?> addUserOld(@RequestBody User user,
                                @RequestParam String plainPassword,
                                HttpServletRequest request) {
        User current = getCurrentUser(request);
        if (current == null || !"admin".equals(current.getRole())) {
            return Result.error(403, "无权限");
        }
        return userService.addUser(user, plainPassword);
    }

    @PutMapping("/user")
    public Result<?> updateUserOld(@RequestBody User user, HttpServletRequest request) {
        User current = getCurrentUser(request);
        if (current == null || !"admin".equals(current.getRole())) {
            return Result.error(403, "无权限");
        }
        return userService.updateUser(user);
    }

    @PutMapping("/user/role")
    public Result<?> changeUserRole(
            @RequestParam Integer userId,
            @RequestParam String newRole,
            HttpServletRequest request) {
        User current = getCurrentUser(request);
        if (current == null || !"admin".equals(current.getRole())) {
            return Result.error(403, "无权限");
        }
        if (current.getId().equals(userId)) {
            return Result.error(403, "不能修改自己的角色");
        }
        return userService.changeUserRole(userId, newRole);
    }

    @PutMapping("/user/reset-password")
    public Result<?> resetPassword(@RequestParam Integer userId, HttpServletRequest request) {
        User current = getCurrentUser(request);
        if (current == null || !"admin".equals(current.getRole())) {
            return Result.error(403, "无权限");
        }
        return userService.resetUserPassword(userId);
    }

    @PutMapping("/user/status")
    public Result<?> toggleStatus(
            @RequestParam Integer userId,
            @RequestParam Integer status,
            HttpServletRequest request) {
        User current = getCurrentUser(request);
        if (current == null || !"admin".equals(current.getRole())) {
            return Result.error(403, "无权限");
        }
        if (current.getId().equals(userId)) {
            return Result.error(403, "不能禁用或启用自己");
        }
        return userService.toggleUserStatus(userId, status);
    }

    @DeleteMapping("/user/{userId}")
    public Result<?> deleteUser(@PathVariable Integer userId, HttpServletRequest request) {
        User current = getCurrentUser(request);
        if (current == null || !"admin".equals(current.getRole())) {
            return Result.error(403, "无权限");
        }
        if (current.getId().equals(userId)) {
            return Result.error(403, "不能删除自己");
        }
        return userService.deleteUser(userId);
    }
}