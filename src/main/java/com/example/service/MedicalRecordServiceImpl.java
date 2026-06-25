package com.example.service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.common.Result;
import com.example.dao.MedicalRecord;
import com.example.dao.MedicalRecordMapper;
import com.example.dao.PatientMapper;

@Service
public class MedicalRecordServiceImpl implements MedicalRecordService {

    @Autowired
    private MedicalRecordMapper medicalRecordMapper;
    
    @Autowired
    private PatientMapper patientMapper;
 
   @Override
    public Result<?> getRecordsByPatientId(Integer patientId) {
        // 检查病人是否存在
        if (patientMapper.findById(patientId) == null) {
            return Result.error(404, "病人不存在");
        }
        
        List<MedicalRecord> list = medicalRecordMapper.findByPatientId(patientId);
        return Result.success(list);
    }

    @Override
    public Result<?> getRecordById(Integer id) {
        MedicalRecord record = medicalRecordMapper.findById(id);
        if (record == null) {
            return Result.error(404, "病历不存在");
        }
        return Result.success(record);
    }

    @Override
    public Result<?> getRecordList(Map<String, Object> params, int page, int size) {
        // 构建查询参数
        Map<String, Object> query = new HashMap<>();
        if (params.containsKey("patientId")) {
            query.put("patientId", params.get("patientId"));
        }
        if (params.containsKey("diagnosis")) {
            query.put("diagnosis", params.get("diagnosis"));
        }
        
        // 分页参数
        int offset = (page - 1) * size;
        query.put("offset", offset);
        query.put("limit", size);
        
        // 查询数据
        List<MedicalRecord> list = medicalRecordMapper.findByCondition(query);
        int total = medicalRecordMapper.countByCondition(query);
        
        // 封装返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        
        return Result.success(result);
    }

    // ========== 新增方法实现 ==========
    
    @Override
    @Transactional
    public Result<?> createRecord(MedicalRecord record) {
        // 参数校验
        if (record.getPatientId() == null) {
            return Result.error(400, "病人ID不能为空");
        }
        
        // 检查病人是否存在
        if (patientMapper.findById(record.getPatientId()) == null) {
            return Result.error(404, "病人不存在");
        }
        
        // 设置创建时间和更新时间
        record.setCreateTime(new Date());
        record.setUpdateTime(new Date());
        
        int rows = medicalRecordMapper.insert(record);
        if (rows > 0) {
            return Result.success(record);
        } else {
            return Result.error(500, "创建病历失败");
        }
    }

    @Override
    @Transactional
    public Result<?> updateRecord(MedicalRecord record) {
        // 参数校验
        if (record.getId() == null) {
            return Result.error(400, "病历ID不能为空");
        }
        
        // 检查病历是否存在
        MedicalRecord existing = medicalRecordMapper.findById(record.getId());
        if (existing == null) {
            return Result.error(404, "病历不存在");
        }
        
        // 设置更新时间
        record.setUpdateTime(new Date());
        
        int rows = medicalRecordMapper.update(record);
        if (rows > 0) {
            return Result.success("修改成功");
        } else {
            return Result.error(500, "编辑病历失败");
        }
    }

    @Override
    @Transactional
    public Result<?> deleteRecord(Integer id) {
        // 检查病历是否存在
        MedicalRecord existing = medicalRecordMapper.findById(id);
        if (existing == null) {
            return Result.error(404, "病历不存在");
        }
        
        int rows = medicalRecordMapper.deleteById(id);
        if (rows > 0) {
            return Result.success("删除成功");
        } else {
            return Result.error(500, "删除病历失败");
        }
    }
    @Override
    public MedicalRecord getLatestByPatientId(Integer patientId) {
        List<MedicalRecord> records = medicalRecordMapper.findByPatientId(patientId);
        if (records != null && !records.isEmpty()) {
            return records.get(0);
        }
        return null;
    }
}