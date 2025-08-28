package com.yupi.zoj.judge;

import com.yupi.zoj.judge.codesandbox.CodeSandbox;
import com.yupi.zoj.judge.codesandbox.SingletonCodeSandboxFactory;
import com.yupi.zoj.judge.codesandbox.model.ExecuteCodeRequest;

/**
 * 单例工厂使用示例
 * 演示单例工厂模式的优势和使用方法
 */
public class SingletonFactoryExample {
    
    /**
     * 演示单例工厂的使用
     */
    public void demonstrateSingletonFactory() {
        System.out.println("=== 单例工厂模式演示 ===");
        
        // 获取单例工厂实例
        SingletonCodeSandboxFactory factory = SingletonCodeSandboxFactory.getInstance();
        
        // 1. 比较传统静态工厂和单例工厂
        System.out.println("1. 传统静态方法调用:");
        System.out.println("   CodeSandbox sandbox1 = CodeSandboxFactory.newInstance(\"example\");");
        
        System.out.println("\n2. 单例工厂方法调用:");
        System.out.println("   SingletonCodeSandboxFactory factory = SingletonCodeSandboxFactory.getInstance();");
        System.out.println("   CodeSandbox sandbox2 = factory.newInstance(\"example\");");
        
        // 3. 演示单例实例复用
        System.out.println("\n3. 单例实例复用演示:");
        CodeSandbox singleton1 = factory.getSingletonInstance("example");
        CodeSandbox singleton2 = factory.getSingletonInstance("example");
        System.out.println("   singleton1 == singleton2: " + (singleton1 == singleton2));
        
        CodeSandbox newInstance1 = factory.newInstance("example");
        CodeSandbox newInstance2 = factory.newInstance("example");
        System.out.println("   newInstance1 == newInstance2: " + (newInstance1 == newInstance2));
        
        System.out.println("\n=== 单例工厂优势 ===");
        System.out.println("1. 控制实例化过程：工厂本身是单例");
        System.out.println("2. 灵活的对象创建策略：支持单例和多例");
        System.out.println("3. 统一的访问点：通过工厂实例管理所有创建逻辑");
        System.out.println("4. 易于扩展：可以添加更多的创建策略");
    }
    
    /**
     * 性能对比演示
     */
    public void performanceComparison() {
        System.out.println("\n=== 性能对比演示 ===");
        
        SingletonCodeSandboxFactory factory = SingletonCodeSandboxFactory.getInstance();
        
        // 测试创建10000个实例的性能
        long startTime = System.currentTimeMillis();
        for (int i = 0; i < 10000; i++) {
            CodeSandbox sandbox = factory.newInstance("example");
        }
        long newInstancesTime = System.currentTimeMillis() - startTime;
        
        // 测试获取10000个单例的性能
        startTime = System.currentTimeMillis();
        for (int i = 0; i < 10000; i++) {
            CodeSandbox sandbox = factory.getSingletonInstance("example");
        }
        long singletonTime = System.currentTimeMillis() - startTime;
        
        System.out.println("创建10000个新实例耗时: " + newInstancesTime + "ms");
        System.out.println("获取10000个单例耗时: " + singletonTime + "ms");
        System.out.println("性能提升: " + (newInstancesTime > 0 ? (newInstancesTime - singletonTime) * 100.0 / newInstancesTime : 0) + "%");
    }
}