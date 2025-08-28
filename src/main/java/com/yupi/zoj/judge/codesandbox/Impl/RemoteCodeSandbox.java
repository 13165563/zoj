package com.yupi.zoj.judge.codesandbox.Impl;

import cn.hutool.json.JSONUtil;
import com.yupi.zoj.judge.codesandbox.CodeSandbox;
import com.yupi.zoj.judge.codesandbox.model.ExecuteCodeRequest;
import com.yupi.zoj.judge.codesandbox.model.ExecuteCodeResponse;
import com.yupi.zoj.utils.ApiClientUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 远程代码沙箱
 */
@Slf4j
@Component
public class RemoteCodeSandbox implements CodeSandbox {
    
    // 远程代码沙箱服务的基础URL
    @Value("${codesandbox.remote.base-url}")
    private String baseUrl;
    
    // 访问密钥
    @Value("${codesandbox.remote.access-key}")
    private String accessKey;
    
    // 密钥
    @Value("${codesandbox.remote.secret-key}")
    private String secretKey;
    
    // 认证方式：signature（签名验证）或 simple（简单密钥验证）
    @Value("${codesandbox.remote.auth-type:signature}")
    private String authType;
    
    @Override
    public ExecuteCodeResponse executeCode(ExecuteCodeRequest request) {
        log.info("准备调用远程代码沙箱服务: baseUrl={}, authType={}", baseUrl, authType);
        
        try {
            String responseStr;
            if ("simple".equalsIgnoreCase(authType)) {
                // 使用简单密钥验证方式
                log.info("使用简单密钥验证方式调用远程代码沙箱");
                responseStr = ApiClientUtil.executeCodeWithSimpleAuth(baseUrl, request);
            } else {
                // 默认使用签名验证方式
                log.info("使用签名验证方式调用远程代码沙箱: accessKey={}", accessKey);
                responseStr = ApiClientUtil.executeCodeWithSignature(baseUrl, request, accessKey, secretKey);
            }
            
            log.info("远程代码沙箱调用成功，响应内容: {}", responseStr);
            
            // 检查响应是否为有效的JSON格式
            if (responseStr != null && responseStr.startsWith("{") && responseStr.endsWith("}")) {
                // 解析响应结果
                return JSONUtil.toBean(responseStr, ExecuteCodeResponse.class);
            } else {
                // 返回错误信息
                return ExecuteCodeResponse.builder()
                        .message("远程代码沙箱返回非JSON格式响应: " + responseStr)
                        .status(3) // 失败状态
                        .build();
            }
        } catch (Exception e) {
            log.error("远程代码沙箱调用失败: ", e);
            // 返回错误信息
            return ExecuteCodeResponse.builder()
                    .message("远程代码沙箱调用失败: " + e.getMessage())
                    .status(3) // 失败状态
                    .build();
        }
    }
}