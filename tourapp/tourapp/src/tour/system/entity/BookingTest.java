package tour.system.entity;

import org.junit.Test;
import static org.junit.Assert.*;

public class BookingTest {

    @Test
    public void testBookingGettersAndSetters() {
        Booking b = new Booking("b1", "u1", "t1", "Тур 1", "2023-10-10", "ACTIVE", 500.0);

        assertEquals("b1", b.getId());
        assertEquals("u1", b.getUserUid());
        assertEquals("t1", b.getTourId());
        assertEquals("Тур 1", b.getTourName());
        assertEquals("2023-10-10", b.getDate());
        assertEquals("ACTIVE", b.getStatus());

        assertEquals(500.0, b.getTotalPrice(), 0.01);

        b.setStatus("CANCELLED");
        assertEquals("CANCELLED", b.getStatus());
    }
}