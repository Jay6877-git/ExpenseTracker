package com.jaypatel.expensetracker.formatting;

import com.jaypatel.expensetracker.model.Expense;

/**
 * Defines how an {@link Expense} is converted into a formatted string output.
 *
 * <p>Used by components such as CSV writers or console printers
 * to generate consistent headers and line formats.</p>
 */
public interface ExpenseFormatter {
    /**
     * Returns the header row to be written before formatted expenses.
     *
     * @return a string representing the header line (e.g., column names)
     */
    String header();

    /**
     * Converts an {@link Expense} into its formatted string representation.
     *
     * @param e the expense to format
     * @return the formatted string (without trailing newline)
     */
    String format(Expense e);
}
