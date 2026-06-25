package com.example.service;

import java.util.Map;

import com.example.common.Result;
import com.example.dao.Patient;



public interface PatientService {
	Result<?> getPatientList(Map<String, Object> params, int page, int size);
	Result<?> getPatientById(Integer id);
	Result<?> addPatient(Patient patient);
	Result<?> updatePatient(Patient patient);
	Result<?> deletePatient(Integer id);
	Result<?> discharge(Integer id);
	Long countByDoctor(Integer doctorId);
	Long countByStatus(Integer status, Integer doctorId);
	Long countTodayNew(Integer doctorId);
	Result<?> getDepartmentPatients(Integer doctorId, Map<String, Object> params, int page, int size);

}
