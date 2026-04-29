package com.example.devopsagent.agent;

import com.example.devopsagent.common.RiskLevel;
import com.example.devopsagent.dto.AgentAnalyzeRequest;
import com.example.devopsagent.dto.AgentStepResult;
import com.example.devopsagent.util.TextUtils;
import org.springframework.stereotype.Component;

@Component
public class LogAnalysisAgent implements DevOpsAgent {
    public String name() { return "日志分析Agent"; }
    public boolean supports(AgentAnalyzeRequest request) {
        String q = TextUtils.lower(request.getQuestion());
        return TextUtils.hasText(request.getLogText()) || q.contains("日志") || q.contains("异常") || q.contains("报错");
    }
    public AgentStepResult analyze(AgentAnalyzeRequest request) {
        AgentStepResult r = new AgentStepResult(name());
        String log = TextUtils.lower(request.getLogText());
        r.setSummary("从异常日志中识别错误类型、根因方向和排查路径。");
        if (!TextUtils.hasText(log)) {
            r.addFinding("未提供日志文本。");
            r.addSuggestion("补充完整异常堆栈、请求参数、接口路径和发生时间。");
            return r;
        }
        if (log.contains("nullpointerexception")) {
            r.setRiskLevel(RiskLevel.HIGH);
            r.addFinding("发现 NullPointerException，通常是对象、集合、配置或依赖返回为空。");
            r.addSuggestion("定位堆栈第一处业务代码行，补充判空、默认值或前置校验。");
        }
        if (log.contains("sqlsyntaxerrorexception") || log.contains("bad sql grammar")) {
            r.setRiskLevel(RiskLevel.HIGH);
            r.addFinding("发现 SQL 语法错误或 MyBatis SQL 拼接错误。");
            r.addSuggestion("打印最终 SQL 和参数，检查 XML 动态标签、字段名、关键字、逗号和引号。");
        }
        if (log.contains("connection timeout") || log.contains("hikaripool")) {
            r.setRiskLevel(RiskLevel.CRITICAL);
            r.addFinding("发现数据库连接池超时，可能是连接池耗尽、慢 SQL、事务未释放或数据库不可达。");
            r.addSuggestion("检查慢 SQL、连接池 active/idle、数据库连接数、事务边界和网络连通性。");
            r.addCommand("SHOW PROCESSLIST;");
        }
        if (log.contains("connect timed out") || log.contains("read timed out") || log.contains("timeout")) {
            r.setRiskLevel(RiskLevel.HIGH);
            r.addFinding("发现超时异常，可能是下游服务慢、网络不通、线程池拥塞或接口阻塞。");
            r.addSuggestion("按调用链排查：入口接口耗时 -> 下游接口耗时 -> DB耗时 -> 线程池队列。");
        }
        if (log.contains("outofmemoryerror")) {
            r.setRiskLevel(RiskLevel.CRITICAL);
            r.addFinding("发现 OOM，服务可能存在内存泄漏、大对象加载或堆配置不足。");
            r.addSuggestion("保留 heap dump，使用 MAT/Arthas 分析大对象和 GC 情况。");
            r.addCommand("jmap -dump:format=b,file=/tmp/heap.hprof <pid>");
        }
        if (r.getFindings().isEmpty()) {
            r.addFinding("未识别到常见异常关键字。");
            r.addSuggestion("建议补充完整堆栈，尤其是 Caused by 和第一行业务代码。");
        }
        return r;
    }
}
