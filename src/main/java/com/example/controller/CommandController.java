package com.example.controller;

import com.example.common.Result;
import com.example.dao.Command;
import com.example.dao.User;
import com.example.service.CommandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.Map;

@RestController
@RequestMapping("/api/assistant")
@CrossOrigin(origins = "*")
public class CommandController {

    @Autowired
    private CommandService commandService;

    // 获取当前登录用户
    private User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            return (User) session.getAttribute("loginUser");
        }
        return null;
    }

    /**
     * 智能助手查询接口
     * POST /api/assistant/query
     * 请求体: { "keyword": "首页" }
     */
    @PostMapping("/query")
    public Result<?> query(@RequestBody Map<String, String> payload, HttpServletRequest request) {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }

        String keyword = payload.get("keyword");
        if (keyword == null || keyword.trim().isEmpty()) {
            return Result.error(400, "关键词不能为空");
        }

        String role = currentUser.getRole();
        return commandService.executeCommand(keyword.trim(), role);
    }

    // ========== 管理端指令管理 ==========
    @GetMapping("/commands")
    public Result<?> listCommands(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        User current = getCurrentUser(request);
        if (current == null || !"admin".equals(current.getRole())) {
            return Result.error(403, "无权限");
        }
        return commandService.listCommands(page, size);
    }

    @GetMapping("/commands/{id}")
    public Result<?> getCommand(@PathVariable Integer id, HttpServletRequest request) {
        User current = getCurrentUser(request);
        if (current == null || !"admin".equals(current.getRole())) {
            return Result.error(403, "无权限");
        }
        return commandService.getCommandById(id);
    }

    @PostMapping("/commands")
    public Result<?> addCommand(@RequestBody Command command, HttpServletRequest request) {
        User current = getCurrentUser(request);
        if (current == null || !"admin".equals(current.getRole())) {
            return Result.error(403, "无权限");
        }
        return commandService.addCommand(command);
    }

    @PutMapping("/commands")
    public Result<?> updateCommand(@RequestBody Command command, HttpServletRequest request) {
        User current = getCurrentUser(request);
        if (current == null || !"admin".equals(current.getRole())) {
            return Result.error(403, "无权限");
        }
        return commandService.updateCommand(command);
    }

    @DeleteMapping("/commands/{id}")
    public Result<?> deleteCommand(@PathVariable Integer id, HttpServletRequest request) {
        User current = getCurrentUser(request);
        if (current == null || !"admin".equals(current.getRole())) {
            return Result.error(403, "无权限");
        }
        return commandService.deleteCommand(id);
    }
}