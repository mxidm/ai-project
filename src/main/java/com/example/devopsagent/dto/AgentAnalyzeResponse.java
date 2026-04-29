package com.example.devopsagent.dto;

import com.example.devopsagent.common.RiskLevel;
import java.util.ArrayList;
import java.util.List;

public class AgentAnalyzeResponse {
    private String requestId;
    private String taskType;
    private RiskLevel riskLevel;
    private String summary;
    private List<String> workflow = new ArrayList<String>();
    private List<AgentStepResult> agentResults = new ArrayList<AgentStepResult>();
    private List<String> finalSuggestions = new ArrayList<String>();

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public String getTaskType() { return taskType; }
    public void setTaskType(String taskType) { this.taskType = taskType; }
    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel riskLevel) { this.riskLevel = riskLevel; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public List<String> getWorkflow() { return workflow; }
    public void setWorkflow(List<String> workflow) { this.workflow = workflow; }
    public List<AgentStepResult> getAgentResults() { return agentResults; }
    public void setAgentResults(List<AgentStepResult> agentResults) { this.agentResults = agentResults; }
    public List<String> getFinalSuggestions() { return finalSuggestions; }
    public void setFinalSuggestions(List<String> finalSuggestions) { this.finalSuggestions = finalSuggestions; }
}
