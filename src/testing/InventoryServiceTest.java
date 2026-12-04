package testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import restaurant.InventoryService;

public class InventoryServiceTest {
    private InventoryService inventoryService;

    @BeforeEach
    public void setUp() {
        inventoryService = new InventoryService();
    }

    @Test
    public void testCheckStockAvailability() {
        boolean available = inventoryService.isAvailable("Beef Patty", 2.0);
        assertTrue(available);

        boolean unavailable = inventoryService.isAvailable("Beef Patty", 1000.0);
        assertFalse(unavailable);
    }

    @Test
    public void testDeductStock() {
        double initial = inventoryService.getStock("Beef Patty");

        inventoryService.deductStock("Beef Patty", 5.0);

        assertEquals(initial - 5.0, inventoryService.getStock("Beef Patty"), 0.01);
    }

    @Test
    public void testDeductStockThrowsExceptionWhenInsufficient() {
        inventoryService.setStock("Beef Patty", 1.0);

        assertThrows(IllegalStateException.class, () -> {
            inventoryService.deductStock("Beef Patty", 5.0);
        });
    }

    @Test
    public void testRestockIngredient() {
        double initial = inventoryService.getStock("Cheese");

        inventoryService.restock("Cheese", 20.0);

        assertEquals(initial + 20.0, inventoryService.getStock("Cheese"), 0.01);
    }

    @Test
    public void testLowStockAlert() {
        inventoryService.setStock("Lemon", 5.0);

        assertTrue(inventoryService.isLowStock("Lemon", 10.0));
        assertFalse(inventoryService.isLowStock("Lemon", 2.0));
    }
}
