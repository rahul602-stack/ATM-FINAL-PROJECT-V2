import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SessionTest {

    @Test
    void login_shouldAuthenticateAndStoreCardNumber() {
        Session session = new Session();
        session.login("1234567890");
        assertTrue(session.isAuthenticated());
        assertEquals("1234567890", session.getCardNumber());
    }

    @Test
    void logout_shouldClearAuthenticationAndCardNumber() {
        Session session = new Session();
        session.login("1234567890");
        session.logout();
        assertFalse(session.isAuthenticated());
        assertNull(session.getCardNumber());
    }
}
