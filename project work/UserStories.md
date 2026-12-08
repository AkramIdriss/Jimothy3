<!--

UserStories.md
Flashlight for whats going to happen on this project

Sarah Rawls - smr23a
Akram Idriss - ami22a
Isaac England - ile22a

-->

# User Stories

## Example User

**As a** student with access to the Maker Lab, **I want** to type in the size of a box and get a laser-ready SVG, **so that** I can cut a box that fits my things without drawing the joints myself.

I wanted a based box, so I selected that style, entered 200mm for the length, 200mm for the width, 200mm for the height, and 22mm for the tooth width. I also entered the monogram "BX." I then downloaded the SVG and laser cut it in the Maker Lab.

**Acceptance Criteria**
- Values of 0 or less show an error
- "BX" appears on the top panel, sized to fit; the menu asks whether to make it UPPERCASE
- The SVG shows all 6 panels with labels
- Sizes too small for the material (4 × the thickness or less) or over 1000 mm show an error
- The SVG is sized in mm, so the laser cuts it at the real size

*Tests:* `SimpleBoxTest`, `SvgUnitsTest`, `MaterialTest`

## Example User 2

**As a** student who studies with sticky notes or index cards, **I want** a holder sized exactly for them, **so that** my cards stay together on my desk.

I wanted somewhere to keep my index cards while studying, so I selected the note holder style and chose the index card size. I entered "Reeves" as the engraving, checked the preview to make sure it fit on the bottom panel, and downloaded the SVG to cut in the Maker Lab.

**Acceptance Criteria**
- The index card holder is 138 × 86 × 60 mm
- "Reeves" appears on the bottom panel, sized to fit (UPPERCASE is optional in the menu)
- The SVG opens in a browser to preview it
- The terminal preview shows the panels and the engraving before cutting

*Tests:* `NoteHolderBoxTest`, `SvgAsciiPreviewTest`

## Example User 3

**As a** person who keeps small jewelry, **I want** a box with a drawer that slides out, **so that** I can keep it closed and still reach things easily.

I wanted a box with a drawer to hold my jewelry, so I selected the sliding box style and entered 150mm for the width, 80mm for the height, 120mm for the depth, and 10mm for the tooth width. I also entered the monogram "SR." The terminal showed me the size of the inner drawer, so I knew it would fit inside the outer box. I then took the SVG to the Maker Lab, cut it out of 3mm wood, and glued the outer box and drawer together.

**Acceptance Criteria**
- The drawer is sized to fit inside the outer box (6 mm material by default; `--thickness` changes it)
- The SVG shows both box sizes (outer and inner, in mm) and labels the outer box's panels and the drawer's panels separately
- "SR" appears on the outer top and inner bottom panels
- The drawer's side has a handle cut-out

*Tests:* `SlidingBoxTest`

## Example User 4

**As a** home cook, **I want** an open crate with air holes in the walls, **so that** I can store vegetables and let them breathe.

I wanted a crate to store my vegetables, so I selected the crate style and entered 300mm for the length, 200mm for the width, 200mm for the height, and 15mm for the tooth width. I wanted air to flow through it, so I chose circles for the holes on the sides. I checked the labels on the SVG to see where each panel goes, then laser cut it in the Maker Lab and taped it together.

**Acceptance Criteria**
- The user can turn on a lattice of rounded holes (`--lattice`) and choose the wood between holes (`--strut`), the hole size (`--cell`) and the pattern (`--seed`)
- The holes stay away from the finger joints (and the floor slots, the handle and the edges)
- Each panel is labeled in the SVG
- Crates 100 mm or taller get feet and a raised, curved top with a handle hole
- The floor slides into slots in the walls, which are 0.5 mm bigger than its tabs so it fits
- An engraved wall gets no lattice, and the terminal says so

*Tests:* `CrateBoxTest`, `LatticePatternTest`

## Example User 5

**As a** gift giver, **I want** a box whose lid opens on a built-in wooden hinge, **so that** the box looks finished and needs no metal hardware.

I wanted a box for a present, so I selected the hinge box style, entered 150mm for the length, 100mm for the width, 80mm for the height and 8mm for the tooth width, and engraved a name on the lid. I cut it in the Maker Lab and pushed the two hinge pins through to join the lid to the box.

**Acceptance Criteria**
- The SVG has the box walls, the lid walls, the bottom, the lid and two hinge pins, each labeled
- The lid sides' end teeth are big enough to hold, and their slots are 0.5 mm bigger so they fit
- No slot pokes past the edge of its panel
- An engraving works on every panel, including the lid

*Tests:* `HingeBoxFitTest`, `HingeBoxEngravingTest`, `SvgUnitsTest`

## Example User 6

**As a** maker who likes rounded shapes, **I want** a box whose wall bends around rounded corners, **so that** it looks smooth instead of boxy.

I wanted a pencil box with round corners, so I selected the flex box style and entered 150mm for the length, 100mm for the width, 80mm for the height and 8mm for the tooth width. The rows of short cuts in the wall let it bend around the two side panels.

**Acceptance Criteria**
- The bending cuts never cut a row all the way through, so the wall stays in one piece
- Every tooth on the side panels has a matching slot in the wall
- An engraving on a side panel stays inside it

*Tests:* `FlexBoxTest`

## Example User 7

**As a** person making a gift, **I want** to engrave my own text, logo or picture on any panel, **so that** the box is personal.

I wanted a recipe box for my sister, so on one line I typed `simple 100 80 60 5 --text "Sarah's|Recipes" --font serif --on top --logo logo.svg --on front`. The text was engraved on the top on two lines in a serif font, and my logo on the front.

**Acceptance Criteria**
- Text (with `|` for a new line and a choice of font), an SVG logo or a black-and-white picture can be engraved on any panel of any box
- Each engraving is scaled to fit inside its panel, away from the joints
- If an engraving cannot fit, the terminal says it was not engraved instead of cutting it badly
- Mistakes (an unknown panel or font, a missing file) give a clear message

*Tests:* `EngravingPlanTest`, `TextEngravingTest`, `SvgLogoEngravingTest`, `ImageEngravingTest`, `EngravingMenuTest`, `CommandLineTest` (see also [AnalysisEngravingInputStory.md](AnalysisEngravingInputStory.md))

## Example User 8

**As a** maker with thinner wood, **I want** to set the material thickness and where the file goes on one line, **so that** the joints fit my wood and I can make boxes without answering questions.

I had 3mm plywood, so I typed `simple 100 80 60 5 --thickness 3 --clearance 0.2 --output ~/Desktop/thin_box.svg` and the teeth came out 3mm deep, with the file saved on my Desktop.

**Acceptance Criteria**
- `--thickness` changes how deep every box's teeth and slots are; `--clearance` changes the extra room in the slots
- `--output` saves to the given path; without it the file goes to Downloads with a name made from the box and its sizes
- A box side over 1000 mm or a thickness over 20 mm is refused with a clear message

*Tests:* `MaterialTest`, `MainAppOptionsTest`
