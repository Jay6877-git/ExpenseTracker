package com.jaypatel.expensetracker.formatting;

import com.jaypatel.expensetracker.model.Expense;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Formats {@link Expense} objects as CSV rows:
 * Header: Id,Description,Amount,Category
 *
 * CSV rules:
 * - Double quotes inside fields are escaped by doubling them.
 * - Fields are quoted only if they contain a comma or a quote.
 * - Newlines are replaced with spaces to keep one row per expense.
 * - Amounts are formatted with US locale and two decimals (e.g., 12.50).
 */
public final class CsvExpenseFormatter implements ExpenseFormatter {

    /**
     * Returns the CSV header line corresponding to the Expense columns.
     *
     * @return a comma-separated header line, e.g. {@code "Id,Description,Amount,Category"}
     */
    @Override
    public String header(){
        return "Id,Description,Amount,Category";
    }

    /**
     * Formats a single {@link Expense} into a valid CSV line according to the rules
     * defined above. Handles field sanitization and escaping automatically.
     *
     * @param e the expense to format
     * @return a single CSV line (no trailing newline character)
     */
    @Override
     public String format(Expense e) {
        // Sanitize first (escape quotes, remove newlines, trim)
        String description = sanitize(e.getDescription());
        String category = sanitize(e.getCategory());
        String amount = formatAmount(e.getAmount());
        int id = e.getId();

        // Quote only when needed (after sanitize)
        description = quoteIfNeeded(description);
        category = quoteIfNeeded(category);

        return id + "," + description + "," + amount + "," + category;
    }

    /**
     * Escapes problematic characters from a text field and normalizes it for CSV output.
     * <ul>
     *   <li>Replaces double quotes with doubled quotes.</li>
     *   <li>Removes carriage returns and newlines.</li>
     *   <li>Trims leading/trailing whitespace.</li>
     * </ul>
     *
     * @param s the original string (nullable)
     * @return a cleaned string safe for CSV inclusion
     */
    public static String sanitize (String s) {
        if (s == null) return "";

        return s.replace("\"","\"\"").
                replace("\n"," ").
                replace("\r"," ").trim();
    }

    /**
     * Adds double quotes around a field if it contains a comma or a quote.
     *
     * @param s the sanitized string
     * @return the quoted string if needed, otherwise the original string
     */
    public static String quoteIfNeeded(String s) {
        return (s.contains(",") || s.contains("\"")) ? "\"" + s + "\"" : s;
    }

    /**
     * Formats a numeric amount into a localized currency-style value
     * with two decimal digits using US formatting rules.
     *
     * @param amount the raw amount as a double
     * @return formatted amount string (e.g., {@code "12.50"})
     */
    private static String formatAmount(double amount) {
        DecimalFormat df = (DecimalFormat) NumberFormat.getNumberInstance(Locale.US);
        df.applyPattern("0.00"); // or "0.##"
        return df.format(amount);
    }
}
