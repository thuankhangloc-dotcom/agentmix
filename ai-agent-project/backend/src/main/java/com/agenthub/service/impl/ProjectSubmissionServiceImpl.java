package com.agenthub.service.impl;

import com.agenthub.common.PageResult;
import com.agenthub.dto.SubmissionDTO;
import com.agenthub.entity.ProjectSubmission;
import com.agenthub.mapper.ProjectSubmissionMapper;
import com.agenthub.service.ProjectSubmissionService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProjectSubmissionServiceImpl implements ProjectSubmissionService {

    private final ProjectSubmissionMapper mapper;

    @Override
    public Long saveOrUpdate(SubmissionDTO dto) {
        ProjectSubmission entity = toEntity(dto);

        // 计算字数
        if (StringUtils.hasText(dto.getContent())) {
            entity.setWordCount(dto.getContent().length());
        }

        if (dto.getId() != null) {
            mapper.updateById(entity);
        } else {
            mapper.insert(entity);
        }
        return entity.getId();
    }

    @Override
    public PageResult<ProjectSubmission> page(Integer pageNum, Integer pageSize, String keyword) {
        LambdaQueryWrapper<ProjectSubmission> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(ProjectSubmission::getProjectName, keyword)
                   .or().like(ProjectSubmission::getPainPoint, keyword)
                   .or().like(ProjectSubmission::getCoreLogic, keyword);
        }
        wrapper.orderByDesc(ProjectSubmission::getCreateTime);

        IPage<ProjectSubmission> result = mapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(result.getTotal(), result.getRecords());
    }

    @Override
    public ProjectSubmission getById(Long id) {
        return mapper.selectById(id);
    }

    @Override
    public void delete(Long id) {
        mapper.deleteById(id);
    }

    @Override
    public Object statistics() {
        LambdaQueryWrapper<ProjectSubmission> total = new LambdaQueryWrapper<>();
        LambdaQueryWrapper<ProjectSubmission> submitted = new LambdaQueryWrapper<ProjectSubmission>()
                .eq(ProjectSubmission::getStatus, 2);
        LambdaQueryWrapper<ProjectSubmission> draft = new LambdaQueryWrapper<ProjectSubmission>()
                .eq(ProjectSubmission::getStatus, 1);

        Map<String, Object> stats = new HashMap<>();
        stats.put("total", mapper.selectCount(total));
        stats.put("submitted", mapper.selectCount(submitted));
        stats.put("draft", mapper.selectCount(draft));
        return stats;
    }

    private ProjectSubmission toEntity(SubmissionDTO dto) {
        ProjectSubmission entity = new ProjectSubmission();
        entity.setId(dto.getId());
        entity.setProjectName(dto.getProjectName());
        entity.setPainPoint(dto.getPainPoint());
        entity.setCoreLogic(dto.getCoreLogic());
        entity.setAgentType(dto.getAgentType());
        entity.setTokenUsage(dto.getTokenUsage());
        entity.setTeamSize(dto.getTeamSize());
        entity.setEfficiency(dto.getEfficiency());
        entity.setContent(dto.getContent());
        entity.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        return entity;
    }
}
