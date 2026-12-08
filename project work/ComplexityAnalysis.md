<!--

ComplexityAnalysis.md
McCabe (cyclomatic) complexity of every box in the project

Sarah Rawls - smr23a
Akram Idriss - ami22a
Isaac England - ile22a

-->

# Complexity Analysis

> **Note:** These numbers were measured on 2026-12-07 with Lizard 1.26.1, on all six boxes, the engraving package and `MainApp`. They will change as we refactor and add new boxes.

## What is McCabe Complexity?

McCabe complexity (also called **cyclomatic complexity**, or **CCN**) was created by Thomas McCabe in 1976. It counts the number of independent paths through a piece of code.

- Every function starts at **1**.
- Each decision point adds **1**: `if`, `else if`, `for`, `while`, `case`, `catch`, `&&`, `||`, and `?:`.

A higher number means the function has more paths to understand and more cases to test. A function with CCN 10 needs at least 10 test cases to cover every path.

| CCN | Meaning |
|-----|---------|
| 1–10 | Simple, low risk |
| 11–20 | Moderately complex, worth watching |
| 21–50 | Complex, high risk |
| 50+ | Untestable, should be split up |

## How We Measured It

We used [Lizard](https://github.com/terryyin/lizard), a free code complexity analyzer. From `project work/26F-SE1-Project`:

```bash
pip install lizard
lizard src/main/java
lizard src/main/java -C 10 -w     # only the functions with a CCN over 10
```

Lizard flags any function with a CCN over **15**.

We also flag anything over **10**, McCabe's own limit, so the tables below mark both.

| Column | Meaning |
|--------|---------|
| **NLOC** | Lines of code, not counting comments or blank lines |
| **CCN** | Cyclomatic (McCabe) complexity |
| **Params** | Number of parameters the function takes |

## Whole Project

| | Functions | NLOC | Avg CCN | Highest CCN | Over 10 | Over 15 |
|-|-----------|------|---------|-------------|---------|---------|
| **All of `src/main/java`** | **276** | **4436** | **3.6** | **35** | **18** (6.5%) | **9** |

## Summary by File

| File | Functions | NLOC | Avg CCN | Highest CCN | Over 10 | Over 15 |
|------|-----------|------|---------|-------------|---------|---------|
| **Boxes** | | | | | | |
| `SimpleBox.java` | 7 | 491 | **11.6** | 19 | 4 | 4 |
| `SlidingBox.java` | 16 | 745 | 6.7 | 19 | 6 | 3 |
| `NoteHolderBox.java` | 8 | 376 | 2.0 | 4 | 0 | 0 |
| `CrateBox.java` | 26 | 317 | 2.6 | 12 | 1 | 0 |
| `HingeBox.java` | 23 | 336 | 2.5 | 9 | 0 | 0 |
| `FlexBox.java` | 40 | 274 | 1.9 | 9 | 0 | 0 |
| `LatticePattern.java` | 16 | 209 | 3.5 | 11 | 1 | 0 |
| `Material.java` | 7 | 40 | 2.1 | 5 | 0 | 0 |
| **App** | | | | | | |
| `MainApp.java` | 7 | 208 | 6.7 | **35** | 1 | 1 |
| **Engraving** | | | | | | |
| `SvgPathParser.java` | 11 | 189 | 5.7 | 16 | 3 | 1 |
| `SvgAsciiPreview.java` | 32 | 485 | 5.2 | 11 | 1 | 0 |
| `CommandLine.java` | 8 | 101 | 3.8 | 12 | 1 | 0 |
| the other 13 engraving files | 75 | 665 | 2.8 | 10 | 0 | 0 |

## Every Function Over 10

| File | Function | NLOC | CCN | Params |
|------|----------|------|-----|--------|
| `MainApp.java` | `main` | 172 | **35** ⚠️ | 1 |
| `SlidingBox.java` | `makeFrontPanelPath` | 116 | **19** ⚠️ | 15 |
| `SimpleBox.java` | `makeSidePanelPath` | 111 | **19** ⚠️ | 5 |
| `SlidingBox.java` | `makeSidePanelPath` | 113 | **18** ⚠️ | 14 |
| `SimpleBox.java` | `makeFrontPanelPath` | 108 | **18** ⚠️ | 5 |
| `SimpleBox.java` | `makeTopPanelPath` | 102 | **18** ⚠️ | 5 |
| `SlidingBox.java` | `makeTopPanelPath` | 104 | **17** ⚠️ | 15 |
| `SimpleBox.java` | `makeBottomPanelPath` | 97 | **16** ⚠️ | 5 |
| `SvgPathParser.java` | `draw` | 50 | **16** ⚠️ | 1 |
| `SlidingBox.java` | `makeInnerBottomPanelPath` | 92 | 14 | 14 |
| `SvgPathParser.java` | `run` | 29 | 13 | 0 |
| `SvgPathParser.java` | `number` | 25 | 13 | 0 |
| `SlidingBox.java` | `makeInnerFrontPanelPath` | 86 | 12 | 14 |
| `SlidingBox.java` | `makeInnerLeftSidePanelPath` | 78 | 12 | 14 |
| `CrateBox.java` | `makeWallPanelPath` | 72 | 12 | 7 |
| `CommandLine.java` | `parse` | 35 | 12 | 2 |
| `SvgAsciiPreview.java` | `collect` | 30 | 11 | 5 |
| `LatticePattern.java` | `holes` | 27 | 11 | 2 |

⚠️ = also over Lizard's default limit of 15.

## What We Found

1. **`MainApp.main` is the most complex function in the project (CCN 35).** It holds the whole question-and-answer menu for all six boxes in one function, and each box repeats the same "ask for measurements, ask for a file name, save" steps.
2. **The finger-joint panels of the two oldest boxes are the rest of the problem.** 10 of the 18 flagged functions are `SimpleBox` and `SlidingBox` panel functions. Each one works out every tooth along all four edges by itself, so the same `if`/loop logic is copied into each panel (`SimpleBox.makeFrontPanelPath` and `makeSidePanelPath` are still nearly identical: 108 vs 111 NLOC, CCN 18 vs 19). The `SlidingBox` panel functions also take 14–15 parameters each.
3. **The newer boxes show the fix works.** `CrateBox`, `HingeBox` and `FlexBox` build the same kind of joints but work out the tooth positions once in a small shared helper (`HingeBox.teeth`, `CrateBox.tabStarts`, `FlexBox.teeth`) that every panel calls, so their average CCN is 1.9–2.6 and only one function (`CrateBox.makeWallPanelPath`, 12, because of the optional feet and raised top) is over 10. `NoteHolderBox` stays at 4 or below.
4. **The engraving code is mostly simple.** Only the SVG path reader (`SvgPathParser`) has more than one flagged function: reading every kind of path command (`M`, `L`, `C`, `A`, …) is one `switch` with many cases.


## First Measurement (2026-11-02)

The first time we ran Lizard, only three boxes were built. These were the numbers and findings then.

### Summary by Box (2026-11-02)

| Box | Functions | Total NLOC | Avg CCN | Highest CCN | Functions over 15 |
|-----|-----------|------------|---------|-------------|-------------------|
| Simple Box | 6 | 529 | **13.7** | 20 | 4 |
| Sliding Box | 18 | 776 | 6.5 | 19 | 3 |
| Note Holder | 10 | 441 | 2.7 | 7 | 0 |
| **All boxes** | **34** | **1746** | **6.6** | **20** | **7** |

### Simple Box (`SimpleBox.java`)

| Function | NLOC | CCN | Params |
|----------|------|-----|--------|
| `makeFrontPanelPath` | 108 | **20** ⚠️ | 5 |
| `makeSidePanelPath` | 108 | **20** ⚠️ | 5 |
| `makeBottomPanelPath` | 97 | **16** ⚠️ | 5 |
| `makeTopPanelPath` | 95 | **16** ⚠️ | 5 |
| `main` | 34 | 7 | 1 |
| `generateBoxSVG` | 84 | 3 | 5 |

### Sliding Box (`SlidingBox.java`)

| Function | NLOC | CCN | Params |
|----------|------|-----|--------|
| `makeFrontPanelPath` | 107 | **19** ⚠️ | 5 |
| `makeSidePanelPath` | 104 | **18** ⚠️ | 4 |
| `makeTopPanelPath` | 102 | **17** ⚠️ | 5 |
| `makeInnerBottomPanelPath` | 85 | 14 | 2 |
| `makeInnerFrontPanelPath` | 77 | 12 | 2 |
| `makeInnerLeftSidePanelPath` | 77 | 12 | 2 |
| `main` | 35 | 8 | 1 |
| `generateSVG` | 112 | 5 | 0 |
| `calculateFontSize` | 16 | 3 | 3 |
| `SlidingBox` (constructor) | 10 | 1 | 5 |
| `makeInnerRightSidePanelPath` | 14 | 1 | 2 |
| `makeOuterFrontPanelPath` | 3 | 1 | 2 |
| `makeOuterBackPanelPath` | 3 | 1 | 2 |
| `makeOuterSidePanelPath` | 3 | 1 | 2 |
| `makeOuterTopPanelPath` | 3 | 1 | 2 |
| `makeOuterBottomPanelPath` | 3 | 1 | 2 |
| `makeInnerBackPanelPath` | 3 | 1 | 2 |
| `saveToFile` | 5 | 1 | 1 |

### Note Holder (`NoteHolderBox.java`)

| Function | NLOC | CCN | Params |
|----------|------|-----|--------|
| `main` | 37 | 7 | 1 |
| `makeBottomPanelNHPath` | 71 | 4 | 2 |
| `setDimensionsFromStyle` | 20 | 3 | 1 |
| `calculateFontSize` | 16 | 3 | 3 |
| `generateSVG` | 65 | 3 | 0 |
| `makeBackPanelNHPath` | 81 | 2 | 2 |
| `makeSidePanelNHPath` | 76 | 2 | 2 |
| `NoteHolderBox` (constructor) | 5 | 1 | 2 |
| `makeFrontPanelNHPath` | 52 | 1 | 2 |
| `saveToFile` | 5 | 1 | 1 |

### What We Found (2026-11-02)

1. **All 7 functions over the limit build finger-joint panels.** Working out where each tooth goes along an edge takes many `if` and loop decisions.
2. **The Simple Box has the most complex code**, even though it is the simplest box. Its average CCN (13.7) is about twice the Sliding Box's and five times the Note Holder's.
3. **`SimpleBox.makeFrontPanelPath` and `makeSidePanelPath` look duplicated.** They match on every measurement (108 NLOC, CCN 20, 970 tokens). The four Simple Box panel functions probably repeat the same tooth logic.
4. **The Note Holder shows a lower-complexity approach works.** Its panel functions score 1–4 while building the same kind of joints.

### Plans We Made (2026-11-02)

- Pull the shared finger-joint logic into one helper (for example, `makeToothedEdge(length, toothWidth, ...)`). Each panel can then call it once per edge.
- Merge `SimpleBox.makeFrontPanelPath` and `makeSidePanelPath` into one function.
- Re-run Lizard after each change and update this file. The goal is **no functions over 15**.
- Measure each new box (Crate, Hinge, Flex) with Lizard as it is added.

## Change Since the First Measurement (2026-11-02)

| | 2026-11-02 | 2026-12-07 |
|-|------------|------------|
| Boxes measured | 3 (Simple, Sliding, Note Holder) | 6, plus the engraving package and `MainApp` |
| Functions | 34 | 276 |
| Avg CCN | 6.6 | 3.6 |
| Functions over 15 | 7 | 9 |
| `SimpleBox` avg CCN | 13.7 | 11.6 |

The average fell because the new code was written in small functions. The number over 15 went up by two: `MainApp.main` grew as each new box was added to the menu, and `SvgPathParser.draw` came with the engraving package. The 7 panel functions flagged on 2026-11-02 are all still flagged.

## Plans to Lower Complexity

- **Split `MainApp.main`** into one small function per box (for example, `askForSimpleBox(scanner)`), plus one shared `askForMeasurements` and `askForFileName`. That alone takes the highest CCN from 35 to under 10.
- **Give `SimpleBox` and `SlidingBox` the helper the newer boxes use:** one `toothedEdge(...)` function that draws the teeth along one edge, called once per edge. Each panel function would then be a short list of four edges, and the copied tooth logic would live in one tested place.
- **Bundle the `SlidingBox` panel parameters** into a small record (like `FlexBox.Layout`) instead of passing 14–15 numbers.
- Re-run `lizard src/main/java -C 10 -w` after each change and update this file. The goal is **no function over 10**.
