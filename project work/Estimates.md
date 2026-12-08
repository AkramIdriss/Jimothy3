<!--

Estimates.md general estimates on how long things will take.

Sarah Rawls - smr23a Akram Idriss - ami22a Isaac England - ile22a

-->
# Estimates

Each estimate is in calendar time, with the hours of work it stands for. We count **1 week ≈ 6 hours** and **1 day ≈ 1 hour** of team work. "Done" dates come from the git history.

## UI Removal
1 week (about 6 hours)

- **Status:** Done 2026-11-10 (Sarah). The JavaFX window was replaced by a terminal menu and one-line commands.


## Bugfix - Width of Tooth Insert on Based Box
2 days (about 2 hours)

- **Status:** Done 2026-12-06 (Sarah, inserts made bigger) and 2026-12-07 (Isaac, corners fixed so all panels fit).


## Properly Identify Which Part of the Box goes Where
2 weeks (about 12 hours)

- **Status:** Done. Every panel of every box is labeled in the SVG (Front, Side (Left), Lid, ...).


## Remove Space between Boxes
1 week (about 6 hours)

- **Status:** Open. Panels are still laid out with a gap between them.


## Fit the SVG to the Laser Cutter's Max Size
3 days (about 3 hours)

- **Status:** Partly done 2026-12-07. Every SVG is sized in mm, and box sides over 1000 mm are refused. The sheet is not yet split to fit a smaller bed.


## Terminal Preview of the Box
3 days (about 3 hours)

- **Status:** Done 2026-11-09 (Akram).


## Lower Complexity of the Panel Functions
1 week (about 6 hours)

- **Status:** Open. Measured on 2026-12-07; see [ComplexityAnalysis.md](ComplexityAnalysis.md).


## Engraving (text, fonts, logos, pictures) and One-Line Commands
2 weeks (about 12 hours)

- **Status:** Done 2026-11-09 (Akram); works on every panel of every box since 2026-12-06.


## Crate
2 weeks (about 12 hours)

- **Status:** Done. First version 2026-11-30, hidden floor, feet and lattice 2026-12-06, fit fixes 2026-12-07 (Akram).


## Flex Box
1 week (about 6 hours)

- **Status:** Done 2026-12-04 (Isaac).


## Hinge Box
1 week (about 6 hours)

- **Status:** Done 2026-12-05 (Sarah); fit fixes 2026-12-07.


## Shared Material Thickness and Command-Line Options
3 days (about 3 hours)

- **Status:** Done 2026-12-07 (Akram). One 6 mm thickness for every box, plus `--thickness`, `--clearance` and `--output`.


# Sprint Plan

Two-week sprints over the 16-week project, from the first commit to the December hand-in.

| Sprint | Dates | Goal | What got done |
|--------|-------|------|---------------|
| 1 | Sep 21 – Oct 4 | Set up the team and the code | Repo and .gitignore, Drucker exercises, glossary, project uploaded from Canvas, first unit tests, license |
| 2 | Oct 5 – Oct 18 | Plan the product | Inception deck, user stories, project pictures, tests up to 30, zero-height bug fixed |
| 3 | Oct 19 – Nov 1 | Organize and test | Project files moved and renamed, duplicate folder removed, four more tests per box |
| 4 | Nov 2 – Nov 15 | Measure, plan, and drop the UI | Complexity analysis, flow charts, estimates, acceptance criteria; UI removed; engraving, one-line commands, terminal preview; Chapter 9 analysis |
| 5 | Nov 16 – Nov 29 | Clean up | Documentation updated, duplicate Chapter 9 removed, PR #6 merged |
| 6 | Nov 30 – Dec 13 | Finish every box | Crate, flex box and hinge box; engraving on every panel; shared 6 mm material and slot clearance; SVGs in mm; `--thickness`, `--clearance`, `--output`; docs and Javadoc |

