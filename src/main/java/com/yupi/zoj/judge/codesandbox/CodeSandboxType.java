package com.yupi.zoj.judge.codesandbox;

import lombok.Getter;

/**
 * 代码沙箱类型枚
 */
@Getter
public enum CodeSandboxType {
    
    /**
     * 示例代码沙箱
     */
    EXAMPLE("example", "示例代码沙箱"),
    
    /**
     * 远程代码沙箱
     */
    REMOTE("remote", "远程代码沙箱"),
    
    /**
     * 第三方代码沙箱
     */
    THIRD_PARTY("thirdParty", "第三方代码沙箱");

    /**
     * 类型值
     */
    private final String value;

    /**
     * 描述
     */
    private final String description;

    CodeSandboxType(String value, String description) {
        this.value = value;
        this.description = description;
    }

    /**
     * 根据值获取枚举类型
     *
     * @param value 值
     * @return 对应的枚举类型
     */
    public static CodeSandboxType getEnumByValue(String value) {
        for (CodeSandboxType type : CodeSandboxType.values()) {
            if (type.value.equals(value)) {
                return type;
            }
        }
        return null;
    }
}