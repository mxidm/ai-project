# 架构说明

```text
用户问题/上下文
   |
   v
AgentOrchestratorService
   |
   +-- CodeReviewAgent
   +-- SqlOptimizationAgent
   +-- ApiDebugAgent
   +-- LogAnalysisAgent
   +-- OpsTroubleshootingAgent
   +-- ZabbixMetricAgent
   +-- KnowledgeQaAgent
   |
   v
统一结果 AgentAnalyzeResponse
   |
   v
agent_analysis_record 落库
```

## 核心流程

1. 需求理解：根据 taskType、question 和上下文判断任务类型。
2. 上下文检索：读取代码、SQL、日志、服务器指标、Zabbix 指标、知识库。
3. 多 Agent 分析：每个 Agent 只处理自己擅长的领域。
4. 风险合并：按 LOW/MEDIUM/HIGH/CRITICAL 取最高风险。
5. 输出方案：包含问题发现、修复建议、排查命令和最终建议。

## 可扩展点

- 新增 Agent：实现 `DevOpsAgent` 接口并加 `@Component`。
- 接入真实大模型：在 Agent 内部调用 LLM 或新增统一 LLM 服务。
- 接入 RAG：替换 `KnowledgeBaseService`。
- 接入 Zabbix：新增 Zabbix API Client，把指标传给 `ZabbixMetricAgent`。
