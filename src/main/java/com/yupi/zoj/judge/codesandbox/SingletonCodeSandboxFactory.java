package com.yupi.zoj.judge.codesandbox;

import com.yupi.zoj.config.CodeSandboxConfig;
import com.yupi.zoj.judge.codesandbox.Impl.ExampleCodeSandbox;
import com.yupi.zoj.judge.codesandbox.Impl.RemoteCodeSandbox;
import com.yupi.zoj.judge.codesandbox.Impl.ThirdPartyCodeSandbox;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 单例代码沙箱工厂类
 * 使用单例模式管理代码沙箱实例创建，确保工厂类只有一个实例
 */
public class SingletonCodeSandboxFactory {
    
    // 饿汉式单例 - 类加载时就创建实例
    private static final SingletonCodeSandboxFactory INSTANCE = new SingletonCodeSandboxFactory();
    
    // 用于存储沙箱类型的映射关系
    private final Map<CodeSandboxType, Supplier<CodeSandbox>> sandboxMap = new EnumMap<>(CodeSandboxType.class);
    
    // 存储单例的代码沙箱实例（线程安全的无状态对象）
    private final Map<CodeSandboxType, CodeSandbox> singletonSandboxMap = new EnumMap<>(CodeSandboxType.class);
    
    /**
     * 私有构造函数，防止外部实例化
     */
    private SingletonCodeSandboxFactory() {
        // 注册所有类型的沙箱
        sandboxMap.put(CodeSandboxType.EXAMPLE, ExampleCodeSandbox::new);
        sandboxMap.put(CodeSandboxType.REMOTE, RemoteCodeSandbox::new);
        sandboxMap.put(CodeSandboxType.THIRD_PARTY, ThirdPartyCodeSandbox::new);
        
        // 为线程安全的无状态对象创建单例实例
        singletonSandboxMap.put(CodeSandboxType.EXAMPLE, new ExampleCodeSandbox());
        singletonSandboxMap.put(CodeSandboxType.REMOTE, new RemoteCodeSandbox());
        singletonSandboxMap.put(CodeSandboxType.THIRD_PARTY, new ThirdPartyCodeSandbox());
    }
    
    /**
     * 获取工厂单例实例
     * 
     * @return 单例工厂实例
     */
    public static SingletonCodeSandboxFactory getInstance() {
        return INSTANCE;
    }
    
    /**
     * 根据类型获取代码沙箱实例（每次都创建新实例）
     *
     * @param type 沙箱类型字符串
     * @return 对应的代码沙箱实现类的新实例，如果类型不支持则返回默认示例沙箱
     */
    public CodeSandbox newInstance(String type) {
        CodeSandboxType sandboxType = CodeSandboxType.getEnumByValue(type);
        if (sandboxType == null) {
            // 如果类型不支持，返回默认的示例代码沙箱
            return new ExampleCodeSandbox();
        }
        return sandboxMap.get(sandboxType).get();
    }
    
    /**
     * 根据类型获取代码沙箱实例（单例模式）
     * 对于线程安全的无状态对象，复用单例实例
     *
     * @param type 沙箱类型字符串
     * @return 对应的代码沙箱实现类的实例
     */
    public CodeSandbox getSingletonInstance(String type) {
        CodeSandboxType sandboxType = CodeSandboxType.getEnumByValue(type);
        if (sandboxType == null || !singletonSandboxMap.containsKey(sandboxType)) {
            // 如果类型不支持或没有对应的单例，创建新实例
            return new ExampleCodeSandbox();
        }
        return singletonSandboxMap.get(sandboxType);
    }
    
    /**
     * 根据类型获取代码沙箱实例（代理增强实例）
     *
     * @param type 沙箱类型字符串
     * @return 对应的代码沙箱代理实例，如果类型不支持则返回默认示例沙箱的代理
     */
    public CodeSandbox newInstanceWithProxy(String type) {
        CodeSandbox codeSandbox = newInstance(type);
        return new CodeSandboxProxy(codeSandbox);
    }
    
    /**
     * 根据枚举类型获取代码沙箱实例（每次都创建新实例）
     *
     * @param type 沙箱类型枚举
     * @return 对应的代码沙箱实现类的新实例
     */
    public CodeSandbox newInstance(CodeSandboxType type) {
        if (!sandboxMap.containsKey(type)) {
            // 如果类型不支持，返回默认的示例代码沙箱
            return new ExampleCodeSandbox();
        }
        return sandboxMap.get(type).get();
    }
    
    /**
     * 根据枚举类型获取代码沙箱实例（单例模式）
     *
     * @param type 沙箱类型枚举
     * @return 对应的代码沙箱实现类的单例实例
     */
    public CodeSandbox getSingletonInstance(CodeSandboxType type) {
        if (!singletonSandboxMap.containsKey(type)) {
            // 如果类型不支持，返回默认的示例代码沙箱
            return new ExampleCodeSandbox();
        }
        return singletonSandboxMap.get(type);
    }
    
    /**
     * 根据枚举类型获取代码沙箱实例（代理增强实例）
     *
     * @param type 沙箱类型枚举
     * @return 对应的代码沙箱代理实例
     */
    public CodeSandbox newInstanceWithProxy(CodeSandboxType type) {
        CodeSandbox codeSandbox = newInstance(type);
        return new CodeSandboxProxy(codeSandbox);
    }
    
    /**
     * 获取默认的代码沙箱实例
     * 
     * @return 默认的代码沙箱实现类的新实例
     */
    public CodeSandbox getDefaultInstance(CodeSandboxConfig config) {
        String defaultType = config.getDefaultType();
        return newInstance(defaultType);
    }
    
    /**
     * 获取默认的代码沙箱实例（单例模式）
     * 
     * @return 默认的代码沙箱实现类的单例实例
     */
    public CodeSandbox getSingletonDefaultInstance(CodeSandboxConfig config) {
        String defaultType = config.getDefaultType();
        return getSingletonInstance(defaultType);
    }
    
    /**
     * 获取默认的代码沙箱实例（代理增强实例）
     * 
     * @return 默认的代码沙箱代理实例
     */
    public CodeSandbox getDefaultInstanceWithProxy(CodeSandboxConfig config) {
        String defaultType = config.getDefaultType();
        return newInstanceWithProxy(defaultType);
    }
}