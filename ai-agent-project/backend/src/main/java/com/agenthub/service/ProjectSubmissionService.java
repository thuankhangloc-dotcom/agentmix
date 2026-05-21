package com.agenthub.service;

import com.agenthub.common.PageResult;
import com.agenthub.dto.SubmissionDTO;
import com.agenthub.entity.ProjectSubmission;

public interface ProjectSubmissionService {

    /**
     * 保存或更新提交（草稿/正式提交）
     */
    Long saveOrUpdate(SubmissionDTO dto);

    /**
     * 分页查询列表
     */
    PageResult<ProjectSubmission> page(Integer pageNum, Integer pageSize, String keyword);

    /**
     * 根据ID查询详情
     */
    ProjectSubmission getById(Long id);

    /**
     * 删除
     */
    void delete(Long id);

    /**
     * 统计数据
     */
    Object statistics();
}
