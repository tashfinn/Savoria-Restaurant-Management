package restaurant;

import java.awt.GraphicsEnvironment;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class RestaurantApp {
    public static void main(String[] args) {
        // If not running in a headless environment and without --cli flag, launch the Desktop GUI
        boolean forceCli = args != null && args.length > 0 && "--cli".equalsIgnoreCase(args[0]);

        if (!GraphicsEnvironment.isHeadless() && !forceCli) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}

            SwingUtilities.invokeLater(() -> {
                RestaurantGUI gui = new RestaurantGUI();
                gui.setVisible(true);
            });
            return;
        }

        // CLI Simulation Mode (Console / Headless)
        System.out.println("==================================================");
        System.out.println("       SAVORIA - RESTAURANT MANAGEMENT APP        ");
        System.out.println("==================================================");

        // 1. Initialize services
        InventoryService inventory = new InventoryService();
        OrderManager orderManager = new OrderManager(inventory);
        DiscountService discountService = new DiscountService();
        PaymentProcessor paymentProcessor = new PaymentProcessor();

        // 2. Menu Items
        MenuItem burger = new MenuItem("DSH-01", "Gourmet Angus Burger", "Main", 15.50);
        MenuItem steak = new MenuItem("DSH-02", "Prime Ribeye Steak", "Main", 28.00);
        MenuItem lemonade = new MenuItem("BEV-01", "Fresh Lemonade", "Beverage", 4.50);

        System.out.println("[1] Created Menu Items:");
        System.out.println("  - " + burger);
        System.out.println("  - " + steak);
        System.out.println("  - " + lemonade);

        // 3. Create and place order
        Order order = orderManager.createOrder(1, "Alex Mercer");
        orderManager.addItemToOrder(order.getOrderId(), burger, 2, "Beef Patty");
        orderManager.addItemToOrder(order.getOrderId(), lemonade, 1, "Lemon");

        System.out.println("\n[2] Placed Order #" + order.getOrderId() + " for Table #1");
        System.out.println("  - Subtotal: $" + order.calculateSubtotal());

        // 4. Apply Happy Hour discount
        discountService.applyDiscountToOrder(order, "HAPPYHOUR");
        System.out.println("\n[3] Applied HAPPYHOUR Coupon (20% Off):");
        System.out.println("  - Discount: $" + order.getDiscountAmount());
        System.out.println("  - Tax (10%): $" + order.calculateTax());
        System.out.println("  - Total with $5 Tip: $" + order.calculateGrandTotal(5.0));

        // 5. Process Payment
        double change = paymentProcessor.processCashPayment(order, 50.0, 5.0);
        System.out.println("\n[4] Settled Cash Payment ($50.00 Tendered):");
        System.out.println("  - Change Returned: $" + change);
        System.out.println("  - Order Status: " + order.getStatus());

        System.out.println("\n==================================================");
        System.out.println("       RESTAURANT APP INITIALIZED SUCCESSFULLY!   ");
        System.out.println("==================================================");
    }
}
