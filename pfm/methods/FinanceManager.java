package pfm.methods;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

import pfm.exceptions.*;

public class FinanceManager {

    // Read transactions from CSV (FIXED)
    public static List<Transaction> readTransactions(String fileName) throws Exception {

        List<Transaction> list = new ArrayList<>();

        InputStream is = FinanceManager.class
                .getClassLoader()
                .getResourceAsStream(fileName);

        if (is == null) {
            throw new FileNotFoundException(fileName + " not found in src/resources");
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {

            String line;
            boolean isFirstLine = true; // ✅ HEADER FLAG

            while ((line = br.readLine()) != null) {

                // ✅ Skip CSV header
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }

                if (line.trim().isEmpty())
                    continue;

                String[] data = line.split(",");

                if (data.length < 4)
                    continue;

                String date = data[0].trim();
                String type = data[1].trim();
                String category = data[2].trim();

                double amount;
                try {
                    amount = Double.parseDouble(data[3].trim());
                } catch (NumberFormatException e) {
                    continue; // skip bad row
                }

                if ("INCOME".equalsIgnoreCase(type)) {
                    list.add(new Income(date, category, amount));
                } else if ("EXPENSE".equalsIgnoreCase(type)) {
                    list.add(new Expense(date, category, amount));
                }
            }
        }
        return list;
    }

    // Group by category
    public static Map<String, Double> groupByCategory(List<Transaction> list) {
        return list.stream()
                .collect(Collectors.groupingBy(
                        t -> t.category,
                        Collectors.summingDouble(t -> t.amount)
                ));
    }


    // Generate monthly report
    public static Report generateMonthlyReport(
            List<Transaction> list,
            TaxRule taxRule,
            double budgetLimit) throws OverBudgetException {

        double totalIncome = list.stream()
                .filter(t -> "INCOME".equalsIgnoreCase(t.getType()))
                .mapToDouble(t -> t.amount)
                .sum();

        double totalExpense = list.stream()
                .filter(t -> "EXPENSE".equalsIgnoreCase(t.getType()))
                .mapToDouble(t -> t.amount)
                .sum();

        double adjustedExpense =
                (taxRule == null) ? totalExpense : taxRule.applyTax(totalExpense);

        if (adjustedExpense > budgetLimit) {
            System.out.println(
                " WARNING: Budget Exceeded! Expense: " + adjustedExpense
            );
        }


        double savingsRatio =
                totalIncome == 0 ? 0 :
                        (totalIncome - adjustedExpense) / totalIncome;

        return new Report(totalIncome, adjustedExpense, savingsRatio);
    }

    // Write monthly summary
    public static void writeMonthlySummary(Report report) throws Exception {
        try (FileWriter fw = new FileWriter("monthly_summary.csv")) {
            fw.write("Total Income,Total Expense,Savings Ratio\n");
            fw.write(report.getTotalIncome() + ","
                    + report.getTotalExpense() + ","
                    + report.getSavingsRatio());
        }
    }
}
