package restaurant;

import java.util.ArrayList;
import java.util.List;

public class Employee {
    private String id;
    private String name;
    private String role; // "WAITER", "CHEF", "MANAGER", "BARTENDER"
    private double salary;
    private boolean active;
    private List<Integer> scheduledDays; // Days worked, e.g., 1, 2, 3

    public Employee(String id, String name, String role, double salary) {
        if (salary < 0) {
            throw new IllegalArgumentException("Salary cannot be negative");
        }
        this.id = id;
        this.name = name;
        this.role = role;
        this.salary = salary;
        this.active = true;
        this.scheduledDays = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getRole() {
        return role;
    }

    public double getSalary() {
        return salary;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public List<Integer> getScheduledDays() {
        return scheduledDays;
    }

    public boolean canScheduleDay(int day) {
        if (!active) return false;
        // Check consecutive days policy: cannot work 3 days in a row
        if (scheduledDays.contains(day - 1) && scheduledDays.contains(day - 2)) {
            return false;
        }
        return true;
    }

    public void addShift(int day) {
        if (!canScheduleDay(day)) {
            throw new IllegalStateException("Cannot schedule shift: violates maximum consecutive days policy");
        }
        scheduledDays.add(day);
    }
}
