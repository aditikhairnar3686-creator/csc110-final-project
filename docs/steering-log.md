# Steering Log
<!-- How YOU directed Claude. /checkpoint drafts an entry at the end of each task and asks you to correct it.
Be honest and specific. The best entries show a moment you changed Claude's direction.
You'll use these in your write-up and slides. Template:

## <date> — <task>
- **Goal:**
- **What I asked for:**
- **How I steered / corrected Claude:** (rejected an idea, caught a bug, asked for simpler code, gave an example...)
- **What I learned:**
- **Next:**
-->

## 2026-11-26 — Finish and submit proposal
- **Goal:** Finalize docs/01-proposal.md (Mile Marker road trip planner) and turn it in.
- **What I asked for:** To see the finished proposal, then whether I needed a git tag for it.
- **How I steered / corrected Claude:** Nothing to correct in this chat. I asked about the tag myself before committing.
- **What I learned:** Each deliverable needs a git tag (`proposal`, `plan-design-prototype`, `final`) so the instructor can see what I had on the due date.
- **Next:** /project-plan (due Mon Nov 30 with the class design and UI prototype).

## 2026-11-26 — Project plan
- **Goal:** Write docs/02-project-plan.md with every official requirement mapped to a feature.
- **What I asked for:** Ran /project-plan and answered three rounds of questions (12 questions) on rules, priorities and the demo.
- **How I steered / corrected Claude:** I first picked 1B (a leg counts toward the day you leave from), then changed my mind to 1A (the day you arrive). Claude updated D1. I accepted Claude's recommendations for the other 11 questions.
- **What I learned:** The requirements leave rules open (when a leg is "outdated", what "over budget" means, whether days can go backwards). I have to decide them and write them down in decisions.md so I can explain why.
- **Next:** /class-design (due Mon Nov 30 with the plan and UI prototype).

## 2026-11-27 — Class design
- **Goal:** Write docs/03-class-design.md (classes, diagram, where the rules live, save format).
- **What I asked for:** Ran /class-design and answered 4 design questions (Leg as its own class, String error messages, double money, edge cases). All four went with Claude's recommendations.
- **How I steered / corrected Claude:** Claude decided D16 (new stops are placed by day) without asking me, and flagged it for my confirmation. I approved it. I then asked Claude to check the design against the official requirements and keep it beginner-friendly so I can explain every method. That check found 4 problems in Claude's draft: setters that didn't validate, editing from a filtered list, a wrong setLeg signature in the diagram, and Move Up/Down at the ends of the list. Claude fixed them. I approved the new D17 rule (leg minutes 0–59).
- **What I learned:** Trip is the manager that owns the stops and enforces the rules. addStop returns a String so the program can report success or explain why a stop was rejected. Totals are calculated fresh, not stored, so they always stay correct.
- **Next:** /ui-prototype (due Mon Nov 30 with the plan and class design).

## 2026-11-28 — UI prototype
- **Goal:** Build a clickable HTML prototype of Mile Marker and write docs/04-ui-prototype.md.
- **What I asked for:** Ran /ui-prototype and clicked through the prototype. In a new chat I said "let's work on next thing", and Claude finished the write-up (screens, navigation, error messages).
- **How I steered / corrected Claude:** Clicking through, I found "leg" and "OUTDATED" confusing. I had the screen say "Drive here" / "Edit Drive" and "⚠ Re-check", while the code keeps `Leg` and `OUTDATED` (D18). The plain "OVER BUDGET" text was easy to miss, so I asked for a red banner with an "Update budget" button (D19).
- **What I learned:** The words on screen can differ from the names in the code. The UI decides what to display, and the model keeps the rules. Finding confusing words in a cheap HTML draft is easier than changing Swing code later.
- **Next:** /build-feature for the model classes (Stop, Leg, Trip) with tests, then the Swing main window.

## 2026-11-30 — F1 Trip settings
- **Goal:** Build F1: set the trip budget, daily drive limit, and number of days, with validation.
- **What I asked for:** Approved the mini-plan (Leg, Stop, Trip + 3 tests + MainWindow settings row). Asked Claude to open the prototype in Safari and to launch the app; I tested all 3 manual checks myself (−50 budget, 6h 0m limit, "abc" days) and they passed.
- **How I steered / corrected Claude:** After seeing the app, I said the summary line was confusing and asked for a table-like layout. Claude changed it to a two-column "Current trip settings" table. I asked whether to do colors now or later and agreed to wait until more of the screen is built (after F2–F6).
- **What I learned:** A setter checks first and returns early, so a bad value is never stored. Labels that refresh() updates must be fields (scope), but labels that never change can be local. The Java window only shows features that are built, unlike the full prototype.
- **Next:** /build-feature F2 (add / edit / remove stops), then a styling pass after F6.

## 2026-11-30 — F2 Add / edit / remove stops
- **Goal:** Build F2: add, edit, and remove stops, with validation (blank/duplicate name, day range, negative cost, days never going backwards).
- **What I asked for:** Said "go" on the mini-plan (Trip methods + 3 tests + StopDialog + Add/Edit/Remove buttons). Asked how to run the app, ran `bash run.sh`, and checked manual tests #3–#6 myself. They worked.
- **How I steered / corrected Claude:** I didn't change Claude's plan or code this time. I approved it and tested it. At checkpoint, Claude pointed out that the "Drive here" column shows the code words "(Missing)"/"(Outdated)" instead of my D18 screen wording, and I chose to fix it in F4.
- **What I learned:** editStop keeps the old Leg because a new Leg() starts MISSING, and editing a stop doesn't change which stop comes before it (D8). Add/remove change the previous stop, so they mark legs OUTDATED. You run the app from Terminal with `cd` into the project folder, then `bash run.sh`.
- **Next:** /build-feature F3 (Move Up / Move Down). In F4, switch the "Drive here" column to the D18 screen wording ("⚠ Re-check" instead of "Outdated") and check manual test #7.

## 2026-11-30 — F3 Reorder stops
- **Goal:** Build F3: Move Up / Move Down for stops, only within the same day (D6), and mark the affected legs OUTDATED.
- **What I asked for:** Said "go" on the mini-plan (Trip.moveUp/moveDown + 2 tests + two buttons in MainWindow). Ran the app and checked manual tests #8 and #9 myself. The swap worked and moving across days gave the error.
- **How I steered / corrected Claude:** I didn't change Claude's plan or code this time. I approved it and tested it.
- **What I learned:** A swap marks three legs outdated: the two stops that swapped, plus the stop after them, because its previous stop changed. markOutdated checks the index first (a guard check), so calling it past the end of the list doesn't crash.
- **Next:** /build-feature F4 (legs: enter distance + time). Also switch the "Drive here" column to the D18 wording and check manual test #7.

## 2026-12-02 — F4 Legs (Edit Drive)
- **Goal:** Build F4: enter a drive (miles + hours + minutes) for a stop, with validation and the ✓ OK / ⚠ Re-check / Not entered statuses.
- **What I asked for:** Said "go" on the mini-plan (Trip.setLeg + 2 tests + LegDialog + Edit Drive button). Ran the app and checked that Edit Drive, the red Re-check cells, and the text wrapping all worked (manual tests #10–#12).
- **How I steered / corrected Claude:** I told Claude I couldn't see the Edit Drive button. First it turned out old app windows were still open. Then Claude found the real bug: the button row was too wide and Swing cut off the last button, so Claude put the buttons in two rows. I reported that adding a stop "between" didn't show a change. Claude explained that a drive that was never entered stays "Not entered", and that a new stop is placed by its day (D16). I asked for Re-check drives to turn red. I picked red over the plan's yellow, on just that cell (D20). I also asked for long text to wrap onto a new line instead of showing "…".
- **What I learned:** A running app doesn't change when the code changes. You have to close it and run `bash run.sh` again. FlowLayout hides buttons that don't fit instead of wrapping them. Only a ✓ OK drive can become ⚠ Re-check.
- **Next:** Test manual #7 (remove a middle stop). Then /build-feature F6 (Summary: totals, remaining budget, over budget, over-limit days, incomplete warning).

## 2026-12-03 — F5 Search & filter
- **Goal:** Build F5: search stops by name and filter by day or category.
- **What I asked for:** Said "next". Claude suggested F6 (Summary) because the build order schedules it first, but I chose F5 instead. I said "go" on the mini-plan (Trip.getMatchingStops + getIndexOf, 2 tests, and a filter bar in MainWindow). I ran the app and checked that search and filter both worked (manual tests #14 and #15). I also asked Claude to open the HTML prototype.
- **How I steered / corrected Claude:** I picked F5 over Claude's suggested F6. I accepted the plan that buttons keep working on the real stop while the list is filtered (D21).
- **What I learned:** When the table is filtered, a row number is no longer the stop's index in the trip. The window has to look the stop up with getIndexOf.
- **Next:** /build-feature F6 (Summary). Test manual #7 (remove a middle stop).

## 2026-12-05 — F6 Summary + one Edit form (D22)
- **Goal:** Build F6 (totals, remaining budget, over-budget flag, over-limit days, ⚠ Incomplete warning), then merge Edit Drive into the Edit form.
- **What I asked for:** F6 Summary with red color for over-limit days / over budget. After F6, one Edit feature instead of separate Edit and Edit Drive buttons.
- **How I steered / corrected Claude:** I asked for one Edit form for a stop and its drive (D22). LegDialog and the Edit Drive button were removed; Re-check drives start blank so renaming never secretly approves old numbers.
- **What I learned:** Totals are never stored in fields. Trip adds them up fresh every time the screen refreshes, so changing a stop updates the rest of the plan automatically.
- **Next:** /build-feature F7 (Save / load + sample trip).

## 2026-12-05 — F7 Save / load
- **Goal:** Build F7: save the trip to data/trip.txt, load it on start, and ship a sample trip.
- **What I asked for:** Said "go" on the mini-plan, asked to checkpoint F6 first, and told Claude to make up the sample stops. Ran the app and checked manual tests #18 (save, close, reopen) and #19 (missing file). Both passed.
- **How I steered / corrected Claude:** I chose to checkpoint the F6 work before starting F7 so each feature has its own commit. I let Claude make up the sample trip. Claude changed its own first idea (some drives already Re-check) to all drives OK, so my demo story works (D23).
- **What I learned:** Loading uses addLoadedStop instead of addStop, because addStop would mark the next drive outdated, start the leg as Missing, and re-place the stop by day. The file is already in order and nothing changed.
- **Next:** Should items: confirm box before removing a stop. Still to check: manual tests #7, #13, #16, #17.

## 2026-12-05 — Confirm box + fresh-download test
- **Goal:** Add a confirm box before removing a stop (Should item) and check the app works from a fresh clone of GitHub.
- **What I asked for:** Asked which manual tests were left, ran #7, #13, #16, #17 (all passed). Asked Claude to build the confirm box and run the fresh-download test without touching my project or sample data.
- **How I steered / corrected Claude:** I reported that Yes/No wasn't appearing. Claude found the real cause: the window I tested was a leftover copy from its fresh-download test (cloned from GitHub, so it didn't have the new code), still running because its timer didn't close the app. Claude closed it, relaunched from my project folder, and the confirm box worked.
- **What I learned:** The removeStop() check `index != -1` stops getStop(-1) from crashing when nothing is selected; the "Pick a stop first." rule stays in Trip. A running window only has the code it was started with, so check which copy you're testing. Commands like `cd` go in Terminal (or after `!` in Claude), not in the chat.
- **Next:** Make the app look more attractive (my idea, before the Dec 7 freeze). Then /final-writeup (README is still the template) and /demo-prep.

## 2026-12-05 — Final write-up, concept map, README
- **Goal:** Fill in the concept map, the final write-up and the README, and add a real screenshot.
- **What I asked for:** Ran `/final-writeup`. Picked my top 3 concepts (ArrayList, filtering into a new list, hours/minutes calculations) and wrote why each matters. Asked Claude to open the app so I could take a screenshot. Asked for help with section 8. Wrote sections 8, 9 and 10 myself.
- **How I steered / corrected Claude:** I chose my own top 3 and which steering moments to use in section 8 (the missing button and one commit per feature). When I asked Claude to help write section 8, it gave me questions instead of writing it, and I answered them in my own words. Claude noticed my first screenshot was missing Los Angeles (from testing), so I retook it with the full sample trip. I rewrote section 10 to name one specific feature (the printable itinerary) instead of general ideas.
- **What I learned:** `getDayMinutes(day)` already adds up one day's current drive minutes, so a printable itinerary could reuse it, and `isDayOverLimit` is built on it. Finder can hide `.png` while you rename a file, so a file can end up named `screenshot.png .png`.
- **Next:** Tag `final`, then `/demo-prep` for the demo script and slides.

## 2026-12-07 — Demo prep (script, slides, practice Q&A)
- **Goal:** Get ready for the Dec 9 demo: a timed demo script, slide content, and practice for the Q&A.
- **What I asked for:** Ran /demo-prep. Answered 6 practice questions (2 on my code, 2 on my design, 2 on working with Claude). Partway through, I asked Claude to open the app so I could look at the ⚠ Re-check behavior while answering. Then I asked for a Sage & Cream visual polish and chose to checkpoint first.
- **How I steered / corrected Claude:** I didn't change the demo script or slides in this chat. When Claude flagged that styling on freeze day means a new screenshot, updated slides and a re-test, I chose to save this work as its own commit before any styling starts.
- **What I learned:** Practice score 19/30. My reasoning was right, but I lost points for being general. Strong answers name a real method (`editStop`, `stops.set`), a number (20 JUnit tests, 19 manual checks) or a real story (the confirm box). Edit can only change a stop's day if it still fits between its neighbors; otherwise Remove + Add. A bad line in trip.txt makes `lineToStop` return null, so that one line is skipped.
- **Next:** Send the full palette for the styling plan (or skip it), new screenshot + slides, /explain-it Trip.editStop, rehearse once with a timer from the reset steps.

## 2026-12-08 — Sage & Cream visual polish + row-height bug
- **Goal:** Make the app look polished (Sage & Cream palette) without changing any features, logic, or save/load.
- **What I asked for:** Pasted a full design brief (palette, cards, buttons, spacing, soft Re-check warning) with strict rules: styling only, no renames, no removed features. Said yes to the plan, then asked Claude to open the app so I could check it. Asked what Move Up / Move Down do.
- **How I steered / corrected Claude:** Claude's plan switched Swing to its cross-platform look so the buttons could be sage-colored. Partway through, I changed that to "keep the Mac look", so buttons stay native and only colors, cards, spacing and fonts changed. I asked why there was so much space. I caught a bug: after minimizing and going full screen again, the table rows stayed huge. The cause was older code: the renderer could only make rows taller, never shorter. Claude fixed it so rows shrink back, and I checked it in the app.
- **What I learned:** Move Up/Down only swaps stops on the same day (so days never go backwards), and the drives around the swap turn ⚠ Re-check. Row heights now use the "find the max" loop over a row's cells. All the colors live in one class (Theme), so the look can change in one place.
- **Next:** New screenshot for the README and slides, then rehearse the demo.

## 2026-12-08 — New screenshot + slides PDF
- **Goal:** Finish the last `final` deliverable pieces: a screenshot showing the new look, and the slides PDF in docs/.
- **What I asked for:** Asked "is there anything I haven't done?" and got a to-do list (the slides PDF was missing). Asked Claude to open the app, took the screenshot myself and put it in docs/images/. Asked Claude to check it, then asked for help making the slides PDF.
- **How I steered / corrected Claude:** My demo notes said to build the deck myself, but I asked Claude to make it. Claude built docs/slides.pdf (from docs/slides.html) using the slide content I'd already planned in docs/demo-script.md, in the Sage & Cream colors. Claude checked the facts on the slides against my code and changed "Red ⚠ Re-check" to "highlighted" because it's amber now. Claude caught that my screenshot was saved as " screenshot.png" (a space at the start), so the README would have kept the old picture, and renamed it. I reviewed the slides and approved them.
- **What I learned:** A file name with a hidden space doesn't match what the README looks for. The slides only hold short points; I do the talking in my own words.
- **Next:** Move the `final` tag, fresh-download test, rehearse the demo once with a timer (say "amber/highlighted", not "red", in steps 4 and 9).

## 2026-12-09 — Final checks + Requirements → How to Test appendix
- **Goal:** Run the final submission checks and fix anything missing.
- **What I asked for:** Ran `/final-writeup`. Claude reported that the concept map and write-up were already done, fixed one wrong line number (`StopDialog.java:152` → `:153`), and found that the write-up had no requirements → how-to-test table. I chose option 1: a short appendix in `final-writeup.md`, keeping my main reflection sections unchanged.
- **How I steered / corrected Claude:** I told Claude to use only the real requirements, features and manual checklist from my plan, not to invent any tests, and not to claim anything was verified unless it actually was. I also asked to see the changes afterward. So the appendix says my manual checks were done Nov 30 – Dec 5 (before the Dec 8 restyle) and the 20 JUnit tests were re-run Dec 9. The "hand-entered estimates" requirement has no JUnit test, and the appendix says so.
- **What I learned:** Each requirement should have a concrete way to test it. Some are checked by JUnit (rules in `Trip`), some by hand in the app (Swing screens), and a design choice like "no maps" isn't a rule you can unit-test.
- **Next:** Rehearse the demo once with a timer.
