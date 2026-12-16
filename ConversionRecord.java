public class ConversionRecord {
    private final String directionLabel;
    private final String currencyCode;
    private final double inputAmount;
    private final double exchangeRate;
    private final double outputAmount;
    private final String formula;

    public ConversionRecord(
            String directionLabel,
            String currencyCode,
            double inputAmount,
            double exchangeRate,
            double outputAmount,
            String formula
    ) {
        this.directionLabel = directionLabel;
        this.currencyCode = currencyCode;
        this.inputAmount = inputAmount;
        this.exchangeRate = exchangeRate;
        this.outputAmount = outputAmount;
        this.formula = formula;
    }

    public double getOutputAmount() {
        return outputAmount;
    }

    public String getFormula() {
        return formula;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s", directionLabel, currencyCode, formula);
    }
}
