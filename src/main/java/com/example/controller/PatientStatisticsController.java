package com.example.controller;

import java.util.HashMap;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.common.Result;
import com.example.dao.User;
import com.example.service.PatientService;
import com.example.service.TreatmentPlanService;

@RestController
@RequestMapping("/api/statistics")
public class PatientStatisticsController {
    
    @Autowired
    private PatientService patientService;
    
    @Autowired
    private TreatmentPlanService treatmentPlanService;
    
    private User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            return (User) session.getAttribute("loginUser");
        }
        return null;
    }
    
    @GetMapping("/dashboard")
    public Result<?> getDashboardStats(HttpServletRequest request) {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        
        Map<String, Object> stats = new HashMap<>();
        
        Integer userId = currentUser.getId();
        String role = currentUser.getRole();
        
        // 如果是医生，只统计自己负责的病人
        Integer doctorId = "doctor".equals(role) ? userId : null;
        
        // 病人总数
        Long totalPatients = patientService.countByDoctor(doctorId);
        stats.put("totalPatients", totalPatients != null ? totalPatients : 0L);
        
        // 住院中（status = 1）
        Long hospitalized = patientService.countByStatus(1, doctorId);
        stats.put("hospitalized", hospitalized != null ? hospitalized : 0L);
        
        // 今日新增
        Long todayNew = patientService.countTodayNew(doctorId);
        stats.put("todayNew", todayNew != null ? todayNew : 0L);
        
        // 待完成任务（只统计医生制定的任务）
        Long pendingTasks = treatmentPlanService.countPending(userId);
        stats.put("pendingTasks", pendingTasks != null ? pendingTasks : 0L);
        
        return Result.success(stats);
    }
}