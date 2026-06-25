package com.example.service;

import com.example.common.Result;
import com.example.dao.Command;
import com.example.dao.CommandMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CommandServiceImpl implements CommandService {

    @Autowired
    private CommandMapper commandMapper;

    @Override
    @Transactional
    public Result<?> executeCommand(String keyword, String role) {
        // 1. 查询匹配的指令
        Command command = commandMapper.findBestMatch(keyword, role);
        if (command == null) {
            return Result.error(404, "未找到匹配的指令，请检查关键词或角色");
        }

        // 2. 增加调用次数
        commandMapper.incrementUsage(command.getId());

        // 3. 构造返回数据（前端根据 intent 执行动作）
        Map<String, Object> result = new HashMap<>();
        result.put("commandId", command.getId());
        result.put("intent", command.getIntent());
        result.put("target", command.getTarget());
        // 解析 params JSON（若需要可转为 Map）
        result.put("params", command.getParams());
        result.put("response", command.getResponse());

        return Result.success(result);
    }

    // ========== 管理端 CRUD ==========

    @Override
    public Result<?> listCommands(int page, int size) {
        int offset = (page - 1) * size;
        List<Command> list = commandMapper.findAll(offset, size);
        int total = commandMapper.countAll();
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", total);
        data.put("page", page);
        data.put("size", size);
        return Result.success(data);
    }

    @Override
    public Result<?> getCommandById(Integer id) {
        Command command = commandMapper.findById(id);
        if (command == null) return Result.error(404, "指令不存在");
        return Result.success(command);
    }

    @Override
    @Transactional
    public Result<?> addCommand(Command command) {
        // 校验必要字段
        if (command.getKeyword() == null || command.getIntent() == null || command.getRole() == null) {
            return Result.error(400, "关键词、意图和角色为必填字段");
        }
        command.setIsActive(1);
        command.setUsageCount(0);
        int rows = commandMapper.insert(command);
        return rows > 0 ? Result.success(command) : Result.error("添加失败");
    }

    @Override
    @Transactional
    public Result<?> updateCommand(Command command) {
        if (command.getId() == null) return Result.error(400, "ID不能为空");
        Command existing = commandMapper.findById(command.getId());
        if (existing == null) return Result.error(404, "指令不存在");
        int rows = commandMapper.update(command);
        return rows > 0 ? Result.success("更新成功") : Result.error("更新失败");
    }

    @Override
    @Transactional
    public Result<?> deleteCommand(Integer id) {
        int rows = commandMapper.deleteById(id);
        return rows > 0 ? Result.success("删除成功") : Result.error("删除失败");
    }
}