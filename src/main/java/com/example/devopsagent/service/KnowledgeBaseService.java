package com.example.devopsagent.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.devopsagent.entity.AgentKnowledgeDoc;
import com.example.devopsagent.mapper.AgentKnowledgeDocMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class KnowledgeBaseService {
    private final AgentKnowledgeDocMapper mapper;

    public KnowledgeBaseService(AgentKnowledgeDocMapper mapper) {
        this.mapper = mapper;
    }

    public List<String> search(String keyword) {
        List<String> result = new ArrayList<String>();
        if (keyword == null) keyword = "";
        QueryWrapper<AgentKnowledgeDoc> qw = new QueryWrapper<AgentKnowledgeDoc>()
                .like("title", keyword).or().like("content", keyword).or().like("tags", keyword)
                .last("limit 5");
        List<AgentKnowledgeDoc> docs = mapper.selectList(qw);
        for (AgentKnowledgeDoc doc : docs) {
            result.add("【" + doc.getCategory() + "】" + doc.getTitle() + "：" + doc.getContent());
        }
        return result;
    }
}
