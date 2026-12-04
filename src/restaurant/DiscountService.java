package restaurant;

public class DiscountService {

    public double calculateDiscount(String couponCode, double subtotal) {
        if (couponCode == null || couponCode.trim().isEmpty()) {
            return 0.0;
        }

        String code = couponCode.trim().toUpperCase();

        switch (code) {
            case "HAPPYHOUR":
                return subtotal * 0.20; // 20% discount

            case "STUDENT15":
                return subtotal * 0.15; // 15% discount

            case "FLAT5OFF":
                if (subtotal < 25.0) {
                    throw new IllegalArgumentException("Minimum spend of $25.00 required for FLAT5OFF coupon");
                }
                return 5.0; // Flat $5 off

            default:
                throw new IllegalArgumentException("Invalid coupon code: " + couponCode);
        }
    }

    public double applyDiscountToOrder(Order order, String couponCode) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }
        double subtotal = order.calculateSubtotal();
        double discount = calculateDiscount(couponCode, subtotal);
        order.setDiscountAmount(discount);
        return discount;
    }
}
