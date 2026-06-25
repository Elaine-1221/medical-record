package com.example.controller;

import java.util.Map;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.example.common.Result;
import com.example.dao.User;
import com.example.service.UserService;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    // 获取当前登录用户的个人信息
    @GetMapping("/profile")
    public Result<?> getProfile(HttpSession session) {
        User user = userService.getCurrentUserProfile(session);
        if (user == null) {
            return Result.error(401, "未登录");
        }
        return Result.success(user);
    }

    // 修改个人信息（只允许修改 phone, department）
    @PutMapping("/profile")
    public Result<?> updateProfile(@RequestBody User updateInfo, HttpSession session) {
        return userService.updateUserProfile(updateInfo, session);
    }

    // 修改密码
    @PostMapping("/change-password")
    public Result<?> changePassword(@RequestBody Map<String, String> params, HttpSession session) {
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        String confirmPassword = params.get("confirmPassword");
        
        if (oldPassword == null || newPassword == null || confirmPassword == null) {
            return Result.error(400, "参数不完整");
        }
        if (!newPassword.equals(confirmPassword)) {
            return Result.error(400, "两次输入的新密码不一致");
        }
        if (newPassword.length() < 6) {
            return Result.error(400, "新密码长度不能少于6位");
        }
        return userService.changePassword(oldPassword, newPassword, session);
    }

    // 获取当前角色的权限列表
    @GetMapping("/permissions")
    public Result<?> getPermissions(HttpSession session) {
        return userService.getPermissions(session);
    }

    // 获取所有医生
    @GetMapping("/doctors")
    public Result<?> getDoctors() {
        return Result.success(userService.getDoctors());
    }

    // 获取所有护士
    @GetMapping("/nurses")
    public Result<?> getNurses() {
        return Result.success(userService.getNurses());
    }

    // 管理员获取所有用户（分页）
    @GetMapping("/all")
    public Result<?> getAllUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        User current = userService.getCurrentUser(session);
        if (current == null || !"admin".equals(current.getRole())) {
            return Result.error(403, "无权限");
        }
        return userService.getAllUsers(page, size);
    }
}