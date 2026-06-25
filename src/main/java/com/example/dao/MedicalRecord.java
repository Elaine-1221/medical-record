package com.example.dao;

import java.util.Date;

//病历表实体类
//对应数据库表：medical_record
 
public class MedicalRecord {
    private Integer id;           // 病历唯一标识
    private Integer patientId;    // 关联的病人ID
    private Integer doctorId;     // 创建该病历的医生ID
    private String symptoms;      // 患者症状描述
    private String diagnosis;     // 诊断结果
    private String prescription;  // 医嘱
    private Date creatTime;      // 病历创建时间
    private Date updateTime;      // 最后修改时间
    private String treatmentPlan; 
    // 关联对象（非数据库字段）
    private Patient patient;      // 关联的病人信息

    // 无参构造
    public MedicalRecord() {}

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getPatientId() { return patientId; }
    public void setPatientId(Integer patientId) { this.patientId = patientId; }

    public Integer getDoctorId() { return doctorId; }
    public void setDoctorId(Integer doctorId) { this.doctorId = doctorId; }

    public String getSymptoms() { return symptoms; }
    public void setSymptoms(String symptoms) { this.symptoms = symptoms; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getPrescription() { return prescription; }
    public void setPrescription(String prescription) { this.prescription = prescription; }

    public Date getCreateTime() { return creatTime; }
    public void setCreateTime(Date creatTime) { this.creatTime = creatTime; }

    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }

    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }

	public String getTreatmentPlan() {
		return treatmentPlan;
	}

	public void setTreatmentPlan(String treatmentPlan) {
		this.treatmentPlan = treatmentPlan;
	}
}