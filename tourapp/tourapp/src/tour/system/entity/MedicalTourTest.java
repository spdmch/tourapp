package tour.system.entity;

import org.junit.Test;
import static org.junit.Assert.*;

public class MedicalTourTest {

    @Test
    public void testEmptyConstructorAndSetters() {
        MedicalTour tour = new MedicalTour();
        assertNotNull(tour);

        tour.setTreatment("Оздоровчий масаж");

        assertEquals("Оздоровчий масаж", tour.getTreatment());
        assertEquals("MEDICAL", tour.getTourType());
    }

    @Test
    public void testAllArgsConstructor() {
        MedicalTour tour = new MedicalTour(
                "M001", "Здоров'я в Карпатах", "Україна", "Трускавець",
                14, 80.0, "TRAIN", "ALL_INCLUSIVE", 4.7, "Лікування мінеральними водами",
                "Грязьові ванни"
        );

        assertEquals("Грязьові ванни", tour.getTreatment());
        assertEquals("M001", tour.getId());
        assertEquals("Здоров'я в Карпатах", tour.getName());
    }
}