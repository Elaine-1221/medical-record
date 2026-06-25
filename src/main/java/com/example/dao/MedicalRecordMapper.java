package com.example.dao;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

public interface MedicalRecordMapper {
    
    // 已有方法
    MedicalRecord findById(@Param("id") Integer id);
    List<MedicalRecord> findByPatientId(@Param("patientId") Integer patientId);
    List<MedicalRecord> findByCondition(Map<String, Object> params);
    int countByCondition(Map<String, Object> params);
    
    // 新增病历
    int insert(MedicalRecord record);
    
    // 更新病历
    int update(MedicalRecord record);
    
    // 删除病历
    int deleteById(@Param("id") Integer id);
}