package com.example.computerscience.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

public class EmailValidator implements ConstraintValidator<Email, String> {
    // 邮箱正则表达式
    private static final String EMAIL_REGEX = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
    private static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isEmpty()) {
            // 允许为空，非空校验可以使用@NotNull等其他注解
            return true;
        }
        return EMAIL_PATTERN.matcher(value).matches();
    }
}
/**^[a-zA-Z0-9_+&*-]+：用户名部分，允许字母、数字、下划线和特定符号

(?:\.[a-zA-Z0-9_+&*-]+)*：允许点号分隔的多个用户名部分

@：必须包含@符号

(?:[a-zA-Z0-9-]+\.)+：域名部分，允许字母、数字、连字符和点号

[a-zA-Z]{2,7}$：顶级域名，2-7个字母 */