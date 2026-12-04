package restaurant;

import java.util.ArrayList;
import java.util.List;

public class EmployeeManager {
    private List<Employee> employees;

    public EmployeeManager() {
        employees = new ArrayList<>();
        employees.add(new Employee("EMP-01", "Alex Mercer", "WAITER", 2500.0));
        employees.add(new Employee("EMP-02", "Elena Vance", "CHEF", 4000.0));
        employees.add(new Employee("EMP-03", "David Miller", "MANAGER", 4500.0));
    }

    public List<Employee> getAllEmployees() {
        return employees;
    }

    public Employee getEmployee(String id) {
        for (Employee e : employees) {
            if (e.getId().equalsIgnoreCase(id)) {
                return e;
            }
        }
        return null;
    }

    public void addEmployee(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null");
        }
        employees.add(employee);
    }

    public boolean terminateEmployee(String id) {
        Employee e = getEmployee(id);
        if (e != null) {
            e.setActive(false);
            return true;
        }
        return false;
    }

    public List<Employee> getEmployeesByRole(String role) {
        List<Employee> list = new ArrayList<>();
        for (Employee e : employees) {
            if (e.isActive() && e.getRole().equalsIgnoreCase(role)) {
                list.add(e);
            }
        }
        return list;
    }

    public void scheduleShift(String employeeId, int day) {
        Employee e = getEmployee(employeeId);
        if (e == null) {
            throw new IllegalArgumentException("Employee not found");
        }
        e.addShift(day);
    }
}
