package com.agenthub.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("project_submission")
public class ProjectSubmission {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String projectName;

    private String painPoint;

    private String coreLogic;

    private String agentType;

    private Long tokenUsage;

    private Integer teamSize;

    private Integer efficiency;

    private String content;

    private Integer wordCount;

    /** 状态：1草稿 2已提交 */
    private Integer status;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
