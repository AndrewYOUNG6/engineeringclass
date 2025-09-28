#!/bin/bash

# 阿里巴巴Java代码规范测试脚本
# 用于验证阿里巴巴规范插件的功能

echo "=== 阿里巴巴Java代码规范测试 ==="

# 检查Java环境
echo "1. 检查Java环境..."
java -version
echo ""

# 检查Maven环境
echo "2. 检查Maven环境..."
mvn -version
echo ""

# 编译项目
echo "3. 编译项目..."
cd computerscience
mvn clean compile
echo ""

# 运行阿里巴巴规范检查（如果配置正确）
echo "4. 尝试运行阿里巴巴规范检查..."
# 注意：需要先配置正确的规则集路径
# mvn pmd:check

echo "5. 检查测试文件中的规范问题..."
echo "测试文件：src/main/java/com/example/computerscience/TestCode.java"
echo ""
echo "预期检测到的问题："
echo "- 常量命名：test_constant → TEST_CONSTANT"
echo "- 成员变量命名：UserName → userName"
echo "- 内部类命名：testInnerClass → TestInnerClass"
echo "- 魔法数字：10"
echo "- System.out使用"
echo "- 空的catch块"
echo "- 未使用变量"
echo ""

echo "=== 测试完成 ==="
echo ""
echo "下一步："
echo "1. 在IntelliJ IDEA中安装阿里巴巴插件"
echo "2. 右键点击TestCode.java文件"
echo "3. 选择'编码规范扫描'"
echo "4. 查看检测结果并修复问题"