module.exports = {
    env: {
        browser: true,
        es2021: true,
        node: true,
    },
    // 继承 Vue 官方推荐的 TypeScript 规则集
    extends: [
        'eslint:recommended',
        'plugin:vue/vue3-recommended', // 使用 Vue 3 推荐规则
        'plugin:@typescript-eslint/recommended',
    ],
    parser: 'vue-eslint-parser', // 使用 vue-eslint-parser 解析 .vue 文件
    parserOptions: {
        ecmaVersion: 'latest',
        // 使用 @typescript-eslint/parser 解析 <script> 块
        parser: '@typescript-eslint/parser',
        sourceType: 'module',
    },
    plugins: [
        'vue',
        '@typescript-eslint',
    ],
    rules: {
    // --- 代码格式规则 ---
    // 对应规范【强制】：缩进统一使用 4 个空格
        'indent': ['error', 4],
        'vue/html-indent': ['error', 4],

        // 对应规范【强制】：单行字符数不超过 120 个
        'max-len': ['error', { code: 120 }],

        // 对应规范【强制】：方法间空 1 行
        'lines-between-class-members': ['error', 'always', { exceptAfterSingleLine: true }],

        // 对应规范【强制】：代码块前后空 1 行
        'padding-line-between-statements': [
            'error',
            { blankLine: 'always', prev: ['block-like', 'if', 'for', 'while', 'switch'], next: '*' },
            { blankLine: 'always', prev: '*', next: ['block-like', 'if', 'for', 'while', 'switch', 'return'] }
        ],

        // --- 命名风格规则 ---
        '@typescript-eslint/naming-convention': [
            'error',
            // 对应规范【强制】：JS/TS 变量 / 方法：小驼峰
            {
                selector: ['variable', 'function'],
                format: ['camelCase'],
                leadingUnderscore: 'allow', // <-- 这里修正了拼写错误
            },
            // 对应规范【强制】：类名/接口名：大驼峰 (适用于TS)
            {
                selector: 'typeLike',
                format: ['PascalCase'],
            },
            // 对应规范【强制】：枚举项全大写 + 下划线
            {
                selector: 'enumMember',
                format: ['UPPER_CASE']
            }
        ],
        // 对应规范【强制】：Vue 组件文件：大驼峰
        'vue/component-name-in-template-casing': ['error', 'PascalCase'],
        'vue/name-property-casing': ['error', 'PascalCase'],

        // --- 注释规约 ---
        // 对应规范【强制】：组件 / 工具函数：JSDoc 注释
        'require-jsdoc': ['warn', {
            require: {
                FunctionDeclaration: true,
                MethodDefinition: false,
                ClassDeclaration: false,
                ArrowFunctionExpression: false,
                FunctionExpression: false
            }
        }],

        // --- 其他推荐规则 ---
        'quotes': ['error', 'single'],
        'semi': ['error', 'never'],
        'no-console': process.env.NODE_ENV === 'production' ? 'warn' : 'off',
        'no-debugger': process.env.NODE_ENV === 'production' ? 'warn' : 'off',
    },
}