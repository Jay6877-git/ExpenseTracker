# 📊 Expense Tracker CLI
A simple command-line expense tracker written in Java.

This project is built as a learning exercise to practice Java fundamentals, Gradle, collections, and clean coding with an interactive CLI.

---
## ✨ Features

- ➕ Add: Create a new expense with description, amount, and category
- 📃 List: Display all recorded expenses with IDs
- ✏️ Edit: Update an existing expense by ID (press Enter to keep a field unchanged)
- ❌ Delete: Remove an expense by ID (with a list-on-demand option)
- 🚪 Exit: Quit the application

---
## 📂 Project Structure
```declarative
src/
 └── main/java/com/jaypatel/expensetracker/
      ├── cli/
      │   └── App.java        # Main CLI entry point
      └── model/
          └── Expense.java    # Expense model class
build.gradle                  # Gradle build configuration
```

---
## ⚡ Getting Started
### Prerequisites
- Java 17+ installed
- Gradle (or use the included Gradle wrapper ./gradlew)

### Run the App
```declarative
# Clone the repo
git clone https://github.com/<your-username>/expense-tracker-cli.git
cd expense-tracker-cli

# Run with Gradle
./gradlew run
```
---
## 💻 Usage
Once running, type commands in the prompt:
```declarative
Expense Tracker – type 'help', 'exit', 'add', 'list', 'edit', 'delete'
> help
Available commands:
   help    Show this 'help' message 
   exit    Quit the application
   add     Add a new expense
   list    List all expenses
   edit    Edit an existing expense
   delete  Delete an expense by ID
```

### Example Session
```declarative
> add
Enter description -> Coffee
Enter the Amount -> 3.5
Enter the category -> Food
Expense added: [#1] Coffee - $3.5 (Food)

> list
[#1] Coffee - $3.5 (Food)

> edit
Enter ID of expense to edit (type 'list' to view all expenses) -> 1
Editing: [#1] Coffee - $3.5 (Food)
New description (Enter to keep 'Coffee') -> Cappuccino
New amount (Enter to keep '3.5') -> 4
New category (Enter to keep 'Food') -> Drinks
Updated: [#1] Cappuccino - $4.0 (Drinks)

> delete
Enter ID of expense to delete (type 'list' to view all expenses) -> 1
Deleted : [#1] Cappuccino - $4.0 (Drinks)

> exit
Bye!
```
---
## 🛠️ Built With
- Java 17 – Core programming
- Gradle – Build and dependency management
- JUnit 5 – Planned for unit tests

---
## 🚀 Roadmap / Future Ideas
- [x] Initialize Gradle project with IntelliJ
- [x] Setup CLI loop (help / exit commands)
- [x] Implement `add` command (description, amount, category)
- [x] Implement `list` command to display expenses
- [x] Implement `edit` command (update expense by ID)
- [x] Implement `delete` command (remove expense by ID)
- [x] Add input validation (non-negative amounts, number parsing)
- [ ] Refactor CLI logic into service classes (cleaner structure)
- [ ] Save expenses to a CSV file
- [ ] Load expenses from a CSV file
- [ ] Add totals by category / monthly reports
- [ ] Add unit tests with JUnit 5
- [ ] Setup GitHub Actions for CI (build + test)
- [ ] Switch to persistent storage (SQLite database)
- [ ] Add export/import functionality
- [ ] Polish documentation & usage examples

---
## 🎯 Learning Goals

This project is a personal learning journey to get comfortable with Java development through a hands-on CLI app.  
Key goals include:

- Reinforce core **Java syntax** and **OOP concepts** (classes, objects, encapsulation, collections).
- Practice using **Gradle** for project setup and dependency management.
- Learn **input validation**, **error handling**, and safe user interaction.
- Gain experience with **collections** (`List`, `Map`) and iteration patterns.
- Apply **code organization** (packages: `cli`, `model`, later `service`).
- Write **unit tests** with JUnit 5 and practice TDD.
- Explore **Git & GitHub workflows** (commits, branches, README, roadmap).
- Set up **GitHub Actions CI/CD** for automated build & test.
- Add **file/database persistence** (CSV first, then SQLite).
- Improve **documentation** to make the project portfolio-ready.