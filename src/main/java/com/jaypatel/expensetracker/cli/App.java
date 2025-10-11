/**
 * Expense Tracker CLI (learning project)
 *
 * Features:
 * - add:    add a new expense (description, amount, category)
 * - list:   list all expenses
 * - edit:   update an existing expense by ID (press Enter to keep a field)
 * - delete: remove an expense by ID (with list-on-demand prompt)
 *
 * Notes:
 * - Stores data in-memory (via ExpenseService); data is cleared on exit.
 * - IDs are auto-incremented integers (starting from 1).
 *
 * Future ideas:
 * - CSV/SQLite persistence
 * - Category enum + monthly totals
 * - JUnit tests + GitHub Actions CI
 */

package com.jaypatel.expensetracker.cli;

import com.jaypatel.expensetracker.model.Expense;

import com.jaypatel.expensetracker.service.ExpenseService;
import com.jaypatel.expensetracker.utility.FilePathValidator;

import java.nio.file.Path;
import java.util.*;

/**
 * Entry point for the Expense Tracker CLI.
 *
 * <p>Loop:</p>
 * <ol>
 *   <li>Print a prompt ({@code "> "})</li>
 *   <li>Read a command</li>
 *   <li>Dispatch to handler (help, add, list, edit, delete, exit)</li>
 * </ol>
 *
 * <p>Responsibilities:</p>
 * <ul>
 *   <li><b>CLI (this class):</b> user I/O (prompts, parsing, printing)</li>
 *   <li><b>Service layer:</b> business logic and data management</li>
 * </ul>
 */
public class App {

    // ---- Constants (messages & prompt) --------------------------------------

    /** CLI prompt displayed before each user input. */
    private static final String PROMPT = "> ";

    /** Message displayed when no expenses exist. */
    private static final String MSG_EMPTY = "Expense list is empty.";


    /**
     * Prints all expenses, one per line. If the list is empty, prints an informative message.
     *
     * @param expenses list (read-only view) of expenses to print
     */
    private static void printExpenseList(List<Expense> expenses){
        if (expenses.isEmpty()){
            System.out.println("Expense list is empty.");
        }
        else {
            for (Expense e : expenses){
                System.out.println(e.toString());
            }
        }
    }

    /**
     * Starts the CLI loop and dispatches commands to the service layer.
     *
     * @param args unused
     */
    public static void main(String[] args) {

        // Service layer: owns data structures and ID assignment
        ExpenseService service = new ExpenseService();

        // Read-only "live view" of expenses; reflects updates made by service
        List<Expense> expenses = service.listAll();

        String optionSelect;
        Scanner input = new Scanner(System.in);

        System.out.println("Expense Tracker – type 'help', 'exit', 'add', 'list', 'edit', 'delete'");

        // Main REPL loop: read -> parse -> handle -> repeat
        do {
            System.out.print(PROMPT);

            // Read a full line, normalize to lower-case command
            optionSelect = input.nextLine().trim().toLowerCase();

            switch (optionSelect) {
                case "help" -> {
                    // Keep help text aligned and complete (covers all implemented commands).
                    System.out.println("Available commands:\n" +
                            "   help    Show this 'help' message \n" +
                            "   exit    Quit the application\n" +
                            "   add     Add a new expense\n" +
                            "   list    List all expenses.\n" +
                            "   edit    Edit an existing expense\n" +
                            "   delete  Delete an expense by ID\n" +
                            "   save    Save expenses to a CSV file");
                }
                case "exit" -> {
                    // Graceful shutdown message; loop condition will exit after this iteration.
                    System.out.println("Bye!");
                }
                case "add" -> {
                    // --- ADD ----------------------------------------------------------
                    String description, category;
                    String strAmount;
                    double amount;

                    // 1) Description (free text)
                    System.out.print("Enter description -> ");
                    description = input.nextLine().trim();

                    // 2) Amount (validated numeric, non-negative)
                    // Defensive loop: keep asking until we get a valid, non-negative amount
                    while(true){
                        System.out.print("Enter the Amount -> ");
                        strAmount = input.nextLine();
                        try {
                            amount = Double.parseDouble(strAmount);
                            if (amount < 0){
                                System.out.println("Amount cannot be negative.");
                            } else {
                                break;
                            }
                        }
                        catch (NumberFormatException e) {
                            System.out.println("Invalid number. Try again.");
                        }
                    }

                    // 3) Category (free text for now)
                    System.out.print("Enter the category -> ");
                    category = input.nextLine().trim();

                    // 4) Create + store via service layer
                    Expense e = service.add(description, amount, category);

                    // 5) Confirm to user
                    System.out.println("Expense added: " + e.toString());
                }
                case "list" -> {
                    // --- LIST --------------------------------------------------------
                    printExpenseList(expenses);
                }
                case "edit" -> {
                    // --- EDIT ---------------------------------------------------------
                    int parsedEditId = -1;
                    String editId;
                    String editDescription, editCategory;
                    double editAmount;

                    // Prompt supports inline 'list' to help recall IDs.
                    System.out.print("Enter ID of expense to edit (type 'list' to view all expenses) -> ");

                    // Loop until we get a valid integer ID (or show the list and re-prompt).
                    while (true){
                        editId = input.nextLine().trim();

                        if ("list".equalsIgnoreCase(editId)){
                            if (expenses.isEmpty()){
                                System.out.println(MSG_EMPTY);
                            } else {
                                printExpenseList(expenses);
                                System.out.print("Enter ID of expense to edit -> ");
                            }
                            continue;
                        }
                        try {
                            parsedEditId = Integer.parseInt(editId);
                            break; // valid number, break out of loop
                        } catch (NumberFormatException e){
                            System.out.println("Invalid input. Please enter a valid number.");
                            System.out.print("Enter ID of expense to edit -> ");
                        }
                    }

                    // Lookup by ID via service
                    Optional<Expense> target = service.findById(parsedEditId);

                    if(target.isEmpty()){
                        System.out.println("No expense with id " + parsedEditId);
                    } else {
                        // Unwrap once and reuse
                        Expense current = target.get();
                        System.out.println("Editing: " + current.toString());

                        // Description (Enter keeps existing)
                        System.out.print("New description (Enter to keep '" + current.getDescription() + "') -> ");
                        editDescription = input.nextLine().trim();

                        // Amount (retry on bad number; Enter keeps old)
                        while (true) {
                            System.out.print("New amount (Enter to keep '" + current.getAmount() + "') -> ");

                            String amtStr = input.nextLine().trim();
                            if (amtStr.isEmpty()) {
                                editAmount = current.getAmount();
                                break;
                            }
                            try {
                                editAmount = Double.parseDouble(amtStr);
                                if (editAmount < 0){
                                    System.out.println("Amount cannot be negative.");
                                }else {
                                    break;
                                }
                            }
                            catch (NumberFormatException e) {
                                System.out.println("Invalid number. Try again.");
                                System.out.print(PROMPT);
                            }
                        }

                        // Category (Enter keeps existing)
                        System.out.print("New category (Enter to keep '" + current.getCategory() + "') -> ");
                        editCategory = input.nextLine().trim();

                        // Apply edits (service mutates the existing object in place)
                        service.edit(parsedEditId, editDescription, editAmount, editCategory);

                        System.out.println("Updated: " + current.toString());
                    }
                }
                case "delete" -> {
                    // --- DELETE -------------------------------------------------------
                    int deleteId = -1;
                    String strDeleteId;
                    System.out.print("Enter ID of expense to delete (type 'list' to view all expenses) -> ");

                    // Loop until we get a valid integer ID (or show the list and re-prompt).
                    while (true){
                        strDeleteId = input.nextLine().trim();

                        if ("list".equalsIgnoreCase(strDeleteId)){
                            if (expenses.isEmpty()){
                                System.out.println(MSG_EMPTY);
                            } else {
                                printExpenseList(expenses);
                                System.out.print("Enter ID of expense to delete -> ");
                            }
                            continue;
                        }
                        try {
                            deleteId = Integer.parseInt(strDeleteId);
                            break; // valid number, break out of loop
                        } catch (NumberFormatException e){
                            System.out.println("Invalid input. Please enter a valid number.");
                            System.out.print(PROMPT);
                        }
                    }

                    // Look up (for confirmation print) and then remove via service
                    Optional<Expense> target = service.findById(deleteId);

                    // Lookup and remove from both map (by key) and list (by object reference).
                    if (service.deleteById(deleteId)){
                        System.out.println("Deleted : " + target.get().toString());
                    } else {
                        System.out.println("No expense with id " + deleteId);
                    }
                }

                case "save" -> {
                    FilePathValidator validator = new FilePathValidator();

                    System.out.print("Enter name of the file (Enter to keep expenses.csv) -> ");

                    String strFilePath = input.nextLine();

                    while (true) {
                        strFilePath = validator.validatePath(strFilePath);

                        if (strFilePath.endsWith(".csv")){
                            break;
                        }
                        System.out.print(strFilePath);
                        strFilePath = input.nextLine();
                    }

                    Path filePath = Path.of(strFilePath);

                    filePath = service.saveToCSV(filePath);

                    if (filePath == null){
                        System.out.println("Failed to save file");
                    } else {
                        System.out.println(filePath.toAbsolutePath().toString());
                    }
                }

                default -> {
                    // Unknown command safeguard.
                    System.out.println("Unknown command. Type 'help' to see options.");
                }
            }
        } while (!optionSelect.equalsIgnoreCase("exit"));

        // Close Scanner resource on exit.
        input.close();
    }
}
