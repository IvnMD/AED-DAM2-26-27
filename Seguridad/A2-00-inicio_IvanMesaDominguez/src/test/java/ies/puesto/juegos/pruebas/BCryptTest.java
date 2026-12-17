package ies.puesto.juegos.pruebas;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;
class BCryptTest {
    @Test void mismaClaveDistintoHash() {
        var encoder = new BCryptPasswordEncoder();
        var a = encoder.encode("ana123");
        var b = encoder.encode("ana123");
        assertNotEquals(a, b);
        assertTrue(encoder.matches("ana123", a));
        assertTrue(encoder.matches("ana123", b));
        assertFalse(encoder.matches("incorrecta", a));
    }
}
