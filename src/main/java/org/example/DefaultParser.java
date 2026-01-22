package org.example;

import java.math.BigDecimal;
import java.math.BigInteger;

public class DefaultParser implements MyValueTypeParser {

    @Override
    public MyValueType parse(String str) {
        if (isBigInteger(str)) {
            return MyValueType.INT;
        } else if (isBigDecimal(str)) {
            return MyValueType.FLOAT;
        } else {
            return MyValueType.STRING;
        }
    }

    private boolean isBigInteger(String str) {
        if (str == null) return false;

        String trimmed = str.trim();
        if (trimmed.isEmpty()) return false;

        try {
            new BigInteger(trimmed);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean isBigDecimal(String str) {
        if (str == null) return false;

        String trimmed = str.trim();
        if (trimmed.isEmpty()) return false;

        // Если это BigInteger — считаем INT
        if (isBigInteger(trimmed)) {
            return false;
        }

        try {
            new BigDecimal(trimmed);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}