package com.example.devopsagent.dto;

import java.util.Map;

public class AgentAnalyzeRequest {
    private String taskType;
    private String question;
    private String codeSnippet;
    private String sql;
    private String apiInfo;
    private String logText;
    private Map<String, Object> serverMetrics;
    private Map<String, Object> zabbixMetrics;

    public String getTaskType() { return taskType; }
    public void setTaskType(String taskType) { this.taskType = taskType; }
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public String getCodeSnippet() { return codeSnippet; }
    public void setCodeSnippet(String codeSnippet) { this.codeSnippet = codeSnippet; }
    public String getSql() { return sql; }
    public void setSql(String sql) { this.sql = sql; }
    public String getApiInfo() { return apiInfo; }
    public void setApiInfo(String apiInfo) { this.apiInfo = apiInfo; }
    public String getLogText() { return logText; }
    public void setLogText(String logText) { this.logText = logText; }
    public Map<String, Object> getServerMetrics() { return serverMetrics; }
    public void setServerMetrics(Map<String, Object> serverMetrics) { this.serverMetrics = serverMetrics; }
    public Map<String, Object> getZabbixMetrics() { return zabbixMetrics; }
    public void setZabbixMetrics(Map<String, Object> zabbixMetrics) { this.zabbixMetrics = zabbixMetrics; }
}
