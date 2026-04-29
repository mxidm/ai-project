INSERT INTO agent_knowledge_doc(title, category, content, tags) VALUES
('MyBatis like 查询索引风险', 'SQL优化', 'like "%xx%" 通常无法有效使用普通 BTree 索引。可考虑前缀匹配、全文索引、倒排索引、冗余检索字段或改造业务查询条件。', 'mysql,mybatis,index'),
('接口 415 排查', '接口联调', 'HTTP 415 一般是 Content-Type 不匹配。JSON 请求应使用 application/json，文件上传应使用 multipart/form-data。Spring Controller 的 consumes 配置也需要匹配。', 'api,http,spring'),
('Linux 磁盘满排查', '运维排障', '磁盘使用率接近 100% 时，优先使用 df -h 查看分区，du -sh /* 排查大目录，lsof | grep deleted 查找已删除但仍被进程占用的文件。', 'linux,disk'),
('Zabbix CPU 指标说明', 'Zabbix监控', 'cpuUser 表示用户态 CPU 使用，cpuSystem 表示系统态 CPU 使用，cpuIdle 表示空闲 CPU。cpuIdle 过低且 load 过高通常说明 CPU 繁忙。', 'zabbix,cpu');
