package com.example.devopsagent.service;

import com.example.devopsagent.agent.DevOpsAgent;
import com.example.devopsagent.common.RiskLevel;
import com.example.devopsagent.dto.AgentAnalyzeRequest;
import com.example.devopsagent.dto.AgentAnalyzeResponse;
import com.example.devopsagent.dto.AgentStepResult;
import com.example.devopsagent.entity.AgentAnalysisRecord;
import com.example.devopsagent.mapper.AgentAnalysisRecordMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AgentOrchestratorService {
    private final List<DevOpsAgent> agents;
    private final AgentAnalysisRecordMapper recordMapper;
    private final ObjectMapper objectMapper;

    public AgentOrchestratorService(List<DevOpsAgent> agents,
                                    AgentAnalysisRecordMapper recordMapper,
                                    ObjectMapper objectMapper) {
        this.agents = agents;
        this.recordMapper = recordMapper;
        this.objectMapper = objectMapper;
    }

    public AgentAnalyzeResponse analyze(AgentAnalyzeRequest request) {
        if (request.getTaskType() == null || request.getTaskType().trim().isEmpty()) {
            request.setTaskType("AUTO");
        }
        AgentAnalyzeResponse response = new AgentAnalyzeResponse();
        response.setRequestId(UUID.randomUUID().toString().replace("-", ""));
        response.setTaskType(request.getTaskType());
        response.getWorkflow().add("1. 需求理解：识别任务类型、输入上下文和目标结果");
        response.getWorkflow().add("2. 上下文检索：合并代码、SQL、接口、日志、监控和知识库信息");
        response.getWorkflow().add("3. 多Agent分析：按领域拆解给代码/SQL/接口/日志/运维/Zabbix/知识库Agent");
        response.getWorkflow().add("4. 问题归因：汇总风险等级和可能根因");
        response.getWorkflow().add("5. 方案生成：输出可执行排查命令、改造建议和风险校验点");

        RiskLevel maxRisk = RiskLevel.LOW;
        for (DevOpsAgent agent : agents) {
            if (agent.supports(request)) {
                AgentStepResult step = agent.analyze(request);
                response.getAgentResults().add(step);
                maxRisk = RiskLevel.max(maxRisk, step.getRiskLevel());
            }
        }
        if (response.getAgentResults().isEmpty()) {
            for (DevOpsAgent agent : agents) {
                if ("知识库问答Agent".equals(agent.name())) {
                    response.getAgentResults().add(agent.analyze(request));
                    break;
                }
            }
        }
        response.setRiskLevel(maxRisk);
        response.setSummary(buildSummary(response));
        response.setFinalSuggestions(buildFinalSuggestions(response));
        saveRecord(request, response);
        return response;
    }

    private String buildSummary(AgentAnalyzeResponse response) {
        String names = response.getAgentResults().stream().map(AgentStepResult::getAgentName).collect(Collectors.joining("、"));
        return "本次由 " + names + " 参与分析，综合风险等级为 " + response.getRiskLevel() + "。建议按：日志/监控确认现象 -> SQL/接口定位瓶颈 -> 代码和配置修复 -> 回归验证 的顺序处理。";
    }

    private List<String> buildFinalSuggestions(AgentAnalyzeResponse response) {
        List<String> list = new ArrayList<String>();
        list.add("先保留现场：请求参数、完整日志、慢 SQL、EXPLAIN、服务器指标和发生时间。");
        list.add("优先处理 CRITICAL/HIGH 风险项，例如磁盘满、连接池耗尽、OOM、慢 SQL。 ");
        list.add("所有修改都需要补充回归验证：接口返回、SQL耗时、服务日志、Zabbix指标恢复情况。");
        list.add("将本次问题沉淀到知识库，形成可复用的排查手册和自动化规则。");
        return list;
    }

    private void saveRecord(AgentAnalyzeRequest request, AgentAnalyzeResponse response) {
        try {
            AgentAnalysisRecord record = new AgentAnalysisRecord();
            record.setRequestId(response.getRequestId());
            record.setTaskType(response.getTaskType());
            record.setQuestion(request.getQuestion());
            record.setSummary(response.getSummary());
            record.setRiskLevel(String.valueOf(response.getRiskLevel()));
            record.setAgentNames(response.getAgentResults().stream().map(AgentStepResult::getAgentName).collect(Collectors.joining(",")));
            record.setResultJson(objectMapper.writeValueAsString(response));
            record.setCreateTime(LocalDateTime.now());
            recordMapper.insert(record);
        } catch (Exception ignored) {
        }
    }
}
