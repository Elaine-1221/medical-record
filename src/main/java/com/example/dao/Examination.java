package com.example.dao;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

//检查表实体类
 
@TableName("examination")
public class Examination {
    
    @TableId(type = IdType.AUTO)
    private Integer id;                 // 检查记录唯一标识
    
    private Integer patientId;          // 关联的病人ID
    
    private Integer medicalRecordId;    // 关联的病历ID（可选）
    
    private Integer doctorId;           // 开立检查的医生ID
    
    private String examName;            // 检查项目名称
    
    private String status;              // 状态：待执行、执行中、已完成
    
    private String result;              // 检查结果报告
    
    private Integer nurseId;			//相关护士id
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime creatTime;   // 检查开立时间
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;   // 状态或结果最后更新时间

	public Integer getPatientId() {
		return patientId;
	}

	public void setPatientId(Integer patientId) {
		this.patientId = patientId;
	}

	public Integer getMedicalRecordId() {
		return medicalRecordId;
	}

	public void setMedicalRecordId(Integer medicalRecordId) {
		this.medicalRecordId = medicalRecordId;
	}

	public Integer getDoctorId() {
		return doctorId;
	}

	public void setDoctorId(Integer doctorId) {
		this.doctorId = doctorId;
	}

	public String getExamName() {
		return examName;
	}

	public void setExamName(String examName) {
		this.examName = examName;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getResult() {
		return result;
	}

	public void setResult(String result) {
		this.result = result;
	}

	public Integer getNurseId() {
		return nurseId;
	}

	public void setNurseId(Integer nurseId) {
		this.nurseId = nurseId;
	}

	public void setCreatTime(LocalDateTime now) {
		this.creatTime=now;
		
	}

	public void setUpdateTime(LocalDateTime now) {
		this.updateTime=now;
		
	}

	public Integer getId() {
		return id;
	}


	
}