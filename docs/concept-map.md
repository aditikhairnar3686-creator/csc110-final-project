# Concept Map
<!-- Filled by /final-writeup (Part 1). Mark your top 3 with ⭐ for the slides. -->

## CSC110 concepts in my code
| Concept | Where (File:line → method) | How it's used here |
|---|---|---|
| Classes & objects | `Trip.java:6` → `Trip`; `Stop.java:3` → `Stop`; `Leg.java:3` → `Leg` | Three model classes split the job: `Trip` is the manager, each `Stop` is one place, each `Leg` is the drive to that place. |
| Objects holding other objects | `Stop.java:23` → `Stop(name, day, category, cost, leg)`; `Trip.java:7` → `stops` field | A `Trip` holds an `ArrayList` of `Stop`s, and every `Stop` holds a reference to its own `Leg` object. |
| Constructors & `this` | `Trip.java:18` → `Trip(budget, dailyLimitMinutes, numDays)`; `Trip.java:13` → `Trip()` | `this.budget = budget` separates the field from the parameter; the empty constructor calls `this(0, 480, 7)` to reuse the other one with default values. |
| Encapsulation (`private` + getters) | `Stop.java:11-15` fields → `getName()`, `getCost()` … | All fields are `private`. `Stop` has getters but no setters on purpose, so every change has to go through `Trip`'s rules (`editStop`). |
| `toString` | `Leg.java:56` → `toString()`; `Stop.java:61` → `toString()` | `Leg` turns itself into text like `120.0 mi, 2h 5m (Current)`, or `— (Missing)` if no drive was entered. |
| Methods: parameters, return values, breaking a problem into pieces | `Trip.java:76` → `addStop()` calls `validateStop()` and `markOutdated()` | Every method that changes the trip returns `""` if it worked or an error message if not, and the big jobs are split into small private helpers. |
| `if / else` validation | `Trip.java:192` → `checkDrive()`; `Trip.java:317` → `validateStop()` | A chain of `if` checks returns a friendly message for the first problem found (negative miles, minutes over 59, no drive to the first stop). |
| Boolean logic (`&&`, `\|\|`, `!`) and boolean methods | `Trip.java:285` → `getMatchingStops()`; `Trip.java:279` → `isIncomplete()` | A stop matches only if `nameOk && dayOk && categoryOk`; `day == 0 \|\| ...` makes 0 mean "any day". |
| `for` loop (index) | `Trip.java:213` → `getTotalMiles()`; `Trip.java:82` → `addStop()` | Total loops start at `i = 1` because the first stop has no drive to it; `addStop` loops to find where in the day order the new stop belongs. |
| Enhanced for-each loop | `Trip.java:235` → `getPlannedCost()`; `Stop.java:52` → `isValidCategory()` | Walks every stop to add up the cost, and walks the categories array to check a category is allowed. |
| `while` loop | `TripFileStore.java:48` → `load()` | Keeps reading lines while the save file has another line. |
| `do-while` loop | `MainWindow.java:197` → `addStop()` | Shows the Add Stop form at least once, and again while `Trip` says there's an error, so the user can fix their input instead of losing it. |
| Accumulators & counters | `Trip.java:254` → `getDayMinutes(day)`; `Trip.java:354` → `countLegsWithStatus()` | `total = total + ...` adds up only current drives on one day; a counter counts how many legs are Outdated or Missing. |
| ⭐ Calculations (`*`, `/`, `%`) | `Trip.java:169` → `setLeg()`; `Leg.java:60` → `toString()` | Hours and minutes are stored as `hours * 60 + minutes`, then shown again with `minutes / 60` (integer division) and `minutes % 60`. |
| ⭐ `ArrayList` (`add`, `get`, `set`, `remove`, `size`) | `Trip.java:87` → `addStop()` (`add(position, …)`); `Trip.java:147` → `swapWithNext()` (`set`); `Trip.java:118` → `removeStop()` | The list's order *is* the route order, so adding at a position, swapping with `set`, and `remove` are how stops get planned. |
| Searching a list | `Trip.java:340` → `isNameTaken()`; `Trip.java:301` → `getIndexOf()` | Loops through the stops looking for a matching name (to block duplicates) or the position of one stop. |
| ⭐ Filtering into a new list | `Trip.java:285` → `getMatchingStops()` | Builds a new `ArrayList<Stop>` with only the stops that match the search text, day, and category. |
| Arrays (1D) | `Stop.java:9` → `CATEGORIES`; `TripFileStore.java:94` → `lineToStop()` (`String[] parts`) | A fixed array lists the 5 allowed categories; when loading, each saved line is split into an array of fields. |
| Arrays (2D) | Not used | Nothing in the trip is a grid, so a 2D array wasn't needed. |
| `String` methods | `Trip.java:342` → `isNameTaken()` (`equalsIgnoreCase`, `trim`); `Trip.java:286` → `getMatchingStops()` (`toLowerCase`, `contains`) | Duplicate names are caught even with different capitals ("Hearst Castle" = "hearst castle"), and search matches part of a name. |
| `Scanner` / console I/O | Not used for the keyboard | The app is a GUI, so input comes from text boxes instead of `Scanner`. (`Scanner` *is* used to read the save file; that's beyond CSC110, see below.) |
| String constants for statuses | `Leg.java:4-6` → `CURRENT`, `OUTDATED`, `MISSING`; `Leg.java:46` → `markOutdated()` | A leg's status is one of three constant Strings, and only a Current leg can become Outdated. |
| Testing with JUnit | `test/TripTest.java:175` → `totalsCountOnlyCurrentLegsAndSkipFirstStop()`; `test/TripFileStoreTest.java:11` | `assertEquals` checks the rules (totals, budget, validation, save/load round trip) without opening the window. |

## Beyond CSC110 (Claude wrote these; I can describe what they do)
| Topic | Where | What it does |
|---|---|---|
| Swing GUI | `MainWindow.java`, `StopDialog.java`, `Main.java:11` | Builds the window, the stop table (`JTable`), drop-downs (`JComboBox`), and the Add/Edit form; `invokeLater` starts the window safely. |
| Layouts | `MainWindow.java:58`, `:101`, `:283` | `GridLayout` and `BorderLayout` decide where buttons and summary labels sit on screen. |
| Lambdas & listeners | `MainWindow.java:86`, `:107`, `:161`, `:165` | `e -> ...` is the code that runs when a button is clicked or a drop-down changes; a `DocumentListener` re-runs the search as you type. |
| Inheritance / interfaces (`extends`, `implements`) | `MainWindow.java:23`, `StopCellRenderer.java:11` | `extends JFrame` makes `MainWindow` a window; `StopCellRenderer` extends `JTextArea` and implements `TableCellRenderer` to color and wrap table cells. |
| Colors, borders & app-wide styling | `Theme.java:31` → `apply()`, `:45` → `makeCard()` | All the Sage & Cream colors live in one class; `UIManager` changes Swing's defaults for the whole app, and a `Border` draws the white "card" outline with a colored stripe. |
| File saving / loading | `TripFileStore.java:24` → `save()`, `:42` → `load()` | `PrintWriter` writes one `|`-separated line per stop to `data/trip.txt`; `Scanner` reads it back; `split("\\|")` cuts a line into fields. |
| Exceptions (`try/catch`) | `TripFileStore.java:25`, `:44`, `:81`; `MainWindow.java:425`; `StopDialog.java:97` | Stops the app from crashing when the file is missing or someone types `abc` where a number belongs; shows a message instead. |
| Casting a Swing value | `StopDialog.java:152` | `(String)` tells Java that the selected drop-down item is a `String`. |

## My top 3 ⭐ and why they matter (in my words)
1. **ArrayList (add, set, remove):** I used ArrayList to manage the stops in a user's trip. It allows users to add new destinations, update existing ones, and remove stops whenever they want. Without it, managing a trip where the number and order of stops can change would be much harder.
2. **Filtering into a new list:** I used filtering in my getMatchingStops() method to create a new list containing only the stops that match what the user searches for. This makes it easier to find specific destinations without changing or affecting the original trip.
3. **Calculations (hours and minutes):** I used calculations to convert travel time into total minutes by multiplying hours by 60 and adding the remaining minutes. This makes it easier to calculate travel times accurately and then convert the result back into hours and minutes for display in the app.
