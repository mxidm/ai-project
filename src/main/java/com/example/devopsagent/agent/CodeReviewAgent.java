package com.example.devopsagent.agent;

import com.example.devopsagent.common.RiskLevel;
import com.example.devopsagent.dto.AgentAnalyzeRequest;
import com.example.devopsagent.dto.AgentStepResult;
import com.example.devopsagent.util.TextUtils;
import org.springframework.stereotype.Component;

@Component
public class CodeReviewAgent implements DevOpsAgent {
    public String name() { return "代码审查Agent"; }
    public boolean supports(AgentAnalyzeRequest request) {
        String q = TextUtils.lower(request.getQuestion());
        return TextUtils.hasText(request.getCodeSnippet()) || q.contains("代码") || q.contains("mybatis") || q.contains("java");
    }
    public AgentStepResult analyze(AgentAnalyzeRequest request) {
        AgentStepResult r = new AgentStepResult(name());
        String code = TextUtils.lower(request.getCodeSnippet());
        r.setSummary("对代码片段进行安全性、可维护性和线上风险检查。");
        if (!TextUtils.hasText(code)) {
            r.addFinding("未提供代码片段。");
            r.addSuggestion("补充 Controller、Service、Mapper XML 或异常堆栈对应代码。");
            return r;
        }
        if (code.contains("select *")) {
            r.setRiskLevel(RiskLevel.MEDIUM);
            r.addFinding("代码中存在 select *，不利于接口性能和字段变更控制。");
            r.addSuggestion("Mapper 中明确返回字段，并映射到 VO/DTO。");
        }
        if (code.contains("@transactional") && code.contains("catch") && !code.contains("throw")) {
            r.setRiskLevel(RiskLevel.HIGH);
            r.addFinding("事务方法中 catch 后未重新抛出异常，可能导致事务不回滚。");
            r.addSuggestion("catch 后抛出 RuntimeException，或手动 TransactionAspectSupport.currentTransactionStatus().setRollbackOnly()。");
        }
        if (code.contains("new fixedthreadpool") || code.contains("executors.newfixedthreadpool")) {
            r.setRiskLevel(RiskLevel.MEDIUM);
            r.addFinding("线程池使用 Executors 创建，队列可能无界，任务堆积时有 OOM 风险。");
            r.addSuggestion("使用 ThreadPoolExecutor 明确 core/max/queue/rejectPolicy/threadFactory。");
        }
        if (code.contains("system.out.println")) {
            r.addFinding("存在 System.out.println，不利于线上日志检索和级别控制。");
            r.addSuggestion("替换为 slf4j logger，并打印 requestId/业务主键。");
        }
        if (code.contains("like concat('%'")) {
            r.setRiskLevel(RiskLevel.HIGH);
            r.addFinding("MyBatis 中存在前置模糊查询，可能导致索引失效。");
            r.addSuggestion("根据业务改造为精确匹配、前缀匹配或独立搜索能力。");
        }
        if (r.getFindings().isEmpty()) {
            r.addFinding("未发现明显代码风险。");
            r.addSuggestion("继续补充上下游调用、事务范围和并发量，以便更准确审查。");
        }
        return r;
    }
}
