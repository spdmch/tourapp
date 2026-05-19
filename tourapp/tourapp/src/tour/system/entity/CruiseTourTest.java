package tour.system.entity;

import org.junit.Test;
import static org.junit.Assert.*;

public class CruiseTourTest {

    @Test
    public void testEmptyConstructorAndSetters() {
        CruiseTour tour = new CruiseTour();
        assertNotNull(tour);

        tour.setShipName("Симфонія морів");
        tour.setPortsCount(5);

        assertEquals("Симфонія морів", tour.getShipName());
        assertEquals(5, tour.getPortsCount());

        assertEquals("CRUISE", tour.getTourType());
    }

    @Test
    public void testAllArgsConstructor() {
        CruiseTour tour = new CruiseTour(
                "C001", "Середземноморська казка", "Італія", "Рим",
                14, 150.0, "SHIP", "ALL_INCLUSIVE", 4.9, "Чудовий круїз",
                "Перлина", 7
        );

        assertEquals("Перлина", tour.getShipName());
        assertEquals(7, tour.getPortsCount());

        assertEquals("C001", tour.getId());
        assertEquals("Середземноморська казка", tour.getName());
    }
}