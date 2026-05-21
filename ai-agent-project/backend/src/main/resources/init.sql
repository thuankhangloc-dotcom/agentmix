-- 创建数据库
CREATE DATABASE IF NOT EXISTS agenthub_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE agenthub_db;

-- 项目成果表
CREATE TABLE IF NOT EXISTS `project_submission` (
    `id`            BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `project_name`  VARCHAR(200)    NOT NULL COMMENT '项目名称',
    `pain_point`    TEXT            NOT NULL COMMENT '核心痛点',
    `core_logic`    TEXT            NOT NULL COMMENT '核心逻辑',
    `agent_type`    VARCHAR(100)             COMMENT 'Agent类型（多选，逗号分隔）',
    `token_usage`   BIGINT                   COMMENT '日均Token消耗',
    `team_size`     INT                      COMMENT '团队规模',
    `efficiency`    INT                      COMMENT '效率提升百分比',
    `content`       TEXT            NOT NULL COMMENT '完整介绍内容',
    `word_count`    INT             DEFAULT 0 COMMENT '字数统计',
    `status`        TINYINT         DEFAULT 1 COMMENT '状态：1草稿 2已提交',
    `deleted`       TINYINT         DEFAULT 0 COMMENT '逻辑删除：0正常 1删除',
    `create_time`   DATETIME        DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AgentHub项目成果提交表';

-- 插入示例数据
INSERT INTO `project_submission` (`project_name`, `pain_point`, `core_logic`, `agent_type`, `token_usage`, `team_size`, `efficiency`, `content`, `word_count`, `status`) VALUES
(
    '智能代码重构系统',
    '公司后端代码库经过多年迭代，积累了大量违反现行架构规范的历史写法，人工Code Review效率低下，每季度技术债清理占用约30%的研发资源。',
    '设计并实现了由三个专职Agent组成的协作流水线：扫描Agent、重构Agent、验证Agent，采用长链推理模式（CoT + ReAct），通过结构化消息总线传递上下文。',
    '多Agent协作,长链推理,闭环验证',
    5000000,
    20,
    80,
    '我们构建了一个基于多Agent协作的自动化代码库重构系统。它能自动扫描存量代码中的技术债，根据最新的架构规范生成重构PR，并自动运行单元测试进行闭环验证。目前已在公司20人的后端团队落地，每日消耗约500万Token，将代码规范评估的效率提升了80%。',
    100,
    2
);
