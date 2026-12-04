import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.ArrayList;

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

    @Test
    void movingStopUpSwapsOrderAndOutdatesAffectedLegs() {
        Trip trip = new Trip();
        trip.addStop("San Diego", 1, Stop.LODGING, 0);
        trip.addStop("Los Angeles", 2, Stop.SIGHTSEEING, 45);
        trip.addStop("Santa Monica", 2, Stop.FOOD, 20);
        trip.addStop("San Francisco", 3, Stop.FOOD, 60);
        for (int i = 1; i < 4; i++) {
            trip.getStop(i).getLeg().setEstimate(100, 120);
        }
        assertEquals("", trip.moveUp(2));
        assertEquals("Santa Monica", trip.getStop(1).getName());
        assertEquals("Los Angeles", trip.getStop(2).getName());
        assertEquals(Leg.OUTDATED, trip.getStop(1).getLeg().getStatus());
        assertEquals(Leg.OUTDATED, trip.getStop(2).getLeg().getStatus());
        assertEquals(Leg.OUTDATED, trip.getStop(3).getLeg().getStatus());
    }

    @Test
    void cannotMoveAcrossDaysOrPastTheEnds() {
        Trip trip = new Trip();
        trip.addStop("Los Angeles", 2, Stop.SIGHTSEEING, 45);
        trip.addStop("San Francisco", 3, Stop.FOOD, 60);
        assertNotEquals("", trip.moveUp(1));
        assertNotEquals("", trip.moveUp(0));
        assertNotEquals("", trip.moveDown(1));
        assertEquals("Los Angeles", trip.getStop(0).getName());
        assertEquals("San Francisco", trip.getStop(1).getName());
    }

    @Test
    void cannotEnterDriveForFirstStopOrMissingStop() {
        Trip trip = new Trip();
        trip.addStop("San Diego", 1, Stop.LODGING, 0);
        trip.addStop("Los Angeles", 1, Stop.SIGHTSEEING, 45);
        assertNotEquals("", trip.setLeg(0, 120, 2, 10));
        assertNotEquals("", trip.setLeg(5, 120, 2, 10));
        assertEquals(Leg.MISSING, trip.getStop(0).getLeg().getStatus());
    }

    @Test
    void rejectsBadDriveNumbersThenStoresGoodOnesAsMinutes() {
        Trip trip = new Trip();
        trip.addStop("San Diego", 1, Stop.LODGING, 0);
        trip.addStop("Los Angeles", 1, Stop.SIGHTSEEING, 45);
        assertNotEquals("", trip.setLeg(1, -20, 1, 0));
        assertNotEquals("", trip.setLeg(1, 95, -1, 0));
        assertNotEquals("", trip.setLeg(1, 95, 1, 60));
        assertEquals(Leg.MISSING, trip.getStop(1).getLeg().getStatus());

        assertEquals("", trip.setLeg(1, 95, 1, 45));
        Leg leg = trip.getStop(1).getLeg();
        assertEquals(Leg.CURRENT, leg.getStatus());
        assertEquals(95.0, leg.getMiles());
        assertEquals(105, leg.getMinutes());
    }

    // A small trip used by the search and filter tests.
    private Trip makeSearchTrip() {
        Trip trip = new Trip();
        trip.addStop("San Diego", 1, Stop.LODGING, 0);
        trip.addStop("Santa Barbara", 2, Stop.SIGHTSEEING, 25);
        trip.addStop("Taco Stand", 2, Stop.FOOD, 12);
        trip.addStop("Las Vegas", 3, Stop.FOOD, 40);
        return trip;
    }

    @Test
    void searchIgnoresCapitalsAndMatchesPartOfName() {
        Trip trip = makeSearchTrip();
        ArrayList<Stop> found = trip.getMatchingStops("VEG", 0, "");
        assertEquals(1, found.size());
        assertEquals("Las Vegas", found.get(0).getName());
        assertEquals(3, trip.getIndexOf(found.get(0)));
    }

    @Test
    void dayAndCategoryFiltersCombineAndBlankMeansAny() {
        Trip trip = makeSearchTrip();
        assertEquals(4, trip.getMatchingStops("", 0, "").size());
        assertEquals(2, trip.getMatchingStops("", 2, "").size());
        ArrayList<Stop> found = trip.getMatchingStops("", 2, Stop.FOOD);
        assertEquals(1, found.size());
        assertEquals("Taco Stand", found.get(0).getName());
    }
}
