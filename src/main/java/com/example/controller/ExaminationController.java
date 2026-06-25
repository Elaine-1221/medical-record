package com.example.controller;

import com.example.common.PageResult;
import com.example.common.Result;
import com.example.dao.Examination;
import com.example.dao.User;
import com.example.service.ExaminationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

//检查管理控制器
//功能：检查项目开立、状态更新、结果录入、查询统计
//医生（全部操作）、护士（仅查看和更新状态）
@RestController
@RequestMapping("/api/examination")
@CrossOrigin(origins = "*")
public class ExaminationController {

    @Autowired
    private ExaminationService examinationService;

    //从 Session 中获取当前登录用户
    private User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            return (User) session.getAttribute("loginUser");
        }
        return null;
    }

    //获取当前登录用户ID
    private Integer getCurrentUserId(HttpServletRequest request) {
        User user = getCurrentUser(request);
        return user != null ? user.getId() : null;
    }

    //获取当前登录用户角色
    private String getCurrentUserRole(HttpServletRequest request) {
        User user = getCurrentUser(request);
        return user != null ? user.getRole() : null;
    }

    //分页查询检查记录
    //GET /api/examination/list
    @GetMapping("/list")
    public Result<PageResult<Examination>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer patientId,
            @RequestParam(required = false) String status,
            HttpServletRequest request) {
        
        //检查是否登录
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        
        String role = currentUser.getRole();
        Integer userId = currentUser.getId();
        
        //护士只能看到自己科室相关的检查
        PageResult<Examination> pageResult = examinationService.getExaminationList(
            pageNum, pageSize, patientId, status, role, userId);
        
        return Result.success(pageResult);
    }

    //获取单条检查详情
    //GET /api/examination/{id}
    @GetMapping("/{id}")
    public Result<Examination> getById(@PathVariable Integer id, HttpServletRequest request) {
        //检查是否登录
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        
        Examination examination = examinationService.getById(id);
        if (examination == null) {
            return Result.error(404, "检查记录不存在");
        }
        return Result.success(examination);
    }

    //开立新增检查（医生专用）
    //POST /api/examination/add
    @PostMapping("/add")
    public Result<Map<String, Integer>> add(
            @RequestParam Integer patientId,
            @RequestParam String examName,
            @RequestParam(required = false) Integer medicalRecordId,
            @RequestParam(required = false) Integer nurseId,  // 新增，可选
            HttpServletRequest request) {
        
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        if (!"doctor".equals(currentUser.getRole())) {
            return Result.error(403, "只有医生可以开立检查");
        }
        if (patientId == null || examName == null || examName.trim().isEmpty()) {
            return Result.error(400, "病人ID和检查项目名称不能为空");
        }
        
        // 若前端未传 nurseId，则传 null（后续可由护士认领）
        Integer examinationId = examinationService.addExamination(
                patientId, examName, medicalRecordId, currentUser.getId(), nurseId);
        
        Map<String, Integer> result = new HashMap<>();
        result.put("id", examinationId);
        return Result.success(result);
    }

    //更新检查执行状态
    //医生、护士都可以操作
    //PUT /api/examination/status/{id}
    @PutMapping("/status/{id}")
    public Result<Void> updateStatus(
            @PathVariable Integer id,
            @RequestParam String status,
            HttpServletRequest request) {
        
        //检查是否登录
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        
        //权限校验：医生和护士都可以更新状态
        String role = currentUser.getRole();
        if (!"doctor".equals(role) && !"nurse".equals(role)) {
            return Result.error(403, "无权限操作");
        }
        
        //参数校验
        if (status == null || status.trim().isEmpty()) {
            return Result.error(400, "状态不能为空");
        }
        
        //校验状态值是否合法
        if (!"待执行".equals(status) && !"执行中".equals(status) && !"已完成".equals(status)) {
            return Result.error(400, "状态值不合法，应为：待执行、执行中、已完成");
        }
        
        boolean success = examinationService.updateStatus(id, status);
        if (success) {
            return Result.success();
        } else {
            return Result.error(500, "更新状态失败");
        }
    }

    //录入检查结果（医生专用）
    //PUT /api/examination/result/{id}
    @PutMapping("/result/{id}")
    public Result<Void> updateResult(
            @PathVariable Integer id,
            @RequestParam String result,
            HttpServletRequest request) {
        
        //检查是否登录
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        
        //权限校验：只有医生可以录入结果
        String role = currentUser.getRole();
        if (!"doctor".equals(role)) {
            return Result.error(403, "只有医生可以录入检查结果");
        }
        
        //参数校验
        if (result == null || result.trim().isEmpty()) {
            return Result.error(400, "检查结果不能为空");
        }
        
        boolean success = examinationService.updateResult(id, result);
        if (success) {
            return Result.success();
        } else {
            return Result.error(500, "录入结果失败");
        }
    }

    //检查数据统计
    //医生、管理员、护士都可以查看
    //GET /api/examination/statistics
    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics(
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            HttpServletRequest request) {
        
        //检查是否登录
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        
        String role = currentUser.getRole();
        // 允许 doctor、admin、nurse 查看统计
        if (!"doctor".equals(role) && !"admin".equals(role) && !"nurse".equals(role)) {
            return Result.error(403, "无权限查看统计");
        }
        
        Integer doctorId = null;
        Integer nurseId = null;
        
        // 医生只能看自己的统计数据
        if ("doctor".equals(role)) {
            doctorId = currentUser.getId();
        }
        // 护士只能看自己的统计数据
        if ("nurse".equals(role)) {
            nurseId = currentUser.getId();
        }
        // admin 看全部（doctorId 和 nurseId 都为 null）
        
        Map<String, Object> statistics = examinationService.getStatistics(startTime, endTime, doctorId, nurseId);
        return Result.success(statistics);
    }
}