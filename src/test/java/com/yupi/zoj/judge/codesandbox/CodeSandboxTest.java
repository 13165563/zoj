package com.yupi.zoj.judge.codesandbox;

import com.yupi.zoj.MainApplication;
import com.yupi.zoj.judge.codesandbox.Impl.RemoteCodeSandbox;
import com.yupi.zoj.judge.codesandbox.model.ExecuteCodeRequest;
import com.yupi.zoj.judge.codesandbox.model.ExecuteCodeResponse;
import com.yupi.zoj.model.enums.QuestionSubmitLanguageEnum;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.List;

@SpringBootTest(classes = MainApplication.class)
class CodeSandboxTest {

    @Value("${codesandbox.default-type}")
    private String type;

    @Test
    void executeCode() {
        CodeSandbox codeSandbox = new RemoteCodeSandbox();
        String language = QuestionSubmitLanguageEnum.JAVA.getValue();
        String code = "public class Main { public static void main(String[] args) { System.out.println(\"Hello World\"); } }";
        List<String> inputList = Arrays.asList("1 2", "3 4");
        ExecuteCodeRequest request = ExecuteCodeRequest.builder()
                .code(code)
                .language(language)
                .inputList(inputList)
                .build();
        ExecuteCodeResponse response = codeSandbox.executeCode(request);
        Assertions.assertNotNull(response);
    }
    @Test
    void executeCodeByProxy() {
        CodeSandbox codeSandbox = CodeSandboxFactory.newInstanceWithProxy("remote");
        codeSandbox = new CodeSandboxProxy(codeSandbox);
        String language = QuestionSubmitLanguageEnum.JAVA.getValue();
        String code = "public class Main { public static void main(String[] args) { System.out.println(\"Hello World\"); } }";
        List<String> inputList = Arrays.asList("1 2", "3 4");
        ExecuteCodeRequest request = ExecuteCodeRequest.builder()
                .code(code)
                .language(language)
                .inputList(inputList)
                .build();
        ExecuteCodeResponse response = codeSandbox.executeCode(request);
        Assertions.assertNotNull(response);
    }
}