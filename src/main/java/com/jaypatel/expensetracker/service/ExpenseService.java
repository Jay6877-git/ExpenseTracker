package com.jaypatel.expensetracker.service;

import java.nio.file.Path;
import java.util.*;
import com.jaypatel.expensetracker.model.Expense;
import com.jaypatel.expensetracker.storage.ExpenseStorage;

/**
 * Service class responsible for managing all expense operations.
 * <p>
 * This class encapsulates business logic for creating, listing, editing, and deleting
 * {@link Expense} objects. It maintains an internal {@code List} to preserve insertion order
 * and a {@code Map} for fast lookups by expense ID.
 * </p>
 *
 * <p>Designed for use by the CLI layer (App.java).</p>
 */
public class ExpenseService {
    /** Ordered list of expenses (preserves insertion order for listing). */
    private final List<Expense> expenses = new ArrayList<>();

    /** Fast lookup of expenses by ID. */
    private final Map<Integer, Expense> expenseMap = new HashMap<>();

    /** Counter to assign unique IDs to each expense. */
    private int nextId = 1;

    /**
     * Adds a new expense to the tracker.
     *
     * @param description a short explanation of the expense
     * @param amount      the monetary value of the expense (must be non-negative)
     * @param category    the category (e.g., "Food", "Travel"); defaults to "Uncategorized" if blank
     * @return the newly created {@link Expense} object
     * @throws IllegalArgumentException if the amount is negative
     */
    public Expense add(String description, double amount, String category){
        if (amount < 0) throw new IllegalArgumentException("amount cannot be negative");

        // Safely handle null or blank values
        String d = description == null ? "" : description.trim();
        String c = category == null ? "Uncategorized" : category.trim();

        // Use "Uncategorized" if category is empty or blank
        Expense expenseToAdd = new Expense(nextId, description, amount, c.isBlank() ? "Uncategorized" : c);

        // Store in both the list and the map for consistency
        expenses.add(expenseToAdd);
        expenseMap.put(nextId, expenseToAdd);
        nextId++;

        return expenseToAdd;
    }

    /**
     * Returns an unmodifiable view of all recorded expenses.
     * <p>
     * Prevents external modification to internal data structures.
     * </p>
     *
     * @return a read-only list of all expenses
     */
    public List<Expense> listAll() {
        return Collections.unmodifiableList(expenses);
    }

    /**
     * Finds an expense by its unique ID.
     *
     * @param idToFind the ID of the expense
     * @return an {@link Optional} containing the expense if found, otherwise empty
     */
    public Optional<Expense> findById(int idToFind) {
        return Optional.ofNullable(expenseMap.get(idToFind));
    }

    /**
     * Deletes an expense by its ID.
     *
     * @param idToDelete the ID of the expense to remove
     * @return true if the expense was found and removed, false otherwise
     */
    public boolean deleteById (int idToDelete) {
        Expense expense = expenseMap.remove(idToDelete);
        if (expense == null) return false;

        // Also remove from the ordered list
        expenses.remove(expense);
        return true;
    }

    /**
     * Edits an existing expense. Only non-null and non-blank fields are updated.
     *
     * @param idToEdit   the ID of the expense to edit
     * @param description new description (or null/blank to keep unchanged)
     * @param amount      new amount (or null to keep unchanged; must be non-negative)
     * @param category    new category (or null/blank to keep unchanged)
     * @return an {@link Optional} containing the updated expense, or empty if not found
     */
    public Optional<Expense> edit(int idToEdit, String description, Double amount, String category) {
        Expense expense = expenseMap.get(idToEdit);

        if (expense == null) return Optional.empty();

        // Update fields only if valid
        if (description != null && !description.isBlank()){
            expense.setDescription(description.trim());
        }

        if (amount != null && amount >= 0 && Double.compare(amount, expense.getAmount()) != 0) {
            expense.setAmount(amount);
        }

        if (category != null && !category.isBlank()) {
            expense.setCategory(category.trim());
        }

        return Optional.of(expense);
    }

    /**
     * Saves all expenses to a CSV file using {@link ExpenseStorage}.
     *
     * @param filePath destination file path
     * @return absolute path if successful, null if save failed
     */
    public Path saveToCSV (Path filePath) {
        ExpenseStorage storage = new ExpenseStorage();

        if (expenses.isEmpty()){
            System.out.println("");
        }

        return (storage.writeCSVFile(filePath, expenses)) ? filePath.toAbsolutePath() : null;
    }

    /**
     * Checks whether there are any expenses currently stored.
     *
     * @return true if no expenses exist, false otherwise
     */
    public boolean isEmpty() {
        return expenseMap.isEmpty();
    }
}
