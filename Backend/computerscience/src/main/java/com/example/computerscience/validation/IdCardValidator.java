package com.example.computerscience.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Calendar;
import java.util.regex.Pattern;

public class IdCardValidator implements ConstraintValidator<IdCard, String> {
    // 身份证号正则表达式
    private static final String ID_CARD_REGEX = "^[1-9]\\d{5}(18|19|20)\\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\\d{3}[0-9Xx]$";
    private static final Pattern ID_CARD_PATTERN = Pattern.compile(ID_CARD_REGEX);
    // 身份证号校验码权重
    private static final int[] WEIGHT = {7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2};
    // 身份证号校验码对应值
    private static final char[] CHECK_CODE = {'1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2'};

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isEmpty()) {
            // 允许为空，非空校验可以使用@NotNull等其他注解
            return true;
        }

        // 1. 验证基本格式
        if (!ID_CARD_PATTERN.matcher(value).matches()) {
            return false;
        }

        // 2. 验证校验码
        return validateCheckCode(value);
    }

    /**
     * 验证身份证号的校验码
     */
    private boolean validateCheckCode(String idCard) {
        try {
            // 计算前17位的加权和
            int sum = 0;
            for (int i = 0; i < 17; i++) {
                int digit = Character.getNumericValue(idCard.charAt(i));
                sum += digit * WEIGHT[i];
            }
            // 计算校验码
            int remainder = sum % 11;
            char expectedCheckCode = CHECK_CODE[remainder];
            // 比较校验码
            char actualCheckCode = Character.toUpperCase(idCard.charAt(17));
            return expectedCheckCode == actualCheckCode;
        } catch (Exception e) {
            return false;
        }
    }
}