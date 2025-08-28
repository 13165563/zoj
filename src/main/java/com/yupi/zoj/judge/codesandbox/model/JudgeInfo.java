package com.yupi.zoj.judge.codesandbox.model;

import com.yupi.zoj.model.enums.JudgeInfoMessageEnum;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * 判题信息
 */
@Builder
@Data
public class JudgeInfo implements Serializable {

    /**
     * 判题状态
     */
    private Integer status;

    /**
     * 判题信息
     */
    private String message;

    /**
     * 判题信息文本描述
     */
    private String messageText;

    /**
     * 消耗时间（ms）
     */
    private Long time;

    /**
     * 消耗内存（KB）
     */
    private Long memory;

    private static final long serialVersionUID = 1L;

    /**
     * 获取判题信息的文本描述
     *
     * @return
     */
    public String getMessageText() {
        if (message != null) {
            JudgeInfoMessageEnum messageEnum = JudgeInfoMessageEnum.getEnumByValue(message);
            if (messageEnum != null) {
                return messageEnum.getText();
            }
        }
        return message;
    }
}
