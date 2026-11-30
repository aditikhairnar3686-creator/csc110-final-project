// One place on the trip (name, day, category, cost) plus the leg that drives you there.
// No setters: Trip.editStop replaces the whole Stop so every change goes through the rules.
public class Stop {
    public static final String FOOD = "Food";
    public static final String SIGHTSEEING = "Sightseeing";
    public static final String LODGING = "Lodging";
    public static final String ACTIVITY = "Activity";
    public static final String OTHER = "Other";
    public static final String[] CATEGORIES = {FOOD, SIGHTSEEING, LODGING, ACTIVITY, OTHER};

    private String name;
    private int day;
    private String category;
    private double cost;
    private Leg leg;

    // A new stop starts with a MISSING leg.
    public Stop(String name, int day, String category, double cost) {
        this(name, day, category, cost, new Leg());
    }

    // Rebuilds a stop with a leg it already had (used when editing or loading).
    public Stop(String name, int day, String category, double cost, Leg leg) {
        this.name = name;
        this.day = day;
        this.category = category;
        this.cost = cost;
        this.leg = leg;
    }

    public String getName() {
        return name;
    }

    public int getDay() {
        return day;
    }

    public String getCategory() {
        return category;
    }

    public double getCost() {
        return cost;
    }

    public Leg getLeg() {
        return leg;
    }

    // true if the category is one of the five in CATEGORIES.
    public static boolean isValidCategory(String category) {
        for (String c : CATEGORIES) {
            if (c.equals(category)) {
                return true;
            }
        }
        return false;
    }

    public String toString() {
        return "Day " + day + " · " + name + " (" + category + ") $" + String.format("%.2f", cost);
    }
}
