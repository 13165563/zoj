package com.yupi.zoj.judge;

import com.yupi.zoj.model.entity.Question;
import com.yupi.zoj.model.entity.QuestionSubmit;
import com.yupi.zoj.model.vo.QuestionSubmitVO;

/**
 * 判题服务
 *
 */
public interface JudgeService {
    /**
     * 判题服务（通过ID）
     * @param questionSubmitId 题目提交ID
     * @return 题目提交VO
     */
    QuestionSubmitVO doJudge(long questionSubmitId);
    
    /**
     * 判题服务（通过对象）
     * @param questionSubmit 题目提交对象
     * @param question 题目对象
     * @return 题目提交VO
     */
    QuestionSubmitVO doJudge(QuestionSubmit questionSubmit, Question question);
}