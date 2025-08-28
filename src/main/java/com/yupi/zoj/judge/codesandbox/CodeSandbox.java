package com.yupi.zoj.judge.codesandbox;

import com.yupi.zoj.judge.codesandbox.model.ExecuteCodeRequest;
import com.yupi.zoj.judge.codesandbox.model.ExecuteCodeResponse;
/**
 * 代码沙箱接口
 */
public interface CodeSandbox {
    /**
     * 执行代码
     *
     * @param request
     * @return
     */
    ExecuteCodeResponse executeCode(ExecuteCodeRequest request);
}
