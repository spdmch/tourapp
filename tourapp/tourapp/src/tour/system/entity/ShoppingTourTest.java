package tour.system.entity;

import org.junit.Test;
import static org.junit.Assert.*;

public class ShoppingTourTest {

    @Test
    public void testEmptyConstructorAndSetters() {
        ShoppingTour tour = new ShoppingTour();
        assertNotNull(tour);

        tour.setMallsInfo("Dubai Mall, Mall of the Emirates");

        assertEquals("Dubai Mall, Mall of the Emirates", tour.getMallsInfo());
        assertEquals("SHOPPING", tour.getTourType());
    }

    @Test
    public void testAllArgsConstructor() {
        ShoppingTour tour = new ShoppingTour(
                "S-777", "Шопінг-вікенд", "Польща", "Краків",
                3, 40.0, "BUS", "NONE", 4.6, "Тур по найкращих ТРЦ",
                "Galeria Krakowska"
        );

        assertEquals("Galeria Krakowska", tour.getMallsInfo());
        assertEquals("S-777", tour.getId());
        assertEquals("Краків", tour.getCity());
    }
}