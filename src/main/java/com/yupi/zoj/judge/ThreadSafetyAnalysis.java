package com.yupi.zoj.judge;

import com.yupi.zoj.judge.codesandbox.CodeSandbox;
import com.yupi.zoj.judge.codesandbox.CodeSandboxFactory;
import com.yupi.zoj.judge.codesandbox.CodeSandboxType;
import com.yupi.zoj.judge.codesandbox.Impl.ExampleCodeSandbox;
import com.yupi.zoj.judge.codesandbox.model.ExecuteCodeRequest;
import com.yupi.zoj.judge.codesandbox.model.ExecuteCodeResponse;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 线程安全分析示例
 * 分析代码沙箱实现的线程安全性
 */
public class ThreadSafetyAnalysis {
    
    /**
     * 分析示例代码沙箱的线程安全性
     */
    public void analyzeExampleCodeSandbox() {
        System.out.println("=== 示例代码沙箱线程安全性分析 ===");
        
        System.out.println("1. 查看ExampleCodeSandbox类结构：");
        System.out.println("   - 没有实例变量");
        System.out.println("   - 没有可修改的状态");
        System.out.println("   - executeCode方法是无状态的");
        System.out.println("   - 每次调用都基于传入参数进行计算");
        System.out.println("   => 这是一个无状态对象，线程安全");
        
        System.out.println("\n2. 示例代码沙箱源码分析：");
        System.out.println("   public class ExampleCodeSandbox implements CodeSandbox {");
        System.out.println("       @Override");
        System.out.println("       public ExecuteCodeResponse executeCode(ExecuteCodeRequest request) {");
        System.out.println("           // 只使用传入的参数进行计算");
        System.out.println("           List<String> inputList = request.getInputList();");
        System.out.println("           // 返回新的对象，不修改任何共享状态");
        System.out.println("           return ExecuteCodeResponse.builder()...");
        System.out.println("       }");
        System.out.println("   }");
        System.out.println("   => 没有实例变量，每次调用都是独立的");
        
        System.out.println("\n=== 线程安全性结论 ===");
        System.out.println("示例代码沙箱是线程安全的，因为：");
        System.out.println("1. 无状态：没有实例变量存储状态");
        System.out.println("2. 无副作用：不修改传入参数");
        System.out.println("3. 纯函数：相同输入总是产生相同输出");
        System.out.println("4. 无共享资源：不访问共享的文件、网络等资源");
    }
    
    /**
     * 演示线程安全的单例使用
     */
    public void demonstrateThreadSafeSingleton() {
        System.out.println("\n=== 线程安全单例使用演示 ===");
        
        // 获取单例实例
        CodeSandbox exampleSandbox = new ExampleCodeSandbox();
        
        // 创建线程池模拟并发访问
        ExecutorService executor = Executors.newFixedThreadPool(10);
        
        // 提交多个任务并发执行
        for (int i = 0; i < 20; i++) {
            final int taskId = i;
            executor.submit(() -> {
                try {
                    // 准备执行参数
                    ExecuteCodeRequest request = ExecuteCodeRequest.builder()
                            .code("public class Main { public static void main(String[] args) { System.out.println(\"Task " + taskId + "\"); } }")
                            .language("java")
                            .inputList(java.util.Arrays.asList("input" + taskId))
                            .build();
                    
                    // 执行代码
                    ExecuteCodeResponse response = exampleSandbox.executeCode(request);
                    System.out.println("Task " + taskId + " executed successfully: " + response.getMessage());
                } catch (Exception e) {
                    System.err.println("Task " + taskId + " failed: " + e.getMessage());
                }
            });
        }
        
        // 关闭线程池
        executor.shutdown();
        try {
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }
        
        System.out.println("=== 并发执行演示结束 ===");
    }
    
    /**
     * 对比有状态对象的线程安全问题
     */
    public void demonstrateStatefulObjectIssues() {
        System.out.println("\n=== 有状态对象的线程安全问题演示 ===");
        
        // 创建一个有状态的对象示例
        StatefulCounter counter = new StatefulCounter();
        
        System.out.println("有状态对象示例：");
        System.out.println("public class StatefulCounter {");
        System.out.println("    private int count = 0;  // 实例变量，共享状态");
        System.out.println("    ");
        System.out.println("    public void increment() {");
        System.out.println("        count++;  // 修改共享状态");
        System.out.println("    }");
        System.out.println("    ");
        System.out.println("    public int getCount() {");
        System.out.println("        return count;");
        System.out.println("    }");
        System.out.println("}");
        
        System.out.println("\n问题分析：");
        System.out.println("1. 多个线程同时访问increment()方法");
        System.out.println("2. count++操作不是原子操作（读取->增加->写入）");
        System.out.println("3. 可能出现竞态条件，导致计数不准确");
        System.out.println("4. 需要使用同步机制（synchronized、Lock等）来保证线程安全");
        
        System.out.println("\n解决方案：");
        System.out.println("1. 使用synchronized关键字");
        System.out.println("2. 使用java.util.concurrent包中的原子类");
        System.out.println("3. 使用不可变对象模式");
        System.out.println("4. 避免共享状态");
    }
    
    /**
     * 如何保证代码沙箱线程安全的建议
     */
    public void threadSafetyRecommendations() {
        System.out.println("\n=== 保证代码沙箱线程安全的建议 ===");
        
        System.out.println("1. 设计原则：");
        System.out.println("   - 无状态设计：避免实例变量");
        System.out.println("   - 无副作用：不修改输入参数");
        System.out.println("   - 不可变性：使用不可变对象");
        System.out.println("   - 纯函数：相同输入产生相同输出");
        
        System.out.println("\n2. 实现技巧：");
        System.out.println("   - 所有数据通过方法参数传递");
        System.out.println("   - 返回新对象而不是修改现有对象");
        System.out.println("   - 避免使用静态变量");
        System.out.println("   - 避免访问共享资源（文件、数据库连接等）");
        
        System.out.println("\n3. 测试验证：");
        System.out.println("   - 进行压力测试");
        System.out.println("   - 使用多线程并发测试");
        System.out.println("   - 检查结果一致性");
        System.out.println("   - 监控资源使用情况");
        
        System.out.println("\n4. 代码沙箱特殊情况：");
        System.out.println("   - 如果需要访问外部资源（如文件系统、网络），需要特别处理");
        System.out.println("   - 可以使用ThreadLocal来隔离线程间的状态");
        System.out.println("   - 可以使用对象池来管理有状态的资源");
    }
    
    /**
     * 有状态计数器示例（用于演示线程安全问题）
     */
    public static class StatefulCounter {
        private int count = 0; // 共享状态
        
        public void increment() {
            count++; // 非原子操作，线程不安全
        }
        
        public int getCount() {
            return count;
        }
    }
}