package com.example.dao;

import java.util.Date;

public class User {
	 private Integer id;
	    private String username;
	    private String realName;
	    private String password;
	    private String role;      // admin, doctor, nurse
	    private String phone;
	    private String department;
	    private Integer status;   // 1启用，0禁用
	    private Date creatTime;
	    private Date updateTime;
	    private String gender;      
	    private Date birthDate; 
	 // User.java 新增属性
	    private String avatar; // 头像URL

	    
	    // 无参构造方法（MyBatis 需要）
	    public User() {}

	    // 全参构造方法
	    public User(Integer id, String username, String realName, String password, String role,
	                String phone, String department, Integer status, Date creatTime, Date updateTime) {
	        this.id = id;
	        this.username = username;
	        this.realName = realName;
	        this.password = password;
	        this.role = role;
	        this.phone = phone;
	        this.department = department;
	        this.status = status;
	        this.creatTime = creatTime;
	        this.updateTime = updateTime;
	    }

	    // Getter 和 Setter
	    public Integer getId() {return id; }
	    public void setId(Integer id) {this.id = id;}

	    public String getUsername() {return username; }
	    public void setUsername(String username) {this.username = username; }

	    public String getRealName() {return realName;}
	    public void setRealName(String realName) {this.realName = realName; }

	    public String getPassword() {return password;}
	    public void setPassword(String password) { this.password = password;}

	    public String getRole() {return role; }
	    public void setRole(String role) {this.role = role; }

	    public String getPhone() {return phone;}
	    public void setPhone(String phone) { this.phone = phone;}
	    
	    public String getDepartment() { return department;}
	    public void setDepartment(String department) { this.department = department; }

	    public Integer getStatus() { return status; }
	    public void setStatus(Integer status) { this.status = status;}
	    
	    public Date getCreatTime() {return creatTime;}
	    public void setCreatTime(Date creatTime) {this.creatTime = creatTime;}

	    public Date getUpdateTime() { return updateTime; }
	    public void setUpdateTime(Date updateTime) {this.updateTime = updateTime; }
	    
	    public String getGender() {return gender;}
		public void setGender(String gender) {this.gender = gender;}

		public Date getBirthDate() {return birthDate;}
		public void setBirthDate(Date birthDate) {this.birthDate = birthDate;}
	 
	    public String getAvatar() { return avatar; }
	    public void setAvatar(String avatar) { this.avatar = avatar; }
	    // 重写 toString() 便于日志输出
	    @Override
	    public String toString() {
	        return "User{" +
	                "id=" + id +
	                ", username='" + username + '\'' +
	                ", realName='" + realName + '\'' +
	                ", role='" + role + '\'' +
	                ", phone='" + phone + '\'' +
	                ", department='" + department + '\'' +
	                ", status=" + status +
	                ", creatTime=" + creatTime +
	                ", updateTime=" + updateTime +
	                '}';
	    }

		
}
