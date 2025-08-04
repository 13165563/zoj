package com.yupi.zoj.model.dto.questionsubmit;

import com.yupi.zoj.model.enums.QuestionSubmitLanguageEnum;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;

/**
 * 提交题目请求
 */
@Data
public class QuestionSubmitAddRequest implements Serializable {

    /**
     * 题目 id
     */
    private Long questionId;

    /**
     * 编程语言
     */
    private String language;

    /**
     * 提交代码
     */
    private String code;

    private static final long serialVersionUID = 1L;

    /**
     * 校验编程语言是否合法
     *
     * @return
     */
    public boolean isValidLanguage() {
        return StringUtils.isNotBlank(language) &&
                QuestionSubmitLanguageEnum.getEnumByValue(language) != null;
    }
}
