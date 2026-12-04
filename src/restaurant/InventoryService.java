package restaurant;

import java.util.HashMap;
import java.util.Map;

public class InventoryService {
    private Map<String, Double> stock; // Ingredient Name -> Stock Quantity

    public InventoryService() {
        stock = new HashMap<>();
        // Seed standard stock
        stock.put("Beef Patty", 50.0);
        stock.put("Brioche Bun", 50.0);
        stock.put("Cheese", 100.0);
        stock.put("Pasta", 40.0);
        stock.put("Lemon", 30.0);
    }

    public double getStock(String ingredient) {
        return stock.getOrDefault(ingredient, 0.0);
    }

    public void setStock(String ingredient, double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Stock amount cannot be negative");
        }
        stock.put(ingredient, amount);
    }

    public boolean isAvailable(String ingredient, double requiredAmount) {
        return getStock(ingredient) >= requiredAmount;
    }

    public void deductStock(String ingredient, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deduct amount must be positive");
        }
        double current = getStock(ingredient);
        if (current < amount) {
            throw new IllegalStateException("Insufficient stock for " + ingredient + ". Available: " + current + ", Required: " + amount);
        }
        stock.put(ingredient, current - amount);
    }

    public void restock(String ingredient, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Restock amount must be positive");
        }
        stock.put(ingredient, getStock(ingredient) + amount);
    }

    public boolean isLowStock(String ingredient, double threshold) {
        return getStock(ingredient) <= threshold;
    }
}
