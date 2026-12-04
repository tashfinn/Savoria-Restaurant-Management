package restaurant;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ReservationManager {
    private Map<String, Reservation> reservations;
    private List<Table> tables;

    public ReservationManager() {
        reservations = new HashMap<>();
        tables = new ArrayList<>();
        // Seed default tables
        tables.add(new Table(1, 2));
        tables.add(new Table(2, 2));
        tables.add(new Table(3, 4));
        tables.add(new Table(4, 4));
        tables.add(new Table(5, 8));
    }

    public List<Table> getTables() {
        return tables;
    }

    public Table findAvailableTable(int partySize) {
        for (Table table : tables) {
            if (table.canAccommodate(partySize)) {
                return table;
            }
        }
        return null;
    }

    public Reservation createReservation(String customerName, String phone, int partySize) {
        if (partySize <= 0) {
            throw new IllegalArgumentException("Party size must be positive");
        }

        Table availableTable = findAvailableTable(partySize);
        if (availableTable == null) {
            throw new IllegalStateException("No available table for party size of " + partySize);
        }

        String resId = "RES-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        Reservation reservation = new Reservation(resId, customerName, phone, partySize, availableTable.getTableNumber());
        reservations.put(resId, reservation);
        return reservation;
    }

    public Reservation getReservation(String reservationId) {
        return reservations.get(reservationId);
    }

    public boolean cancelReservation(String reservationId) {
        Reservation res = getReservation(reservationId);
        if (res != null) {
            res.cancel();
            return true;
        }
        return false;
    }

    public Table checkInAndSeat(String reservationId, Order order) {
        Reservation res = getReservation(reservationId);
        if (res == null) {
            throw new IllegalArgumentException("Reservation not found");
        }
        for (Table table : tables) {
            if (table.getTableNumber() == res.getTableNumber()) {
                table.seat(order);
                res.markSeated();
                return table;
            }
        }
        return null;
    }
}
