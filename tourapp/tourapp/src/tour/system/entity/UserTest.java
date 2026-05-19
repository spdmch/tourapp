package tour.system.entity;

import org.junit.Test;
import static org.junit.Assert.*;

public class UserTest {

    @Test
    public void testUserGettersAndSetters() {
        User user = new User("123", "testlogin", "pass000", "Іван", "ivan@gmail.com", "CLIENT");

        assertEquals("123", user.getUid());
        assertEquals("testlogin", user.getLogin());
        assertEquals("pass000", user.getPassword());
        assertEquals("Іван", user.getName());
        assertEquals("ivan@gmail.com", user.getEmail());
        assertEquals("CLIENT", user.getRole());

        user.setName("Петро");
        user.setEmail("petro@test.com");

        assertEquals("Петро", user.getName());
        assertEquals("petro@test.com", user.getEmail());
    }

    @Test
    public void testEmptyConstructor() {
        User u = new User();
        Booking b = new Booking();
        assertNotNull(u);
        assertNotNull(b);
    }
}