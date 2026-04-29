package com.example.devopsagent.agent;

import com.example.devopsagent.dto.AgentAnalyzeRequest;
import com.example.devopsagent.dto.AgentStepResult;

public interface DevOpsAgent {
    String name();
    boolean supports(AgentAnalyzeRequest request);
    AgentStepResult analyze(AgentAnalyzeRequest request);
}
