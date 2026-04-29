# 接口示例

## 多 Agent 分析

POST `/api/agent/analyze`

```json
{
  "taskType": "AUTO",
  "question": "接口一直收不到返回，日志里有 SQL 慢查询和服务器磁盘告警",
  "codeSnippet": "select * from institution_file_event where deal_user like concat('%',#{dealUser},'%')",
  "sql": "select * from institution_file_event where deal_user like concat('%',#{dealUser},'%') and approval_status != '4'",
  "apiInfo": "POST /api/file/page",
  "logText": "java.sql.SQLTransientConnectionException: HikariPool connection timeout",
  "serverMetrics": {
    "cpuUsedPercent": 82,
    "memoryUsedPercent": 91,
    "diskUsedPercent": 96,
    "loadAverage": 8.5
  },
  "zabbixMetrics": {
    "cpuIdle": 5,
    "memoryUsedPercent": 92,
    "diskUsedPercent": 96
  }
}
```
