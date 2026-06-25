package com.example.dao;

import java.util.Date;

public class Command {
    private Integer id;
    private String keyword;
    private String intent;          // navigate, fetch_patient_overview, fetch_tasks, open_patient, search_and_open_patient, logout
    private String target;          // 路由地址，仅 intent=navigate 时使用
    private String params;          // JSON 格式附加参数
    private String response;        // 助手回复文案
    private String role;            // doctor, nurse, admin
    private Integer priority;       // 越小越优先
    private Integer isActive;       // 1启用，0禁用
    private Integer usageCount;
    private Date createTime;
    private Date updateTime;

    // 无参构造
    public Command() {}

    // Getter / Setter
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }

    public String getIntent() { return intent; }
    public void setIntent(String intent) { this.intent = intent; }

    public String getTarget() { return target; }
    public void setTarget(String target) { this.target = target; }

    public String getParams() { return params; }
    public void setParams(String params) { this.params = params; }

    public String getResponse() { return response; }
    public void setResponse(String response) { this.response = response; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Integer getPriority() { return priority; }
    public void setPriority(Integer priority) { this.priority = priority; }

    public Integer getIsActive() { return isActive; }
    public void setIsActive(Integer isActive) { this.isActive = isActive; }

    public Integer getUsageCount() { return usageCount; }
    public void setUsageCount(Integer usageCount) { this.usageCount = usageCount; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
}