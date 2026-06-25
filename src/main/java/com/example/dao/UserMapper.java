package com.example.dao;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

public interface UserMapper {
//根据用户名查询用户
    User findByUsername(@Param("username") String username);
    
//根据ID查询用户
    User findById(@Param("id") Integer id);
    
 // 用于获取科室所有医生
    List<User> findByDepartment(@Param("department") String department);
    
    
// 根据角色查询用户列表（用于获取医生、护士列表）
    List<User> findByRole(@Param("role") String role);
    
// 分页查询所有用户（管理员使用）
    List<User> findAll(@Param("offset") int offset, @Param("limit") int limit);
    int countAll();

	int update(User updater);

	int updatePassword(Integer id, String encodedNewPwd);
	
// 分页条件查询用户
	List<User> findByCondition(Map<String, Object> params);
	int countByCondition(Map<String, Object> params);

	// 新增用户
	int insert(User user);

	// 更新角色
	int updateRole(@Param("id") Integer id, @Param("role") String role);

	// 更新状态
	int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

	// 删除用户
	int deleteById(@Param("id") Integer id);

	// 统计总记录数（已有 countAll，可复用）
	// int countAll();
}
