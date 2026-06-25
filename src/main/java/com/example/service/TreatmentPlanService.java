package com.example.service;

import java.util.Map;

import javax.servlet.http.HttpSession;

import com.example.common.Result;
import com.example.dao.TreatmentPlan;

public interface TreatmentPlanService {
	// 新增方案（医生）
    Result<?> createPlan(TreatmentPlan plan, HttpSession session);
    
    // 编辑方案（医生，仅限待执行或进行中）
    Result<?> updatePlan(TreatmentPlan plan, HttpSession session);
    
    // 护士更新状态和备注
    Result<?> updateStatusAndRemark(Integer planId, String status, String remark, HttpSession session);
    
    // 分页条件查询
    Result<?> queryPlans(Map<String, Object> params, int page, int size, HttpSession session);
    
    // 查看详情（关联追溯）
    Result<?> getPlanDetail(Integer id, HttpSession session);
    Long countPending(Integer doctorId);
    //护士统计方法 
    Long countTodayByNurseId(Integer nurseId);
    Long countPendingByNurseId(Integer nurseId);
    Long countCompletedByNurseId(Integer nurseId);
}
