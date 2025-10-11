package com.jaypatel.expensetracker.utility;

import java.util.List;

/**
 * Validates and normalizes user-provided CSV file names.
 *
 * <p>Returns one of two kinds of strings:
 * <ul>
 *   <li>A valid, normalized file name ending with <code>.csv</code></li>
 *   <li>An error message prompting the user to re-enter a name</li>
 * </ul>
 *
 * <p>This design lets the caller detect validity by checking
 * <code>endsWith(".csv")</code>.</p>
 */
public class FilePathValidator {
    /** Characters not allowed in file names on most platforms. */
    private final List<String> INVALID_CHARS = List.of(":", "*", "?", "\"", "<", ">", "|");

    /**
     * Validates a given file name or path string.
     *
     * @param filePath raw user input
     * @return a valid normalized CSV file name, or a user-facing message
     */
    public String validatePath(String filePath){

        if (filePath == null || filePath.isBlank()){
            return "expense.csv";
        }

        filePath = filePath.trim();

        // Check for invalid characters
        for (String c : INVALID_CHARS){
            if (filePath.contains(c)){
                System.out.println();
                return "Name contains invalid Character\n" +
                        "Enter file name again -> ";
            }
        }

        // Disallow full/relative paths; only file names are accepted
        if (filePath.contains("\\") || filePath.contains("/")){
            return "File path not accepted.\n" +
                    "Enter file name again -> ";
        }

        // Add .csv if no extension
        if (!filePath.contains(".")){
            return filePath + ".csv";
        }

        // Only one '.' allowed (prevents 'my.file.csv.csv')
        if (filePath.indexOf(".") != filePath.lastIndexOf(".")){
            return "File path contains more than one . extensions\n" +
                    "Enter file name again ->";
        }

        // Handle trailing dot: "expenses." → "expenses.csv"
        if(filePath.endsWith(".")){
            return filePath + "csv";
        }

        // Must end with .csv
        if (filePath.endsWith(".csv")){
            return filePath;
        }
        return "File name contains invalid extension only '.csv' accepted\n" +
                "Enter file name again -> ";
    }
}
