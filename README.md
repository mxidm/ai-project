# DevOps Agent Platform

企业级研发智能体平台示例项目，面向研发、测试、运维全流程提供智能化辅助能力。

## 已包含能力

- 多 Agent 协同编排：需求理解、上下文检索、问题归因、方案生成、风险校验、结果反馈
- 代码审查 Agent：识别危险写法、硬编码、事务/异常处理风险
- SQL 优化 Agent：识别慢 SQL、索引风险、`select *`、`like '%xx%'`、函数索引失效等
- 接口联调 Agent：分析 404/405/415/500、JSON/form-data、超时、鉴权等常见问题
- 日志分析 Agent：从异常日志中提取错误类型、根因方向、排查路径
- 运维排障 Agent：根据服务器 CPU/内存/磁盘/端口/进程状态生成排查命令
- Zabbix 指标 Agent：根据 CPU、内存、磁盘、网络等指标辅助判断异常原因
- 知识库问答 Agent：内置简单知识库检索，可扩展为向量库/RAG
- 简单 Web 页面：`http://localhost:8080/`

## 技术栈

- JDK 8
- Spring Boot 2.7.18
- MyBatis-Plus
- H2 内存数据库，方便直接启动
- 可切换 MySQL，见 `application-mysql.yml`

## 启动

```bash
mvn clean package
java -jar target/devops-agent-platform-1.0.0.jar
```

浏览器打开：

```text
http://localhost:8080/
```

## 测试接口

### 1. 多 Agent 自动分析

```bash
curl -X POST http://localhost:8080/api/agent/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "taskType":"AUTO",
    "question":"接口一直收不到返回，日志里有 SQL 慢查询和服务器磁盘告警",
    "codeSnippet":"select * from institution_file_event where deal_user like concat(''%'',#{dealUser},''%'')",
    "sql":"select * from institution_file_event where deal_user like concat(''%'',#{dealUser},''%'') and approval_status != ''4''",
    "logText":"java.sql.SQLTransientConnectionException: HikariPool connection timeout",
    "serverMetrics":{"cpuUsedPercent":82,"memoryUsedPercent":91,"diskUsedPercent":96,"loadAverage":8.5},
    "zabbixMetrics":{"cpuIdle":5,"memoryUsedPercent":92,"diskUsedPercent":96}
  }'
```

### 2. 只跑 SQL Agent

```bash
curl -X POST http://localhost:8080/api/agent/sql \
  -H "Content-Type: application/json" \
  -d '{"sql":"select * from user where date(create_time)=curdate() and name like ''%张三%''"}'
```

### 3. 健康检查

```bash
curl http://localhost:8080/api/health
```

## 数据库说明

项目默认使用 H2，启动会自动执行 `schema.sql` 和 `data.sql`。

如需切换 MySQL：

```bash
java -jar target/devops-agent-platform-1.0.0.jar --spring.profiles.active=mysql
```

然后修改 `src/main/resources/application-mysql.yml` 中的账号密码。

## 后续扩展建议

1. 接入真实 LLM：实现 `LlmClient`，替换 `RuleBasedLlmClient`。
2. 接入向量库：把 `KnowledgeBaseService` 替换为 Chroma、pgvector、Milvus 或 Elasticsearch。
3. 接入 GitLab/GitHub：把 Merge Request diff 传给 `CodeReviewAgent`。
4. 接入 Zabbix API：定时拉取 host metrics，传给 `ZabbixMetricAgent`。
5. 接入工单系统：将 `AgentAnalysisRecord` 和审批流/运维工单关联。
