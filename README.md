# Mile Marker: Road Trip Planner

A Java Swing desktop app that tells you whether a multi-day road trip fits your budget and your daily driving limit.

![Screenshot of Mile Marker](docs/images/screenshot.png)

## How to run
Requires Java 21 or newer.
- **Windows:** double-click `run.bat`
- **Mac / Linux:** `bash run.sh`
- **Tests:** `test.bat` or `bash test.sh`

The sample trip in `data/trip.txt` (7 days, San Diego → Los Angeles → San Francisco → Las Vegas) loads on start.
Clicking **Save** overwrites it; restore the original with `git checkout data/trip.txt`.

## Features
- Set a trip budget, a daily drive-time limit, and the number of days
- Add, edit, remove (with a confirm box), and reorder stops: name, day, category, cost
- Enter the miles and drive time for each drive between stops (typed in by hand, no maps)
- Drives are highlighted amber as **⚠ Re-check** when the stops around them change, and stop counting toward totals
- Search stops by name; filter by day or category
- Summary: total miles, total drive time, planned cost, remaining budget
- Warnings for over budget, days over the drive limit, and incomplete drive estimates
- Clear error messages for bad input (negative numbers, blank or duplicate names, days going backwards)
- Save and reopen everything from `data/trip.txt`

## Project documents
- [Proposal](docs/01-proposal.md) · [Plan](docs/02-project-plan.md) · [Class design](docs/03-class-design.md) · [UI prototype](docs/04-ui-prototype.md)
- [Final write-up](docs/final-writeup.md) · [Concept map](docs/concept-map.md) · [Steering log](docs/steering-log.md) · [Decisions](docs/decisions.md)

Built for CSC110 by Aditi Khairnar, with Claude Code as a pair programmer.
