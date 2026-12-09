# Final Write-up
<!-- Assembled with /final-writeup. Due Wed Dec 9. Sections marked (YOU) must be in your own words. -->

**Name:** Aditi Khairnar · **Project:** Mile Marker (Road Trip Planner) · **Repo:** https://github.com/aditikhairnar3686-creator/csc110-final-project

## 1. Overview
Mile Marker is a Java Swing desktop app for a traveler planning a multi-day road trip who wants to know whether the
trip fits their budget and how much driving they can handle each day. You add stops (name, day, category, cost),
type in the miles and drive time between stops, and the app adds up total distance, drive time, planned cost and
remaining budget. It warns you when the trip is over budget, when a day has more driving than your daily limit, and
when a drive needs re-checking because the stops around it changed. The sample trip is a real 7-day route:
San Diego → Los Angeles → San Francisco → Las Vegas.

## 2. Requirements and how I met them
Manual test numbers (#) refer to the checklist in [`docs/02-project-plan.md`](02-project-plan.md#manual-test-checklist).

| Requirement | How it's met | How to test it |
|---|---|---|
| Set a trip budget and a daily travel-time limit | Trip settings at the top of the window; `Trip.setBudget` rejects < 0 and `Trip.setDailyLimit` rejects ≤ 0 | Set budget to −50 → error, old value kept (#1). Set limit to 6h 0m → summary shows it (#2) |
| Add, edit, remove stops (name, day, category, cost) | Add / Edit / Remove buttons and the stop form; `Trip.addStop`, `editStopAndDrive`, `removeStop`; confirm box before removing | Add "Santa Barbara", Day 3, Sightseeing, $25 (#3); edit its cost (#6); remove a middle stop (#7) |
| Reorder stops | Move Up / Move Down; `Trip.moveUp/moveDown` only swap stops on the same day so days never go backwards (D6) | Move a stop up within a day (#8); try moving a Day 3 stop above Day 2 → error (#9) |
| Enter distance and travel time between consecutive stops | Miles / hours / minutes boxes in the Edit form (D22); `Trip.setLeg` stores the time as whole minutes | Edit Santa Barbara's drive: 95 mi, 1h 45m → shows ✓ OK, totals go up (#10) |
| Reject negative values and connections to missing stops | `Trip.checkDrive`: no drive for the first stop or a stop that doesn't exist; miles/hours ≥ 0; minutes 0–59 | Enter −20 miles → error (#11); try to enter a drive for the first stop → rejected (#12) |
| Flag outdated estimates instead of using them | Adding, removing or moving a stop marks the affected drives Outdated (shown as an amber-highlighted "⚠ Re-check"); they are not counted in totals (D2, D3) | Add a stop between LA and SF → the SF drive turns ⚠ Re-check (#7, #8, #13) |
| Search stops by name | Search box; `Trip.getMatchingStops` matches part of the name and ignores capitals | Type "vegas" → only Las Vegas stops show (#14) |
| Filter stops by day or category | Day and Category drop-downs, combined with the search (`getMatchingStops`) | Filter Day 3, then Food (#15) |
| Show total distance, travel time, planned cost, remaining budget | Summary panel; `Trip` adds the totals up fresh every refresh (never stored) | Sample trip shows 1,120 mi, 19h 25m, $940 planned, $260 remaining |
| Flag over budget and days over the limit | Summary shows "⚠ Over budget" and a negative remaining budget, and lists over-limit days, all in amber warning text (`Trip.isOverBudget`, `isDayOverLimit`); "over" means *more than*, equal is OK (D4) | Add a $300 stop → over budget, remaining negative (#16). Make one day's drives exceed the limit (#17) |
| Clearly show when estimates are incomplete | "⚠ Incomplete: X outdated, Y missing" in the summary (`Trip.isIncomplete`) | Make one drive Re-check → warning appears (#13) |
| Save and reopen with stops, order, estimates, budget, limit intact | Save button writes `data/trip.txt`; the app loads it on start (`TripFileStore`) | Save, close, run again → everything is the same (#18) |
| Fictional / hand-entered estimates only | All miles and times are typed in by the user; the sample drives were entered by hand | Open the Edit form: the drive boxes are plain text boxes, no maps |
| (All projects) data in classes/objects and `ArrayList`s | `Trip` holds `ArrayList<Stop>`; each `Stop` holds a `Leg` | See [`docs/03-class-design.md`](03-class-design.md) |
| (All projects) data stays consistent when things change | Every change goes through a `Trip` method that checks the rules first; `Stop` has no setters; a bad Edit changes nothing (D22) | Edit a stop with a bad drive value → nothing changes (JUnit `editWithBadDriveChangesNothing`) |
| (All projects) clear messages for bad input | Each rule method returns a plain-English error message, shown in a pop-up (D11); typing "abc" for a number is caught | Add a stop with a blank name, cost −10 or day 9 (#4); a duplicate name like "las vegas" (#5) |
| (All projects) missing save file doesn't crash | `Main` checks `fileExists()`; starts an empty trip with a friendly message | Rename `data/trip.txt`, start the app (#19) |

## 3. Architecture
Full design, class diagram, and "where each rule lives" table: [`docs/03-class-design.md`](03-class-design.md).

- **Model (no Swing):** `Trip` is the manager. It owns the `ArrayList<Stop>`, the budget, daily limit and number of
  days, and checks every rule. Each `Stop` holds one `Leg`: the drive *from the previous stop to this one*, with miles,
  minutes and a status (Current / Outdated / Missing).
- **Save/load:** `TripFileStore` writes the trip to `data/trip.txt` as one `|`-separated line per record, and reads it back.
- **UI (Swing):** `Main` loads the trip and opens `MainWindow`. `MainWindow` shows the stop table, buttons, search/filters,
  settings and summary. `StopDialog` is the Add/Edit form. `StopCellRenderer` wraps long text and highlights ⚠ Re-check cells in amber.
  `Theme` holds all the Sage & Cream colors and fonts in one place, so the look can change without touching any rules.
- **The rule that holds it together:** the UI never changes the list itself. It calls a `Trip` method, which returns `""`
  if it worked or an error message to show (D11). Totals are never stored, so changing a stop always updates the plan.

**Changes from the original design (all recorded in [`docs/decisions.md`](decisions.md)):**
- **D22:** The separate Edit Drive button and `LegDialog` were removed. The drive boxes moved into the one Edit form, with
  `Trip.editStopAndDrive` checking everything before changing anything. I asked for this so fixing a stop and its drive happens in one place.
- **D20 / D18:** From the prototype and testing, "Outdated" is shown on screen as "⚠ Re-check" and leg/status words
  were made friendlier. `StopCellRenderer` was added to highlight those cells and wrap text.
- **D21:** Buttons keep working while the list is filtered (`Trip.getIndexOf` finds the stop's real position).
- **Sage & Cream polish (Dec 8):** a styling-only change. The new `Theme` class sets colors, cards, spacing and fonts.
  Warnings that were red (D20) are now a softer amber, and buttons keep the normal Mac look. No rules or features changed.

## 4. How to run
Requires Java 21 or newer.
- **Windows:** double-click `run.bat` (tests: `test.bat`)
- **Mac:** open Terminal in this folder → `bash run.sh` (tests: `bash test.sh`)
- **Sample data:** `data/trip.txt` loads automatically on start. It is an 11-stop, 7-day San Diego → LA → SF → Las Vegas
  trip: budget $1,200, daily limit 7h 0m, planned cost $940, all drives ✓ OK (D23). Clicking **Save** overwrites this file,
  so keep a copy (or restore it with `git checkout data/trip.txt`) if you want the original sample back.

## 5. Testing
**JUnit (model rules only, run with `bash test.sh`): 20 tests, all passing (last run Dec 8).**

`test/TripTest.java`
| Test | What it checks |
|---|---|
| `rejectsNegativeBudgetAndKeepsOldValue` | Budget < 0 is rejected and the old budget stays |
| `rejectsZeroDailyLimitAndKeepsOldValue` | Daily limit must be > 0 |
| `rejectsZeroDaysButAcceptsValidDays` | Number of days must be ≥ 1 |
| `rejectsBadStopsAndDuplicateNameIgnoringCapitals` | Blank name, bad day/cost/category, and duplicate names (any capitals) are rejected |
| `addingStopInMiddleOutdatesNextStopsLeg` | Adding a stop marks the next stop's drive Outdated |
| `removingStopOutdatesTheStopThatMovesUp` | Removing a stop marks the drive of the stop that moves into its place Outdated |
| `movingStopUpSwapsOrderAndOutdatesAffectedLegs` | Move Up swaps the order and outdates the affected drives |
| `cannotMoveAcrossDaysOrPastTheEnds` | Can't move across days, above the first stop or below the last |
| `cannotEnterDriveForFirstStopOrMissingStop` | No drive for the first stop or a stop that doesn't exist |
| `rejectsBadDriveNumbersThenStoresGoodOnesAsMinutes` | Negative miles/hours and minutes over 59 rejected; good values stored as hours × 60 + minutes |
| `searchIgnoresCapitalsAndMatchesPartOfName` | Search matches part of a name, any capitals |
| `dayAndCategoryFiltersCombineAndBlankMeansAny` | Day and category filters work together; blank/0 means "any" |
| `totalsCountOnlyCurrentLegsAndSkipFirstStop` | Totals ignore Outdated/Missing drives and the first stop; counts for the Incomplete warning |
| `overBudgetOnlyWhenCostIsMoreThanBudget` | Equal to the budget is OK; more is over |
| `dayOverLimitOnlyWhenDriveIsMoreThanLimit` | Equal to the daily limit is OK; more is over |
| `editWithBadDriveChangesNothing` | A bad drive in the Edit form leaves the stop and drive unchanged |
| `editKeepsRecheckUnlessDriveIsTyped` | Editing only the name/cost keeps a ⚠ Re-check drive as Re-check |

`test/TripFileStoreTest.java`
| Test | What it checks |
|---|---|
| `saveThenLoadKeepsSettingsStopsOrderAndLegs` | Save then load gives back the same settings, stops, order, drives and statuses |
| `missingFileGivesEmptyTripWithoutCrashing` | A missing file gives an empty trip instead of a crash |

`test/SetupCheckTest.java`: `junitRuns` (checks JUnit is set up).

**Manual checklist:** all 19 tests in [`docs/02-project-plan.md`](02-project-plan.md#manual-test-checklist) passed ☑
(run by me in the app). The app was also tested from a fresh clone of the GitHub repo on Dec 5 and again on Dec 8 (after the styling
change): it compiled, all 20 tests passed, the sample trip loaded, and a saved change was still there after reopening.

## 6. Known issues / not finished
- **Stretch goal not built:** the printable day-by-day itinerary screen (a "Could" item) was not started.
- **Save overwrites the sample:** there is one save file, so saving replaces the sample trip (restore it with `git checkout data/trip.txt`).
- **"Update budget" button not built:** the prototype (D19) had a red over-budget banner with an **Update budget** button
  that jumps to the budget box. The Java app shows a "⚠ Over budget" warning in the summary instead, and you change the
  budget in the settings row.
- **Hand-entered drives only:** by design, the app can't look up real distances; a wrong number typed in is trusted as long as it isn't negative.
- **The save file must not be edited by hand carelessly:** lines it can't read are skipped (no crash), but those stops are lost on the next save.
<!-- Add anything you've noticed while using the app. -->

## 7. Concept connections
Full map: [`docs/concept-map.md`](concept-map.md). My top 3:
1. **⭐ ArrayList (add, set, remove):** `Trip.stops` holds the stops in route order. `addStop` inserts at a position,
   `editStop`/`swapWithNext` use `set`, and `removeStop` uses `remove`, so the trip's size and order can change freely.
2. **⭐ Filtering into a new list:** `Trip.getMatchingStops()` builds a new `ArrayList<Stop>` of only the stops that match
   the search text, day and category, without changing the real trip.
3. **⭐ Calculations (hours and minutes):** `Trip.setLeg()` stores drive time as `hours * 60 + minutes`, so totals are simple
   sums. `Leg.toString()` turns it back with `minutes / 60` and `minutes % 60`.

## 8. How I steered Claude (YOU)
**Moment 1: The missing button (Dec 2).** I noticed that the button I expected to see wasn't showing up in the
application, so I told Claude that it was missing and asked it to look into the issue. The real problem was related to
the Swing layout, which was causing part of the interface to get cut off instead of displaying everything properly.
I also wanted the Re-check cells to be red because red makes warnings stand out more clearly and helps users notice
which drives need attention. I learned that even if the code looks correct, I still need to check how the application
actually looks and works on the screen. I also learned that Swing layouts can affect how components are displayed.

**Moment 2: One commit per feature (Dec 5).** Before starting the save/load feature, I decided to save and commit the
summary feature separately. I wanted each feature to have its own commit so that I could track my progress and go back
to a previous version if something went wrong with the next feature. I learned that working with Claude requires giving
clear directions and making decisions about how the project should be developed. I shouldn't just let it make every
decision; I need to review its work and guide the development process.

## 9. What I learned (YOU)
During this project, I learned how to use Java concepts in an actual application instead of just writing small programs
for assignments. I became more comfortable understanding classes, objects, ArrayLists, methods, and file handling.
I also learned that building an application takes more than just writing code. Testing, debugging, organizing the code,
and improving the user interface are equally important. I also learned how to work with Claude more effectively. Giving
clear instructions, checking the result, and asking for changes helped me understand that AI is a tool that supports
development, but I still need to make decisions and understand what is being built.

## 10. With one more week I would... (YOU)
If I had one more week, I would work on the printable day-by-day itinerary feature. I think it would be useful for
travelers because they could have their daily stops and travel plans organized in one place and easily refer to them
while traveling, even without constantly opening the application. I would also spend more time improving the interface
and making the information easier to read.

## Notes: "In my words" explanations (YOU, optional, from /explain-it)
