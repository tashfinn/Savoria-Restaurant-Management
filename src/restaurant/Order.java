package restaurant;

import java.util.ArrayList;
import java.util.List;

public class Order {
    private String orderId;
    private int tableNumber;
    private String serverName;
    private String status; // "RECEIVED", "PREPARING", "READY", "PAID", "CANCELLED"
    private List<OrderItem> items;
    private double discountAmount;

    public Order(String orderId, int tableNumber, String serverName) {
        this.orderId = orderId;
        this.tableNumber = tableNumber;
        this.serverName = serverName;
        this.status = "RECEIVED";
        this.items = new ArrayList<>();
        this.discountAmount = 0.0;
    }

    public String getOrderId() {
        return orderId;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public String getServerName() {
        return serverName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(double discountAmount) {
        if (discountAmount < 0) {
            throw new IllegalArgumentException("Discount cannot be negative");
        }
        this.discountAmount = discountAmount;
    }

    public void addItem(MenuItem item, int quantity) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        for (OrderItem orderItem : items) {
            if (orderItem.getMenuItem().getId().equals(item.getId())) {
                orderItem.setQuantity(orderItem.getQuantity() + quantity);
                return;
            }
        }
        items.add(new OrderItem(item, quantity));
    }

    public boolean removeItem(String menuItemId) {
        return items.removeIf(orderItem -> orderItem.getMenuItem().getId().equals(menuItemId));
    }

    public boolean decreaseQuantity(String menuItemId, int quantity) {
        for (OrderItem item : items) {
            if (item.getMenuItem().getId().equals(menuItemId)) {
                if (item.getQuantity() <= quantity) {
                    items.remove(item);
                } else {
                    item.setQuantity(item.getQuantity() - quantity);
                }
                return true;
            }
        }
        return false;
    }

    public double calculateSubtotal() {
        double subtotal = 0.0;
        for (OrderItem item : items) {
            subtotal += item.getTotalPrice();
        }
        return subtotal;
    }

    public double calculateTax() {
        double taxableAmount = Math.max(0.0, calculateSubtotal() - discountAmount);
        return taxableAmount * 0.10; // 10% tax
    }

    public double calculateGrandTotal(double tip) {
        double taxableAmount = Math.max(0.0, calculateSubtotal() - discountAmount);
        return taxableAmount + calculateTax() + Math.max(0.0, tip);
    }
}
