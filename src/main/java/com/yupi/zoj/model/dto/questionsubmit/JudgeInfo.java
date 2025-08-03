package com.yupi.zoj.model.dto.questionsubmit;

import lombok.Data;

// JudgeInfo.java (可以放在 model.dto.questionsubmit 包下)
@Data
public class JudgeInfo {
    /**
     * 判题状态
     */
    private Integer status;

    /**
     * 判题信息
     */
    private String message;

    /**
     * 消耗时间（ms）
     */
    private Long time;

    /**
     * 消耗内存（KB）
     */
    private Long memory;
}
