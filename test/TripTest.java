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

    @Test
    void rejectsBadStopsAndDuplicateNameIgnoringCapitals() {
        Trip trip = new Trip();
        assertEquals("", trip.addStop("Las Vegas", 7, Stop.FOOD, 20));
        assertNotEquals("", trip.addStop("las vegas", 7, Stop.FOOD, 20));
        assertNotEquals("", trip.addStop("   ", 2, Stop.FOOD, 20));
        assertNotEquals("", trip.addStop("Diner", 2, Stop.FOOD, -10));
        assertNotEquals("", trip.addStop("Diner", 9, Stop.FOOD, 20));
        assertEquals(1, trip.getStopCount());
    }

    @Test
    void addingStopInMiddleOutdatesNextStopsLeg() {
        Trip trip = new Trip();
        trip.addStop("Los Angeles", 1, Stop.SIGHTSEEING, 45);
        trip.addStop("San Francisco", 3, Stop.FOOD, 60);
        trip.getStop(1).getLeg().setEstimate(380, 360);
        trip.addStop("Santa Barbara", 2, Stop.SIGHTSEEING, 25);
        assertEquals("Santa Barbara", trip.getStop(1).getName());
        assertEquals(Leg.OUTDATED, trip.getStop(2).getLeg().getStatus());
        assertEquals(Leg.MISSING, trip.getStop(1).getLeg().getStatus());
    }

    @Test
    void removingStopOutdatesTheStopThatMovesUp() {
        Trip trip = new Trip();
        trip.addStop("Los Angeles", 1, Stop.SIGHTSEEING, 45);
        trip.addStop("Santa Barbara", 2, Stop.SIGHTSEEING, 25);
        trip.addStop("San Francisco", 3, Stop.FOOD, 60);
        trip.getStop(2).getLeg().setEstimate(330, 330);
        assertEquals("", trip.removeStop(1));
        assertEquals("San Francisco", trip.getStop(1).getName());
        assertEquals(Leg.OUTDATED, trip.getStop(1).getLeg().getStatus());
    }
}
