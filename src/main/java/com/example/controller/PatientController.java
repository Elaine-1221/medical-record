package com.example.controller;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.common.Result;
import com.example.dao.MedicalRecord;
import com.example.dao.Patient;
import com.example.dao.User;
import com.example.service.MedicalRecordService;
import com.example.service.PatientService;
import com.example.service.UserService;

@RestController
@RequestMapping("/api/patient")
public class PatientController {

    @Autowired
    private PatientService patientService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private MedicalRecordService medicalRecordService;

    // 从 Session 中获取当前登录用户
    private User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            return (User) session.getAttribute("loginUser");
        }
        return null;
    }

    // 获取当前用户角色
    private String getCurrentUserRole(HttpServletRequest request) {
        User user = getCurrentUser(request);
        return user != null ? user.getRole() : null;
    }

    // 分页查询病人列表（医生、护士均可）
    @GetMapping("/list")
    public Result<?> listPatients(@RequestParam Map<String, Object> params,
                                  @RequestParam(defaultValue = "1") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  HttpServletRequest request) {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        // 角色过滤 
        String role = currentUser.getRole();
        if ("doctor".equals(role)) {
            // 医生只能看自己的病人
            params.put("doctorId", currentUser.getId());
        }else if ("nurse".equals(role)) {
            // 护士只看与自己相关的病人
            params.put("nurseId", currentUser.getId());
        }
        return patientService.getPatientList(params, page, size);
    }
    

    // 新增：医生查看科室全部病例（含住院/出院）
    @GetMapping("/department/list")
    public Result<?> listDepartmentPatients(@RequestParam Map<String, Object> params,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int size,
                                            HttpServletRequest request) {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) return Result.error(401, "未登录");
        if (!"doctor".equals(currentUser.getRole())) {
            return Result.error(403, "仅医生可查看科室病例");
        }
        // 调用Service的科室查询
        return patientService.getDepartmentPatients(currentUser.getId(), params, page, size);
    }
  

    // 根据ID查询病人详情（医生、护士均可）
    @GetMapping("/{id}")
    public Result<?> getPatient(@PathVariable Integer id, HttpServletRequest request) {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        
        Result<?> result = patientService.getPatientById(id);
        if (result.getCode() == 200 && result.getData() != null) {
            Patient patient = (Patient) result.getData();
            
            // 获取主治医师姓名
            if (patient.getDoctorId() != null) {
                User doctor = userService.getUserById(patient.getDoctorId());
                if (doctor != null) {
                    patient.setDoctorName(doctor.getRealName());
                }
            }
            
            // 获取最新的病历信息（包含治疗方案）
            Result<?> recordResult = medicalRecordService.getRecordsByPatientId(id);
            if (recordResult.getCode() == 200 && recordResult.getData() != null) {
                Object data = recordResult.getData();
                if (data instanceof java.util.List) {
                    java.util.List<MedicalRecord> records = (java.util.List<MedicalRecord>) data;
                    if (!records.isEmpty()) {
                        MedicalRecord latestRecord = records.get(0);
                        patient.setSymptom(latestRecord.getSymptoms());
                        patient.setDiagnosis(latestRecord.getDiagnosis());
                        patient.setAdvice(latestRecord.getPrescription());
                        // ========== 新增：读取治疗方案 ==========
                        patient.setTreatmentPlan(latestRecord.getTreatmentPlan());
                        // 同时设置 treatment 字段，兼容前端
                        patient.setTreatment(latestRecord.getTreatmentPlan());
                    }
                }
            }
        }
        
        return result;
    }

    // 新增病人（医生专用）
    @PostMapping("/add")
    public Result<?> addPatient(@RequestBody Patient patient, HttpServletRequest request) {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        String role = currentUser.getRole();
        if (!"doctor".equals(role)) {
            return Result.error(403, "只有医生可以新增病人");
        }
        // 自动设置主治医生ID
        patient.setDoctorId(currentUser.getId());
        return patientService.addPatient(patient);
    }

    // 修改病人信息（医生专用）- 同时支持更新病历
    @PutMapping("/update")
    public Result<?> updatePatient(@RequestBody Map<String, Object> requestData, HttpServletRequest request) {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        String role = currentUser.getRole();
        if (!"doctor".equals(role)) {
            return Result.error(403, "只有医生可以修改病人信息");
        }
        
        try {
            // 提取病人ID
            Integer patientId = null;
            if (requestData.containsKey("id")) {
                Object idObj = requestData.get("id");
                if (idObj instanceof Integer) {
                    patientId = (Integer) idObj;
                } else if (idObj instanceof String) {
                    patientId = Integer.parseInt((String) idObj);
                }
            }
            if (patientId == null) {
                return Result.error(400, "病人ID不能为空");
            }
            
            // ========== 1. 更新病人基本信息 ==========
            Patient patient = new Patient();
            patient.setId(patientId);
            
            if (requestData.containsKey("name") && requestData.get("name") != null) {
                patient.setName((String) requestData.get("name"));
            }
            if (requestData.containsKey("gender") && requestData.get("gender") != null) {
                patient.setGender((String) requestData.get("gender"));
            }
            if (requestData.containsKey("age") && requestData.get("age") != null) {
                Object ageObj = requestData.get("age");
                if (ageObj instanceof Integer) {
                    patient.setAge((Integer) ageObj);
                } else if (ageObj instanceof String) {
                    patient.setAge(Integer.parseInt((String) ageObj));
                }
            }
            if (requestData.containsKey("phone") && requestData.get("phone") != null) {
                patient.setPhone((String) requestData.get("phone"));
            }
            if (requestData.containsKey("admissionDate") && requestData.get("admissionDate") != null) {
                Object dateObj = requestData.get("admissionDate");
                if (dateObj instanceof Date) {
                    patient.setAdmissionDate((Date) dateObj);
                } else if (dateObj instanceof String) {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    patient.setAdmissionDate(sdf.parse((String) dateObj));
                }
            }
            if (requestData.containsKey("bedNo") && requestData.get("bedNo") != null) {
                patient.setBedNo((String) requestData.get("bedNo"));
            }
            if (requestData.containsKey("allergyHistory") && requestData.get("allergyHistory") != null) {
                patient.setAllergyHistory((String) requestData.get("allergyHistory"));
            }
            if (requestData.containsKey("medicalHistory") && requestData.get("medicalHistory") != null) {
                patient.setMedicalHistory((String) requestData.get("medicalHistory"));
            }
            
            patientService.updatePatient(patient);
            
            // ========== 2. 更新病历信息 ==========
            String symptoms = null;
            String diagnosis = null;
            String prescription = null;
            String treatmentPlan = null;
            
            if (requestData.containsKey("symptom") && requestData.get("symptom") != null) {
                symptoms = (String) requestData.get("symptom");
            }
            if (requestData.containsKey("diagnosis") && requestData.get("diagnosis") != null) {
                diagnosis = (String) requestData.get("diagnosis");
            }
            if (requestData.containsKey("advice") && requestData.get("advice") != null) {
                prescription = (String) requestData.get("advice");
            }
            if (requestData.containsKey("treatment") && requestData.get("treatment") != null) {
                treatmentPlan = (String) requestData.get("treatment");
            }
            
            // 如果有病历信息需要更新
            if (symptoms != null || diagnosis != null || prescription != null || treatmentPlan != null) {
                // 获取该病人最新的病历
                MedicalRecord existingRecord = medicalRecordService.getLatestByPatientId(patientId);
                
                MedicalRecord record = new MedicalRecord();
                record.setPatientId(patientId);
                record.setDoctorId(currentUser.getId());
                record.setSymptoms(symptoms);
                record.setDiagnosis(diagnosis);
                record.setPrescription(prescription);
                record.setTreatmentPlan(treatmentPlan);
                record.setUpdateTime(new Date());
                
                if (existingRecord != null) {
                    // 更新已有病历
                    record.setId(existingRecord.getId());
                    record.setCreateTime(existingRecord.getCreateTime());
                    medicalRecordService.updateRecord(record);
                } else {
                    // 创建新病历
                    record.setCreateTime(new Date());
                    medicalRecordService.createRecord(record);
                }
            }
            
            return Result.success("保存成功");
            
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(500, "保存失败：" + e.getMessage());
        }
    }
    
    // 删除病人（医生专用）
    @DeleteMapping("/{id}")
    public Result<?> deletePatient(@PathVariable Integer id, HttpServletRequest request) {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        String role = currentUser.getRole();
        if (!"doctor".equals(role)) {
            return Result.error(403, "只有医生可以删除病人");
        }
        return patientService.deletePatient(id);
    }

    // 病人出院（医生专用）
    @PutMapping("/discharge/{id}")
    public Result<?> discharge(@PathVariable Integer id, HttpServletRequest request) {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        String role = currentUser.getRole();
        if (!"doctor".equals(role)) {
            return Result.error(403, "只有医生可以办理出院");
        }
        return patientService.discharge(id);
    }
}