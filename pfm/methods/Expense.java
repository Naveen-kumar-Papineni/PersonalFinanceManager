package pfm.methods;

import pfm.exceptions.InvalidCurrencyException;

public class Expense extends Transaction {

    public Expense(String date, String category, double amount)
            throws InvalidCurrencyException {
        super(date, category, amount);
    }

    @Override
    public String getType() {
        return "EXPENSE";
    }
}
