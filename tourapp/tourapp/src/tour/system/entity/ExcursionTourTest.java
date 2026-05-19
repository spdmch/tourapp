package tour.system.entity;

import org.junit.Test;
import static org.junit.Assert.*;

public class ExcursionTourTest {

    @Test
    public void testEmptyConstructorAndSetters() {
        ExcursionTour tour = new ExcursionTour();
        assertNotNull(tour);

        tour.setSitesCount(10);

        assertEquals(10, tour.getSitesCount());
        assertEquals("EXCURSION", tour.getTourType());
    }

    @Test
    public void testAllArgsConstructor() {
        ExcursionTour tour = new ExcursionTour(
                "E001", "Замки Закарпаття", "Україна", "Мукачево",
                3, 50.0, "BUS", "BREAKFAST", 4.8, "Цікава екскурсія",
                5
        );

        assertEquals(5, tour.getSitesCount());
        assertEquals("E001", tour.getId());
        assertEquals("Замки Закарпаття", tour.getName());
    }
}