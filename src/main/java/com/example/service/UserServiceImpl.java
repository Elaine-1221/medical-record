package com.example.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.common.Result;
import com.example.dao.TreatmentPlanMapper;
import com.example.dao.User;
import com.example.dao.UserMapper;

@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private TreatmentPlanMapper treatmentPlanMapper;
    
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public Result<?> login(String username, String password, HttpSession session) {
        System.out.println("================ 新代码已生效 ================");
        session.removeAttribute("loginUser");
        
        User user = userMapper.findByUsername(username);
        if (user == null) {
            return Result.error(401, "用户名不存在");
        }
        
        System.out.println("数据库中的密码: " + user.getPassword().trim());
        System.out.println("输入的密码: " + password);
        
        // ========== 兼容两种密码验证方式 ==========
        boolean passwordMatches = false;
        
        // 方式1：明文验证（直接比对）
        if (password.equals(user.getPassword())) {
            passwordMatches = true;
            System.out.println("✅ 明文密码验证通过");
        }
        
        // 方式2：BCrypt加密验证（如果明文验证失败，尝试加密验证）
        if (!passwordMatches) {
            try {
                if (passwordEncoder.matches(password, user.getPassword())) {
                    passwordMatches = true;
                    System.out.println("✅ BCrypt加密密码验证通过");
                }
            } catch (Exception e) {
                System.out.println("BCrypt验证异常: " + e.getMessage());
            }
        }
        
        // 如果两种方式都验证失败
        if (!passwordMatches) {
            System.out.println("❌ 密码验证失败");
            return Result.error(401, "密码错误");
        }
        
        if (user.getStatus() == 0) {
            return Result.error(401, "账号已被禁用，请联系管理员");
        }
        
        // 登录成功，保存完整用户信息到 Session
        session.setAttribute("loginUser", user);
        
        // 移除密码字段，返回安全信息
        user.setPassword(null);
        return Result.success(user);
    }

    @Override
    public Result<?> logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
        return Result.success("退出成功");
    }

    @Override
    public User getCurrentUser(HttpSession session) {
        return (User) session.getAttribute("loginUser");
    }
    
    @Override
    public List<User> getDoctors() {
        List<User> doctors = userMapper.findByRole("doctor");
        doctors.forEach(u -> u.setPassword(null));
        return doctors;
    }

    @Override
    public List<User> getNurses() {
        List<User> nurses = userMapper.findByRole("nurse");
        nurses.forEach(u -> u.setPassword(null));
        return nurses;
    }

    @Override
    public Result<?> getAllUsers(int page, int size) {
        int offset = (page - 1) * size;
        List<User> list = userMapper.findAll(offset, size);
        list.forEach(u -> u.setPassword(null));
        int total = userMapper.countAll();
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        return Result.success(result);
    }
    @Override
    public Result<?> listUsers(String username, String realName, Integer userId, String role, Integer status, int page, int size) {
        Map<String, Object> params = new HashMap<>();
        params.put("username", username);
        params.put("realName", realName);
        params.put("userId", userId);
        params.put("role", role);
        params.put("status", status);
        int offset = (page - 1) * size;
        params.put("offset", offset);
        params.put("limit", size);

        List<User> list = userMapper.findByCondition(params);
        list.forEach(u -> u.setPassword(null));
        int total = userMapper.countByCondition(params);

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        return Result.success(result);
    }
    

    @Override
    public User getCurrentUserProfile(HttpSession session) {
        User current = getCurrentUser(session);
        if (current == null) return null;
        User fresh = userMapper.findById(current.getId());
        if (fresh != null) {
            fresh.setPassword(null);
            System.out.println("查询到的用户信息: " + fresh);
        }
        return fresh;
    }

    @Override
    public void updateAvatar(Integer userId, String avatarUrl) {
        User updater = new User();
        updater.setId(userId);
        updater.setAvatar(avatarUrl);
        updater.setUpdateTime(new Date());
        userMapper.update(updater);
    }

    @Override
    @Transactional
    public Result<?> updateUserProfile(User updateInfo, HttpSession session) {
        User current = getCurrentUser(session);
        if (current == null) return Result.error(401, "未登录");

        User updater = new User();
        updater.setId(current.getId());

        // 允许修改用户名
        if (updateInfo.getUsername() != null && !updateInfo.getUsername().trim().isEmpty()) {
            String newUsername = updateInfo.getUsername().trim();
            // 检查是否与其他用户重复（排除自己）
            User exist = userMapper.findByUsername(newUsername);
            if (exist != null && !exist.getId().equals(current.getId())) {
                return Result.error(400, "用户名已被占用");
            }
            updater.setUsername(newUsername);
        }
        updater.setPhone(updateInfo.getPhone());
        updater.setDepartment(updateInfo.getDepartment());
        updater.setUpdateTime(new Date());

        int rows = userMapper.update(updater);
        if (rows > 0) {
            User updated = userMapper.findById(current.getId());
            updated.setPassword(null);
            session.setAttribute("loginUser", updated);
            return Result.success(updated);
        }
        return Result.error("修改失败");
    }

    @Override
    @Transactional
    public Result<?> changePassword(String oldPassword, String newPassword, HttpSession session) {
        User current = getCurrentUser(session);
        if (current == null) return Result.error(401, "未登录");

        // 兼容旧密码验证（明文或加密）
        boolean oldPasswordMatches = false;
        
        // 明文验证
        if (oldPassword.equals(current.getPassword())) {
            oldPasswordMatches = true;
        }
        
        // BCrypt加密验证
        if (!oldPasswordMatches) {
            try {
                if (passwordEncoder.matches(oldPassword, current.getPassword())) {
                    oldPasswordMatches = true;
                }
            } catch (Exception e) {
                System.out.println("BCrypt验证异常: " + e.getMessage());
            }
        }
        
        if (!oldPasswordMatches) {
            return Result.error(401, "旧密码错误");
        }

        String encodedNewPwd = passwordEncoder.encode(newPassword);
        int rows = userMapper.updatePassword(current.getId(), encodedNewPwd);
        if (rows > 0) {
            session.invalidate();
            return Result.success("密码修改成功，请重新登录");
        } else {
            return Result.error("密码修改失败");
        }
    }

    @Override
    public Result<?> getPermissions(HttpSession session) {
        User current = getCurrentUser(session);
        if (current == null) return Result.error(401, "未登录");

        String role = current.getRole();
        List<Map<String, Object>> permissions = new ArrayList<>();

        switch (role) {
            case "admin":
                permissions.add(createPermission("用户管理", "/admin/users", "menu"));
                permissions.add(createPermission("治疗方案管理", "/treatment/plans", "menu"));
                permissions.add(createPermission("个人中心", "/user/profile", "menu"));
                break;
            case "doctor":
                permissions.add(createPermission("病人管理", "/patient/list", "menu"));
                permissions.add(createPermission("病历管理", "/medical-record/list", "menu"));
                permissions.add(createPermission("治疗方案制定", "/treatment/plans", "menu"));
                permissions.add(createPermission("个人中心", "/user/profile", "menu"));
                break;
            case "nurse":
                permissions.add(createPermission("病人查看", "/patient/view", "menu"));
                permissions.add(createPermission("治疗方案执行", "/treatment/tasks", "menu"));
                permissions.add(createPermission("个人中心", "/user/profile", "menu"));
                break;
            default:
                return Result.error("未知角色");
        }
        return Result.success(permissions);
    }

    private Map<String, Object> createPermission(String name, String path, String type) {
        Map<String, Object> map = new HashMap<>();
        map.put("name", name);
        map.put("path", path);
        map.put("type", type);
        return map;
    }
    
    @Override
    public Result<?> listUsers(String username, String role, Integer status, int page, int size) {
        Map<String, Object> params = new HashMap<>();
        params.put("username", username);
        params.put("role", role);
        params.put("status", status);
        int offset = (page - 1) * size;
        params.put("offset", offset);
        params.put("limit", size);
        
        List<User> list = userMapper.findByCondition(params);
        list.forEach(u -> u.setPassword(null));
        int total = userMapper.countByCondition(params);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        return Result.success(result);
    }

    @Override
    @Transactional
    public Result<?> addUser(User user, String plainPassword) {
        User exist = userMapper.findByUsername(user.getUsername());
        if (exist != null) {
            return Result.error("用户名已存在");
        }
        user.setPassword(passwordEncoder.encode(plainPassword));
        user.setStatus(1);
        user.setCreatTime(new Date());
        user.setUpdateTime(new Date());
        int rows = userMapper.insert(user);
        if (rows > 0) {
            user.setPassword(null);
            return Result.success(user);
        }
        return Result.error("新增用户失败");
    }

    @Override
    @Transactional
    public Result<?> updateUser(User user) {
        User updater = new User();
        updater.setId(user.getId());
        updater.setRealName(user.getRealName());
        updater.setPhone(user.getPhone());
        updater.setDepartment(user.getDepartment());
        updater.setUpdateTime(new Date());
        int rows = userMapper.update(updater);
        return rows > 0 ? Result.success("更新成功") : Result.error("更新失败");
    }

    @Override
    @Transactional
    public Result<?> changeUserRole(Integer userId, String newRole, HttpSession adminSession) {
        User admin = getCurrentUser(adminSession);
        if (admin == null) return Result.error(401, "未登录");
        if (admin.getId().equals(userId)) {
            return Result.error(403, "不能修改自己的角色");
        }
        int rows = userMapper.updateRole(userId, newRole);
        return rows > 0 ? Result.success("角色修改成功") : Result.error("修改失败");
    }

    @Override
    @Transactional
    public Result<?> resetUserPassword(Integer userId) {
        String defaultPassword = "123456";
        String encodedPwd = passwordEncoder.encode(defaultPassword);
        int rows = userMapper.updatePassword(userId, encodedPwd);
        return rows > 0 ? Result.success("密码已重置为 " + defaultPassword) : Result.error("重置失败");
    }

    @Override
    @Transactional
    public Result<?> toggleUserStatus(Integer userId, Integer status) {
        if (status != 0 && status != 1) {
            return Result.error("状态值无效");
        }
        int rows = userMapper.updateStatus(userId, status);
        return rows > 0 ? Result.success("状态更新成功") : Result.error("更新失败");
    }

    @Override
    @Transactional
    public Result<?> deleteUser(Integer userId) {
        int planCount = treatmentPlanMapper.countByDoctorId(userId) + treatmentPlanMapper.countByNurseId(userId);
        if (planCount > 0) {
            return Result.error("该用户关联了治疗方案，无法删除");
        }
        int rows = userMapper.deleteById(userId);
        if (rows > 0) {
            return Result.success("删除成功");
        } else {
            return Result.error("用户不存在或已被删除");
        }
    }

    @Override
    public Result<?> changeUserRole(Integer userId, String newRole) {
        return null;
    }

    // 根据ID查询用户
    @Override
    public User getUserById(Integer id) {
        User user = userMapper.findById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }


	@Override
	public List<User> getDoctorsByDepartment(String department) {
		List<User> doctors = userMapper.findByDepartment(department);
	    doctors.forEach(u -> u.setPassword(null));
	    return doctors;
	}

	
}