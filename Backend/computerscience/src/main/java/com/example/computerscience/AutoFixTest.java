package com.example.computerscience;

import java.util.*;

/**
 * 测试阿里巴巴代码规范的示例类 - 包含可自动修复的问题
 * 
 * @author Developer
 * @version 1.0
 */
public class AutoFixTest {
    
    // ✅ 可自动修复：常量名应该大写
    private static final String test_constant = "test";
    
    // ✅ 可自动修复：成员变量名应该小驼峰
    private String UserName;
    
    // ✅ 可自动修复：方法名应该小驼峰
    public void TestMethod() {
        System.out.println("测试方法");
    }
    
    /**
     * 测试方法
     * 
     * @param input 输入参数
     * @return 处理结果
     */
    public String processData(String input) {
        // ⚠️ 部分支持修复：魔法数字（可能需要手动定义常量）
        if (input.length() > 10) {
            return "too long";
        }
        
        // ❌ 不支持自动修复：空的catch块
        try {
            Integer.parseInt(input);
        } catch (Exception e) {
            // 空的catch块 - 需要手动添加处理逻辑
        }
        
        return input.toUpperCase();
    }
    
    /**
     * 另一个测试方法
     * 
     * @param list 列表参数
     */
    public void anotherTestMethod(List<String> list) {
        // ✅ 可自动修复：未使用的import（如果未使用java.util.*）
        // ⚠️ 魔法数字
        for (int i = 0; i < 10; i++) {
            System.out.println(i);
        }
        
        // ✅ 可自动修复：未使用的变量
        String unusedVariable = "unused";
        
        // ✅ 可自动修复：简化布尔表达式
        boolean flag = true;
        if (flag == true) {
            System.out.println("简化前");
        }
    }
    
    // ✅ 可自动修复：内部类名应该使用大驼峰
    public class testInnerClass {
        // 空的内部类
    }
    
    // ✅ 可自动修复：枚举命名
    enum color {
        RED, GREEN, BLUE
    }

    public static String getTestConstant() {
        return test_constant;
    }

    public String getUserName() {
        return UserName;
    }

    public void setUserName(String userName) {
        UserName = userName;
    }
}