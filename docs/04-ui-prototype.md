# UI Prototype

**Open the prototype:** `docs/prototype/index.html` (double-click it, or `open docs/prototype/index.html` on Mac).
It is a throwaway HTML draft. The real app will be Java Swing, laid out the same way.

## Screens
| Screen | What's on it | Requirements |
|---|---|---|
| Main window: **Trip settings** panel | Budget, daily drive limit (h + m), number of days, **Apply settings** button | F1 budget + daily limit; bad-input messages |
| Main window: **Stops** panel | Search-by-name box, Day and Category filters, stop table (#, Day, Name, Category, Cost, Drive here), status help line, buttons **Add / Edit / Remove / Move Up / Move Down / Edit Drive / Save** | F2 add/edit/remove, F3 reorder, F4 outdated flags, F5 search + filter, F7 save |
| Main window: **Summary** panel | Total miles, total drive time, planned cost, remaining budget, Within budget / red over-budget banner with **Update budget** button, drive time per day with "(over limit)" days in red, warning when drives are missing or need re-checking | F6 totals, over budget, over limit, incomplete estimates |
| **Add Stop / Edit Stop** dialog | Name, Day, Category (dropdown), Cost $, Cancel / OK | F2, with validation |
| **Edit Drive** dialog | Miles, drive time (hours + minutes), Cancel / OK | F4 enter distance + time, reject negatives |
| **Message** pop-up | Error or info text with OK (or Yes / No to confirm) | All bad-input messages |

## Navigation flow
- Main → [Add] → Add Stop dialog → [OK] → back to Main (stop placed by its day, its drive shows "Not entered", summary updates). [Cancel] closes with no change.
- Main → select a row → [Edit] → Edit Stop dialog (filled in) → [OK] → Main updates.
- Main → select a row → [Remove] → Yes/No pop-up → [Yes] → stop gone, the next stop's drive shows "⚠ Re-check".
- Main → select a row → [Move Up]/[Move Down] → order changes, affected drives show "⚠ Re-check".
- Main → select a row → [Edit Drive] → Edit Drive dialog → [OK] → drive shows "✓ OK", totals update.
- Main → type in Search / pick Day or Category → table shows only matching stops.
- Main → [Apply settings] → summary updates. Main → [Save] → "Saved" message.
- Over budget → [Update budget] → cursor jumps to the Budget box.

## Errors and messages
All errors appear in a **pop-up message box with OK**, and nothing changes until the input is fixed. Exact messages:
- Stop name can't be blank. · Stop name can't contain the | character. · A stop named "*name*" already exists.
- Day must be from 1 to *N*. · Pick a category from the list. · Cost can't be negative.
- Day *d* would put this stop out of order. Days can't go backwards in the stop list (allowed here: day *a* to *b*).
- This stop is already at the top. · This stop is already at the bottom.
- You can only move a stop past another stop on the same day. Days can't go backwards in the stop list.
- That stop doesn't exist. · The first stop has no previous stop, so there is no drive to it.
- Miles can't be negative. · Hours can't be negative. · Minutes must be from 0 to 59.
- Budget can't be negative. · Daily drive limit must be more than 0 minutes. · Number of days must be at least 1.

Warnings (not pop-ups) show in the Summary: the red over-budget banner, days "(over limit)" in red, and a note when drives are missing or need re-checking.

## Screenshots
<!-- TODO: add 1–2 screenshots (Mac: Cmd+Shift+4) saved in docs/images/ -->
<!-- ![Main window](images/prototype-main.png) -->

## What I found clicking through
<!-- Draft from decisions D18 and D19. Reword these in your own words. -->
- The word **"leg"** confused me. It's a programmer word, not something a traveler says. On screen it's now **"Drive here (from previous stop)"** and the button is **Edit Drive**. The Java class is still `Leg` (D18).
- **"OUTDATED"** didn't tell me what to do. Now it shows **⚠ Re-check**, plus ✓ OK and Not entered, with a help line under the table that explains each one. The `CURRENT`/`OUTDATED`/`MISSING` constants in the code stay the same (D18).
- The plain **"OVER BUDGET"** text was easy to miss. Now there's a red banner that says how much I'm over, with an **Update budget** button that jumps to the budget box. The rule itself didn't change (D19).
- No requirement was missing. Every Must feature could be done in the prototype, so the class design didn't change. Only the on-screen words did.
