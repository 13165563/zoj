package com.yupi.zoj.judge.codesandbox;

import com.yupi.zoj.config.CodeSandboxConfig;
import com.yupi.zoj.judge.codesandbox.model.ExecuteCodeRequest;
import com.yupi.zoj.judge.codesandbox.model.ExecuteCodeResponse;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 代码沙箱服务类
 * 演示如何使用工厂模式创建和使用代码沙箱
 */
@Service
public class CodeSandboxService {

    @Resource
    private CodeSandboxConfig codeSandboxConfig;

    /**
     * 执行代码（带代理增强功能）
     *
     * @param request  执行代码请求
     * @param type     沙箱类型
     * @return 执行结果
     */
    public ExecuteCodeResponse executeCode(ExecuteCodeRequest request, String type) {
        CodeSandbox codeSandbox = CodeSandboxFactory.newInstance(type);
        // 使用代理模式增强功能
        CodeSandboxProxy codeSandboxProxy = new CodeSandboxProxy(codeSandbox);
        return codeSandboxProxy.executeCode(request);
    }

    /**
     * 使用默认沙箱类型执行代码（带代理增强功能）
     *
     * @param request 执行代码请求
     * @return 执行结果
     */
    public ExecuteCodeResponse executeCode(ExecuteCodeRequest request) {
        CodeSandbox codeSandbox = CodeSandboxFactory.getDefaultInstance(codeSandboxConfig);
        // 使用代理模式增强功能
        CodeSandboxProxy codeSandboxProxy = new CodeSandboxProxy(codeSandbox);
        return codeSandboxProxy.executeCode(request);
    }

    /**
     * 获取配置的超时时间
     *
     * @return 超时时间（毫秒）
     */
    public Long getTimeout() {
        return codeSandboxConfig.getTimeout();
    }

    /**
     * 获取配置的最大内存限制
     *
     * @return 最大内存限制（MB）
     */
    public Integer getMaxMemory() {
        return codeSandboxConfig.getMaxMemory();
    }
}