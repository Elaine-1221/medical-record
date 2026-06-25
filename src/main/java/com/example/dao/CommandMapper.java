package com.example.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface CommandMapper {

    /**
     * 根据关键词和角色查询匹配的指令（按优先级升序，取第一个）
     */
    Command findBestMatch(@Param("keyword") String keyword, @Param("role") String role);

    /**
     * 更新指令的调用次数
     */
    int incrementUsage(@Param("id") Integer id);

    // 以下为管理端 CRUD（可选）
    List<Command> findAll(@Param("offset") int offset, @Param("limit") int limit);
    int countAll();
    Command findById(@Param("id") Integer id);
    int insert(Command command);
    int update(Command command);
    int deleteById(@Param("id") Integer id);
}