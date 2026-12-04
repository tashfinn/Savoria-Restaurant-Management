package restaurant;

public class Reservation {
    private String reservationId;
    private String customerName;
    private String phone;
    private int partySize;
    private int tableNumber;
    private String status; // "CONFIRMED", "CANCELLED", "SEATED"

    public Reservation(String reservationId, String customerName, String phone, int partySize, int tableNumber) {
        if (partySize <= 0) {
            throw new IllegalArgumentException("Party size must be positive");
        }
        this.reservationId = reservationId;
        this.customerName = customerName;
        this.phone = phone;
        this.partySize = partySize;
        this.tableNumber = tableNumber;
        this.status = "CONFIRMED";
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getPhone() {
        return phone;
    }

    public int getPartySize() {
        return partySize;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void cancel() {
        this.status = "CANCELLED";
    }

    public void markSeated() {
        this.status = "SEATED";
    }
}
