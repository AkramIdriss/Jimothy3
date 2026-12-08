# Glossary for the Laser Box Project

> **Note:** This glossary is a work in progress. It will change as we learn more, and the list of terms is not complete yet.

| Term | Definition |
|------|------------|
| **Cyclomatic Complexity (CCN)** | A number that counts how many different paths the code can take through a function. Each function starts at 1, and every decision point adds 1. Higher numbers mean the code is harder to understand and needs more tests. See our [Complexity Analysis](ComplexityAnalysis.md). |
| **Decision Point** | A place where the code can go more than one way, such as an `if`, `else if`, `for`, `while`, `case`, `catch`, `&&`, or `\|\|`. Each one adds 1 to the cyclomatic complexity. |
| **Engraving / Monogram** | Text (such as a name or initials) that the laser marks on a panel without cutting through it. In our app, the text can be on several lines, in a font the user picks, and made UPPERCASE if they want. A logo (SVG) or a black-and-white picture can be engraved too. |
| **Finger Joint (Tooth)** | The interlocking rectangular "teeth" along a panel's edges that let the panels slot together into a box. |
| **Fit Clearance** | Extra room (0.5 mm by default) added to every slot a tab pushes through, so the tab slides in even if the wood is a little thicker than expected. Set with `--clearance`. |
| **Kerf** | The width of material the laser beam burns away as it cuts. In practice, this is the thickness of the laser beam's cut line. |
| **Kerf Compensation** | Shifting the laser's cutting path to make up for the kerf, so the parts come out the correct size and the joints fit snugly. |
| **Laser Cutting (Vector Cutting)** | Cutting all the way through the wood along a path. |
| **Lattice (Voronoi Pattern)** | The random pattern of rounded holes the crate can cut into its walls. Each hole is the area closer to one scattered point than to any other, with a strut of wood left between neighbours. |
| **Living Hinge** | Rows of short cuts that let a flat strip of wood bend. The flex box uses one so its wall wraps around the rounded corners. |
| **Lizard** | A free tool that measures the cyclomatic complexity and length of every function in our code. We use it for our Complexity Analysis. |
| **Material Thickness** | How thick the wood or sheet is. Every box uses 6 mm (¼") material unless `--thickness` changes it, and each finger-joint tooth is as deep as the wood is thick. |
| **McCabe Complexity** | Another name for cyclomatic complexity, named after Thomas McCabe, who created it in 1976. |
| **Mortise** | A slot cut through a panel for another panel's tab to push into. The hinge box and the crate floor use them. |
| **NLOC** | Number of Lines Of Code, not counting comments or blank lines. Lizard reports it for each function. |
| **Panel** | One flat piece of the box (front, back, side, top, or bottom). The SVG lays out all the panels together. |
| **Raster** | An image made of pixels. Raster engraving moves the laser back and forth line by line to engrave an image or filled area onto the surface. |
| **Refactoring** | Changing how code is written without changing what it does, such as merging duplicate functions to lower their complexity. |
| **Scoring (Laser Vector Scoring)** | Marking the wood along a path without cutting all the way through it. |
| **Seed** | The number that picks which random lattice a crate gets. The same seed always makes the same pattern. |
| **Strut** | The strip of wood left between two lattice holes. Thinner than 2 mm burns through or snaps. |
| **SVG** | Scalable Vector Graphics, the file type the laser cutter accepts and the format our app outputs. |
| **Terminal Preview** | The rough drawing of the cut sheet the app prints in the terminal after saving, so the user can check it without opening the SVG. |
| **Tooth Width** | How wide each finger-joint tooth is, in millimeters. |
| **Vector** | A drawing made of lines and paths (not pixels) that tells the laser exactly where to cut or score. SVG is a vector format. |
