package com.agenthub.controller;

import com.agenthub.common.PageResult;
import com.agenthub.common.Result;
import com.agenthub.dto.SubmissionDTO;
import com.agenthub.entity.ProjectSubmission;
import com.agenthub.service.ProjectSubmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/submissions")
@RequiredArgsConstructor
public class ProjectSubmissionController {

    private final ProjectSubmissionService service;

    /**
     * 新建或更新提交
     * POST /api/submissions
     */
    @PostMapping
    public Result<Long> save(@Valid @RequestBody SubmissionDTO dto) {
        Long id = service.saveOrUpdate(dto);
        return Result.success(id);
    }

    /**
     * 分页查询列表
     * GET /api/submissions?pageNum=1&pageSize=10&keyword=xxx
     */
    @GetMapping
    public Result<PageResult<ProjectSubmission>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        return Result.success(service.page(pageNum, pageSize, keyword));
    }

    /**
     * 查询单条详情
     * GET /api/submissions/{id}
     */
    @GetMapping("/{id}")
    public Result<ProjectSubmission> detail(@PathVariable Long id) {
        ProjectSubmission data = service.getById(id);
        if (data == null) {
            return Result.error(404, "记录不存在");
        }
        return Result.success(data);
    }

    /**
     * 更新（复用 save 接口，id 不为空时走更新）
     * PUT /api/submissions/{id}
     */
    @PutMapping("/{id}")
    public Result<Long> update(@PathVariable Long id, @Valid @RequestBody SubmissionDTO dto) {
        dto.setId(id);
        Long result = service.saveOrUpdate(dto);
        return Result.success(result);
    }

    /**
     * 删除
     * DELETE /api/submissions/{id}
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return Result.success();
    }

    /**
     * 统计概览
     * GET /api/submissions/statistics
     */
    @GetMapping("/statistics")
    public Result<Object> statistics() {
        return Result.success(service.statistics());
    }
}
