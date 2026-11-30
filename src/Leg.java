// The drive to one stop from the stop before it: miles, minutes,
// and a status that says whether those numbers can be trusted.
public class Leg {
    public static final String CURRENT = "Current";
    public static final String OUTDATED = "Outdated";
    public static final String MISSING = "Missing";

    private double miles;
    private int minutes;
    private String status;

    // A brand-new leg: no numbers entered yet.
    public Leg() {
        miles = 0;
        minutes = 0;
        status = MISSING;
    }

    // Rebuilds a leg exactly as it was saved (used when loading the file).
    public Leg(double miles, int minutes, String status) {
        this.miles = miles;
        this.minutes = minutes;
        this.status = status;
    }

    public double getMiles() {
        return miles;
    }

    public int getMinutes() {
        return minutes;
    }

    public String getStatus() {
        return status;
    }

    // Stores new numbers. Trip.setLeg checks they are valid before calling this.
    public void setEstimate(double miles, int minutes) {
        this.miles = miles;
        this.minutes = minutes;
        status = CURRENT;
    }

    // Only a CURRENT leg can become OUTDATED. MISSING stays MISSING.
    public void markOutdated() {
        if (status.equals(CURRENT)) {
            status = OUTDATED;
        }
    }

    public boolean isCurrent() {
        return status.equals(CURRENT);
    }

    public String toString() {
        if (status.equals(MISSING)) {
            return "— (" + status + ")";
        }
        return miles + " mi, " + (minutes / 60) + "h " + (minutes % 60) + "m (" + status + ")";
    }
}
