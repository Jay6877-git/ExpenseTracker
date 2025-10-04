package com.jaypatel.expensetracker.model;

/**
 * Represents a single expense entry in the Expense Tracker.
 *
 * <p>Each expense has:
 * <ul>
 *   <li><b>id</b> – a unique, auto-incremented identifier (assigned by App)</li>
 *   <li><b>description</b> – short text describing the expense (e.g., "Coffee")</li>
 *   <li><b>amount</b> – monetary value of the expense (must be non-negative)</li>
 *   <li><b>category</b> – logical grouping of the expense (e.g., "Food", "Housing")</li>
 * </ul>
 *
 * <p>Notes:
 * <ul>
 *   <li>Immutable <em>id</em>: cannot be changed after creation.</li>
 *   <li>Other fields (description, amount, category) are mutable via setters or editing flow.</li>
 *   <li>{@link #toString()} prints a human-readable representation with the ID for CLI display.</li>
 * </ul>
 */
public class Expense {
    /** Short text describing the expense. */
    private String description;

    /** Monetary amount of the expense (non-negative). */
    private double amount;

    /** Category for grouping this expense (free text). */
    private String category;

    /** Unique ID assigned at creation (immutable). */
    private final int id;

    /**
     * Constructs a new Expense.
     *
     * @param id          unique identifier assigned by the tracker
     * @param description description of the expense
     * @param amount      monetary amount (must be non-negative)
     * @param category    category of the expense
     */
    public Expense(int id, String description, double amount, String category) {
        this.description = description;
        this.amount = amount;
        this.category = category;
        this.id = id;
    }

    /** @return unique ID of this expense */
    public int getId() {
        return id;
    }

    /** @return description of the expense */
    public String getDescription() {
        return description;
    }

    /** @return amount of the expense */
    public double getAmount() {
        return amount;
    }

    /** @return category of the expense */
    public String getCategory() {
        return category;
    }

    /** Updates the description of this expense. */
    public void setAmount(double amount) {
        this.amount = amount;
    }

    /** Updates the amount of this expense. */
    public void setCategory(String category) {
        this.category = category;
    }

    /** Updates the category of this expense. */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Human-readable string representation for CLI use.
     *
     * <p>Format: <code>[#id] description - $amount (category)</code>
     * Example: <code>[#1] Coffee - $3.5 (Food)</code>
     */
    @Override
    public String toString() {
        return "[#" + id + "] " + description + " - $" + amount + " (" + category + ")";
    }
}
