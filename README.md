# Hostel Management System (JavaFX)

A desktop Hostel Management System built with **Java** and **JavaFX** as a **CSE110 (Object-Oriented Programming)** course project. It supports managing student hostel records, calculating meal and rent dues, and persisting records in a local UTF-8 CSV file.

## Features

- **Add Student:** Validates required fields and prevents duplicate Student IDs (case-insensitive).
- **Search Student:** Looks up a student record by Student ID.
- **Remove Student:** Deletes a student record after a confirmation prompt.
- **Payment Due Calculation:** Computes total dues from the number of meals plus fixed rent and utility bills.
- **Save & Load Persistence:** Safely saves and reloads student records (including original admission dates and dues) in `hostel_data.txt` using CSV escaping and `try-with-resources`.
- **Error Handling:** Validates numeric inputs, blocks negative meal counts, prevents overflow, and shows clear alert dialogs.

## Payment Formula

```text
Total Payment Due = (Meals × 80) + 5000 (Monthly Rent) + 500 (Utility Bill)
```

## OOP Concepts Applied

| Concept | Where It Is Used |
|---|---|
| **Abstraction** | `Person` abstract class and `AllocationStorage` interface |
| **Inheritance** | `Student` extends `Person` |
| **Polymorphism** | `Student` overrides `getDisplayInfo()` and `toString()` |
| **Encapsulation** | Private fields with getters, input validation, and read-only list access in `HostelManager` |
| **Association** | `Student` holds a `Room` object |
| **Separation of Concerns** | Models (`Person`, `Room`, `Student`), manager (`HostelManager`), storage (`AllocationStorage`), and UI (`HostelManagementApp`) are split cleanly |

## Project Structure

```text
HostelManagementSystem/
├── src/
│   └── hostelmanage/
│       ├── AllocationStorage.java
│       ├── HostelManagementApp.java
│       ├── HostelManager.java
│       ├── Person.java
│       ├── Room.java
│       └── Student.java
├── .gitignore
└── README.md
```

## Requirements

- **JDK** (Java 11 or later recommended)
- **JavaFX SDK** matching your JDK version (if not already bundled with your JDK)

## How to Run

### Using the Command Line

Replace `<path-to-javafx-lib>` with the path to your JavaFX SDK `lib` folder (for example, `C:\javafx-sdk\lib` on Windows or `/path/to/javafx-sdk/lib` on macOS/Linux).

**macOS / Linux:**
```bash
javac --module-path "<path-to-javafx-lib>" --add-modules javafx.controls -d out src/hostelmanage/*.java
java --module-path "<path-to-javafx-lib>" --add-modules javafx.controls -cp out hostelmanage.HostelManagementApp
```

**Windows (PowerShell / CMD):**
```bat
javac --module-path "<path-to-javafx-lib>" --add-modules javafx.controls -d out src\hostelmanage\*.java
java --module-path "<path-to-javafx-lib>" --add-modules javafx.controls -cp out hostelmanage.HostelManagementApp
```

### Using an IDE (IntelliJ IDEA / Eclipse / VS Code)

1. Open the project and mark `src` as the Sources Root.
2. Add the JavaFX SDK `lib` folder as a project library.
3. Add the following VM options to the run configuration for `hostelmanage.HostelManagementApp`:
   ```text
   --module-path "<path-to-javafx-lib>" --add-modules javafx.controls
   ```
4. Run `HostelManagementApp.main()`.

## Screenshots

<!-- After adding screenshots inside a screenshots/ folder, remove these comment tags:
![Hostel Management System UI](screenshots/home.png)
-->

_Screenshots coming soon._

## Author

- **<Your Name>** — GitHub: [@<your-username>](https://github.com/<your-username>)