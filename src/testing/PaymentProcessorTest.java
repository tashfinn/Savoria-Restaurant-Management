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
import restaurant.PaymentProcessor;

public class PaymentProcessorTest {
    private OrderManager orderManager;
    private PaymentProcessor paymentProcessor;
    private MenuItem burger;

    @BeforeEach
    public void setUp() {
        InventoryService inventory = new InventoryService();
        orderManager = new OrderManager(inventory);
        paymentProcessor = new PaymentProcessor();
        burger = new MenuItem("DSH-01", "Gourmet Angus Burger", "Main", 15.50);
    }

    @Test
    public void testCalculateBill() {
        Order order = orderManager.createOrder(1, "Alex Mercer");
        orderManager.addItemToOrder(order.getOrderId(), burger, 2, "Beef Patty"); // Subtotal = $31.00

        double tip = 5.00;
        double subtotal = order.calculateSubtotal();
        double tax = order.calculateTax();
        double grandTotal = order.calculateGrandTotal(tip);

        assertEquals(31.00, subtotal, 0.01);
        assertEquals(3.10, tax, 0.01); // 10% tax
        assertEquals(39.10, grandTotal, 0.01); // 31.00 + 3.10 + 5.00
    }

    @Test
    public void testCashPaymentWithChange() {
        Order order = orderManager.createOrder(1, "Alex Mercer");
        orderManager.addItemToOrder(order.getOrderId(), burger, 1, "Beef Patty"); // $15.50 + $1.55 tax = $17.05

        double cashTendered = 20.00;
        double change = paymentProcessor.processCashPayment(order, cashTendered, 0.0);

        assertEquals(2.95, change, 0.01); // 20.00 - 17.05
        assertEquals("PAID", order.getStatus());
    }

    @Test
    public void testCashPaymentInsufficientTenderThrowsException() {
        Order order = orderManager.createOrder(1, "Alex Mercer");
        orderManager.addItemToOrder(order.getOrderId(), burger, 1, "Beef Patty"); // Total = $17.05

        double insufficientCash = 10.00;

        assertThrows(IllegalArgumentException.class, () -> {
            paymentProcessor.processCashPayment(order, insufficientCash, 0.0);
        });
    }

    @Test
    public void testCardPayment() {
        Order order = orderManager.createOrder(1, "Alex Mercer");
        orderManager.addItemToOrder(order.getOrderId(), burger, 1, "Beef Patty");

        String authCode = paymentProcessor.processCardPayment(order, "4111222233334444", 0.0);

        assertNotNull(authCode);
        assertEquals("AUTH-4444", authCode);
        assertEquals("PAID", order.getStatus());
    }

    @Test
    public void testGiftCardPaymentDeduction() {
        Order order = orderManager.createOrder(1, "Alex Mercer");
        orderManager.addItemToOrder(order.getOrderId(), burger, 1, "Beef Patty"); // Total = $17.05

        String cardCode = "GC-1001"; // Initial balance = $50.00
        double initialBalance = paymentProcessor.getGiftCardBalance(cardCode);

        boolean success = paymentProcessor.processGiftCardPayment(order, cardCode, 0.0);

        assertTrue(success);
        assertEquals("PAID", order.getStatus());
        assertEquals(initialBalance - 17.05, paymentProcessor.getGiftCardBalance(cardCode), 0.01);
    }
}
