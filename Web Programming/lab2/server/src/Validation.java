import java.math.BigDecimal;
import java.util.Set;
import java.util.regex.Pattern;

public final class Validation {

    private Validation() {}

    private static final Set<String> X_ALLOWED =
        Set.of("-4", "-3", "-2", "-1", "0", "1", "2", "3", "4");

    private static final Pattern NUMBER =
        Pattern.compile("-?\\d+(\\.\\d+)?");

    public static final class Parsed {
        public final BigDecimal x;
        public final BigDecimal y;
        public final BigDecimal r;

        public final String xString;
        public final String yString;
        public final String rString;

        Parsed(BigDecimal x, BigDecimal y, BigDecimal r,
               String xs, String ys, String rs) {
            this.x = x;
            this.y = y;
            this.r = r;
            this.xString = xs;
            this.yString = ys;
            this.rString = rs;
        }
    }

    public static final class ValidationException
            extends RuntimeException {
        public ValidationException(String msg) {
            super(msg);
        }
    }

    public static Parsed validateForm(
            String xRaw, String yRaw, String rRaw) {

        if (xRaw == null || !X_ALLOWED.contains(xRaw)) {
            throw new ValidationException("Некорректное значение X.");
        }

        BigDecimal x = new BigDecimal(xRaw);
        BigDecimal y = parseNumber(yRaw, "Y", "-3", "3");
        BigDecimal r = parseR(rRaw);

        return new Parsed(x, y, r, xRaw, yRaw, rRaw);
    }

    private static BigDecimal parseNumber(
            String raw, String name, String min, String max) {

        if (raw == null || raw.isEmpty()
                || !NUMBER.matcher(raw).matches()) {
            throw new ValidationException(
                "Некорректное значение " + name + "."
            );
        }

        BigDecimal value = new BigDecimal(raw);

        if (value.compareTo(new BigDecimal(min)) < 0
                || value.compareTo(new BigDecimal(max)) > 0) {
            throw new ValidationException(
                name + " должен быть в диапазоне от "
                + min + " до " + max + "."
            );
        }

        return value;
    }

    private static BigDecimal parseR(String raw) {
        if (raw == null || raw.isEmpty()
                || !NUMBER.matcher(raw).matches()) {
            throw new ValidationException("Выберите значение R.");
        }

        BigDecimal value = new BigDecimal(raw);

        for (int allowed = 1; allowed <= 4; allowed++) {
            if (value.compareTo(BigDecimal.valueOf(allowed)) == 0) {
                return value;
            }
        }

        throw new ValidationException("Недопустимое значение R.");
    }
}
