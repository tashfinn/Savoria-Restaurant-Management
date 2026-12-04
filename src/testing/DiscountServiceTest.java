package testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import restaurant.DiscountService;
import restaurant.InventoryService;
import restaurant.MenuItem;
import restaurant.Order;
import restaurant.OrderManager;

public class DiscountServiceTest {
    private OrderManager orderManager;
    private DiscountService discountService;
    private MenuItem burger;
    private MenuItem steak;

    @BeforeEach
    public void setUp() {
        InventoryService inventory = new InventoryService();
        orderManager = new OrderManager(inventory);
        discountService = new DiscountService();
        burger = new MenuItem("DSH-01", "Gourmet Angus Burger", "Main", 15.50);
        steak = new MenuItem("DSH-02", "Prime Ribeye Steak", "Main", 28.00);
    }

    @Test
    public void testHappyHourDiscount() {
        Order order = orderManager.createOrder(1, "Alex Mercer");
        orderManager.addItemToOrder(order.getOrderId(), burger, 2, "Beef Patty"); // Subtotal = $31.00

        double discount = discountService.applyDiscountToOrder(order, "HAPPYHOUR");

        assertEquals(6.20, discount, 0.01); // 20% of $31.00
        assertEquals(6.20, order.getDiscountAmount(), 0.01);
    }

    @Test
    public void testStudentDiscount() {
        Order order = orderManager.createOrder(1, "Alex Mercer");
        orderManager.addItemToOrder(order.getOrderId(), steak, 1, ""); // Subtotal = $28.00

        double discount = discountService.applyDiscountToOrder(order, "STUDENT15");

        assertEquals(4.20, discount, 0.01); // 15% of $28.00
        assertEquals(4.20, order.getDiscountAmount(), 0.01);
    }

    @Test
    public void testFlatDiscountBelowMinimumSpendThrowsException() {
        Order order = orderManager.createOrder(1, "Alex Mercer");
        orderManager.addItemToOrder(order.getOrderId(), burger, 1, "Beef Patty"); // Subtotal = $15.50 < $25.00

        assertThrows(IllegalArgumentException.class, () -> {
            discountService.applyDiscountToOrder(order, "FLAT5OFF");
        });
    }

    @Test
    public void testFlatDiscountAboveMinimumSpend() {
        Order order = orderManager.createOrder(1, "Alex Mercer");
        orderManager.addItemToOrder(order.getOrderId(), burger, 2, "Beef Patty"); // Subtotal = $31.00 >= $25.00

        double discount = discountService.applyDiscountToOrder(order, "FLAT5OFF");

        assertEquals(5.00, discount, 0.01);
        assertEquals(5.00, order.getDiscountAmount(), 0.01);
    }

    @Test
    public void testInvalidCouponCodeThrowsException() {
        Order order = orderManager.createOrder(1, "Alex Mercer");
        orderManager.addItemToOrder(order.getOrderId(), burger, 1, "Beef Patty");

        assertThrows(IllegalArgumentException.class, () -> {
            discountService.applyDiscountToOrder(order, "FAKE_CODE_123");
        });
    }
}
