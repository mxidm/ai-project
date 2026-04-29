package com.example.devopsagent.agent;

import com.example.devopsagent.common.RiskLevel;
import com.example.devopsagent.dto.AgentAnalyzeRequest;
import com.example.devopsagent.dto.AgentStepResult;
import com.example.devopsagent.util.TextUtils;
import org.springframework.stereotype.Component;

@Component
public class ApiDebugAgent implements DevOpsAgent {
    public String name() { return "接口联调Agent"; }
    public boolean supports(AgentAnalyzeRequest request) {
        String q = TextUtils.lower(request.getQuestion() + " " + request.getApiInfo());
        return TextUtils.hasText(request.getApiInfo()) || q.contains("接口") || q.contains("apifox") || q.contains("http") || q.contains("收不到返回");
    }
    public AgentStepResult analyze(AgentAnalyzeRequest request) {
        AgentStepResult r = new AgentStepResult(name());
        String text = TextUtils.lower(request.getQuestion() + " " + request.getApiInfo() + " " + request.getLogText());
        r.setSummary("生成接口联调排查路径，覆盖请求、网关、后端、数据库和响应返回。");
        if (text.contains("415") || text.contains("unsupported media type")) {
            r.setRiskLevel(RiskLevel.HIGH);
            r.addFinding("疑似 Content-Type 不匹配。");
            r.addSuggestion("JSON 用 application/json；文件上传用 multipart/form-data；检查 Controller consumes。");
        }
        if (text.contains("404")) {
            r.setRiskLevel(RiskLevel.MEDIUM);
            r.addFinding("接口路径未匹配，可能是上下文路径、网关路由、请求方法或路径写错。");
            r.addSuggestion("核对 server.servlet.context-path、Controller @RequestMapping、网关转发路径。");
        }
        if (text.contains("405")) {
            r.setRiskLevel(RiskLevel.MEDIUM);
            r.addFinding("请求方法不匹配，例如接口只支持 POST 但客户端用了 GET。");
            r.addSuggestion("核对 @GetMapping/@PostMapping 与 Apifox 请求方法。");
        }
        if (text.contains("收不到返回") || text.contains("一直转") || text.contains("timeout")) {
            r.setRiskLevel(RiskLevel.HIGH);
            r.addFinding("请求已到后端但客户端收不到返回，常见原因是接口阻塞、下游超时、响应流未关闭、网关超时或前端等待格式不匹配。");
            r.addSuggestion("在入口、Service、Mapper、外部调用前后打印耗时日志，定位卡在哪一层。");
            r.addCommand("curl -v -X POST '接口地址' -H 'Content-Type: application/json' -d '{}' ");
        }
        if (text.contains("401") || text.contains("403")) {
            r.setRiskLevel(RiskLevel.MEDIUM);
            r.addFinding("疑似鉴权或权限问题。");
            r.addSuggestion("检查 token、网关鉴权、登录态、权限注解和用户角色资源绑定。");
        }
        if (r.getFindings().isEmpty()) {
            r.addFinding("未识别到明确 HTTP 错误码，按通用链路排查。");
            r.addSuggestion("先确认请求是否到达服务端，再确认服务端是否正常写出响应，最后检查网关/客户端超时。");
        }
        return r;
    }
}
