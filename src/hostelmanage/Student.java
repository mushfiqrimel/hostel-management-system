package hostelmanage;

import java.time.LocalDate;

public class Student extends Person {

    public static final int MEAL_RATE = 80;
    public static final int MONTHLY_RENT = 5000;
    public static final int UTILITY_BILL = 500;

    private String department;
    private Room room;              // Association
    private LocalDate addedDate;
    private int paymentDue;

    public Student(String id, String name, String department, Room room) {
        this(id, name, department, room, LocalDate.now(), 0);
    }

    // Overloaded constructor for restoring saved records cleanly
    public Student(String id, String name, String department, Room room,
                   LocalDate addedDate, int paymentDue) {
        super(id, name);
        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException("Department cannot be empty.");
        }
        if (room == null) {
            throw new IllegalArgumentException("Room cannot be null.");
        }
        if (addedDate == null) {
            throw new IllegalArgumentException("Added date cannot be null.");
        }
        if (paymentDue < 0) {
            throw new IllegalArgumentException("Payment due cannot be negative.");
        }
        this.department = department.trim();
        this.room = room;
        this.addedDate = addedDate;
        this.paymentDue = paymentDue;
    }

    // Total = (meals * 80) + 5000 (rent) + 500 (utility bill)
    public void calculatePaymentDue(int meals) {
        if (meals < 0) {
            throw new IllegalArgumentException("Number of meals cannot be negative.");
        }
        int mealCost = Math.multiplyExact(meals, MEAL_RATE);
        this.paymentDue = Math.addExact(mealCost, MONTHLY_RENT + UTILITY_BILL);
    }

    // Sets the exact payment due directly without recalculating rent/utility
    public void setRawPaymentDue(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Payment due cannot be negative.");
        }
        this.paymentDue = amount;
    }

    public String getDepartment() {
        return department;
    }

    public Room getRoom() {
        return room;
    }

    public LocalDate getAddedDate() {
        return addedDate;
    }

    public void setAddedDate(LocalDate addedDate) {
        if (addedDate == null) {
            throw new IllegalArgumentException("Added date cannot be null.");
        }
        this.addedDate = addedDate;
    }

    public int getPaymentDue() {
        return paymentDue;
    }

    @Override
    public String toString() {
        return id + "," + name + "," + department + ","
                + room.getRoomNumber() + "," + addedDate + "," + paymentDue;
    }

    @Override
    public String getDisplayInfo() {
        return "ID: " + id +
               " | Name: " + name +
               " | Dept: " + department +
               " | Room: " + room.getRoomNumber() +
               " | Date: " + addedDate +
               " | Payment due: " + paymentDue + " Tk";
    }
}