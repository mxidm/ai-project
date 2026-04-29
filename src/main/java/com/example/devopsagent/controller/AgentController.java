package com.example.devopsagent.controller;

import com.example.devopsagent.common.ApiResult;
import com.example.devopsagent.dto.AgentAnalyzeRequest;
import com.example.devopsagent.dto.AgentAnalyzeResponse;
import com.example.devopsagent.service.AgentOrchestratorService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AgentController {
    private final AgentOrchestratorService orchestratorService;

    public AgentController(AgentOrchestratorService orchestratorService) {
        this.orchestratorService = orchestratorService;
    }

    @GetMapping("/health")
    public ApiResult<Map<String, Object>> health() {
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("status", "UP");
        map.put("name", "DevOps Agent Platform");
        return ApiResult.ok(map);
    }

    @PostMapping("/agent/analyze")
    public ApiResult<AgentAnalyzeResponse> analyze(@RequestBody AgentAnalyzeRequest request) {
        return ApiResult.ok(orchestratorService.analyze(request));
    }

    @PostMapping("/agent/sql")
    public ApiResult<AgentAnalyzeResponse> sql(@RequestBody AgentAnalyzeRequest request) {
        request.setTaskType("SQL_OPTIMIZE");
        return ApiResult.ok(orchestratorService.analyze(request));
    }

    @PostMapping("/agent/log")
    public ApiResult<AgentAnalyzeResponse> log(@RequestBody AgentAnalyzeRequest request) {
        request.setTaskType("LOG_ANALYSIS");
        return ApiResult.ok(orchestratorService.analyze(request));
    }

    @PostMapping("/agent/ops")
    public ApiResult<AgentAnalyzeResponse> ops(@RequestBody AgentAnalyzeRequest request) {
        request.setTaskType("OPS_TROUBLESHOOTING");
        return ApiResult.ok(orchestratorService.analyze(request));
    }
}
