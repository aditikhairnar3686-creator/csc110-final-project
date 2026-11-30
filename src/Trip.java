import java.util.ArrayList;

// The manager: owns the ordered list of stops and the trip settings
// (budget, daily drive limit, number of days) and enforces every rule.
// Methods that change things return "" if it worked, or an error message if not.
public class Trip {
    private ArrayList<Stop> stops;
    private double budget;
    private int dailyLimitMinutes;
    private int numDays;

    // An empty trip: $0 budget, 8 hour daily limit, 7 days.
    public Trip() {
        this(0, 480, 7);
    }

    // Used when loading a saved trip.
    public Trip(double budget, int dailyLimitMinutes, int numDays) {
        stops = new ArrayList<Stop>();
        this.budget = budget;
        this.dailyLimitMinutes = dailyLimitMinutes;
        this.numDays = numDays;
    }

    public double getBudget() {
        return budget;
    }

    public int getDailyLimitMinutes() {
        return dailyLimitMinutes;
    }

    public int getNumDays() {
        return numDays;
    }

    public int getStopCount() {
        return stops.size();
    }

    public Stop getStop(int index) {
        return stops.get(index);
    }

    public String setBudget(double newBudget) {
        if (newBudget < 0) {
            return "Budget can't be negative.";
        }
        budget = newBudget;
        return "";
    }

    public String setDailyLimit(int minutes) {
        if (minutes <= 0) {
            return "Daily drive limit must be more than 0 minutes.";
        }
        dailyLimitMinutes = minutes;
        return "";
    }

    public String setNumDays(int days) {
        if (days < 1) {
            return "Number of days must be at least 1.";
        }
        numDays = days;
        return "";
    }
}
