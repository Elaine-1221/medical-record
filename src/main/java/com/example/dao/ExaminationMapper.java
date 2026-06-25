package com.example.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface ExaminationMapper extends BaseMapper<Examination> {
    
    // 分页查询 
    List<Examination> selectPageWithCondition(
        @Param("offset") int offset,
        @Param("pageSize") int pageSize,
        @Param("patientId") Integer patientId,
        @Param("status") String status,
        @Param("doctorId") Integer doctorId,
        @Param("nurseId") Integer nurseId
    );
    
    // 查询总数 
    int countWithCondition(
        @Param("patientId") Integer patientId,
        @Param("status") String status,
        @Param("doctorId") Integer doctorId,
        @Param("nurseId") Integer nurseId
    );
    
    // 更新检查状态
    int updateStatus(@Param("id") Integer id, @Param("status") String status);
    
    // 更新检查结果
    int updateResult(@Param("id") Integer id, @Param("result") String result);
    
    // 统计检查数量（按状态分组）- 支持 doctorId 和 nurseId
    List<Map<String, Object>> statisticsByStatus(
        @Param("startTime") String startTime,
        @Param("endTime") String endTime,
        @Param("doctorId") Integer doctorId,
        @Param("nurseId") Integer nurseId
    );
    
    // 获取总检查数量 - 支持 doctorId 和 nurseId
    Long getTotalCount(
        @Param("startTime") String startTime,
        @Param("endTime") String endTime,
        @Param("doctorId") Integer doctorId,
        @Param("nurseId") Integer nurseId
    );
}