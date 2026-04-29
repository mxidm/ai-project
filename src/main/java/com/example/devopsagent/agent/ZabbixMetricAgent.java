package com.example.devopsagent.agent;

import com.example.devopsagent.common.RiskLevel;
import com.example.devopsagent.dto.AgentAnalyzeRequest;
import com.example.devopsagent.dto.AgentStepResult;
import com.example.devopsagent.util.TextUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ZabbixMetricAgent implements DevOpsAgent {
    public String name() { return "Zabbix监控Agent"; }
    public boolean supports(AgentAnalyzeRequest request) {
        String q = TextUtils.lower(request.getQuestion());
        return request.getZabbixMetrics() != null || q.contains("zabbix") || q.contains("监控指标");
    }
    public AgentStepResult analyze(AgentAnalyzeRequest request) {
        AgentStepResult r = new AgentStepResult(name());
        Map<String, Object> m = request.getZabbixMetrics();
        r.setSummary("根据 Zabbix 指标判断服务器异常方向。");
        double idle = TextUtils.number(m, "cpuIdle", -1);
        double memory = TextUtils.number(m, "memoryUsedPercent", -1);
        double disk = TextUtils.number(m, "diskUsedPercent", -1);
        double netIn = TextUtils.number(m, "netInMbps", -1);
        double netOut = TextUtils.number(m, "netOutMbps", -1);
        if (idle >= 0 && idle <= 10) {
            r.setRiskLevel(RiskLevel.HIGH);
            r.addFinding("Zabbix 显示 CPU idle 很低：" + idle + "% ，说明 CPU 繁忙。");
            r.addSuggestion("关联 top、进程 CPU、Java 线程栈和 GC 指标确认原因。");
        }
        if (memory >= 90) {
            r.setRiskLevel(RiskLevel.HIGH);
            r.addFinding("Zabbix 显示内存使用率过高：" + memory + "%。");
            r.addSuggestion("结合应用堆内存、缓存、连接池和系统 page cache 判断。");
        }
        if (disk >= 90) {
            r.setRiskLevel(RiskLevel.CRITICAL);
            r.addFinding("Zabbix 显示磁盘使用率过高：" + disk + "%。");
            r.addSuggestion("磁盘满会导致日志写入失败、MySQL异常、临时文件创建失败，应优先处理。");
        }
        if (netIn > 0 || netOut > 0) {
            r.addFinding("网络入口/出口流量：in=" + netIn + "Mbps, out=" + netOut + "Mbps。");
            r.addSuggestion("如流量突增，结合 nginx access log、接口 QPS 和下游调用排查。");
        }
        if (r.getFindings().isEmpty()) {
            r.addFinding("未提供足够 Zabbix 指标。");
            r.addSuggestion("建议补充 cpuIdle、cpuUser、cpuSystem、memoryUsedPercent、diskUsedPercent、netInMbps、netOutMbps。");
        }
        return r;
    }
}
