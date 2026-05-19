package tour.system.entity;

import org.junit.Test;
import static org.junit.Assert.*;

public class TourPackageTest {

    // Створюємо тестового спадкоємця, щоб обійти абстрактність TourPackage
    class DummyTour extends TourPackage {
        public DummyTour() {
            super();
        }

        public DummyTour(String id, String name, String country, String city,
                         int days, double pricePerDay, String transport,
                         String food, double rating, String description) {
            super(id, name, country, city, days, pricePerDay, transport, food, rating, description);
        }

        @Override
        public String getTourType() {
            return "DUMMY_TYPE";
        }
    }

    @Test
    public void testGettersAndSetters() {
        DummyTour tour = new DummyTour();

        tour.setId("T1");
        tour.setName("Супер Тур");
        tour.setCountry("Італія");
        tour.setCity("Рим");
        tour.setDays(7);
        tour.setPricePerDay(100.0);
        tour.setTransport("PLANE");
        tour.setFood("ALL_INCLUSIVE");
        tour.setRating(4.8);
        tour.setDescription("Класний опис");

        assertEquals("T1", tour.getId());
        assertEquals("Супер Тур", tour.getName());
        assertEquals("Італія", tour.getCountry());
        assertEquals("Рим", tour.getCity());
        assertEquals(7, tour.getDays());
        assertEquals(100.0, tour.getPricePerDay(), 0.01);
        assertEquals("PLANE", tour.getTransport());
        assertEquals("ALL_INCLUSIVE", tour.getFood());
        assertEquals(4.8, tour.getRating(), 0.01);
        assertEquals("Класний опис", tour.getDescription());
        assertEquals("DUMMY_TYPE", tour.getTourType());
    }

    @Test
    public void testCalculateTotalPrice() {
        // Тест 1: PLANE + ALL_INCLUSIVE
        // База: 100 * 10 = 1000. Літак (25%): +250. Їжа (10 * 60): +600. Разом: 1850.0
        DummyTour tour1 = new DummyTour("1", "N", "C", "C", 10, 100.0, "PLANE", "ALL_INCLUSIVE", 5.0, "D");
        assertEquals(1850.0, tour1.calculateTotalPrice(), 0.01);

        // Тест 2: SHIP + BREAKFAST
        // База: 100 * 5 = 500. Корабель (20%): +100. Їжа (5 * 20): +100. Разом: 700.0
        tour1.setTransport("SHIP");
        tour1.setFood("BREAKFAST");
        tour1.setDays(5);
        assertEquals(700.0, tour1.calculateTotalPrice(), 0.01);

        // Тест 3: TRAIN + NONE
        // База: 50 * 2 = 100. Потяг (10%): +10. Їжа: 0. Разом: 110.0
        tour1.setPricePerDay(50.0);
        tour1.setTransport("TRAIN");
        tour1.setFood("NONE");
        tour1.setDays(2);
        assertEquals(110.0, tour1.calculateTotalPrice(), 0.01);

        // Тест 4: BUS (default transport) + default food
        // База: 10 * 1 = 10. Транспорт (0%): 0. Їжа: 0. Разом: 10.0
        tour1.setPricePerDay(10.0);
        tour1.setTransport("BUS");
        tour1.setFood("SOMETHING_ELSE");
        tour1.setDays(1);
        assertEquals(10.0, tour1.calculateTotalPrice(), 0.01);
    }

    @Test
    public void testLabels() {
        DummyTour tour = new DummyTour();

        tour.setTransport("PLANE");
        assertEquals("✈ Літак", tour.getTransportLabel());

        tour.setTransport("BUS");
        assertEquals("🚌 Автобус", tour.getTransportLabel());

        tour.setTransport("TRAIN");
        assertEquals("🚂 Потяг", tour.getTransportLabel());

        tour.setTransport("SHIP");
        assertEquals("🚢 Корабель", tour.getTransportLabel());

        tour.setTransport("UFO"); // default case
        assertEquals("UFO", tour.getTransportLabel());

        // Перевіряємо всі мітки їжі
        tour.setFood("ALL_INCLUSIVE");
        assertEquals("🍽 All-Inclusive", tour.getFoodLabel());

        tour.setFood("BREAKFAST");
        assertEquals("☕ Сніданок", tour.getFoodLabel());

        tour.setFood("NONE");
        assertEquals("— Без харчування", tour.getFoodLabel());

        tour.setFood("APPLE"); // default case
        assertEquals("APPLE", tour.getFoodLabel());
    }

    @Test
    public void testEmptyConstructor() {
        User u = new User();
        Booking b = new Booking();
        assertNotNull(u);
        assertNotNull(b);
    }
}