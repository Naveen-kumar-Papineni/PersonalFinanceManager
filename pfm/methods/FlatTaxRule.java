package pfm.methods;

public class FlatTaxRule implements TaxRule {

    @Override
    public double applyTax(double amount) {
        return amount * 0.9; // 10% reduction
    }
}
