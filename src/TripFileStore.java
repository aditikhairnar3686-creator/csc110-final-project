import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;

// Turns a Trip into lines of text in a file, and back again.
// File format (one record per line, fields separated by |):
//   TRIP|budget|dailyLimitMinutes|numDays
//   STOP|name|day|category|cost|legMiles|legMinutes|legStatus
public class TripFileStore {
    private String filePath;

    public TripFileStore(String filePath) {
        this.filePath = filePath;
    }

    // true if the save file is there, so Main can show a friendly message if not.
    public boolean fileExists() {
        // BEYOND CSC110: a File object points at a file on disk so we can ask if it exists.
        return new File(filePath).exists();
    }

    // Writes the trip settings, then every stop in trip order. Returns "" if it worked.
    public String save(Trip trip) {
        // BEYOND CSC110: try/catch runs the code in "try"; if the file can't be written,
        // Java jumps to "catch" instead of crashing, and we return an error message.
        try {
            PrintWriter out = new PrintWriter(filePath);
            out.println("TRIP|" + trip.getBudget() + "|" + trip.getDailyLimitMinutes() + "|" + trip.getNumDays());
            for (int i = 0; i < trip.getStopCount(); i++) {
                out.println(stopToLine(trip.getStop(i)));
            }
            out.close();
            return "";
        } catch (FileNotFoundException e) {
            return "Couldn't save to " + filePath + ". Is the data folder there?";
        }
    }

    // Reads the file back into a Trip. Missing file = a new empty Trip.
    // Lines it can't read are skipped instead of crashing the app.
    public Trip load() {
        Trip trip = new Trip();
        // BEYOND CSC110: try/catch again, in case the file can't be opened.
        try {
            // BEYOND CSC110: a Scanner can read from a File, the same way it reads from the keyboard.
            Scanner in = new Scanner(new File(filePath));
            while (in.hasNextLine()) {
                String line = in.nextLine();
                if (line.startsWith("TRIP|")) {
                    trip = lineToTrip(line, trip);
                } else if (line.startsWith("STOP|")) {
                    Stop stop = lineToStop(line);
                    if (stop != null) {
                        trip.addLoadedStop(stop);
                    }
                }
            }
            in.close();
        } catch (FileNotFoundException e) {
            return new Trip();
        }
        return trip;
    }

    // One stop (and its leg) as one line of text.
    private String stopToLine(Stop stop) {
        Leg leg = stop.getLeg();
        return "STOP|" + stop.getName() + "|" + stop.getDay() + "|" + stop.getCategory() + "|" + stop.getCost()
                + "|" + leg.getMiles() + "|" + leg.getMinutes() + "|" + leg.getStatus();
    }

    // Builds a Trip from the settings line. If the line is bad, keeps the trip we already had.
    private Trip lineToTrip(String line, Trip oldTrip) {
        // BEYOND CSC110: split("\\|") cuts the line at each |. The \\ is needed because
        // split treats a plain | as a special symbol.
        String[] parts = line.split("\\|");
        if (parts.length != 4) {
            return oldTrip;
        }
        // BEYOND CSC110: parseDouble/parseInt throw a NumberFormatException if the text isn't a number.
        try {
            double budget = Double.parseDouble(parts[1]);
            int limit = Integer.parseInt(parts[2]);
            int days = Integer.parseInt(parts[3]);
            return new Trip(budget, limit, days);
        } catch (NumberFormatException e) {
            return oldTrip;
        }
    }

    // Builds a Stop (with its leg) from one STOP line, or returns null if the line is bad.
    private Stop lineToStop(String line) {
        String[] parts = line.split("\\|");
        if (parts.length != 8 || !Stop.isValidCategory(parts[3]) || !isValidStatus(parts[7])) {
            return null;
        }
        try {
            int day = Integer.parseInt(parts[2]);
            double cost = Double.parseDouble(parts[4]);
            double miles = Double.parseDouble(parts[5]);
            int minutes = Integer.parseInt(parts[6]);
            Leg leg = new Leg(miles, minutes, parts[7]);
            return new Stop(parts[1], day, parts[3], cost, leg);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private boolean isValidStatus(String status) {
        return status.equals(Leg.CURRENT) || status.equals(Leg.OUTDATED) || status.equals(Leg.MISSING);
    }
}
