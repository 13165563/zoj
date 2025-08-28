package com.yupi.zoj.judge.strategy;

import com.yupi.zoj.model.dto.question.JudgeCase;
import com.yupi.zoj.judge.codesandbox.model.JudgeInfo;
import com.yupi.zoj.model.entity.Question;
import com.yupi.zoj.model.entity.QuestionSubmit;
import lombok.Data;

import java.util.List;

/**
 * 上下文 （定义策略中传递的参数）
 *
 */
@Data
public class JudgeContext {

    private JudgeInfo judgeInfo;

    private List<String> inputList;

    private List<String> outputList;

    private List<JudgeCase> judgeCaseList;

    private Question question;

    private QuestionSubmit questionSubmit;

}
