package com.yupi.zoj.judge.strategy;

import cn.hutool.json.JSONUtil;
import com.yupi.zoj.model.dto.question.JudgeCase;
import com.yupi.zoj.model.dto.question.QuestionJudgeConfig;
import com.yupi.zoj.judge.codesandbox.model.JudgeInfo;
import com.yupi.zoj.model.entity.Question;
import com.yupi.zoj.model.entity.QuestionSubmit;
import com.yupi.zoj.model.enums.JudgeInfoMessageEnum;

import java.util.List;

/**
 * 默认判题策略
 * 实现基础的判题逻辑，包括输出匹配、时间限制、内存限制等
 */
public class DefaultJudgeStrategy implements JudgeStrategy {

    @Override
    public JudgeInfo doJudge(JudgeContext judgeContext) {
        JudgeInfo judgeInfo = judgeContext.getJudgeInfo();
        List<String> inputList = judgeContext.getInputList();
        List<String> outputList = judgeContext.getOutputList();
        List<JudgeCase> judgeCaseList = judgeContext.getJudgeCaseList();
        Question question = judgeContext.getQuestion();
        QuestionSubmit questionSubmit = judgeContext.getQuestionSubmit();
        
        // 判题信息初始化
        JudgeInfoMessageEnum judgeInfoMessageEnum = JudgeInfoMessageEnum.ACCEPTED;
        
        // 1. 判断输出结果数量是否与预期输入数量一致
        if (outputList.size() != inputList.size()) {
            judgeInfoMessageEnum = JudgeInfoMessageEnum.WRONG_ANSWER;
            judgeInfo.setMessage(judgeInfoMessageEnum.getValue());
            return judgeInfo;
        }
        
        // 2. 依次比较每一项输出与预期输出是否一致
        for (int i = 0; i < judgeCaseList.size(); i++) {
            JudgeCase judgeCase = judgeCaseList.get(i);
            String expectedOutput = judgeCase.getOutput();
            String actualOutput = outputList.get(i);
            
            // 去除首尾空白字符后比较
            if (!expectedOutput.trim().equals(actualOutput.trim())) {
                judgeInfoMessageEnum = JudgeInfoMessageEnum.WRONG_ANSWER;
                judgeInfo.setMessage(judgeInfoMessageEnum.getValue());
                return judgeInfo;
            }
        }
        
        // 3. 判断题目限制是否符合要求
        String judgeConfigStr = question.getJudgeConfig();
        if (judgeConfigStr != null) {
            QuestionJudgeConfig judgeConfig = JSONUtil.toBean(judgeConfigStr, QuestionJudgeConfig.class);
            Long needTimeLimit = judgeConfig.getTimeLimit();
            Long needMemoryLimit = judgeConfig.getMemoryLimit();
            Long time = judgeInfo.getTime();
            Long memory = judgeInfo.getMemory();
            
            // 时间限制判断
            if (time != null && needTimeLimit != null && time > needTimeLimit) {
                judgeInfoMessageEnum = JudgeInfoMessageEnum.TIME_LIMIT_EXCEEDED;
                judgeInfo.setMessage(judgeInfoMessageEnum.getValue());
                return judgeInfo;
            }
            
            // 内存限制判断
            if (memory != null && needMemoryLimit != null && memory > needMemoryLimit) {
                judgeInfoMessageEnum = JudgeInfoMessageEnum.MEMORY_LIMIT_EXCEEDED;
                judgeInfo.setMessage(judgeInfoMessageEnum.getValue());
                return judgeInfo;
            }
        }
        
        // 4. 设置最终判题结果
        judgeInfo.setMessage(judgeInfoMessageEnum.getValue());
        return judgeInfo;
    }
}