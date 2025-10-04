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
 * - Stores data in-memory only (List + Map); exits will clear data.
 * - IDs are auto-incremented integers (starting from 1).
 *
 * Future ideas:
 * - CSV/SQLite persistence
 * - Category enum + monthly totals
 * - JUnit tests + GitHub Actions CI
 */

package com.jaypatel.expensetracker.cli;

import com.jaypatel.expensetracker.model.Expense;

import java.util.*;

/**
 * Entry point for the Expense Tracker CLI.
 *
 * <p>Loop:
 * <ol>
 *   <li>Print a prompt ("> ")</li>
 *   <li>Read a command</li>
 *   <li>Dispatch to handler (help, add, list, edit, delete, exit)</li>
 * </ol>
 *
 * <p>Storage:
 * <ul>
 *   <li><b>List&lt;Expense&gt;</b> preserves insertion order for the <em>list</em> command.</li>
 *   <li><b>Map&lt;Integer, Expense&gt;</b> enables O(1) lookup by ID for <em>edit</em>/<em>delete</em>.</li>
 * </ul>
 */
public class App {

    // ---- Constants (messages & prompt) --------------------------------------
    /** CLI prompt displayed before each user input. */
    private static final String PROMPT = "> ";

    /** Message displayed when no expenses exist. */
    private static final String MSG_EMPTY = "Expense list is empty.";

    /**
     * Applies in-place edits to an existing Expense.
     *
     * <p>Behavior:
     * <ul>
     *   <li>Empty strings for description/category → keep current value.</li>
     *   <li>Amount equal to current value → no change.</li>
     * </ul>
     *
     * @param e           target expense (mutated in-place)
     * @param description new description (empty = keep)
     * @param amount      new amount (same as old = keep)
     * @param category    new category (empty = keep)
     * @return the same expense instance after mutation
     */
    private static Expense edit_Expense(Expense e,
                                        String description,
                                        double amount,
                                        String category) {
        if (!description.isEmpty()) {
            e.setDescription(description);
        }
        if (amount != e.getAmount()){
            e.setAmount(amount);
        }
        if (!category.isEmpty()){
            e.setCategory(category);
        }
        return e;
    }

    /**
     * Prints all expenses, one per line.
     * If the list is empty, prints an informative message.
     *
     * @param expenses list of expenses to print
     */
    private static void print_Expense_List (List<Expense> expenses){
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
     * Starts the CLI loop and dispatches commands.
     *
     * @param args unused
     */
    public static void main(String[] args) {

        // --- State (in-memory) -------------------------------------------------------
        List<Expense> expenses = new ArrayList<>();         // preserves insertion order for 'list'
        Map<Integer, Expense> expenseMap = new HashMap<>(); // O(1) lookup by ID for edit/delete
        int id = 1;                                         // auto-incremented ID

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
                            "   list    List all expenses." +
                            "   edit     Edit an existing expense\n" +
                            "   delete   Delete an expense by ID");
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

                    // 4) Create + store
                    Expense e = new Expense(id, description, amount, category);
                    expenses.add(e);        // maintain display order
                    expenseMap.put(id,e);   // enable O(1) lookup by ID
                    id++;                   // advance ID counter

                    // 5) Confirm to user
                    System.out.println("Expense added: " + e.toString());
                }
                case "list" -> {
                    // --- LIST ---------------------------------------------------------
                    if (expenses.isEmpty()){
                        System.out.println(MSG_EMPTY);
                    }
                    else {
                        print_Expense_List(expenses);
                    }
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
                                print_Expense_List(expenses);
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

                    // Lookup by ID using the map (fast).
                    Expense target = expenseMap.get(parsedEditId);

                    if(target == null){
                        System.out.println("No expense with id " + parsedEditId);
                    } else {
                        // Show current values and allow Enter-to-keep for each field.
                        System.out.println("Editing: " + target.toString());

                        // Description
                        System.out.print("New description (Enter to keep '" + target.getDescription() + "') -> ");
                        editDescription = input.nextLine().trim();

                        // Amount (retry on bad number; Enter keeps old)
                        while (true) {
                            System.out.print("New amount (Enter to keep '" + target.getAmount() + "') -> ");

                            String amtStr = input.nextLine().trim();
                            if (amtStr.isEmpty()) {
                                editAmount = target.getAmount();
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
                                System.out.println(PROMPT);
                            }
                        }

                        // Category
                        System.out.print("New category (Enter to keep '" + target.getCategory() + "') -> ");
                        editCategory = input.nextLine().trim();

                        // Apply in-place mutation (keeps list + map in sync because it's the same object)
                        edit_Expense(target, editDescription, editAmount, editCategory);

                        System.out.println("Updated: " + target);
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
                                print_Expense_List(expenses);
                                System.out.print("Enter ID of expense to delete -> ");
                            }
                            continue;
                        }
                        try {
                            deleteId = Integer.parseInt(strDeleteId);
                            break; // valid number, break out of loop
                        } catch (NumberFormatException e){
                            System.out.println("Invalid input. Please enter a valid number.");
                            System.out.println(PROMPT);
                        }
                    }

                    // Lookup and remove from both map (by key) and list (by object reference).
                    Expense target = expenseMap.get(deleteId);
                    if (target == null){
                        System.out.println("No expense with id " + deleteId);
                    } else {
                        expenseMap.remove(deleteId);    // remove from map by ID
                        expenses.remove(target);        // remove the same object from list
                        System.out.println("Deleted : " + target.toString());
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
