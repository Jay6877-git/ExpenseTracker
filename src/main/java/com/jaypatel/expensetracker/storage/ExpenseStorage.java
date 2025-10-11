package com.jaypatel.expensetracker.storage;

import com.jaypatel.expensetracker.formatting.CsvExpenseFormatter;
import com.jaypatel.expensetracker.formatting.ExpenseFormatter;
import com.jaypatel.expensetracker.model.Expense;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.List;

/**
 * Handles writing {@link Expense} data to a CSV file.
 * <p>
 * Uses an {@link ExpenseFormatter} (default: {@link CsvExpenseFormatter})
 * to output a header line followed by one row per expense.
 * </p>
 */
public class ExpenseStorage {

    // Formatter used to convert Expense objects into CSV lines
    private final ExpenseFormatter formatter = new CsvExpenseFormatter();

    /**
     * Writes the provided expense list to the specified CSV file using UTF-8 encoding.
     * Existing files are truncated; new files are created automatically.
     *
     * @param filePath target CSV file path
     * @param list     list of expenses to write
     * @return {@code true} if writing succeeded, {@code false} if an error occurred
     */
    public boolean writeCSVFile (Path filePath, List<Expense> list) {

        try (
                // Create or overwrite file with UTF-8 encoding
                BufferedWriter bw = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING,StandardOpenOption.CREATE);
                // Wrap BufferedWriter in PrintWriter for easy line writing
                PrintWriter writer = new PrintWriter(bw)) {
            // Write CSV heade
            writer.println(formatter.header());

            // Write one formatted line per expense
            for (Expense e : list){
                writer.println(formatter.format(e));
            }
            return true;
        } catch (IOException e){
            // Log and return failure
            System.err.println("Error writing file: " + e.getMessage());
            e.printStackTrace();
        }
        return false; // Something went wrong
    }
}
