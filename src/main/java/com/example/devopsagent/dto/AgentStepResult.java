package com.example.devopsagent.dto;

import com.example.devopsagent.common.RiskLevel;
import java.util.ArrayList;
import java.util.List;

public class AgentStepResult {
    private String agentName;
    private RiskLevel riskLevel = RiskLevel.LOW;
    private String summary;
    private List<String> findings = new ArrayList<String>();
    private List<String> suggestions = new ArrayList<String>();
    private List<String> commands = new ArrayList<String>();

    public AgentStepResult() {}
    public AgentStepResult(String agentName) { this.agentName = agentName; }

    public void addFinding(String finding) { this.findings.add(finding); }
    public void addSuggestion(String suggestion) { this.suggestions.add(suggestion); }
    public void addCommand(String command) { this.commands.add(command); }

    public String getAgentName() { return agentName; }
    public void setAgentName(String agentName) { this.agentName = agentName; }
    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel riskLevel) { this.riskLevel = riskLevel; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public List<String> getFindings() { return findings; }
    public void setFindings(List<String> findings) { this.findings = findings; }
    public List<String> getSuggestions() { return suggestions; }
    public void setSuggestions(List<String> suggestions) { this.suggestions = suggestions; }
    public List<String> getCommands() { return commands; }
    public void setCommands(List<String> commands) { this.commands = commands; }
}
