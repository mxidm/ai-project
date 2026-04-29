package com.example.devopsagent.agent;

import com.example.devopsagent.dto.AgentAnalyzeRequest;
import com.example.devopsagent.dto.AgentStepResult;
import com.example.devopsagent.service.KnowledgeBaseService;
import com.example.devopsagent.util.TextUtils;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class KnowledgeQaAgent implements DevOpsAgent {
    private final KnowledgeBaseService knowledgeBaseService;
    public KnowledgeQaAgent(KnowledgeBaseService knowledgeBaseService) {
        this.knowledgeBaseService = knowledgeBaseService;
    }
    public String name() { return "知识库问答Agent"; }
    public boolean supports(AgentAnalyzeRequest request) {
        String q = TextUtils.lower(request.getQuestion());
        return q.contains("怎么") || q.contains("为什么") || q.contains("知识库") || q.contains("说明") || q.contains("排查");
    }
    public AgentStepResult analyze(AgentAnalyzeRequest request) {
        AgentStepResult r = new AgentStepResult(name());
        r.setSummary("从内部知识库检索相关经验和处理手册。");
        List<String> docs = knowledgeBaseService.search(request.getQuestion());
        if (docs.isEmpty()) {
            r.addFinding("知识库未命中明确文档。");
            r.addSuggestion("可把历史问题、审批流表单引擎经验、Zabbix排障手册沉淀到知识库。");
        } else {
            for (String doc : docs) r.addFinding(doc);
            r.addSuggestion("优先复用知识库方案，再结合当前日志、SQL、监控指标做二次校验。");
        }
        return r;
    }
}
