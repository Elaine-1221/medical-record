package com.example.service;

import com.example.common.PageResult;
import com.example.dao.Examination;
import com.example.dao.ExaminationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ExaminationServiceImpl implements ExaminationService {
    
    @Autowired
    private ExaminationMapper examinationMapper;
    
    @Override
    public PageResult<Examination> getExaminationList(Integer pageNum, Integer pageSize,
                                                       Integer patientId, String status,
                                                       String role, Integer userId) {
        int offset = (pageNum - 1) * pageSize;
        
        Integer doctorId = null;
        Integer nurseId = null;
        
        // 医生只能看自己开立的检查
        if ("doctor".equals(role) && userId != null) {
            doctorId = userId;
        }
        // 护士只能看分配给自己的检查
        if ("nurse".equals(role) && userId != null) {
            nurseId = userId;
        }
        
        List<Examination> list = examinationMapper.selectPageWithCondition(
            offset, pageSize, patientId, status, doctorId, nurseId);
        
        int total = examinationMapper.countWithCondition(patientId, status, doctorId, nurseId);
        
        return new PageResult<>((long) total, list);
    }
    
    @Override
    public Examination getById(Integer id) {
        return examinationMapper.selectById(id);
    }
    
    @Override
    @Transactional
    public Integer addExamination(Integer patientId, String examName, 
                                  Integer medicalRecordId, Integer doctorId,Integer nurseId) {
        Examination examination = new Examination();
        examination.setPatientId(patientId);
        examination.setExamName(examName);
        examination.setMedicalRecordId(medicalRecordId);
        examination.setDoctorId(doctorId);
        examination.setNurseId(nurseId);
        examination.setStatus("待执行");
        examination.setCreatTime(LocalDateTime.now());
        examination.setUpdateTime(LocalDateTime.now());
        
        int result = examinationMapper.insert(examination);
        if (result > 0) {
            return examination.getId();
        }
        throw new RuntimeException("新增检查失败");
    }
    
    @Override
    public boolean updateStatus(Integer id, String status) {
        int result = examinationMapper.updateStatus(id, status);
        return result > 0;
    }
    
    @Override
    public boolean updateResult(Integer id, String result) {
        int resultCount = examinationMapper.updateResult(id, result);
        return resultCount > 0;
    }
    
    @Override
    public Map<String, Object> getStatistics(String startTime, String endTime, Integer doctorId, Integer nurseId) {
        Map<String, Object> statistics = new HashMap<>();
        
        Long totalCount = examinationMapper.getTotalCount(startTime, endTime, doctorId, nurseId);
        statistics.put("totalCount", totalCount != null ? totalCount : 0L);
        
        List<Map<String, Object>> statusStats = examinationMapper.statisticsByStatus(startTime, endTime, doctorId, nurseId);
        
        long pendingCount = 0;
        long ongoingCount = 0;
        long completedCount = 0;
        
        for (Map<String, Object> stat : statusStats) {
            String status = (String) stat.get("status");
            Long count = (Long) stat.get("count");
            if ("待执行".equals(status)) {
                pendingCount = count;
            } else if ("执行中".equals(status)) {
                ongoingCount = count;
            } else if ("已完成".equals(status)) {
                completedCount = count;
            }
        }
        
        statistics.put("pendingCount", pendingCount);
        statistics.put("ongoingCount", ongoingCount);
        statistics.put("completedCount", completedCount);
        
        return statistics;
    }
}