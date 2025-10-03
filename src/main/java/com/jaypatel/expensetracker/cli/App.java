package com.jaypatel.expensetracker.cli;

import com.jaypatel.expensetracker.model.Expense;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {

        String option_select;
        List<Expense> expenses = new ArrayList<>();
        String description, category;
        double amount;

        Scanner input = new Scanner(System.in);

        System.out.println("Expense Tracker – type 'help' or 'exit'");

        do {
            System.out.print("> ");
            option_select = input.nextLine().trim().toLowerCase();

            switch (option_select) {
                case "help" -> {
                    System.out.println("Available commands:\n" +
                            "   help    Show this 'help' message \n" +
                            "   exit    Quit the application\n" +
                            "   add     Add a new expense\n" +
                            "   list    List all expenses.");
                }
                case "exit" -> {
                    System.out.println("Bye!");
                }
                case "add" -> {
                    System.out.print("Enter description -> ");
                    description = input.nextLine().trim();
                    System.out.print("Enter the amount -> ");
                    amount = input.nextDouble();
                    input.nextLine();
                    System.out.print("Enter the category -> ");
                    category = input.nextLine().trim();

                    Expense e = new Expense(description, amount, category);
                    expenses.add(e);

                    System.out.println("Expense added: " + e.toString());
                }
                case "list" -> {
                    if (expenses.isEmpty()){
                        System.out.println("Expense list is empty.");
                    }
                    else {
                        for (Expense e : expenses){
                            System.out.println(e.toString());
                        }
                    }
                }
                default -> {
                    System.out.println("Unknown command. Type 'help' to see options.");
                }
            }
        } while (!option_select.equalsIgnoreCase("exit"));
        input.close();
    }
}
