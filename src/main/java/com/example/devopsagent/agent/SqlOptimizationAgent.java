package com.example.devopsagent.agent;

import com.example.devopsagent.common.RiskLevel;
import com.example.devopsagent.dto.AgentAnalyzeRequest;
import com.example.devopsagent.dto.AgentStepResult;
import com.example.devopsagent.util.TextUtils;
import org.springframework.stereotype.Component;

@Component
public class SqlOptimizationAgent implements DevOpsAgent {
    public String name() { return "SQL优化Agent"; }
    public boolean supports(AgentAnalyzeRequest request) {
        String q = TextUtils.lower(request.getQuestion());
        return TextUtils.hasText(request.getSql()) || q.contains("sql") || q.contains("索引") || q.contains("慢查询");
    }
    public AgentStepResult analyze(AgentAnalyzeRequest request) {
        AgentStepResult r = new AgentStepResult(name());
        String sql = TextUtils.lower(request.getSql());
        r.setSummary("对 SQL 写法、索引命中、排序和查询条件进行规则化检查。");

        if (!TextUtils.hasText(sql)) {
            r.addFinding("未提供 SQL，无法做精确优化，只能给出通用排查建议。");
            r.addSuggestion("补充完整 SQL、表结构、索引、数据量和 EXPLAIN 结果。");
            return r;
        }
        if (sql.contains("select *")) {
            r.setRiskLevel(RiskLevel.MEDIUM);
            r.addFinding("存在 select *，可能导致无效字段读取、网络传输增加、覆盖索引失效。");
            r.addSuggestion("按页面/接口实际需要列出字段，避免 select *。");
        }
        if (sql.contains("like") && (sql.contains("'%") || sql.contains("concat('%") || sql.contains("concat(\"%"))) {
            r.setRiskLevel(RiskLevel.HIGH);
            r.addFinding("存在前置百分号模糊匹配，例如 like '%xx%'，普通 BTree 索引通常无法有效命中。");
            r.addSuggestion("优先改为前缀匹配；若必须包含匹配，考虑全文索引、ES、倒排索引或冗余搜索字段。");
        }
        if (sql.contains("date(") || sql.contains("left(") || sql.contains("substr(") || sql.contains("substring(") || sql.contains("ifnull(")) {
            r.setRiskLevel(RiskLevel.HIGH);
            r.addFinding("查询条件里对字段使用函数，可能导致索引失效。");
            r.addSuggestion("把函数计算放到参数侧，例如 create_time >= ? and create_time < ?。");
        }
        if (sql.contains(" or ")) {
            r.setRiskLevel(RiskLevel.MEDIUM);
            r.addFinding("存在 OR 条件，如果两边字段索引不一致，可能导致优化器放弃索引。");
            r.addSuggestion("确认 OR 两侧都有合适索引；必要时拆成 UNION ALL。");
        }
        if (sql.contains("order by") && sql.contains("case when")) {
            r.setRiskLevel(RiskLevel.MEDIUM);
            r.addFinding("ORDER BY CASE WHEN 会增加排序成本，大数据量时可能出现 filesort。");
            r.addSuggestion("若排序规则固定，可考虑增加状态优先级字段、冗余排序字段或在业务层做小结果集排序。");
        }
        if (sql.contains("!=") || sql.contains("<>")) {
            r.addFinding("存在不等于条件，选择性差时索引效果可能不稳定。");
            r.addSuggestion("结合数据分布和 EXPLAIN 判断；状态枚举场景可改为 IN 明确列出目标状态。");
        }
        r.addCommand("EXPLAIN " + request.getSql());
        r.addCommand("SHOW INDEX FROM 表名;");
        r.addCommand("SHOW VARIABLES LIKE 'slow_query_log';");
        if (r.getFindings().isEmpty()) {
            r.addFinding("未发现明显 SQL 规则风险。");
            r.addSuggestion("继续结合 EXPLAIN、执行耗时、数据量和索引基数判断。");
        }
        return r;
    }
}
