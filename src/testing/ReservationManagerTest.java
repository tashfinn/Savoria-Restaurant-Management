package testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import restaurant.Order;
import restaurant.Reservation;
import restaurant.ReservationManager;
import restaurant.Table;

public class ReservationManagerTest {
    private ReservationManager reservationManager;

    @BeforeEach
    public void setUp() {
        reservationManager = new ReservationManager();
    }

    @Test
    public void testCreateReservation() {
        Reservation res = reservationManager.createReservation("Arthur Pendelton", "555-0199", 4);

        assertNotNull(res);
        assertEquals("Arthur Pendelton", res.getCustomerName());
        assertEquals(4, res.getPartySize());
        assertEquals("CONFIRMED", res.getStatus());
    }

    @Test
    public void testCreateReservationOversizedPartyThrowsException() {
        assertThrows(IllegalStateException.class, () -> {
            reservationManager.createReservation("Large Group", "555-9999", 50); // Exceeds all tables
        });
    }

    @Test
    public void testCancelReservation() {
        Reservation res = reservationManager.createReservation("Clara Oswald", "555-0100", 2);

        boolean cancelled = reservationManager.cancelReservation(res.getReservationId());

        assertTrue(cancelled);
        assertEquals("CANCELLED", res.getStatus());
    }

    @Test
    public void testCheckInAndSeatReservation() {
        Reservation res = reservationManager.createReservation("Daniel Craig", "555-0188", 2);
        Order order = new Order("ORD-001", res.getTableNumber(), "Alex Mercer");

        Table seatedTable = reservationManager.checkInAndSeat(res.getReservationId(), order);

        assertNotNull(seatedTable);
        assertEquals("OCCUPIED", seatedTable.getStatus());
        assertEquals("SEATED", res.getStatus());
    }
}
