package com.example.controller;

import java.util.Map;
import java.util.HashMap;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.example.common.Result;
import com.example.dao.TreatmentPlan;
import com.example.dao.User;
import com.example.service.TreatmentPlanService;

@RestController
@RequestMapping("/api/treatment")
@CrossOrigin(origins = "*")
public class TreatmentPlanController {

    @Autowired
    private TreatmentPlanService treatmentPlanService;

    // 从 Session 获取当前用户
    private User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            return (User) session.getAttribute("loginUser");
        }
        return null;
    }

    // ========== 前端调用 /list ==========
    @GetMapping("/list")
    public Result<?> list(
            @RequestParam Map<String, Object> params,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        // 添加权限过滤
        params.put("userId", currentUser.getId());
        params.put("role", currentUser.getRole());
        return treatmentPlanService.queryPlans(params, page, size, request.getSession());
    }

    // ========== 前端调用 /create ==========
    @PostMapping("/create")
    public Result<?> create(@RequestBody TreatmentPlan plan, HttpSession session) {
        return treatmentPlanService.createPlan(plan, session);
    }

    // ========== 前端调用 /status ==========
    @PutMapping("/status")
    public Result<?> updateStatus(
            @RequestParam Integer id,
            @RequestParam String status,
            @RequestParam(required = false) String remark,
            HttpSession session) {
        return treatmentPlanService.updateStatusAndRemark(id, status, remark, session);
    }

    // ========== 护士端统计接口 ==========
    @GetMapping("/nurse/statistics")
    public Result<?> getNurseStatistics(HttpServletRequest request) {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        
        if (!"nurse".equals(currentUser.getRole())) {
            return Result.error(403, "只有护士可以查看");
        }
        
        Integer nurseId = currentUser.getId();
        Map<String, Object> stats = new HashMap<>();
        
        // 今日任务（今天创建的任务）
        Long todayTotal = treatmentPlanService.countTodayByNurseId(nurseId);
        stats.put("todayTotal", todayTotal != null ? todayTotal : 0L);
        
        // 待完成（待执行状态）
        Long pending = treatmentPlanService.countPendingByNurseId(nurseId);
        stats.put("pending", pending != null ? pending : 0L);
        
        // 已完成
        Long completed = treatmentPlanService.countCompletedByNurseId(nurseId);
        stats.put("completed", completed != null ? completed : 0L);
        
        return Result.success(stats);
    }

    // ========== 保留原有接口 ==========
    @PostMapping("/plan")
    public Result<?> createPlan(@RequestBody TreatmentPlan plan, HttpSession session) {
        return treatmentPlanService.createPlan(plan, session);
    }

    @PutMapping("/plan")
    public Result<?> updatePlan(@RequestBody TreatmentPlan plan, HttpSession session) {
        return treatmentPlanService.updatePlan(plan, session);
    }

    @PutMapping("/plan/status")
    public Result<?> updateStatusAndRemark(
            @RequestParam Integer planId,
            @RequestParam String status,
            @RequestParam(required = false) String remark,
            HttpSession session) {
        return treatmentPlanService.updateStatusAndRemark(planId, status, remark, session);
    }

    @GetMapping("/plans")
    public Result<?> queryPlans(
            @RequestParam Map<String, Object> params,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        return treatmentPlanService.queryPlans(params, page, size, session);
    }

    @GetMapping("/plan/{id}")
    public Result<?> getPlanDetail(@PathVariable Integer id, HttpSession session) {
        return treatmentPlanService.getPlanDetail(id, session);
    }
}