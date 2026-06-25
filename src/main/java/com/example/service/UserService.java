package com.example.service;

import com.example.common.Result;
import com.example.dao.User;

import java.util.List;

import javax.servlet.http.HttpSession;

public interface UserService {
	
	//登录认证
    Result<?> login(String username, String password, HttpSession session);
    
    //退出登录
    Result<?> logout(HttpSession session);
    
    //获取当前登录用户
    User getCurrentUser(HttpSession session);
    
    // 获取所有医生列表（仅返回基础信息，不包含密码）
    List<User> getDoctors();
    
    // 获取所有护士列表
    List<User> getNurses();
    
 // 获取所有科室医生（仅返回基础信息）
    List<User> getDoctorsByDepartment(String department);
    
    // 管理员：分页获取所有用户
    Result<?> getAllUsers(int page, int size);
    Result<?> listUsers(String username, String realName, Integer userId, String role, Integer status, int page, int size);

    // 管理员：获取当前用户的个人信息
	User getCurrentUserProfile(HttpSession session);

	//修改当前用户的个人信息
	Result<?> updateUserProfile(User updateInfo, HttpSession session);
	void updateAvatar(Integer userId, String avatarUrl);

	//修改当前用户密码
	Result<?> changePassword(String oldPassword, String newPassword, HttpSession session);

	//查看用户权限
	Result<?> getPermissions(HttpSession session);
	
	// 条件分页查询用户（管理员）
	Result<?> listUsers(String username, String role, Integer status, int page, int size);

	// 新增用户（管理员）
	Result<?> addUser(User user, String plainPassword);

	// 修改用户信息（管理员）
	Result<?> updateUser(User user);

	// 修改用户角色（管理员）
	Result<?> changeUserRole(Integer userId, String newRole, HttpSession adminSession);

	// 重置用户密码（管理员）
	Result<?> resetUserPassword(Integer userId);

	// 启用/禁用用户
	Result<?> toggleUserStatus(Integer userId, Integer status);

	// 删除用户（需检查关联数据）
	Result<?> deleteUser(Integer userId);

	Result<?> changeUserRole(Integer userId, String newRole);
	User getUserById(Integer id);
}
