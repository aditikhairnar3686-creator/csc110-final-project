# Decisions
<!-- Claude adds entries during /grill-me and planning. Only the "why did you do it that way?" decisions.
Newest at the bottom. Template:

## D<number>: <short title>
**Decided:** what we chose.
**Why:** the reason, in 1-2 sentences.
**Other options:** what we didn't pick (optional).
-->

## D1: A leg's drive time counts toward the day you arrive
**Decided:** The drive between two stops counts toward the day number of the stop you are driving TO.
**Why:** You drive in the morning and arrive at that day's stop, and the leg is stored on that same stop, so it is simple to explain and to code.
**Other options:** Count it toward the day of the stop you leave from (first picked, then changed).

## D2: Each stop owns the leg from its previous stop; changes mark it OUTDATED
**Decided:** Every stop except the first holds one leg ("from the previous stop") with a status: CURRENT, OUTDATED, or MISSING. If a stop's previous stop changes (add, remove, reorder), its leg becomes OUTDATED: old numbers stay visible but are not used. A new stop's leg starts MISSING.
**Why:** The requirement says to flag outdated estimates, not delete them, and keeping old numbers makes them quick to fix.
**Other options:** Delete old numbers (back to MISSING); store legs in a separate list keyed by stop pairs.

## D3: Totals use only CURRENT legs and warn when incomplete
**Decided:** Total distance/time add only CURRENT legs. If any leg is OUTDATED or MISSING, the summary shows a warning like "Incomplete: 2 outdated, 1 missing".
**Why:** You still get useful numbers, and the warning satisfies "clearly show when estimates are incomplete".
**Other options:** Hide totals until every leg is filled in.

## D4: Units and "over" rules
**Decided:** Distance in miles (decimal allowed). Drive time entered as hours + minutes, stored as whole minutes (`int`). Over budget = planned cost > budget (equal is OK); remaining budget may be negative. A day is over the limit when its drive minutes > the daily limit.
**Why:** Whole minutes keep the math simple; "greater than" is the normal meaning of "over".

## D5: The trip has a set number of days
**Decided:** A trip has a day count (sample trip: 7). A stop's day must be from 1 to that count; anything else is rejected with a message.
**Why:** Gives a clear, testable rule, and the per-day travel-time check needs a known set of days.
**Other options:** Allow any day number of 1 or more.

## D6: Day numbers never go backwards in the stop list
**Decided:** Any add, edit, or reorder that would put a stop with a higher day before a stop with a lower day is rejected with a clear error.
**Why:** Keeps the plan making sense and is one simple rule to test.
**Other options:** Allow it with a warning; treat order and day as unrelated.

## D7: Categories are a fixed list
**Decided:** Food, Sightseeing, Lodging, Activity, Other, stored as `String` constants and picked from a dropdown.
**Why:** Filtering by category only works if the spelling is always identical.
**Other options:** Free-text categories.

## D8: Stop and trip validation rules
**Decided:** Stop name not blank; no duplicate names (ignoring capitals); cost >= 0; budget >= 0; daily limit > 0 minutes. Editing a stop's name, cost, or category does not make a leg OUTDATED; only order changes (add, remove, reorder) do.
**Why:** Unique names keep search results and messages clear; flagging legs only when the drive could have changed avoids false warnings.

## D9: Save with a button; load on start
**Decided:** A Save button writes `data/trip.txt`. The app loads that file when it starts; if it is missing, it starts an empty trip with a friendly message instead of crashing.
**Why:** Saving is visible in the demo ("save, close, reopen") and easier to explain than auto-save.
**Other options:** Save automatically after every change.

## D10: Leg is its own class, held by Stop
**Decided:** A `Leg` class (miles, minutes, status), and each `Stop` holds one `Leg` object.
**Why:** Keeps `Stop` small, puts the leg-status logic in one place, and shows an object holding another object.
**Other options:** Put `legMiles`, `legMinutes`, `legStatus` straight on `Stop`.

## D11: Rule methods return a String message
**Decided:** `Trip` methods that can be rejected return a `String`: `""` means it worked, anything else is the error to show.
**Why:** The rule writes its own message, so it lives in the model and can be tested. Exceptions aren't covered in CSC110 yet.
**Other options:** Return `boolean` and let the UI write the message.

## D12: Money is a double in dollars
**Decided:** Costs and budget are `double` dollars, shown with 2 decimals.
**Why:** Easiest to read and explain; precision is fine at this scale.
**Other options:** `int` cents; `int` whole dollars.

## D13: The first stop's leg is ignored
**Decided:** Whatever stop is first has its leg shown as "—", and it isn't counted in totals or the incomplete warning. If that stop later stops being first, the normal OUTDATED/MISSING rule applies.
**Why:** There is no previous stop to drive from, so the leg means nothing.

## D14: Can't lower the number of days below a stop's day
**Decided:** Changing the trip from 7 days to 5 is rejected if any stop is on day 6 or 7 ("move it first").
**Why:** Same "reject, don't break data" idea as D5 and D6.

## D15: Stop names can't contain "|"
**Decided:** Names containing `|` are rejected.
**Why:** `|` separates fields in the save file, so allowing it would corrupt the file.

## D16: A new stop is placed by its day
**Decided:** `addStop` inserts the new stop after the last stop with the same or an earlier day. Move Up/Down then fine-tune order within a day (they only swap stops with the same day).
**Why:** Appending to the end would break D6 for most new stops (e.g. adding a Day 2 stop to a 7-day trip), and it avoids needing a position picker.
**Other options:** Insert after the selected stop; always append to the end.

## D17: Leg minutes must be 0–59
**Decided:** When entering a leg, hours must be ≥ 0 and minutes must be from 0 to 59 (e.g. 1h 90m is rejected; type 2h 30m).
**Why:** Catches typos and keeps hours + minutes meaning one clear thing.
**Other options:** Allow any minutes ≥ 0 and convert them.

## D18: Friendlier screen words for legs and statuses (from the prototype)
**Decided:** On screen, a leg is called **"Drive here"** (column "Drive here (from previous stop)", button "Edit Drive"). Statuses show as **✓ OK** (CURRENT), **⚠ Re-check** (OUTDATED), **Not entered** (MISSING), with a one-line help note under the table. The Java code keeps `Leg` and the `CURRENT`/`OUTDATED`/`MISSING` constants; only the UI text changes.
**Why:** Clicking through the prototype, "leg" and "outdated" were confusing. "Re-check" tells the user what to do.
**Other options:** Rename the class to `Drive` everywhere; keep the old words and add a help line.

## D19: Red over-budget banner with an "Update budget" button
**Decided:** When planned cost > budget, the summary shows a red banner "⚠ You are over budget by $X. Want to update your budget?" with an **Update budget** button that puts the cursor in the budget box. The rule itself (D4) doesn't change.
**Why:** The plain "OVER BUDGET" text was easy to miss; the button gives the user a quick next step.

## D20: "⚠ Re-check" drive cells are red
**Decided:** In the stop table, a "Drive here" cell that shows ⚠ Re-check (OUTDATED) is painted red. Only that cell changes, not the whole row. This replaces "yellow for outdated legs" in the plan's Should list.
**Why:** I asked for it while testing F4: a red cell is easier to spot than plain text, so I notice which drives to enter again.
**Other options:** Yellow (the original plan); color the whole row.

## D21: Buttons still work while the stop list is filtered
**Decided:** When search or a filter hides some stops, the **#** column still shows each stop's real place in the trip. Edit, Remove, Move Up/Down, and Edit Drive act on that real stop (the window finds it with `Trip.getIndexOf`). A move can jump past hidden stops, but the days-can't-go-backwards rule (D6) still applies. A **Show all** button clears the search and both filters.
**Why:** This matches the prototype, and the user doesn't have to clear the filter before changing a stop they just found.
**Other options:** Turn off the change buttons while a filter is on.

## D22: One Edit form for a stop and its drive
**Decided:** The **Edit Drive** button and `LegDialog` are gone. The **Edit** form now has the stop's name, day, category, cost **and** the drive here (miles, hours, minutes). A blank drive box counts as 0. If all three drive boxes are blank, the drive is not changed. OK drives start filled in; ⚠ Re-check and Not entered drives start blank with the old numbers as a hint, so renaming a stop never secretly approves old numbers (D8 still holds). The first stop's drive boxes are greyed out. If anything in the form is wrong, nothing changes (`Trip.editStopAndDrive`). The Add form stays without drive boxes.
**Why:** After F6 I asked for one Edit feature instead of two buttons; it's quicker to fix a stop and its drive in one place.
**Other options:** Add drive boxes to Add too; let clicking OK on pre-filled Re-check numbers mark them OK.

## D23: Sample trip starts complete
**Decided:** `data/trip.txt` ships with an 11-stop, 7-day San Diego → LA → SF → Las Vegas trip: budget $1,200, daily limit 7h 0m, planned cost $940, and every drive ✓ OK. No day is over the limit.
**Why:** The demo story starts with no warnings. Adding Santa Barbara (Day 3) is what makes the San Francisco drive turn ⚠ Re-check, and adding a $300 Vegas show is what pushes the trip over budget.
**Other options:** Ship some drives already Re-check / Not entered (shows the warning right away, but breaks demo steps 2–3).
