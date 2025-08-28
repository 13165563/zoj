package com.yupi.zoj.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * 代码沙箱配置类
 * 将可配置的参数提取到配置文件中，提高系统的灵活性
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "codesandbox")
public class CodeSandboxConfig {
    
    /**
     * 默认沙箱类型
     */
    private String defaultType = "example";
    
    /**
     * 启用的沙箱类型列表
     */
    private List<String> enabledTypes;
    
    /**
     * 沙箱超时时间（毫秒）
     */
    private Long timeout = 5000L;
    
    /**
     * 最大内存限制（MB）
     */
    private Integer maxMemory = 128;
    
    /**
     * 是否启用远程沙箱
     */
    private Boolean enableRemote = false;
    
    /**
     * 远程沙箱地址
     */
    private String remoteUrl;
    
    /**
     * 第三方沙箱API密钥
     */
    private String thirdPartyApiKey;
}