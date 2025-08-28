package com.yupi.zoj.judge.codesandbox;

import com.yupi.zoj.judge.codesandbox.model.ExecuteCodeRequest;
import com.yupi.zoj.judge.codesandbox.model.ExecuteCodeResponse;
import lombok.extern.slf4j.Slf4j;

/**
 * 代码沙箱代理类
 * 使用代理模式增强代码沙箱功能，添加日志记录等横切关注点
 */
@Slf4j
public class CodeSandboxProxy implements CodeSandbox {
    
    private final CodeSandbox codeSandbox;
    
    public CodeSandboxProxy(CodeSandbox codeSandbox) {
        this.codeSandbox = codeSandbox;
    }
    
    @Override
    public ExecuteCodeResponse executeCode(ExecuteCodeRequest request) {
        log.info("代码沙箱请求开始，请求参数: {}", request);
        
        long startTime = System.currentTimeMillis();
        try {
            ExecuteCodeResponse response = codeSandbox.executeCode(request);
            long endTime = System.currentTimeMillis();
            log.info("代码沙箱请求结束，响应结果: {}，耗时: {}ms", response, endTime - startTime);
            return response;
        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            log.error("代码沙箱请求异常，耗时: {}ms，异常信息: {}", endTime - startTime, e.getMessage());
            throw e;
        }
    }
}