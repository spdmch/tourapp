package tour.system.entity;

import org.junit.Test;
import static org.junit.Assert.*;

public class RestTourTest {

    @Test
    public void testEmptyConstructorAndSetters() {
        RestTour tour = new RestTour();
        assertNotNull(tour);

        tour.setBeachType("Піщаний");

        assertEquals("Піщаний", tour.getBeachType());
        assertEquals("REST", tour.getTourType());
    }

    @Test
    public void testAllArgsConstructor() {
        RestTour tour = new RestTour(
                "R-101", "Мальдівський релакс", "Мальдіви", "Мале",
                10, 300.0, "PLANE", "ALL_INCLUSIVE", 5.0, "Райський відпочинок",
                "Білий пісок"
        );

        assertEquals("Білий пісок", tour.getBeachType());
        assertEquals("R-101", tour.getId());
        assertEquals("Мальдіви", tour.getCountry());
        assertEquals(300.0, tour.getPricePerDay(), 0.01);
    }
}