package restaurant;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class OrderManager {
    private Map<String, Order> activeOrders;
    private InventoryService inventoryService;

    public OrderManager(InventoryService inventoryService) {
        this.activeOrders = new HashMap<>();
        this.inventoryService = inventoryService;
    }

    public Order createOrder(int tableNumber, String serverName) {
        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        Order order = new Order(orderId, tableNumber, serverName);
        activeOrders.put(orderId, order);
        return order;
    }

    public Order getOrder(String orderId) {
        return activeOrders.get(orderId);
    }

    public void addItemToOrder(String orderId, MenuItem item, int quantity, String ingredientUsed) {
        Order order = getOrder(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found: " + orderId);
        }
        if ("PAID".equals(order.getStatus()) || "CANCELLED".equals(order.getStatus())) {
            throw new IllegalStateException("Cannot modify order in state: " + order.getStatus());
        }

        // Deduct inventory if specified
        if (ingredientUsed != null && !ingredientUsed.isEmpty() && inventoryService != null) {
            inventoryService.deductStock(ingredientUsed, quantity);
        }

        order.addItem(item, quantity);
    }

    public boolean decreaseItemQuantity(String orderId, String menuItemId, int quantity) {
        Order order = getOrder(orderId);
        if (order == null) {
            return false;
        }
        return order.decreaseQuantity(menuItemId, quantity);
    }

    public boolean removeItemFromOrder(String orderId, String menuItemId) {
        Order order = getOrder(orderId);
        if (order == null) {
            return false;
        }
        return order.removeItem(menuItemId);
    }

    public void dispatchToKitchen(String orderId) {
        Order order = getOrder(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found: " + orderId);
        }
        order.setStatus("PREPARING");
    }

    public void markOrderReady(String orderId) {
        Order order = getOrder(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found: " + orderId);
        }
        order.setStatus("READY");
    }
}
