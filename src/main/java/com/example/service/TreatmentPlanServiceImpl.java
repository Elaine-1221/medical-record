package com.example.service;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.common.Result;
import com.example.dao.TreatmentPlan;
import com.example.dao.TreatmentPlanMapper;
import com.example.dao.User;

@Service
public class TreatmentPlanServiceImpl implements TreatmentPlanService{
	@Autowired
    private TreatmentPlanMapper planMapper;
    @Autowired
    private UserService userService;

    // 辅助：获取当前用户
    private User getCurrentUser(HttpSession session) {
        return userService.getCurrentUser(session);
    }

    @Override
    @Transactional
    public Result<?> createPlan(TreatmentPlan plan, HttpSession session) {
        User currentUser = getCurrentUser(session);
        if (currentUser == null) return Result.error(401, "未登录");
        // 只有医生可以创建
        if (!"doctor".equals(currentUser.getRole())) {
            return Result.error(403, "无权限，仅医生可制定治疗方案");
        }
        // 基本校验
        if (plan.getPatientId() == null || plan.getContent() == null || plan.getContent().trim().isEmpty()) {
            return Result.error("病人和方案内容不能为空");
        }
        plan.setDoctorId(currentUser.getId());
        plan.setStatus("待执行");
        plan.setRemark(null);
        Date now = new Date();
        plan.setCreatTime(now);
        plan.setUpdateTime(now);
        int rows = planMapper.insert(plan);
        if (rows > 0) {
            return Result.success(plan.getId());
        } else {
            return Result.error("创建失败");
        }
    }

    @Override
    @Transactional
    public Result<?> updatePlan(TreatmentPlan plan, HttpSession session) {
        User currentUser = getCurrentUser(session);
        if (currentUser == null) return Result.error(401, "未登录");
        if (!"doctor".equals(currentUser.getRole())) {
            return Result.error(403, "无权限，仅医生可编辑治疗方案");
        }
        if (plan.getId() == null) {
            return Result.error("方案ID不能为空");
        }
        TreatmentPlan existing = planMapper.findById(plan.getId());
        if (existing == null) {
            return Result.error("方案不存在");
        }
        // 检查是否是当前医生制定的
        if (!existing.getDoctorId().equals(currentUser.getId())) {
            return Result.error(403, "只能编辑自己制定的方案");
        }
        // 已完成不可编辑
        if ("已完成".equals(existing.getStatus())) {
            return Result.error("已完成方案不可编辑");
        }
        // 允许修改内容、更换护士
        if (plan.getContent() != null) existing.setContent(plan.getContent());
        if (plan.getNurseId() != null) existing.setNurseId(plan.getNurseId());
        // 如果修改状态（医生也可直接改状态，但按需求医生可编辑，护士单独更新状态，此处医生也可改状态，但保持业务清晰，暂允许）
        if (plan.getStatus() != null && !plan.getStatus().equals(existing.getStatus())) {
            existing.setStatus(plan.getStatus());
        }
        int rows = planMapper.update(existing);
        if (rows > 0) {
            return Result.success("更新成功");
        } else {
            return Result.error("更新失败");
        }
    }

    @Override
    @Transactional
    public Result<?> updateStatusAndRemark(Integer planId, String status, String remark, HttpSession session) {
        User currentUser = getCurrentUser(session);
        if (currentUser == null) return Result.error(401, "未登录");
        if (!"nurse".equals(currentUser.getRole())) {
            return Result.error(403, "无权限，仅护士可更新执行状态");
        }
        TreatmentPlan plan = planMapper.findById(planId);
        if (plan == null) return Result.error("方案不存在");
        // 护士只能更新分配给自己的方案
        if (!currentUser.getId().equals(plan.getNurseId())) {
            return Result.error(403, "只能更新分配给自己的方案");
        }
        // 状态值校验
        List<String> allowed = Arrays.asList("待执行", "进行中", "已完成");
        if (!allowed.contains(status)) {
            return Result.error("无效的状态");
        }
        plan.setStatus(status);
        if (remark != null) plan.setRemark(remark);
        int rows = planMapper.update(plan);
        if (rows > 0) {
            return Result.success("状态更新成功");
        } else {
            return Result.error("更新失败");
        }
    }

    @Override
    public Result<?> queryPlans(Map<String, Object> params, int page, int size, HttpSession session) {
        User currentUser = getCurrentUser(session);
        if (currentUser == null) return Result.error(401, "未登录");
        // 构建查询参数
        Map<String, Object> queryMap = new HashMap<>();
        if (params.containsKey("patientName")) queryMap.put("patientName", params.get("patientName"));
        if (params.containsKey("patientId")) queryMap.put("patientId", params.get("patientId"));
        if (params.containsKey("status")) queryMap.put("status", params.get("status"));
        if (params.containsKey("startTime")) queryMap.put("startTime", params.get("startTime"));
        if (params.containsKey("endTime")) queryMap.put("endTime", params.get("endTime"));
        // 权限过滤
        String role = currentUser.getRole();
        queryMap.put("role", role);
        queryMap.put("userId", currentUser.getId());
        // 分页参数
        int offset = (page - 1) * size;
        queryMap.put("offset", offset);
        queryMap.put("limit", size);
        
        List<TreatmentPlan> list = planMapper.findByCondition(queryMap);
        int total = planMapper.countByCondition(queryMap);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        return Result.success(result);
    }

    @Override
    public Result<?> getPlanDetail(Integer id, HttpSession session) {
        User currentUser = getCurrentUser(session);
        if (currentUser == null) return Result.error(401, "未登录");
        TreatmentPlan plan = planMapper.findById(id);
        if (plan == null) return Result.error("方案不存在");
        // 权限检查：医生只能看自己制定的，护士只能看分配给自己或自己制定的（护士也可看自己执行的），管理员全看
        String role = currentUser.getRole();
        if ("doctor".equals(role) && !plan.getDoctorId().equals(currentUser.getId())) {
            return Result.error(403, "无权查看此方案");
        }
        if ("nurse".equals(role) && !currentUser.getId().equals(plan.getNurseId())) {
            return Result.error(403, "无权查看此方案");
        }
        return Result.success(plan);
    }

    @Override
    public Long countPending(Integer doctorId) {
        // 统计某医生制定的待执行任务数
        return planMapper.countPending(doctorId);
    }
    @Override
    public Long countTodayByNurseId(Integer nurseId) {
        return planMapper.countTodayByNurseId(nurseId);
    }
    
    @Override
    public Long countPendingByNurseId(Integer nurseId) {
        return planMapper.countPendingByNurseId(nurseId);
    }
    
    @Override
    public Long countCompletedByNurseId(Integer nurseId) {
        return planMapper.countCompletedByNurseId(nurseId);
    }
}
