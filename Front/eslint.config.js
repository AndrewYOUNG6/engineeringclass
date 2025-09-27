const js = require('@eslint/js')
const globals = require('globals')
const vuePlugin = require('eslint-plugin-vue')
const tsPlugin = require('@typescript-eslint/eslint-plugin')

module.exports = [
    // 基础配置
    {
        name: 'base-config',
        files: ['**/*.{js,vue,ts}'],
        languageOptions: {
            globals: {
                ...globals.browser,
                ...globals.node,
                ...globals.es2021,
            },
            ecmaVersion: 'latest',
            sourceType: 'module',
        },
        rules: {
            ...js.configs.recommended.rules,
            // --- 代码格式规则 ---
            'indent': ['error', 4],
            'max-len': ['error', { code: 120 }],
            'lines-between-class-members': ['error', 'always', { exceptAfterSingleLine: true }],
            'padding-line-between-statements': [
                'error',
                { blankLine: 'always', prev: ['block-like', 'if', 'for', 'while', 'switch'], next: '*' },
                { blankLine: 'always', prev: '*', next: ['block-like', 'if', 'for', 'while', 'switch', 'return'] }
            ],
            // --- 基本规则 ---
            'quotes': ['error', 'single'],
            'semi': ['error', 'never'],
            'no-console': 'warn',
            'no-debugger': 'warn',
        },
    },
  
    // Vue 文件配置
    {
        name: 'vue-config',
        files: ['**/*.vue'],
        languageOptions: {
            parser: vuePlugin.parser,
            parserOptions: {
                parser: require('@typescript-eslint/parser'),
                ecmaVersion: 'latest',
                sourceType: 'module',
            },
        },
        plugins: {
            vue: vuePlugin,
        },
        rules: {
            'vue/html-indent': ['error', 4],
            'vue/component-name-in-template-casing': ['error', 'PascalCase'],
            'vue/name-property-casing': ['error', 'PascalCase'],
        },
    },
  
    // TypeScript 文件配置
    {
        name: 'typescript-config',
        files: ['**/*.ts'],
        languageOptions: {
            parser: require('@typescript-eslint/parser'),
        },
        plugins: {
            '@typescript-eslint': tsPlugin,
        },
        rules: {
            '@typescript-eslint/naming-convention': [
                'error',
                // 变量/方法：小驼峰
                {
                    selector: ['variable', 'function'],
                    format: ['camelCase'],
                    leadingUnderscore: 'allow',
                },
                // 类名/接口名：大驼峰
                {
                    selector: 'typeLike',
                    format: ['PascalCase'],
                },
                // 枚举项全大写 + 下划线
                {
                    selector: 'enumMember',
                    format: ['UPPER_CASE']
                }
            ],
        },
    },
]