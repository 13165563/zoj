package com.yupi.zoj.model.vo;

import com.yupi.zoj.model.dto.questionsubmit.JudgeInfo;
import com.yupi.zoj.model.enums.QuestionSubmitLanguageEnum;
import com.yupi.zoj.model.enums.QuestionSubmitStatusEnum;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 题目提交视图对象
 */
@Data
public class QuestionSubmitVO implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 题目 id
     */
    private Long questionId;

    /**
     * 创建用户 id
     */
    private Long userId;

    /**
     * 编程语言
     */
    private String language;

    /**
     * 编程语言文本描述
     */
    private String languageText;

    /**
     * 判题信息
     */
    private JudgeInfo judgeInfo;

    /**
     * 判题状态（0-待判题、1-判题中、2-成功、3-失败）
     */
    private Integer status;

    /**
     * 判题状态文本描述
     */
    private String statusText;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 提交的题目信息
     */
    private QuestionVO questionVO;

    /**
     * 创建用户信息
     */
    private UserVO userVO;

    private static final long serialVersionUID = 1L;

    /**
     * 获取编程语言的文本描述
     *
     * @return
     */
    public String getLanguageText() {
        if (language != null) {
            QuestionSubmitLanguageEnum languageEnum = QuestionSubmitLanguageEnum.getEnumByValue(language);
            if (languageEnum != null) {
                return languageEnum.getText();
            }
        }
        return language;
    }

    /**
     * 获取状态的文本描述
     *
     * @return
     */
    public String getStatusText() {
        if (status != null) {
            QuestionSubmitStatusEnum statusEnum = QuestionSubmitStatusEnum.getEnumByValue(status);
            if (statusEnum != null) {
                return statusEnum.getText();
            }
        }
        return "未知状态";
    }
}
