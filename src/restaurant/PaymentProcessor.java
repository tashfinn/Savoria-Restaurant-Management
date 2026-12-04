package restaurant;

import java.util.HashMap;
import java.util.Map;

public class PaymentProcessor {
    private Map<String, Double> giftCardBalances;

    public PaymentProcessor() {
        giftCardBalances = new HashMap<>();
        giftCardBalances.put("GC-1001", 50.0);
        giftCardBalances.put("GC-1002", 100.0);
    }

    public double getGiftCardBalance(String cardCode) {
        return giftCardBalances.getOrDefault(cardCode, 0.0);
    }

    public double processCashPayment(Order order, double cashTendered, double tip) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }
        double grandTotal = order.calculateGrandTotal(tip);
        if (cashTendered < grandTotal) {
            throw new IllegalArgumentException("Insufficient cash tendered. Total: $" + grandTotal + ", Tendered: $" + cashTendered);
        }

        order.setStatus("PAID");
        double change = cashTendered - grandTotal;
        return change;
    }

    public String processCardPayment(Order order, String cardNumber, double tip) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }
        if (cardNumber == null || cardNumber.trim().length() < 12) {
            throw new IllegalArgumentException("Invalid card number");
        }

        order.setStatus("PAID");
        return "AUTH-" + cardNumber.substring(cardNumber.length() - 4);
    }

    public boolean processGiftCardPayment(Order order, String cardCode, double tip) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }
        double currentBalance = getGiftCardBalance(cardCode);
        double grandTotal = order.calculateGrandTotal(tip);

        if (currentBalance < grandTotal) {
            throw new IllegalArgumentException("Insufficient gift card balance. Balance: $" + currentBalance + ", Total: $" + grandTotal);
        }

        giftCardBalances.put(cardCode, currentBalance - grandTotal);
        order.setStatus("PAID");
        return true;
    }
}
