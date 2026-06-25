package com.example.service;

import com.example.common.Result;
import com.example.dao.Command;

public interface CommandService {

    /**
     * 根据关键词和角色执行指令匹配，返回包含指令信息和前端动作的数据
     */
    Result<?> executeCommand(String keyword, String role);

    // 管理端 CRUD
    Result<?> listCommands(int page, int size);
    Result<?> getCommandById(Integer id);
    Result<?> addCommand(Command command);
    Result<?> updateCommand(Command command);
    Result<?> deleteCommand(Integer id);
}