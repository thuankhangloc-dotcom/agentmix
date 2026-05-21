package com.agenthub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SubmissionDTO {

    private Long id;

    @NotBlank(message = "项目名称不能为空")
    private String projectName;

    @NotBlank(message = "核心痛点不能为空")
    private String painPoint;

    @NotBlank(message = "核心逻辑不能为空")
    private String coreLogic;

    private String agentType;

    private Long tokenUsage;

    private Integer teamSize;

    private Integer efficiency;

    @NotBlank(message = "介绍内容不能为空")
    @Size(min = 100, max = 1200, message = "介绍内容需在100~1200字之间")
    private String content;

    /** 1=保存草稿，2=提交 */
    private Integer status;
}
