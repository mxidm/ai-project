package com.example.devopsagent.agent;

import com.example.devopsagent.common.RiskLevel;
import com.example.devopsagent.dto.AgentAnalyzeRequest;
import com.example.devopsagent.dto.AgentStepResult;
import com.example.devopsagent.util.TextUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class OpsTroubleshootingAgent implements DevOpsAgent {
    public String name() { return "运维排障Agent"; }
    public boolean supports(AgentAnalyzeRequest request) {
        String q = TextUtils.lower(request.getQuestion());
        return request.getServerMetrics() != null || q.contains("linux") || q.contains("服务器") || q.contains("端口") || q.contains("磁盘") || q.contains("进程");
    }
    public AgentStepResult analyze(AgentAnalyzeRequest request) {
        AgentStepResult r = new AgentStepResult(name());
        Map<String, Object> m = request.getServerMetrics();
        r.setSummary("根据服务器状态生成排障路径和可执行命令。");
        double cpu = TextUtils.number(m, "cpuUsedPercent", -1);
        double mem = TextUtils.number(m, "memoryUsedPercent", -1);
        double disk = TextUtils.number(m, "diskUsedPercent", -1);
        double load = TextUtils.number(m, "loadAverage", -1);
        if (cpu >= 80) {
            r.setRiskLevel(RiskLevel.HIGH);
            r.addFinding("CPU 使用率较高：" + cpu + "%");
            r.addSuggestion("检查高 CPU 进程、线程栈和是否存在死循环/频繁 GC。");
            r.addCommand("top -c");
            r.addCommand("ps -eo pid,ppid,cmd,%mem,%cpu --sort=-%cpu | head");
        }
        if (mem >= 85) {
            r.setRiskLevel(RiskLevel.HIGH);
            r.addFinding("内存使用率较高：" + mem + "%");
            r.addSuggestion("检查 Java 堆、缓存、大对象、系统可用内存和 swap。");
            r.addCommand("free -h");
            r.addCommand("jstat -gcutil <pid> 1000 10");
        }
        if (disk >= 90) {
            r.setRiskLevel(RiskLevel.CRITICAL);
            r.addFinding("磁盘使用率过高：" + disk + "%");
            r.addSuggestion("优先清理日志、临时文件、历史包，并检查 deleted 文件占用。");
            r.addCommand("df -h");
            r.addCommand("du -sh /* 2>/dev/null | sort -h");
            r.addCommand("lsof | grep deleted | head");
        }
        if (load >= 4) {
            r.setRiskLevel(RiskLevel.HIGH);
            r.addFinding("系统负载较高：" + load);
            r.addSuggestion("结合 CPU 核数判断是否过载；检查 CPU、IO wait、磁盘和网络等待。");
            r.addCommand("uptime");
            r.addCommand("vmstat 1 5");
        }
        String q = TextUtils.lower(request.getQuestion());
        if (q.contains("端口")) {
            r.addCommand("netstat -tunlp | grep 端口号");
            r.addCommand("lsof -i:端口号");
            r.addSuggestion("Linux 里不要用 Windows 的 findstr，应使用 grep。");
        }
        if (r.getFindings().isEmpty()) {
            r.addFinding("未提供明确服务器异常指标。");
            r.addSuggestion("补充 CPU、内存、磁盘、负载、端口、进程和服务日志。");
            r.addCommand("systemctl status 服务名");
            r.addCommand("journalctl -u 服务名 -n 200 --no-pager");
        }
        return r;
    }
}
