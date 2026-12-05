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

    // A trip with legs in all three states: SD (start), LA (current), SB (current), SF (missing), Vegas (outdated).
    private Trip makeSummaryTrip() {
        Trip trip = new Trip();
        trip.setBudget(100);
        trip.setDailyLimit(240);
        trip.addStop("San Diego", 1, Stop.LODGING, 0);
        trip.addStop("Los Angeles", 1, Stop.SIGHTSEEING, 40);
        trip.addStop("Santa Barbara", 2, Stop.SIGHTSEEING, 25);
        trip.addStop("Las Vegas", 3, Stop.ACTIVITY, 35);
        trip.setLeg(1, 120, 2, 0);
        trip.setLeg(2, 95, 1, 45);
        trip.setLeg(3, 350, 5, 30);
        trip.addStop("San Francisco", 2, Stop.FOOD, 0);
        return trip;
    }

    @Test
    void totalsCountOnlyCurrentLegsAndSkipFirstStop() {
        Trip trip = makeSummaryTrip();
        assertEquals(215.0, trip.getTotalMiles());
        assertEquals(225, trip.getTotalMinutes());
        assertEquals(1, trip.countOutdatedLegs());
        assertEquals(1, trip.countMissingLegs());
        assertEquals(true, trip.isIncomplete());
    }

    @Test
    void overBudgetOnlyWhenCostIsMoreThanBudget() {
        Trip trip = makeSummaryTrip();
        assertEquals(100.0, trip.getPlannedCost());
        assertEquals(0.0, trip.getRemainingBudget());
        assertEquals(false, trip.isOverBudget());
        trip.addStop("Vegas show", 3, Stop.ACTIVITY, 300);
        assertEquals(-300.0, trip.getRemainingBudget());
        assertEquals(true, trip.isOverBudget());
    }

    @Test
    void dayOverLimitOnlyWhenDriveIsMoreThanLimit() {
        Trip trip = makeSummaryTrip();
        assertEquals(120, trip.getDayMinutes(1));
        trip.setDailyLimit(120);
        assertEquals(false, trip.isDayOverLimit(1));
        trip.setLeg(3, 380, 6, 0);
        assertEquals(465, trip.getDayMinutes(2));
        assertEquals(true, trip.isDayOverLimit(2));
    }

    @Test
    void editWithBadDriveChangesNothing() {
        Trip trip = makeSummaryTrip();
        assertNotEquals("", trip.editStopAndDrive(1, "LA", 1, Stop.SIGHTSEEING, 40, true, -5, 1, 0));
        assertEquals("Los Angeles", trip.getStop(1).getName());
        assertEquals(120.0, trip.getStop(1).getLeg().getMiles());
    }

    @Test
    void editKeepsRecheckUnlessDriveIsTyped() {
        Trip trip = makeSummaryTrip();
        // Las Vegas (index 4) is OUTDATED. Renaming it without a drive keeps it Re-check.
        assertEquals("", trip.editStopAndDrive(4, "Vegas", 3, Stop.ACTIVITY, 35, false, 0, 0, 0));
        assertEquals("Vegas", trip.getStop(4).getName());
        assertEquals(Leg.OUTDATED, trip.getStop(4).getLeg().getStatus());
        // Typing a drive (blank minutes counted as 0 by the form) makes it CURRENT.
        assertEquals("", trip.editStopAndDrive(4, "Vegas", 3, Stop.ACTIVITY, 35, true, 330, 5, 0));
        assertEquals(Leg.CURRENT, trip.getStop(4).getLeg().getStatus());
        assertEquals(300, trip.getStop(4).getLeg().getMinutes());
    }
}
