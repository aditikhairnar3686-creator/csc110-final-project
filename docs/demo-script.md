# Demo Script
<!-- Drafted with /demo-prep on Dec 5. About 3.5 minutes of app time. Say it in your own words. -->

**Reset before demo (do this every time, including practice runs):**
1. Close every open Mile Marker window (old windows keep old code and old data).
2. In Terminal, in the project folder: `git checkout data/trip.txt`. This puts back the 11-stop sample trip.
3. `bash run.sh`. Check that the summary shows **1,120 mi · 19h 25m · $940 planned · $260 remaining**, all drives ✓ OK.

**Expected numbers** below were worked out by hand from the sample file, not by running the app. Check them in your first practice run.

| # | Click / do | Say (one sentence) | Requirement shown |
|---|---|---|---|
| 1 | Point at the table and the summary | "This is a real 7-day trip from San Diego to Las Vegas: 11 stops, a $1,200 budget and a 7-hour daily drive limit, loaded from a save file." | Load on start, totals |
| 2 | Type `vegas` in **Search name**, then **Show all**. Pick Day **2** in the Day filter, then **Show all** | "I can search by part of a name, ignoring capitals, or filter by day and category." | Search, filter |
| 3 | **Add** → name `Santa Barbara`, Day `3`, Sightseeing, cost `-10` → OK | "Bad input is rejected with a clear message, and nothing is added." **(error case)** | Validation |
| 4 | Fix cost to `25` → OK | "It goes in by its day, after Santa Monica, and the San Francisco drive turns amber ⚠ Re-check because the stop before it changed." | Add stop, outdated estimates |
| 5 | Point at the summary | "The old San Francisco drive isn't counted any more, and the summary warns that the trip is incomplete." | Incomplete warning |
| 6 | Select Santa Barbara → **Edit** → Miles `-20` → OK | "Negative miles are rejected too, and a bad Edit changes nothing." **(error case)** | Reject negative values |
| 7 | Miles `95`, Hours `1`, Minutes `45` → OK. Then Edit **San Francisco**: `330` mi, `5` h `30` m | "Once I re-enter both drives they show ✓ OK and the warning goes away." Totals should be **1,165 mi · 20h 40m · $965 · $235 left** | Enter drives, totals |
| 8 | Select **Santa Monica Pier** (first stop of Day 3) → **Move Up** | "Stops can only swap within a day, so the trip can never go backwards in time." | Reorder rule |
| 9 | Budget `900`, limit `5` h `0` m → **Apply settings** | "Now I'm $65 over budget, which shows as an amber ⚠ Over budget warning in the summary, and Day 4 has more driving than my limit." | Over budget, over-limit day |
| 10 | **Save** → close the window → `bash run.sh` | "After closing and reopening, Santa Barbara, both drives, the $900 budget and the 5-hour limit are all still there." | Save & reopen |

**After the demo:** run `git checkout data/trip.txt` so the sample is back for next time (and for the instructor).

## Backup plan
- Put screenshots of steps 4, 9 and 10 in the slides (`docs/images/screenshot.png` is the starting view).
- If the app won't start: show the screenshots and say what would happen at each step.
- If something looks wrong mid-demo: don't debug live. Close it, reset, and say "here's what it normally does".
- Have Terminal already open in the project folder before you start.

---

# Slide content
Short bullets only; you do the talking. Build the deck yourself in Google Slides / PowerPoint / Canva.

**1. Title**
- Mile Marker: Road Trip Planner
- "Will my road trip fit?"
- Aditi Khairnar · CSC110
- *Visual:* `docs/images/screenshot.png`

**2. The problem & the user**
- Traveler planning a multi-day road trip
- Needs: stay within budget
- Needs: not too much driving per day
- Plans change, so estimates go stale
- *Visual:* a simple map line SD → LA → SF → Vegas (optional)

**3. Demo roadmap**
- Search and filter the sample trip
- Add a stop: bad input rejected
- Stale drives flagged ⚠ Re-check
- Over budget, save and reopen
- *(Then switch to the app.)*

**4. Architecture**
- Main → MainWindow → Trip
- Trip owns `ArrayList<Stop>`
- Each Stop has one Leg
- TripFileStore saves and loads
- *Sentence:* "Model classes hold data and rules; the UI calls them."
- *Visual:* the Mermaid diagram from `docs/03-class-design.md`, simplified to these 5–6 boxes

**5. A rule I'm proud of: days never go backwards**
- Swap only within the same day
- Three drives marked ⚠ Re-check
- Returns "" or an error message
- *Snippet (from `Trip.swapWithNext`, highlight the `if`):*
```java
Stop first = stops.get(index);
Stop second = stops.get(index + 1);
if (first.getDay() != second.getDay()) {
    return "Stops can only swap with a stop on the same day...";
}
stops.set(index, second);
stops.set(index + 1, first);
markOutdated(index);
markOutdated(index + 1);
markOutdated(index + 2);
return "";
```

**6. Save & reopen**
- Plain text, one line per record
- Fields separated by `|`
- `split` → parse → `new Stop`
- Bad lines skipped, no crash
- *Visual (from `data/trip.txt`):*
```
TRIP|1200.0|420|7
STOP|San Diego|1|Lodging|160.0|0.0|0|Missing
STOP|Los Angeles|2|Lodging|190.0|120.0|130|Current
```
- Be ready to say what each field is (420 = daily limit in minutes; 130 = drive time in minutes).

**7. CSC110 concepts in my code** (your ⭐ top 3)
- ArrayList → `Trip.stops` → order can change
- Filtering → `getMatchingStops` → real trip untouched
- `/` and `%` → `Leg.toString` → minutes to "2h 10m"

**8. How I steered Claude**
- Missing button: Swing cut it off (Dec 2)
- Highlighted ⚠ Re-check, plain words on screen (D18, D20)
- One Edit form for stop + drive (D22)
- *Visual:* before/after screenshot, or a one-line quote from `docs/steering-log.md`

**9. What I learned / what's next**
- Programming: rules belong in the model
- AI: check it on screen myself
- Next: printable day-by-day itinerary

**10. Testing (optional)**
- 20 JUnit tests, all passing
- 19 manual checks passed
- e.g. `editWithBadDriveChangesNothing`
- Bug caught by testing: hidden Edit Drive button (manual check, Dec 2)
