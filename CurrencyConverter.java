cat << 'EOF' > CurrencyConverter.java
import java.util.LinkedHashMap;
import java.util.Map;

public class CurrencyConverter {

    public enum Direction {
        FOREIGN_TO_TWD("外幣 → 新台幣"),
        TWD_TO_FOREIGN("新台幣 → 外幣");

        private final String label;

        Direction(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private final Map<String, Double> defaultRates = new LinkedHashMap<>();

    public CurrencyConverter() {
        defaultRates.put("USD", 32.50);
        defaultRates.put("JPY", 0.215);
        defaultRates.put("EUR", 35.20);
        defaultRates.put("KRW", 0.0235);
        defaultRates.put("CNY", 4.48);
    }

    public Map<String, Double> getDefaultRates() {
        return defaultRates;
    }

    public double getDefaultRate(String currencyCode) {
        return defaultRates.getOrDefault(currencyCode, 1.0);
    }

    public double parsePositiveNumber(String rawText, String fieldName) {
        if (rawText == null || rawText.trim().isEmpty()) {
            throw new IllegalArgumentException("請輸入「" + fieldName + "」。");
        }

        double value;
        try {
            value = Double.parseDouble(rawText.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("「" + fieldName + "」必須是有效數字。");
        }

        if (Double.isNaN(value) || Double.isInfinite(value) || value <= 0) {
            throw new IllegalArgumentException("「" + fieldName + "」必須大於 0。");
        }

        return value;
    }

    public ConversionRecord convert(
            String currencyCode,
            Direction direction,
            double amount,
            double rate
    ) {
        String cleanCode = (currencyCode == null || currencyCode.trim().isEmpty())
                ? "FX"
                : currencyCode.trim().toUpperCase();

        double result;
        String formula;

        if (direction == Direction.FOREIGN_TO_TWD) {
            result = amount * rate;
            formula = String.format("%.2f %s × %.4f = %.2f TWD", amount, cleanCode, rate, result);
        } else {
            result = amount / rate;
            formula = String.format("%.2f TWD ÷ %.4f = %.2f %s", amount, rate, result, cleanCode);
        }

        return new ConversionRecord(
                direction.getLabel(),
                cleanCode,
                amount,
                rate,
                result,
                formula
        );
    }
}
EOF