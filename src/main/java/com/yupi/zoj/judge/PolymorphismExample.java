package com.yupi.zoj.judge;

import com.yupi.zoj.judge.codesandbox.CodeSandbox;
import com.yupi.zoj.judge.codesandbox.CodeSandboxFactory;
import com.yupi.zoj.judge.codesandbox.CodeSandboxProxy;
import com.yupi.zoj.judge.codesandbox.model.ExecuteCodeRequest;
import com.yupi.zoj.judge.codesandbox.model.ExecuteCodeResponse;

/**
 * 多态在代码沙箱中的应用示例
 * 演示如何通过接口使用不同的实现类
 */
public class PolymorphismExample {
    
    /**
     * 使用多态的方式调用代码沙箱
     * 无论具体是哪种实现，都通过接口来调用
     */
    public void demonstratePolymorphism() {
        System.out.println("=== 多态在代码沙箱中的应用 ===");
        
        // 准备执行参数
        ExecuteCodeRequest request = ExecuteCodeRequest.builder()
                .code("public class Main { public static void main(String[] args) { System.out.println(\"Hello\"); } }")
                .language("java")
                .inputList(java.util.Arrays.asList("input1", "input2"))
                .build();
        
        // 1. 使用接口类型接收不同的实现类对象
        System.out.println("1. 使用接口类型接收不同的实现类对象");
        CodeSandbox codeSandbox1 = CodeSandboxFactory.newInstance("example");
        CodeSandbox codeSandbox2 = CodeSandboxFactory.newInstance("remote");
        CodeSandbox codeSandbox3 = CodeSandboxFactory.newInstance("thirdParty");
        
        // 2. 多态调用 - 同样的接口调用，不同的实现
        System.out.println("2. 多态调用 - 同样的接口调用，不同的实现");
        executeCodeWithLogging(codeSandbox1, request, "示例沙箱");
        executeCodeWithLogging(codeSandbox2, request, "远程沙箱");
        executeCodeWithLogging(codeSandbox3, request, "第三方沙箱");
        
        // 3. 使用代理增强功能
        System.out.println("3. 使用代理增强功能");
        CodeSandbox proxySandbox = new CodeSandboxProxy(codeSandbox1);
        executeCodeWithLogging(proxySandbox, request, "代理增强沙箱");
        
        System.out.println("=== 多态应用演示结束 ===");
    }
    
    /**
     * 通过接口类型调用executeCode方法
     * 这就是多态的体现：同样的方法调用，不同的执行逻辑
     * 
     * @param codeSandbox 代码沙箱接口（实际运行时可能是任何实现类）
     * @param request 执行请求
     * @param sandboxType 沙箱类型描述
     */
    private void executeCodeWithLogging(CodeSandbox codeSandbox, ExecuteCodeRequest request, String sandboxType) {
        System.out.println("   调用" + sandboxType + "执行代码...");
        try {
            // 这里体现了多态：编译时是CodeSandbox接口类型，运行时是具体的实现类
            ExecuteCodeResponse response = codeSandbox.executeCode(request);
            System.out.println("   " + sandboxType + "执行结果: " + response);
        } catch (Exception e) {
            System.out.println("   " + sandboxType + "执行异常: " + e.getMessage());
        }
    }
    
    /**
     * 对比：不用多态的情况
     * 如果不使用多态，代码会是什么样？
     */
    public void withoutPolymorphism() {
        System.out.println("\n=== 不使用多态的情况 ===");
        
        ExecuteCodeRequest request = ExecuteCodeRequest.builder()
                .code("print('Hello')")
                .language("python")
                .inputList(java.util.Arrays.asList("test"))
                .build();
        
        // 假设我们要根据类型选择不同的沙箱实现
        String sandboxType = "example"; // 这个值可能来自配置文件或用户输入
        
        // 不使用多态的写法 - 需要大量的if-else判断
        if ("example".equals(sandboxType)) {
            com.yupi.zoj.judge.codesandbox.Impl.ExampleCodeSandbox exampleSandbox = 
                new com.yupi.zoj.judge.codesandbox.Impl.ExampleCodeSandbox();
            ExecuteCodeResponse response = exampleSandbox.executeCode(request);
            System.out.println("   示例沙箱执行结果: " + response);
        } else if ("remote".equals(sandboxType)) {
            com.yupi.zoj.judge.codesandbox.Impl.RemoteCodeSandbox remoteSandbox = 
                new com.yupi.zoj.judge.codesandbox.Impl.RemoteCodeSandbox();
            ExecuteCodeResponse response = remoteSandbox.executeCode(request);
            System.out.println("   远程沙箱执行结果: " + response);
        } else if ("thirdParty".equals(sandboxType)) {
            com.yupi.zoj.judge.codesandbox.Impl.ThirdPartyCodeSandbox thirdPartySandbox = 
                new com.yupi.zoj.judge.codesandbox.Impl.ThirdPartyCodeSandbox();
            ExecuteCodeResponse response = thirdPartySandbox.executeCode(request);
            System.out.println("   第三方沙箱执行结果: " + response);
        }
        
        System.out.println("=== 不使用多态演示结束 ===");
        System.out.println("问题：每次添加新的沙箱类型都需要修改这里的代码！");
    }
    
    /**
     * 多态的优势总结
     */
    public void polymorphismAdvantages() {
        System.out.println("\n=== 多态的优势 ===");
        System.out.println("1. 可扩展性：添加新的代码沙箱实现不需要修改现有代码");
        System.out.println("2. 可维护性：统一的接口调用，逻辑清晰");
        System.out.println("3. 灵活性：运行时决定具体使用哪个实现");
        System.out.println("4. 解耦合：调用方不依赖具体实现类");
        System.out.println("5. 符合开闭原则：对扩展开放，对修改关闭");
        System.out.println("===");

        // 演示添加新实现的容易程度
        System.out.println("\n假设我们要添加一个新的沙箱实现 'DockerCodeSandbox'：");
        System.out.println("1. 创建新的实现类 'DockerCodeSandbox implements CodeSandbox'");
        System.out.println("2. 在 CodeSandboxType 枚举中添加 DOCKER 类型");
        System.out.println("3. 在 CodeSandboxFactory 中注册该类型");
        System.out.println("4. 完成！不需要修改任何现有调用代码");
    }
}