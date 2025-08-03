package com.yupi.zoj.model.dto.question;

import lombok.Data;

/**
 * 题目判题配置
 */
@Data
public class QuestionJudgeConfig {

    /**
     * 时间限制（ms）
     */
    private Long timeLimit;

    /**
     * 内存限制（KB）
     */
    private Long memoryLimit;

    /**
     * 堆栈限制（KB）
     */
    private Long stackLimit;
}
