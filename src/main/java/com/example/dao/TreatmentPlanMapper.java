package com.example.dao;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;

public interface TreatmentPlanMapper {
	 // 插入
    int insert(TreatmentPlan plan);

    // 更新
    int update(TreatmentPlan plan);

    // 根据ID查询（关联病人、病历、医护信息）
    TreatmentPlan findById(@Param("id") Integer id);

    // 分页条件查询
    List<TreatmentPlan> findByCondition(Map<String, Object> params);

    // 查询总数（用于分页）
    int countByCondition(Map<String, Object> params);
    
    // 根据护士ID查询方案（用于护士首页）
    List<TreatmentPlan> findByNurseId(@Param("nurseId") Integer nurseId);
    
    // 根据医生ID查询方案（用于医生首页）
    List<TreatmentPlan> findByDoctorId(@Param("doctorId") Integer doctorId);
 // 统计某医生制定的方案数量
    int countByDoctorId(@Param("doctorId") Integer doctorId);
    // 统计某护士负责的方案数量
    int countByNurseId(@Param("nurseId") Integer nurseId);
    Long countPending(@Param("doctorId") Integer doctorId);
    //护士统计方法
    Long countTodayByNurseId(@Param("nurseId") Integer nurseId);
    Long countPendingByNurseId(@Param("nurseId") Integer nurseId);
    Long countCompletedByNurseId(@Param("nurseId") Integer nurseId);

}
