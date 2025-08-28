package com.yupi.zoj.judge;

import com.yupi.zoj.judge.codesandbox.CodeSandbox;
import com.yupi.zoj.judge.codesandbox.CodeSandboxFactory;
import com.yupi.zoj.judge.codesandbox.CodeSandboxProxy;
import com.yupi.zoj.judge.codesandbox.model.ExecuteCodeRequest;
import com.yupi.zoj.judge.codesandbox.model.ExecuteCodeResponse;

/**
 * 判题工作流程示例
 * 演示判题模块如何使用代码沙箱模块
 */
public class JudgeWorkflowExample {
    
    /**
     * 完整的判题流程演示
     * @param questionSubmitId 题目提交ID
     */
    public void demonstrateJudgeWorkflow(long questionSubmitId) {
        System.out.println("=== Online Judge 系统工作流程演示 ===");
        
        // 1. 获取提交信息（在实际系统中会从数据库获取）
        System.out.println("1. 获取题目和提交信息");
        // QuestionSubmit questionSubmit = questionSubmitService.getById(questionSubmitId);
        // Question question = questionService.getById(questionSubmit.getQuestionId());
        
        // 2. 更新状态为"判题中"
        System.out.println("2. 更新判题状态为'判题中'");
        // questionSubmitService.updateById(updateQuestionSubmit);
        
        // 3. 准备代码沙箱执行参数
        System.out.println("3. 准备代码沙箱执行参数");
        ExecuteCodeRequest executeCodeRequest = ExecuteCodeRequest.builder()
                .code("public class Main { public static void main(String[] args) { System.out.println(\"Hello World\"); } }")
                .language("java")
                .inputList(java.util.Arrays.asList("1 2", "3 4"))
                .build();
        
        // 4. 使用工厂模式获取代码沙箱实例
        System.out.println("4. 使用工厂模式获取代码沙箱实例");
        CodeSandbox codeSandbox = CodeSandboxFactory.newInstance("example");
        
        // 5. 使用代理模式增强沙箱功能（添加日志等）
        System.out.println("5. 使用代理模式增强沙箱功能");
        codeSandbox = new CodeSandboxProxy(codeSandbox);
        
        // 6. 执行代码
        System.out.println("6. 执行代码");
        ExecuteCodeResponse response = codeSandbox.executeCode(executeCodeRequest);
        System.out.println("   执行结果: " + response);
        
        // 7. 判题逻辑（比较输出结果与预期结果）
        System.out.println("7. 执行判题逻辑");
        // compare outputList with expected output
        // update judge info
        
        // 8. 更新题目统计信息
        System.out.println("8. 更新题目统计信息");
        // questionService.update().eq("id", questionId).setSql("acceptedNum = acceptedNum + 1");
        
        System.out.println("=== 判题流程演示结束 ===");
    }
    
    /**
     * 代码沙箱模块独立使用示例
     */
    public void demonstrateCodeSandboxOnly() {
        System.out.println("\n=== 代码沙箱模块独立使用示例 ===");
        
        // 可以单独使用代码沙箱模块执行代码
        CodeSandbox codeSandbox = CodeSandboxFactory.newInstance("example");
        ExecuteCodeRequest request = ExecuteCodeRequest.builder()
                .code("print('Hello World')")
                .language("python")
                .inputList(java.util.Arrays.asList("input1", "input2"))
                .build();
                
        ExecuteCodeResponse response = codeSandbox.executeCode(request);
        System.out.println("代码执行结果: " + response);
        System.out.println("=== 代码沙箱演示结束 ===");
    }
}