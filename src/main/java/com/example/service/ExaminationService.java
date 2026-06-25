package com.example.service;

import com.example.common.PageResult;
import com.example.dao.Examination;
import java.util.Map;

public interface ExaminationService {
    
    PageResult<Examination> getExaminationList(Integer pageNum, Integer pageSize,
            Integer patientId, String status,
            String role, Integer userId);
    
    Examination getById(Integer id);
    
    Integer addExamination(Integer patientId, String examName, 
            Integer medicalRecordId, Integer doctorId,Integer nurseId);
    
    boolean updateStatus(Integer id, String status);
    
    boolean updateResult(Integer id, String result);
    
    // 支持 doctorId 和 nurseId
    Map<String, Object> getStatistics(String startTime, String endTime, Integer doctorId, Integer nurseId);
}