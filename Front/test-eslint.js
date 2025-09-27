// 这个文件用于测试ESLint可视化功能

const test = '双引号字符串'  // ESLint会提示应该使用单引号

function testFunction() {
// eslint-disable-next-line no-console
    console.log('缩进错误')  // 缩进应该是4个空格，双引号应该改为单引号
}

var variableName = 'test'  // 变量名应该使用camelCase，双引号应该改为单引号