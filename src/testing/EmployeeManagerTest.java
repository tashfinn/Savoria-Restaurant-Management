package testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import restaurant.Employee;
import restaurant.EmployeeManager;

public class EmployeeManagerTest {
    private EmployeeManager employeeManager;

    @BeforeEach
    public void setUp() {
        employeeManager = new EmployeeManager();
    }

    @Test
    public void testGetEmployeesByRole() {
        List<Employee> waiters = employeeManager.getEmployeesByRole("WAITER");

        assertFalse(waiters.isEmpty());
        for (Employee waiter : waiters) {
            assertEquals("WAITER", waiter.getRole());
        }
    }

    @Test
    public void testAddAndTerminateEmployee() {
        Employee chef = new Employee("EMP-99", "Marcus Reed", "CHEF", 3500.0);
        employeeManager.addEmployee(chef);

        assertTrue(chef.isActive());

        boolean terminated = employeeManager.terminateEmployee(chef.getId());
        assertTrue(terminated);
        assertFalse(chef.isActive());
    }

    @Test
    public void testScheduleShift() {
        Employee waiter = employeeManager.getEmployeesByRole("WAITER").get(0);

        employeeManager.scheduleShift(waiter.getId(), 1);

        assertTrue(waiter.getScheduledDays().contains(1));
    }

    @Test
    public void testConsecutiveShiftRestrictionThrowsException() {
        Employee waiter = employeeManager.getEmployeesByRole("WAITER").get(0);

        // Schedule Day 1 & Day 2
        employeeManager.scheduleShift(waiter.getId(), 1);
        employeeManager.scheduleShift(waiter.getId(), 2);

        // Day 3 must throw exception (Max 2 consecutive days policy)
        assertThrows(IllegalStateException.class, () -> {
            employeeManager.scheduleShift(waiter.getId(), 3);
        });
    }
}
