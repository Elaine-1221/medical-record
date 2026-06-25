package com.example.controller;

import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.common.Result;
import com.example.dao.MedicalRecord;
import com.example.dao.User;
import com.example.service.MedicalRecordService;

@RestController
@RequestMapping("/api/medical-record")
public class MedicalRecordController {

    @Autowired
    private MedicalRecordService medicalRecordService;

    // 从 Session 中获取当前登录用户
    private User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            return (User) session.getAttribute("loginUser");
        }
        return null;
    }

    // 获取当前用户角色
    private String getCurrentUserRole(HttpServletRequest request) {
        User user = getCurrentUser(request);
        return user != null ? user.getRole() : null;
    }

    // 分页查询病历列表（医生、护士均可）
    @GetMapping("/list")
    public Result<?> listRecords(@RequestParam Map<String, Object> params,
                                 @RequestParam(defaultValue = "1") int page,
                                 @RequestParam(defaultValue = "10") int size,
                                 HttpServletRequest request) {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        return medicalRecordService.getRecordList(params, page, size);
    }

    // 根据病人ID查询病历（医生、护士均可）
    @GetMapping("/by-patient/{patientId}")
    public Result<?> getRecordsByPatient(@PathVariable Integer patientId, HttpServletRequest request) {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        return medicalRecordService.getRecordsByPatientId(patientId);
    }

    // 根据病历ID查询详情（医生、护士均可）
    @GetMapping("/{id}")
    public Result<?> getRecord(@PathVariable Integer id, HttpServletRequest request) {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        return medicalRecordService.getRecordById(id);
    }

    // 创建病历（医生专用）
    @PostMapping("/create")
    public Result<?> createRecord(@RequestBody MedicalRecord record, HttpServletRequest request) {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        String role = currentUser.getRole();
        if (!"doctor".equals(role)) {
            return Result.error(403, "只有医生可以创建病历");
        }
        // 自动设置医生ID
        record.setDoctorId(currentUser.getId());
        return medicalRecordService.createRecord(record);
    }

    // 编辑病历（医生专用）
    @PutMapping("/update")
    public Result<?> updateRecord(@RequestBody MedicalRecord record, HttpServletRequest request) {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        String role = currentUser.getRole();
        if (!"doctor".equals(role)) {
            return Result.error(403, "只有医生可以编辑病历");
        }
        return medicalRecordService.updateRecord(record);
    }

    // 删除病历（医生专用）
    @DeleteMapping("/{id}")
    public Result<?> deleteRecord(@PathVariable Integer id, HttpServletRequest request) {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        String role = currentUser.getRole();
        if (!"doctor".equals(role)) {
            return Result.error(403, "只有医生可以删除病历");
        }
        return medicalRecordService.deleteRecord(id);
    }
}