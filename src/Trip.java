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
        for (Stop stop : stops) {
            if (stop.getDay() > days) {
                return "\"" + stop.getName() + "\" is on Day " + stop.getDay() + ". Move or remove it before shortening the trip.";
            }
        }
        numDays = days;
        return "";
    }

    // Adds a stop after the last stop with the same or an earlier day (D16),
    // so day numbers never go backwards. The stop after it now has a different previous stop.
    public String addStop(String name, int day, String category, double cost) {
        String error = validateStop(name, day, category, cost, -1);
        if (!error.equals("")) {
            return error;
        }
        int position = 0;
        for (int i = 0; i < stops.size(); i++) {
            if (stops.get(i).getDay() <= day) {
                position = i + 1;
            }
        }
        stops.add(position, new Stop(name.trim(), day, category, cost));
        markOutdated(position + 1);
        return "";
    }

    // Replaces a stop with an edited copy that keeps its old leg (D8: editing doesn't outdate).
    // The new day must still fit between the stops before and after it (D6).
    public String editStop(int index, String name, int day, String category, double cost) {
        if (!isValidIndex(index)) {
            return "Pick a stop first.";
        }
        String error = validateStop(name, day, category, cost, index);
        if (!error.equals("")) {
            return error;
        }
        if (index > 0 && day < stops.get(index - 1).getDay()) {
            return "Day " + day + " is earlier than the stop before it. Remove the stop and add it again to move it.";
        }
        if (index < stops.size() - 1 && day > stops.get(index + 1).getDay()) {
            return "Day " + day + " is later than the stop after it. Remove the stop and add it again to move it.";
        }
        Leg oldLeg = stops.get(index).getLeg();
        stops.set(index, new Stop(name.trim(), day, category, cost, oldLeg));
        return "";
    }

    // Removes a stop. The stop that moves up into its place now has a different previous stop.
    public String removeStop(int index) {
        if (!isValidIndex(index)) {
            return "Pick a stop first.";
        }
        stops.remove(index);
        markOutdated(index);
        return "";
    }

    // Swaps a stop with the one above it. Only allowed on the same day, so days never go backwards (D6).
    public String moveUp(int index) {
        if (!isValidIndex(index)) {
            return "Pick a stop first.";
        }
        if (index == 0) {
            return "This is already the first stop.";
        }
        return swapWithNext(index - 1);
    }

    // Swaps a stop with the one below it. Only allowed on the same day (D6).
    public String moveDown(int index) {
        if (!isValidIndex(index)) {
            return "Pick a stop first.";
        }
        if (index == stops.size() - 1) {
            return "This is already the last stop.";
        }
        return swapWithNext(index);
    }

    // Swaps the stops at index and index + 1. All three stops from index to index + 2
    // now have a different previous stop, so their legs become outdated.
    private String swapWithNext(int index) {
        Stop first = stops.get(index);
        Stop second = stops.get(index + 1);
        if (first.getDay() != second.getDay()) {
            return "Stops can only swap with a stop on the same day, so days don't go backwards. "
                    + "To change a stop's day, use Edit.";
        }
        stops.set(index, second);
        stops.set(index + 1, first);
        markOutdated(index);
        markOutdated(index + 1);
        markOutdated(index + 2);
        return "";
    }

    // Enters the drive from the previous stop to the stop at index (D2).
    // Hours + minutes are stored as whole minutes; minutes must be 0-59 (D17).
    public String setLeg(int index, double miles, int hours, int minutes) {
        String error = checkDrive(index, miles, hours, minutes);
        if (!error.equals("")) {
            return error;
        }
        stops.get(index).getLeg().setEstimate(miles, hours * 60 + minutes);
        return "";
    }

    // The one Edit form (D22): changes a stop's details and, if changeDrive is true, its drive too.
    // Everything is checked first, so if anything is wrong NOTHING changes.
    // changeDrive is false when the drive boxes were left blank: the drive keeps its status.
    public String editStopAndDrive(int index, String name, int day, String category, double cost,
                                   boolean changeDrive, double miles, int hours, int minutes) {
        if (changeDrive) {
            String driveError = checkDrive(index, miles, hours, minutes);
            if (!driveError.equals("")) {
                return driveError;
            }
        }
        String error = editStop(index, name, day, category, cost);
        if (!error.equals("") || !changeDrive) {
            return error;
        }
        return setLeg(index, miles, hours, minutes);
    }

    // The drive rules (D2, D17). Returns "" if the drive is allowed, or an error message.
    private String checkDrive(int index, double miles, int hours, int minutes) {
        if (!isValidIndex(index)) {
            return "Pick a stop first.";
        }
        if (index == 0) {
            return "The first stop is the start of the trip, so there is no drive to it.";
        }
        if (miles < 0) {
            return "Miles can't be negative.";
        }
        if (hours < 0) {
            return "Hours can't be negative.";
        }
        if (minutes < 0 || minutes > 59) {
            return "Minutes must be from 0 to 59 (for 90 minutes, type 1h 30m).";
        }
        return "";
    }

    // Summary totals (F6). Totals are never stored: they are added up fresh each time.
    // Loops start at 1 because the first stop has no drive to it. Only CURRENT legs count (D3).
    public double getTotalMiles() {
        double total = 0;
        for (int i = 1; i < stops.size(); i++) {
            Leg leg = stops.get(i).getLeg();
            if (leg.isCurrent()) {
                total = total + leg.getMiles();
            }
        }
        return total;
    }

    public int getTotalMinutes() {
        int total = 0;
        for (int i = 1; i < stops.size(); i++) {
            Leg leg = stops.get(i).getLeg();
            if (leg.isCurrent()) {
                total = total + leg.getMinutes();
            }
        }
        return total;
    }

    public double getPlannedCost() {
        double total = 0;
        for (Stop stop : stops) {
            total = total + stop.getCost();
        }
        return total;
    }

    // Can be negative when the trip is over budget.
    public double getRemainingBudget() {
        return budget - getPlannedCost();
    }

    // Over budget = cost MORE than the budget; equal is OK (D4).
    public boolean isOverBudget() {
        return getPlannedCost() > budget;
    }

    // Drive minutes that arrive on this day (D1). Only CURRENT legs count.
    public int getDayMinutes(int day) {
        int total = 0;
        for (int i = 1; i < stops.size(); i++) {
            Stop stop = stops.get(i);
            if (stop.getDay() == day && stop.getLeg().isCurrent()) {
                total = total + stop.getLeg().getMinutes();
            }
        }
        return total;
    }

    // Over the limit = MORE than the daily limit; equal is OK (D4).
    public boolean isDayOverLimit(int day) {
        return getDayMinutes(day) > dailyLimitMinutes;
    }

    public int countOutdatedLegs() {
        return countLegsWithStatus(Leg.OUTDATED);
    }

    public int countMissingLegs() {
        return countLegsWithStatus(Leg.MISSING);
    }

    // true if any leg's numbers can't be trusted, so the totals are not the whole story.
    public boolean isIncomplete() {
        return countOutdatedLegs() > 0 || countMissingLegs() > 0;
    }

    // Search + filter (F5). Returns the stops that match all three, in trip order.
    // "" means any name, 0 means any day, "" means any category. Name search ignores capitals.
    public ArrayList<Stop> getMatchingStops(String nameText, int day, String category) {
        String lowerText = nameText.trim().toLowerCase();
        ArrayList<Stop> matches = new ArrayList<Stop>();
        for (Stop stop : stops) {
            boolean nameOk = stop.getName().toLowerCase().contains(lowerText);
            boolean dayOk = day == 0 || stop.getDay() == day;
            boolean categoryOk = category.equals("") || stop.getCategory().equals(category);
            if (nameOk && dayOk && categoryOk) {
                matches.add(stop);
            }
        }
        return matches;
    }

    // Position of this stop in the full list, or -1 if it isn't in the trip.
    // Lets the window act on a stop picked from a filtered list.
    public int getIndexOf(Stop stop) {
        for (int i = 0; i < stops.size(); i++) {
            if (stops.get(i) == stop) {
                return i;
            }
        }
        return -1;
    }

    // Used only when loading the saved file: adds the stop at the end, exactly as saved.
    // Unlike addStop, it doesn't mark any leg outdated, because nothing actually changed.
    public void addLoadedStop(Stop stop) {
        stops.add(stop);
    }

    // Checks shared by addStop and editStop. skipIndex is the stop being edited (-1 when adding).
    private String validateStop(String name, int day, String category, double cost, int skipIndex) {
        if (name == null || name.trim().equals("")) {
            return "Stop name can't be blank.";
        }
        if (name.contains("|")) {
            return "Stop name can't contain the | symbol.";
        }
        if (isNameTaken(name, skipIndex)) {
            return "There's already a stop named \"" + name.trim() + "\".";
        }
        if (day < 1 || day > numDays) {
            return "Day must be from 1 to " + numDays + ".";
        }
        if (!Stop.isValidCategory(category)) {
            return "Pick a category from the list.";
        }
        if (cost < 0) {
            return "Cost can't be negative.";
        }
        return "";
    }

    // true if another stop (not the one at skipIndex) already has this name, ignoring capitals.
    private boolean isNameTaken(String name, int skipIndex) {
        for (int i = 0; i < stops.size(); i++) {
            if (i != skipIndex && stops.get(i).getName().equalsIgnoreCase(name.trim())) {
                return true;
            }
        }
        return false;
    }

    private boolean isValidIndex(int index) {
        return index >= 0 && index < stops.size();
    }

    // How many legs (not counting the first stop) have this status.
    private int countLegsWithStatus(String status) {
        int count = 0;
        for (int i = 1; i < stops.size(); i++) {
            if (stops.get(i).getLeg().getStatus().equals(status)) {
                count++;
            }
        }
        return count;
    }

    // Marks the leg of the stop at this index outdated. Does nothing if there is no such stop.
    private void markOutdated(int index) {
        if (isValidIndex(index)) {
            stops.get(index).getLeg().markOutdated();
        }
    }
}
