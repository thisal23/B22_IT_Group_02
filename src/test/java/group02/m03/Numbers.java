package group02.m03;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Numbers {

    private Numbers() {
    }

    public static String money(Object value) {
        return new BigDecimal(value.toString()).setScale(2, RoundingMode.UNNECESSARY).toPlainString();
    }

    public static Object jsonValue(String raw) {
        if (raw.matches("-?\\d+")) {
            return Integer.valueOf(raw);
        }
        if (raw.matches("-?\\d+\\.\\d+")) {
            return new BigDecimal(raw);
        }
        return raw;
    }
}
