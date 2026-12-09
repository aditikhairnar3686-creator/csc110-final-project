# Final Write-up — Mile Marker (Road Trip Planner)
**Name:** Aditi Khairnar · **Repo:** https://github.com/aditikhairnar3686-creator/csc110-final-project

## 1. My app
Mile Marker is a Java Swing desktop app for travelers who want to see whether a multi-day road trip fits their budget
and daily driving limit. You add, edit, remove and reorder stops (name, day, category, cost), type in the miles and
drive time between stops, and search or filter by day and category. The app totals distance, drive time, planned cost
and remaining budget, flags over-budget trips and days over the limit, and marks a drive **⚠ Re-check** (not counted)
when the stops around it change. **Save** writes `data/trip.txt`, which loads on start. `Trip` owns the
`ArrayList<Stop>` and checks every rule; each `Stop` holds a `Leg`. 20 JUnit tests and 19 manual checks pass.
Not built: a printable itinerary and the prototype's "Update budget" button. Run it with `bash run.sh` (Mac) or `run.bat` (Windows).
Details: [README](../README.md), [class design](03-class-design.md), [concept map](concept-map.md).

## 2. How I steered Claude
**Moment 1: The missing button (Dec 2).** I noticed that the button I expected to see wasn't showing up in the
application, so I told Claude that it was missing and asked it to look into the issue. The real problem was related to
the Swing layout, which was causing part of the interface to get cut off instead of displaying everything properly.
I learned that even if the code looks correct, I still need to check how the application actually looks and works on the screen.

**Moment 2: One commit per feature (Dec 5).** Before starting the save/load feature, I decided to save and commit the
summary feature separately. I wanted each feature to have its own commit so that I could track my progress and go back
to a previous version if something went wrong with the next feature. I learned that working with Claude requires giving
clear directions and making decisions about how the project should be developed. I shouldn't just let it make every
decision; I need to review its work and guide the development process.

## 3. Connections to CSC110
1. **ArrayList (add, set, remove):** `Trip.stops` holds the stops in route order, so users can add, update and remove
   stops whenever they want (`addStop`, `swapWithNext`, `removeStop`).
2. **Filtering into a new list:** `Trip.getMatchingStops()` builds a new list of only the matching stops, without
   changing the original trip.
3. **Calculations:** `Trip.setLeg()` stores drive time as `hours * 60 + minutes`; `Leg.toString()` shows it again
   with `minutes / 60` and `minutes % 60`.

## 4. What I learned
During this project, I learned how to use Java concepts in an actual application instead of just writing small programs
for assignments. I became more comfortable understanding classes, objects, ArrayLists, methods, and file handling.
I also learned that building an application takes more than just writing code. Testing, debugging, organizing the code,
and improving the user interface are equally important.

## 5. What's next
If I had one more week, I would work on the printable day-by-day itinerary feature. I think it would be useful for
travelers because they could have their daily stops and travel plans organized in one place and easily refer to them
while traveling, even without constantly opening the application.

---

## Appendix: Requirements → How to Test
Requirements and features are from [02-project-plan.md](02-project-plan.md). **Manual #** = a row in the plan's
*Manual test checklist*. I ran all 19 and they passed between Nov 30 and Dec 5 (see the [steering log](steering-log.md)).
**JUnit** = a test in `test/TripTest.java` or `test/TripFileStoreTest.java`. All 20 passed with `bash test.sh` on Dec 9.
The Dec 8 Sage & Cream change only touched styling and table row heights, and I haven't re-run the manual
checklist since then. The checklist says "OUTDATED", which is called "⚠ Re-check" on screen.

| Requirement | Feature | How to test (manual) | JUnit test(s) |
|---|---|---|---|
| Set a trip budget and daily travel-time limit | F1 | #1, #2 | `rejectsNegativeBudgetAndKeepsOldValue`, `rejectsZeroDailyLimitAndKeepsOldValue`, `rejectsZeroDaysButAcceptsValidDays` |
| Add, edit, remove stops (name, day, category, cost) | F2 | #3, #6, #7 | `addingStopInMiddleOutdatesNextStopsLeg`, `removingStopOutdatesTheStopThatMovesUp` |
| Reorder stops | F3 | #8, #9 | `movingStopUpSwapsOrderAndOutdatesAffectedLegs`, `cannotMoveAcrossDaysOrPastTheEnds` |
| Enter distance and travel time between consecutive stops | F4 | #10 | `rejectsBadDriveNumbersThenStoresGoodOnesAsMinutes` |
| Reject negative values and connections to missing stops | F4, F2 | #4, #11, #12 | `rejectsBadDriveNumbersThenStoresGoodOnesAsMinutes`, `cannotEnterDriveForFirstStopOrMissingStop`, `editWithBadDriveChangesNothing` |
| Flag outdated estimates when stops change | F4, F2, F3 | #7, #8 | `addingStopInMiddleOutdatesNextStopsLeg`, `removingStopOutdatesTheStopThatMovesUp`, `editKeepsRecheckUnlessDriveIsTyped` |
| Search stops by name | F5 | #14 | `searchIgnoresCapitalsAndMatchesPartOfName` |
| Filter stops by day or category | F5 | #15 | `dayAndCategoryFiltersCombineAndBlankMeansAny` |
| Total distance, travel time, planned cost, remaining budget | F6 | #3, #10, #16 | `totalsCountOnlyCurrentLegsAndSkipFirstStop`, `overBudgetOnlyWhenCostIsMoreThanBudget` |
| Flag trip over budget and days over the travel-time limit | F6 | #16, #17 | `overBudgetOnlyWhenCostIsMoreThanBudget`, `dayOverLimitOnlyWhenDriveIsMoreThanLimit` |
| Clearly show when estimates are incomplete | F6, F4 | #13 | `totalsCountOnlyCurrentLegsAndSkipFirstStop` (checks outdated/missing counts and `isIncomplete`) |
| Save and reopen with stops, order, legs, budget, limit intact | F7 | #18, #19 | `saveThenLoadKeepsSettingsStopsOrderAndLegs`, `missingFileGivesEmptyTripWithoutCrashing` |
| Fictional / hand-entered estimates only | F4, F7 | #10 (drives are typed in by hand; the app has no maps or internet) | None (this is a design choice, not a rule to test) |
| Clear messages for bad input | F1–F4 | #1, #4, #5, #9, #11 | `rejectsBadStopsAndDuplicateNameIgnoringCapitals` |
| Data stays consistent when things change | F2, F3, F4 | #7, #8, #9 | `addingStopInMiddleOutdatesNextStopsLeg`, `cannotMoveAcrossDaysOrPastTheEnds`, `editWithBadDriveChangesNothing` |
