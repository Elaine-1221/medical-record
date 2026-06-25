package com.example.dao;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

public interface PatientMapper {
    Patient findById(@Param("id") Integer id);
    
    List<Patient> findByCondition(Map<String, Object> params);
    
    int countByCondition(Map<String, Object> params);
   // 新增病人
    int insert(Patient patient);
	
	 // 修改病人
	 int update(Patient patient);
	
	 // 删除病人
	 int deleteById(@Param("id") Integer id);
	
	 // 出院（修改状态）
	 int updateStatus(@Param("id") Integer id, @Param("status") Integer status);
	 Long countByDoctor(@Param("doctorId") Integer doctorId);
	 Long countByStatus(@Param("status") Integer status, @Param("doctorId") Integer doctorId);
	 Long countTodayNew(@Param("doctorId") Integer doctorId);
	 
	 
}
