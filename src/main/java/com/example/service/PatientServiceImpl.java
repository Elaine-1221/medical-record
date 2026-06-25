package com.example.service;

import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.common.Result;
import com.example.dao.MedicalRecord;
import com.example.dao.Patient;
import com.example.dao.PatientMapper;
import com.example.dao.TreatmentPlan;
import com.example.dao.TreatmentPlanMapper;
import com.example.dao.User;
import com.example.dao.UserMapper;

@Service
public class PatientServiceImpl implements PatientService {

    @Autowired
    private PatientMapper patientMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private TreatmentPlanMapper treatmentPlanMapper;
    @Autowired
    private MedicalRecordService medicalRecordService; 

    @Override
    public Result<?> getPatientList(Map<String, Object> params, int page, int size) {
        Map<String, Object> query = new HashMap<>();
        // 基础条件
        if (params.containsKey("name")) query.put("name", params.get("name"));
        if (params.containsKey("hospitalNo")) query.put("hospitalNo", params.get("hospitalNo"));
        if (params.containsKey("gender")) query.put("gender", params.get("gender"));
        if (params.containsKey("status")) query.put("status", params.get("status"));
        if (params.containsKey("doctorId")) query.put("doctorId", params.get("doctorId"));
        // 日期范围
        if (params.containsKey("admitDateStart")) query.put("admitDateStart", params.get("admitDateStart"));
        if (params.containsKey("admitDateEnd")) query.put("admitDateEnd", params.get("admitDateEnd"));

        // 处理 nurseId → 提取病人ID列表
        if (params.containsKey("nurseId")) {
            Integer nurseId = (Integer) params.get("nurseId");
            List<TreatmentPlan> plans = treatmentPlanMapper.findByNurseId(nurseId);
            if (plans != null && !plans.isEmpty()) {
                List<Integer> patientIds = plans.stream()
                        .map(TreatmentPlan::getPatientId)
                        .distinct()
                        .collect(Collectors.toList());
                query.put("patientIds", patientIds);
            } else {
                // 无关联病人，直接返回空
                Map<String, Object> emptyResult = new HashMap<>();
                emptyResult.put("list", Collections.emptyList());
                emptyResult.put("total", 0);
                emptyResult.put("page", page);
                emptyResult.put("size", size);
                return Result.success(emptyResult);
            }
        }

        // 处理 department → 获取科室所有医生ID列表
        if (params.containsKey("department")) {
            String department = (String) params.get("department");
            List<User> doctors = userService.getDoctorsByDepartment(department);
            if (doctors != null && !doctors.isEmpty()) {
                List<Integer> doctorIds = doctors.stream().map(User::getId).collect(Collectors.toList());
                query.put("doctorIds", doctorIds);
            } else {
                // 无医生，返回空
                Map<String, Object> emptyResult = new HashMap<>();
                emptyResult.put("list", Collections.emptyList());
                emptyResult.put("total", 0);
                emptyResult.put("page", page);
                emptyResult.put("size", size);
                return Result.success(emptyResult);
            }
            // 不再保留 department，因为已转为 doctorIds
        }

        // 分页参数
        int offset = (page - 1) * size;
        query.put("offset", offset);
        query.put("limit", size);

        List<Patient> list = patientMapper.findByCondition(query);
        int total = patientMapper.countByCondition(query);

        // （可选）填充最新病历信息
        for (Patient patient : list) {
            MedicalRecord latest = medicalRecordService.getLatestByPatientId(patient.getId());
            if (latest != null) {
                patient.setSymptom(latest.getSymptoms());
                patient.setDiagnosis(latest.getDiagnosis());
                patient.setTreatment(latest.getTreatmentPlan());
                patient.setAdvice(latest.getPrescription());
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        return Result.success(result);
    }

 // 科室查询（直接调用getPatientList）
    @Override
    public Result<?> getDepartmentPatients(Integer doctorId, Map<String, Object> params, int page, int size) {
        User doctor = userService.getUserById(doctorId);
        if (doctor == null) return Result.error(404, "医生不存在");
        String department = doctor.getDepartment();
        if (department == null) return Result.error(400, "该医生未设置科室");
        params.put("department", department);
        return getPatientList(params, page, size);
    }

 
    
    @Override
    public Result<?> getPatientById(Integer id) {
        Patient patient = patientMapper.findById(id);
        if (patient == null) {
            return Result.error(404, "病人不存在");
        }
        return Result.success(patient);
    }
    
    @Override
    @Transactional
    public Result<?> addPatient(Patient patient) {
        if (patient.getName() == null || patient.getName().trim().isEmpty()) {
            return Result.error(400, "病人姓名不能为空");
        }
        if (patient.getGender() == null || (!"男".equals(patient.getGender()) && !"女".equals(patient.getGender()))) {
            return Result.error(400, "性别必须为男或女");
        }
        
        patient.setCreateTime(new Date());
        patient.setUpdateTime(new Date());
        patient.setStatus(1);
        
        int rows = patientMapper.insert(patient);
        if (rows > 0) {
            return Result.success(patient);
        } else {
            return Result.error(500, "新增病人失败");
        }
    }

    @Override
    @Transactional
    public Result<?> updatePatient(Patient patient) {
        if (patient.getId() == null) {
            return Result.error(400, "病人ID不能为空");
        }
        
        Patient existing = patientMapper.findById(patient.getId());
        if (existing == null) {
            return Result.error(404, "病人不存在");
        }
        
        patient.setUpdateTime(new Date());
        
        int rows = patientMapper.update(patient);
        if (rows > 0) {
            return Result.success("修改成功");
        } else {
            return Result.error(500, "修改病人信息失败");
        }
    }

    @Override
    @Transactional
    public Result<?> deletePatient(Integer id) {
        Patient existing = patientMapper.findById(id);
        if (existing == null) {
            return Result.error(404, "病人不存在");
        }
        
        int rows = patientMapper.deleteById(id);
        if (rows > 0) {
            return Result.success("删除成功");
        } else {
            return Result.error(500, "删除病人失败");
        }
    }

    @Override
    @Transactional
    public Result<?> discharge(Integer id) {
        Patient existing = patientMapper.findById(id);
        if (existing == null) {
            return Result.error(404, "病人不存在");
        }
        
        if (existing.getStatus() == 0) {
            return Result.error(400, "该病人已出院");
        }
        
        int rows = patientMapper.updateStatus(id, 0);
        if (rows > 0) {
            return Result.success("出院成功");
        } else {
            return Result.error(500, "出院操作失败");
        }
    }

    @Override
    public Long countByDoctor(Integer doctorId) {
        // 如果 doctorId 为 null，应该查询所有病人
        return patientMapper.countByDoctor(doctorId);
    }

    @Override
    public Long countByStatus(Integer status, Integer doctorId) {
        return patientMapper.countByStatus(status, doctorId);
    }

    @Override
    public Long countTodayNew(Integer doctorId) {
        return patientMapper.countTodayNew(doctorId);
    }
	 
}