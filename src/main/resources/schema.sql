DROP TABLE IF EXISTS agent_analysis_record;
DROP TABLE IF EXISTS agent_knowledge_doc;

CREATE TABLE agent_analysis_record (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  request_id VARCHAR(64) NOT NULL COMMENT '请求ID',
  task_type VARCHAR(50) NOT NULL COMMENT '任务类型',
  question VARCHAR(2000) COMMENT '用户问题',
  summary VARCHAR(2000) COMMENT '分析摘要',
  risk_level VARCHAR(20) COMMENT '风险等级：LOW/MEDIUM/HIGH/CRITICAL',
  agent_names VARCHAR(500) COMMENT '参与Agent名称，逗号分隔',
  result_json CLOB COMMENT '完整分析结果JSON',
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_request_id (request_id),
  KEY idx_task_type (task_type)
) COMMENT='Agent分析记录表';

CREATE TABLE agent_knowledge_doc (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  title VARCHAR(200) NOT NULL COMMENT '知识标题',
  category VARCHAR(100) NOT NULL COMMENT '知识分类',
  content CLOB NOT NULL COMMENT '知识内容',
  tags VARCHAR(500) COMMENT '标签',
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_category (category)
) COMMENT='知识库文档表';
