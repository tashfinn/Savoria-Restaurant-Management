package testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import restaurant.Order;
import restaurant.Table;
import restaurant.TableManager;

public class TableManagerTest {
    private TableManager tableManager;

    @BeforeEach
    public void setUp() {
        tableManager = new TableManager();
    }

    @Test
    public void testSeatCustomer() {
        Order order = new Order("ORD-001", 1, "Alex Mercer");

        Table seatedTable = tableManager.seatCustomer(2, order);

        assertNotNull(seatedTable);
        assertEquals("OCCUPIED", seatedTable.getStatus());
        assertEquals(order, seatedTable.getCurrentOrder());
    }

    @Test
    public void testSeatOversizedGroupThrowsException() {
        Order order = new Order("ORD-002", 1, "Alex Mercer");

        assertThrows(IllegalStateException.class, () -> {
            tableManager.seatCustomer(50, order); // Larger than capacity
        });
    }

    @Test
    public void testReleaseTable() {
        Order order = new Order("ORD-003", 1, "Alex Mercer");
        Table table = tableManager.seatCustomer(2, order);
        assertEquals("OCCUPIED", table.getStatus());

        tableManager.releaseTable(table.getTableNumber());

        assertEquals("AVAILABLE", table.getStatus());
        assertNull(table.getCurrentOrder());
    }
}