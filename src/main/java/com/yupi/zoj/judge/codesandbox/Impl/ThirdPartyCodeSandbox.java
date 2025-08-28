package com.yupi.zoj.judge.codesandbox.Impl;

import com.yupi.zoj.judge.codesandbox.CodeSandbox;
import com.yupi.zoj.judge.codesandbox.model.ExecuteCodeRequest;
import com.yupi.zoj.judge.codesandbox.model.ExecuteCodeResponse;
import org.springframework.stereotype.Component;

/**
 * 第三方代码沙箱
 */
@Component
public class ThirdPartyCodeSandbox implements CodeSandbox {
    @Override
    public ExecuteCodeResponse executeCode(ExecuteCodeRequest request) {
        System.out.println("第三方代码沙箱");
        return null;
    }
}