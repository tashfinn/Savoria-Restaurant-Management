package testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import restaurant.InventoryService;
import restaurant.MenuItem;
import restaurant.Order;
import restaurant.OrderManager;

public class OrderManagerTest {
    private InventoryService inventoryService;
    private OrderManager orderManager;
    private MenuItem burger;

    @BeforeEach
    public void setUp() {
        inventoryService = new InventoryService();
        orderManager = new OrderManager(inventoryService);
        burger = new MenuItem("DSH-01", "Gourmet Angus Burger", "Main", 15.50);
    }

    @Test
    public void testCreateOrder() {
        Order order = orderManager.createOrder(1, "Alex Mercer");

        assertNotNull(order);
        assertEquals(1, order.getTableNumber());
        assertEquals("Alex Mercer", order.getServerName());
        assertEquals("RECEIVED", order.getStatus());
    }

    @Test
    public void testAddItemToOrder() {
        Order order = orderManager.createOrder(1, "Alex Mercer");
        double initialStock = inventoryService.getStock("Beef Patty");

        orderManager.addItemToOrder(order.getOrderId(), burger, 2, "Beef Patty");

        // Verify item is added
        assertEquals(1, order.getItems().size());
        assertEquals(31.00, order.calculateSubtotal(), 0.01);

        // Verify stock is deducted
        assertEquals(initialStock - 2.0, inventoryService.getStock("Beef Patty"), 0.01);
    }

    @Test
    public void testAddItemThrowsExceptionWhenOutOfStock() {
        Order order = orderManager.createOrder(1, "Alex Mercer");
        inventoryService.setStock("Beef Patty", 0.0); // 0 stock

        assertThrows(IllegalStateException.class, () -> {
            orderManager.addItemToOrder(order.getOrderId(), burger, 1, "Beef Patty");
        });
    }

    @Test
    public void testDecreaseItemQuantity() {
        Order order = orderManager.createOrder(1, "Alex Mercer");
        orderManager.addItemToOrder(order.getOrderId(), burger, 3, "Beef Patty");

        orderManager.decreaseItemQuantity(order.getOrderId(), burger.getId(), 1);

        assertEquals(2, order.getItems().get(0).getQuantity());
        assertEquals(31.00, order.calculateSubtotal(), 0.01);
    }

    @Test
    public void testRemoveItemFromOrder() {
        Order order = orderManager.createOrder(1, "Alex Mercer");
        orderManager.addItemToOrder(order.getOrderId(), burger, 1, "Beef Patty");

        boolean removed = orderManager.removeItemFromOrder(order.getOrderId(), burger.getId());

        assertTrue(removed);
        assertTrue(order.getItems().isEmpty());
    }

    @Test
    public void testDispatchToKitchen() {
        Order order = orderManager.createOrder(1, "Alex Mercer");
        orderManager.addItemToOrder(order.getOrderId(), burger, 1, "Beef Patty");

        orderManager.dispatchToKitchen(order.getOrderId());

        assertEquals("PREPARING", order.getStatus());
    }

    @Test
    public void testModifyPaidOrderThrowsException() {
        Order order = orderManager.createOrder(1, "Alex Mercer");
        orderManager.addItemToOrder(order.getOrderId(), burger, 1, "Beef Patty");
        order.setStatus("PAID");

        assertThrows(IllegalStateException.class, () -> {
            orderManager.addItemToOrder(order.getOrderId(), burger, 1, "Beef Patty");
        });
    }
}
