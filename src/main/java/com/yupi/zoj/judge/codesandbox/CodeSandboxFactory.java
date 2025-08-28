package com.yupi.zoj.judge.codesandbox;

import com.yupi.zoj.config.CodeSandboxConfig;
import com.yupi.zoj.judge.codesandbox.Impl.ExampleCodeSandbox;
import com.yupi.zoj.judge.codesandbox.Impl.RemoteCodeSandbox;
import com.yupi.zoj.judge.codesandbox.Impl.ThirdPartyCodeSandbox;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;

/**
 * 代码沙箱工厂类
 * 根据用户传入的字符串参数创建对应的代码沙箱实现
 */
@Component
public class CodeSandboxFactory implements ApplicationContextAware {

    private static ApplicationContext applicationContext;

    private static final Map<CodeSandboxType, CodeSandbox> sandboxMap = new EnumMap<>(CodeSandboxType.class);

    /**
     * 根据类型获取代码沙箱实例（原始实例）
     *
     * @param type 沙箱类型字符串
     * @return 对应的代码沙箱实现类的新实例，如果类型不支持则返回默认示例沙箱
     */
    public static CodeSandbox newInstance(String type) {
        CodeSandboxType sandboxType = CodeSandboxType.getEnumByValue(type);
        if (sandboxType == null) {
            // 如果类型不支持，返回默认的示例代码沙箱
            return applicationContext.getBean(ExampleCodeSandbox.class);
        }
        return sandboxMap.get(sandboxType);
    }
    
    /**
     * 根据类型获取代码沙箱实例（代理增强实例）
     *
     * @param type 沙箱类型字符串
     * @return 对应的代码沙箱代理实例，如果类型不支持则返回默认示例沙箱的代理
     */
    public static CodeSandbox newInstanceWithProxy(String type) {
        CodeSandbox codeSandbox = newInstance(type);
        return new CodeSandboxProxy(codeSandbox);
    }
    
    /**
     * 根据枚举类型获取代码沙箱实例（原始实例）
     *
     * @param type 沙箱类型枚举
     * @return 对应的代码沙箱实现类的新实例
     */
    public static CodeSandbox newInstance(CodeSandboxType type) {
        if (!sandboxMap.containsKey(type)) {
            // 如果类型不支持，返回默认的示例代码沙箱
            return applicationContext.getBean(ExampleCodeSandbox.class);
        }
        return sandboxMap.get(type);
    }
    
    /**
     * 根据枚举类型获取代码沙箱实例（代理增强实例）
     *
     * @param type 沙箱类型枚举
     * @return 对应的代码沙箱代理实例
     */
    public static CodeSandbox newInstanceWithProxy(CodeSandboxType type) {
        CodeSandbox codeSandbox = newInstance(type);
        return new CodeSandboxProxy(codeSandbox);
    }
    
    /**
     * 获取默认的代码沙箱实例
     * 
     * @return 默认的代码沙箱实现类的新实例
     */
    public static CodeSandbox getDefaultInstance(CodeSandboxConfig config) {
        String defaultType = config.getDefaultType();
        return newInstance(defaultType);
    }

    /**
     * 获取默认的代码沙箱实例（代理增强实例）
     * 
     * @return 默认的代码沙箱代理实例
     */
    public static CodeSandbox getDefaultInstanceWithProxy(CodeSandboxConfig config) {
        String defaultType = config.getDefaultType();
        return newInstanceWithProxy(defaultType);
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        CodeSandboxFactory.applicationContext = applicationContext;

        // 初始化沙箱映射
        sandboxMap.put(CodeSandboxType.EXAMPLE, applicationContext.getBean(ExampleCodeSandbox.class));
        sandboxMap.put(CodeSandboxType.REMOTE, applicationContext.getBean(RemoteCodeSandbox.class));
        sandboxMap.put(CodeSandboxType.THIRD_PARTY, applicationContext.getBean(ThirdPartyCodeSandbox.class));
    }
}