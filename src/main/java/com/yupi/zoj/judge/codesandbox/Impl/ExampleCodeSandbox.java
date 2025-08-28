package com.yupi.zoj.judge.codesandbox.Impl;

import com.yupi.zoj.judge.codesandbox.CodeSandbox;
import com.yupi.zoj.judge.codesandbox.model.ExecuteCodeRequest;
import com.yupi.zoj.judge.codesandbox.model.ExecuteCodeResponse;
import com.yupi.zoj.judge.codesandbox.model.JudgeInfo;
import com.yupi.zoj.model.enums.JudgeInfoMessageEnum;
import com.yupi.zoj.model.enums.QuestionSubmitStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 示例代码沙箱（仅为了跑通业务流程）
 */
@Slf4j
@Component
public class ExampleCodeSandbox implements CodeSandbox {
    @Override
    public ExecuteCodeResponse executeCode(ExecuteCodeRequest request) {
        List<String> inputList = request.getInputList();

        ExecuteCodeResponse executeCodeResponse = ExecuteCodeResponse.builder()
                .outputList(inputList)
                .status(QuestionSubmitStatusEnum.SUCCESS.getValue())
                .message("编译成功")
                .build();
        JudgeInfo judgeInfo = JudgeInfo.builder()
                .status(QuestionSubmitStatusEnum.SUCCESS.getValue())
                .message(JudgeInfoMessageEnum.ACCEPTED.getText())
                .time(100L)
                .memory(100L)
                .build();
        executeCodeResponse.setJudgeInfo(judgeInfo);
        return executeCodeResponse;
    }

}