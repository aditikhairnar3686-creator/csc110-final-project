import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

// Tests that a trip saved to a file comes back exactly the same.
public class TripFileStoreTest {
    private static final String TEST_FILE = "out/test-trip.txt";

    @Test
    void saveThenLoadKeepsSettingsStopsOrderAndLegs() {
        Trip trip = new Trip(1500, 360, 7);
        trip.addStop("San Diego", 1, Stop.LODGING, 0);
        trip.addStop("Los Angeles", 1, Stop.SIGHTSEEING, 45.5);
        trip.addStop("San Francisco", 3, Stop.FOOD, 60);
        trip.setLeg(1, 120, 2, 10);
        trip.setLeg(2, 380, 6, 0);
        trip.moveUp(1);   // swap SD and LA (same day): legs become OUTDATED
        TripFileStore store = new TripFileStore(TEST_FILE);

        assertEquals("", store.save(trip));
        Trip loaded = store.load();

        assertEquals(1500, loaded.getBudget());
        assertEquals(360, loaded.getDailyLimitMinutes());
        assertEquals(7, loaded.getNumDays());
        assertEquals(3, loaded.getStopCount());
        for (int i = 0; i < 3; i++) {
            Stop before = trip.getStop(i);
            Stop after = loaded.getStop(i);
            assertEquals(before.getName(), after.getName());
            assertEquals(before.getDay(), after.getDay());
            assertEquals(before.getCategory(), after.getCategory());
            assertEquals(before.getCost(), after.getCost());
            assertEquals(before.getLeg().getMiles(), after.getLeg().getMiles());
            assertEquals(before.getLeg().getMinutes(), after.getLeg().getMinutes());
            assertEquals(before.getLeg().getStatus(), after.getLeg().getStatus());
        }
    }

    @Test
    void missingFileGivesEmptyTripWithoutCrashing() {
        TripFileStore store = new TripFileStore("out/no-such-file.txt");
        assertFalse(store.fileExists());
        Trip loaded = store.load();
        assertEquals(0, loaded.getStopCount());
    }
}
