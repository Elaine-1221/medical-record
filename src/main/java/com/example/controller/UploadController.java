package com.example.controller;

import com.example.common.Result;
import com.example.dao.User;
import com.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpSession;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
@CrossOrigin(origins = "*")
public class UploadController {

    @Autowired
    private UserService userService;

    @PostMapping("/avatar")
    public Result<?> uploadAvatar(@RequestParam("file") MultipartFile file, HttpSession session) {
        User current = userService.getCurrentUser(session);
        if (current == null) {
            return Result.error(401, "未登录");
        }

        if (file.isEmpty()) {
            return Result.error(400, "文件不能为空");
        }

        try {
            // 实际生产环境应使用OSS或配置路径，此处演示本地保存
            String uploadDir = System.getProperty("user.dir") + "/uploads/avatars/";
            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();

            String originalName = file.getOriginalFilename();
            String ext = originalName.substring(originalName.lastIndexOf("."));
            String newFileName = UUID.randomUUID().toString() + ext;
            File dest = new File(uploadDir + newFileName);
            file.transferTo(dest);

            // 返回可访问的URL（假设静态资源映射）
            String avatarUrl = "/uploads/avatars/" + newFileName;
            userService.updateAvatar(current.getId(), avatarUrl);
            current.setAvatar(avatarUrl);
            session.setAttribute("loginUser", current);
            return Result.success(avatarUrl);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error(500, "头像上传失败: " + e.getMessage());
        }
    }
}