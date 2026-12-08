# Jimothy3

The repo for our team in **SE-1**, taught by the legendary **Dr. Reeves**!

Jimothy3 is a terminal app that generates **laser-cut box templates** as SVG files.
Pick a box style, enter your measurements and anything you want engraved (text, a logo or a picture), and the app
builds every panel with interlocking finger joints, ready to send to a laser cutter.

## Box Styles

All boxes are cut for **6 mm (¼") material**: every finger joint's teeth are as deep as the wood is thick, so they sit flush. If your wood is a different thickness, add `--thickness MM` to the one-line command (or change `DEFAULT_THICKNESS` in `Material.java`) and every box follows. Every slot is also 0.5 mm bigger than its tab so the tabs slide in; change that with `--clearance MM`.

| Box | Description |
|-----|-------------|
| **Simple Box** | A basic finger-jointed box with a custom width, height, depth, and tooth width. It can have engravings on the top, front, back and sides. |
| **Sliding Box** | An outer box plus an inner drawer that slides out. The drawer is sized automatically from the outer box and the material thickness. |
| **Note Holder** | A holder for sticky notes (86 mm wide) or index cards (138 mm wide). It can have engravings on the bottom, back and side panels. |
| **Crate** | An open-top crate like the Boxes.py crate, with a rounded handle hole in all four walls (up to 100 × 25 mm, smaller on small crates). The floor is hidden inside: its tabs push through a row of slots near the bottom of each wall. Crates 100 mm or taller also get a raised, curved top around the handles and feet (a curved notch along the bottom of each wall). It can have engravings on the front, back, sides and bottom; on the walls they go below the handle. With `--lattice` (or answering yes when asked), every wall that isn't engraved gets a random pattern of rounded holes cut into it. |
| **Hinge Box** | A box whose lid turns on two wooden hinge pins, with no metal hardware. Engraving works on every panel, including the lid. |
| **Flex Box** | A box with rounded corners: two side panels and one wall that bends around them using rows of short cuts (a living hinge). |

## Requirements

- Java JDK 17 through 25
- [Apache Maven](https://maven.apache.org/)

## Getting Started

Run these commands from the `project work/26F-SE1-Project` folder.

### Run the app
```bash
mvn compile exec:java
```
It asks which box you want, then the measurements. Type `engraving` after the measurements
(for example `100 80 60 5 engraving`) to add engravings. The SVG file is saved in your **Downloads** folder.

### Run the unit tests
```bash
mvn test
```

### Do it all on one line
Put the box, measurements and engravings straight on the command:
```bash
mvn compile exec:java -Dexec.args="simple 100 80 60 5 --text 'Sarah''s|Recipes' --font serif"
mvn compile exec:java -Dexec.args="sliding 100 80 60 5 --text Pencils --on outer-top --logo logo.svg --on inner-front"
mvn compile exec:java -Dexec.args="note 1 --picture cat.png --on back"
mvn compile exec:java -Dexec.args="crate 200 150 100 6 --text Toys --on front"
mvn compile exec:java -Dexec.args="crate 300 200 200 10 --lattice --seed 7"
mvn compile exec:java -Dexec.args="simple 100 80 60 5 --thickness 3 --output ~/Desktop/thin_box.svg"
```
Or, after `mvn compile`, without Maven:
```bash
java -cp target/classes jimothypackage.MainApp simple 100 80 60 5 --text "Sarah's|Recipes" --font serif
```
`simple`, `sliding`, `crate`, `hinge` and `flex` take `LENGTH WIDTH HEIGHT TOOTH`. `note` takes a style: `1` (sticky note) or `2` (index card). Each side must be more than 4 × the material thickness (24 mm for 6 mm wood) and at most 1000 mm.

| Option | Meaning |
|--------|---------|
| `--text "Line 1\|Line 2"` | Engrave text; `\|` starts a new line |
| `--font NAME` | Font for the `--text` before it: `serif`, `sans`, `mono`, an installed font, or a `.ttf`/`.otf` file |
| `--logo FILE.svg` | Engrave an SVG logo |
| `--picture FILE.png` | Engrave a picture in black and white |
| `--on PANEL` | Panel for the engraving before it (`--help` lists each box's panels) |
| `--no-preview` | Skip the terminal preview |
| `--thickness MM` | Material thickness, how deep every tooth is (default 6, at most 20) |
| `--clearance MM` | Extra room in every slot so tabs slide in (default 0.5); raise it if tabs jam, lower it if they wobble |
| `--output FILE` | Where to save the SVG. A bare name goes to Downloads; a path like `~/Desktop/box.svg` is used as given |
| `--lattice` | Crate only: cut a random lattice of holes into every wall that isn't engraved |
| `--strut MM` / `--cell MM` / `--seed N` | Crate only: wood between holes (default 6), rough hole size (default 35), which pattern (same seed = same crate) |

Without `--output`, files are saved to your Downloads folder with a name made from the box and its sizes. Run with no arguments to be asked questions instead.

### Preview in the terminal
Both ways finish by drawing the sheet in the terminal: `- | +` are cut lines, `.` are small slots, words inside a
panel are the text that will be engraved there, and `#` is an engraved picture or logo (which also gets a close-up). It's an approximate view for checking the layout, so
open the SVG in a browser for the exact result.

### Engraving (terminal version)
When you ask for engraving, the terminal asks what to engrave. Add as many engravings as you like, each on any panel:

| Option | What you give it | Notes |
|--------|------------------|-------|
| **Text** | Any number of lines, then a font: serif, sans-serif, monospaced, any font installed on your computer (search by name), or a `.ttf`/`.otf` file | Letters are converted to outlines, so the laser cutter's computer doesn't need the font |
| **SVG logo** | Path to an `.svg` file | Sharpest result. Every colour becomes the engrave colour, so use one-colour logos |
| **Picture** | Path to a PNG/JPG/GIF/BMP | Turned into pure black and white (you choose the darkness cut-off) and shown as an ASCII preview first |

You can drag a file into the terminal to type its path. Engravings are drawn in **red fill** (`#ff0000`)
and cut lines in thin black strokes, so the laser software can tell them apart. If your cutter needs a
different colour, change `ENGRAVE_COLOR` in `engraving/EngraveStyle.java`.

## Project Structure

```
src/
+-- main/
|   +-- java/
|   |   +-- jimothyPackage/
|   |   |   +-- MainApp.java         # Terminal app: box menu, questions, one-line mode, saving
|   |   |   +-- SimpleBox.java       # Simple box SVG generator
|   |   |   +-- SlidingBox.java      # Sliding box + drawer SVG generator
|   |   |   +-- NoteHolderBox.java   # Sticky note / index card holder SVG generator
|   |   |   +-- CrateBox.java        # Open-top crate with handle holes SVG generator
|   |   |   +-- HingeBox.java        # Box with a lid on two wooden hinge pins SVG generator
|   |   |   +-- FlexBox.java         # Rounded box with a bending (living hinge) wall SVG generator
|   |   |   +-- LatticePattern.java  # Random lattice of rounded holes for crate walls
|   |   |   +-- Material.java        # The material thickness every box's teeth are cut for (6 mm)
|   |   +-- engraving/               # Text / logo / picture engravings shared by all boxes
|   +-- resources/UI/images/     # Logos and box preview images
+-- test/java/                   # JUnit tests for each box type
|   +-- engraving/               # Tests for the engraving package (incl. EngravingContractTest)
```

## Adding an engraving type

Everything about engravings lives in `src/main/java/engraving/`. A box only asks an engraving to
draw itself inside a rectangle, so **a new engraving type never needs changes to the box classes.**

| Class | Job |
|-------|-----|
| `Engraving` | The interface: `toSvg(Bounds area)` returns SVG that fits inside `area` |
| `EngravingOption` | One menu entry: asks the user questions in the terminal and builds an `Engraving` |
| `EngravingMenu` | The terminal menu; `OPTIONS` lists every option |
| `EngravingPlan` | Which engravings go on which panel; boxes call `render(panel, bounds)` |
| `EngraveStyle` | Shared colour, margins and spacing |
| `CommandLine` | Reads the one-line options like `--text` and `--on` into an `EngravingPlan` |
| `SvgAsciiPreview` | Draws a finished SVG in the terminal; it reads the SVG, so new boxes work automatically |
| `SvgUtil`, `Fonts`, `Prompter` | Helpers: shape-to-path and fitting, font loading, terminal questions |

To add one (for example a QR code):

1. **Drawing:** write `QrEngraving implements Engraving`. Draw only inside the area you are given, use
   `EngraveStyle.attributes()` (or `SvgUtil.fitAsPath(shape, area)` if you have a Java `Shape`), and
   don't read input or print anything.
2. **Questions:** write `QrOption implements EngravingOption`, using `Prompter` to ask questions.
3. **Menu:** add `new QrOption()` to `EngravingMenu.OPTIONS`.
4. **Tests:** add a sample `QrEngraving` to `EngravingContractTest.samples()`. That checks the output
   is valid SVG, uses the engrave style and stays inside the area. Then add tests specific to your type.

To make another **panel** engravable, add its name to the box's `ENGRAVABLE_PANELS` and call
`engravings.render(NAME, new Bounds(x, y, width, height))` right after the panel is drawn.
## Glossary

New to laser cutting? Check out the [Glossary](glossary.md) for terms like kerf, vector, and raster.

## Team

- Isaac England
- Sarah Rawls
- Akram Idriss
