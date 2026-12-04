package restaurant;

public class Table {
    private int tableNumber;
    private int capacity;
    private String status; // "AVAILABLE", "OCCUPIED"
    private Order currentOrder;

    public Table(int tableNumber, int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0");
        }
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.status = "AVAILABLE";
        this.currentOrder = null;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Order getCurrentOrder() {
        return currentOrder;
    }

    public void setCurrentOrder(Order currentOrder) {
        this.currentOrder = currentOrder;
    }

    public boolean canAccommodate(int partySize) {
        return "AVAILABLE".equals(status) && partySize <= capacity;
    }

    public void seat(Order order) {
        this.status = "OCCUPIED";
        this.currentOrder = order;
    }

    public void release() {
        this.status = "AVAILABLE";
        this.currentOrder = null;
    }
}
