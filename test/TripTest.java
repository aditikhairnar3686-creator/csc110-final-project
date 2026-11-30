import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

// Tests for the rules that Trip enforces.
public class TripTest {

    @Test
    void rejectsNegativeBudgetAndKeepsOldValue() {
        Trip trip = new Trip();
        trip.setBudget(1500);
        String result = trip.setBudget(-50);
        assertNotEquals("", result);
        assertEquals(1500, trip.getBudget());
    }

    @Test
    void rejectsZeroDailyLimitAndKeepsOldValue() {
        Trip trip = new Trip();
        String result = trip.setDailyLimit(0);
        assertNotEquals("", result);
        assertEquals(480, trip.getDailyLimitMinutes());
    }

    @Test
    void rejectsZeroDaysButAcceptsValidDays() {
        Trip trip = new Trip();
        assertNotEquals("", trip.setNumDays(0));
        assertEquals(7, trip.getNumDays());
        assertEquals("", trip.setNumDays(5));
        assertEquals(5, trip.getNumDays());
    }
}
