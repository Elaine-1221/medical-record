package com.example.service;

import java.util.Map;

import com.example.common.Result;
import com.example.dao.MedicalRecord;

public interface MedicalRecordService {
    
    Result<?> getRecordsByPatientId(Integer patientId);
    Result<?> getRecordById(Integer id);
    Result<?> getRecordList(Map<String, Object> params, int page, int size);
  
    // 创建病历（医生专用）
    Result<?> createRecord(com.example.dao.MedicalRecord record);
    
    // 编辑病历（医生专用）
    Result<?> updateRecord(com.example.dao.MedicalRecord record);
    
    // 删除病历（医生专用）
    Result<?> deleteRecord(Integer id);
    //根据病人ID获取最新病历
    MedicalRecord getLatestByPatientId(Integer patientId);
}