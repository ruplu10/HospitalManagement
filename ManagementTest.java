import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class ManagementTest {

    private Management manager;

    @BeforeEach
    void setUp() {
        manager = new Management();
    }

    @Test
    void testAddPatient() {
        Patient p = new Patient(999, "Test Patient", 30, "Flu", 75, "Dr. Smith", "Tester");
        manager.addPatient(p, false);
        assertEquals(1, manager.getTotalPatients());
    }

    @Test
    void testSearchById() {
        Patient p = new Patient(1, "Alice", 25, "Cold", 80, "Dr. Jones", "Tester");
        manager.addPatient(p, false);
        assertNotNull(manager.searchPatient(1));
        assertNull(manager.searchPatient(99));
    }

    @Test
    void testUpdateHealth() {
        Patient p = new Patient(1, "Bob", 40, "Fever", 85, "Dr. Brown", "Tester");
        manager.addPatient(p, false);
        manager.updateHealth(1, 40);
        Patient updated = manager.searchPatient(1);
        assertEquals(40, updated.getHealthScore());
        assertEquals("Critical", updated.getStatus());
    }
}