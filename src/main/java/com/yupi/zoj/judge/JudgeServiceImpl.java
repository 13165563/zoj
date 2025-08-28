package com.yupi.zoj.judge;

import cn.hutool.json.JSONUtil;
import com.yupi.zoj.common.ErrorCode;
import com.yupi.zoj.config.CodeSandboxConfig;
import com.yupi.zoj.exception.BusinessException;
import com.yupi.zoj.judge.codesandbox.CodeSandbox;
import com.yupi.zoj.judge.codesandbox.CodeSandboxFactory;
import com.yupi.zoj.judge.codesandbox.CodeSandboxProxy;
import com.yupi.zoj.judge.codesandbox.model.ExecuteCodeRequest;
import com.yupi.zoj.judge.codesandbox.model.ExecuteCodeResponse;
import com.yupi.zoj.judge.strategy.JudgeContext;
import com.yupi.zoj.judge.strategy.JudgeStrategy;
import com.yupi.zoj.model.dto.question.JudgeCase;
import com.yupi.zoj.judge.codesandbox.model.JudgeInfo;
import com.yupi.zoj.model.entity.Question;
import com.yupi.zoj.model.entity.QuestionSubmit;
import com.yupi.zoj.model.enums.JudgeInfoMessageEnum;
import com.yupi.zoj.model.enums.QuestionSubmitStatusEnum;
import com.yupi.zoj.model.vo.QuestionSubmitVO;
import com.yupi.zoj.service.QuestionService;
import com.yupi.zoj.service.QuestionSubmitService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class JudgeServiceImpl implements JudgeService {

    @Resource
    private QuestionService questionService;
    
    @Resource
    private QuestionSubmitService questionSubmitService;
    
    @Resource
    private CodeSandboxConfig codeSandboxConfig;
    
    @Resource
    private JudgeManager judgeManager;

    /**
     * 异步执行判题服务（通过ID）
     * @param questionSubmitId 题目提交ID
     * @return 题目提交VO
     */
    @Override
    @Async
    public QuestionSubmitVO doJudge(long questionSubmitId) {
        // 为了解决循环依赖问题，这个方法暂时不实现具体逻辑
        throw new UnsupportedOperationException("为了解决循环依赖问题，推荐使用doJudge(QuestionSubmit, Question)方法");
    }
    
    /**
     * 执行判题逻辑
     * @param questionSubmit 题目提交对象
     * @param question 题目对象
     * @return 题目提交VO
     */
    @Override
    @Async
    public QuestionSubmitVO doJudge(QuestionSubmit questionSubmit, Question question) {
        // 1. 获取题目和提交信息（包含代码、编程语言等）
        if (questionSubmit == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "提交信息不存在");
        }
        if (question == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "题目不存在");
        }
        
        long questionSubmitId = questionSubmit.getId();
        long questionId = question.getId();
        
        // 2. 如果题目提交状态不为等待中，就不用重复执行了
        if (!questionSubmit.getStatus().equals(QuestionSubmitStatusEnum.WAITING.getValue())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "题目正在判题中");
        }
        
        // 3. 更改判题（题目提交）的状态为 "判题中"，防止重复执行，也能让用户即时看到状态
        questionSubmit.setStatus(QuestionSubmitStatusEnum.RUNNING.getValue());
        boolean update = questionSubmitService.updateById(questionSubmit);
        if (!update) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "更新题目提交状态失败");
        }
        
        // 4. 调用沙箱，获取到执行结果
        // 根据配置创建一个代码沙箱实例（可能是远程沙箱、本地沙箱等）
        CodeSandbox codeSandbox = CodeSandboxFactory.getDefaultInstance(codeSandboxConfig);
        // 使用代理模式增强沙箱功能（例如添加日志记录等）
        codeSandbox = new CodeSandboxProxy(codeSandbox);

        // 从题目提交记录中获取编程语言和代码
        String language = questionSubmit.getLanguage();
        String code = questionSubmit.getCode();
        
        // 从题目中获取判题用例（JSON格式的字符串）
        String judgeCaseStr = question.getJudgeCase();
        // 将JSON格式的判题用例字符串转换为List<JudgeCase>对象列表
        List<JudgeCase> judgeCaseList = JSONUtil.toList(judgeCaseStr, JudgeCase.class);
        
        // 使用Java 8 Stream流处理数据，从判题用例列表中提取所有输入参数
        // map(JudgeCase::getInput)相当于.map(judgeCase -> judgeCase.getInput())
        // collect(Collectors.toList())将Stream转换为List
        List<String> inputList = judgeCaseList.stream().map(JudgeCase::getInput).collect(Collectors.toList());

        // 构建代码执行请求参数
        ExecuteCodeRequest executeCodeRequest = ExecuteCodeRequest.builder()
                .inputList(inputList)  // 输入用例列表
                .code(code)            // 用户提交的代码
                .language(language)    // 编程语言
                .build();
        
        // 调用代码沙箱执行代码，获取执行结果
        ExecuteCodeResponse executeCodeResponse = codeSandbox.executeCode(executeCodeRequest);
        
        // 5. 根据沙箱的执行结果，设置题目的判题状态和信息
        /*
        沙箱执行代码，产生实际输出
        构建包含所有必要信息的上下文对象
        策略模式根据上下文信息进行判题
        返回判题结果并更新数据库
        * */
        // 从执行结果中获取判题信息
        JudgeInfo judgeInfo = executeCodeResponse.getJudgeInfo();
        if (judgeInfo == null) {
            // 如果没有判题信息，则创建一个空的判题信息对象
            judgeInfo = JudgeInfo.builder().build();
        }
        
        // 使用策略模式执行判题逻辑
        // 根据题目提交信息获取合适的判题策略（例如Java语言策略、默认策略等）
        JudgeStrategy judgeStrategy = judgeManager.getJudgeStrategy(questionSubmit);
        
        // 创建判题上下文，包含所有判题需要的信息
        JudgeContext judgeContext = new JudgeContext();
        judgeContext.setJudgeInfo(judgeInfo);                    // 沙箱执行结果中的判题信息
        judgeContext.setInputList(inputList);                    // 输入用例列表
        judgeContext.setOutputList(executeCodeResponse.getOutputList()); // 沙箱执行后的输出列表
        judgeContext.setJudgeCaseList(judgeCaseList);            // 题目的判题用例列表
        judgeContext.setQuestion(question);                      // 题目信息
        judgeContext.setQuestionSubmit(questionSubmit);          // 题目提交信息
        
        // 执行具体的判题策略，比较用户代码的输出和预期输出，判断是否正确
        judgeInfo = judgeStrategy.doJudge(judgeContext);
        
        // 处理可能的异常情况
        // 如果沙箱执行过程中出现编译错误
        if (executeCodeResponse.getStatus().equals(JudgeInfoMessageEnum.COMPILE_ERROR.getValue())) {
            judgeInfo.setMessage(JudgeInfoMessageEnum.COMPILE_ERROR.getValue());
        } 
        // 如果沙箱执行过程中出现运行时错误
        else if (executeCodeResponse.getStatus().equals(JudgeInfoMessageEnum.RUNTIME_ERROR.getValue())) {
            judgeInfo.setMessage(JudgeInfoMessageEnum.RUNTIME_ERROR.getValue());
        } 
        // 如果沙箱执行过程中出现系统错误
        else if (executeCodeResponse.getStatus().equals(JudgeInfoMessageEnum.SYSTEM_ERROR.getValue())) {
            judgeInfo.setMessage(JudgeInfoMessageEnum.SYSTEM_ERROR.getValue());
        }
        
        // 更新题目提交记录的判题信息
        questionSubmit.setStatus(QuestionSubmitStatusEnum.SUCCESS.getValue()); // 设置状态为成功
        questionSubmit.setJudgeInfo(JSONUtil.toJsonStr(judgeInfo));            // 保存判题信息（JSON格式）
        questionSubmitService.updateById(questionSubmit);                      // 更新数据库记录
        
        // 更新题目的通过数等统计信息
        // 如果判题结果为通过（Accepted）
        if (judgeInfo.getMessage().equals(JudgeInfoMessageEnum.ACCEPTED.getValue())) {
            questionService.update().eq("id", questionId)
                    .setSql("acceptedNum = acceptedNum + 1")  // 增加题目通过数
                    .update();
        }
        
        // 更新题目的提交数（每次提交都应该增加）
        questionService.update().eq("id", questionId)
                .setSql("submitNum = submitNum + 1")          // 增加题目提交数
                .update();
        
        // 将题目提交实体转换为VO对象并返回
        return QuestionSubmitVO.objToVo(questionSubmit);
    }
}