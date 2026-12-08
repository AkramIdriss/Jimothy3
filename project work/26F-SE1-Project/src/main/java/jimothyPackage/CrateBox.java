/*

CrateBox.java
makes an open-top crate like the Boxes.py crate:
  - a raised, rounded top on every wall with a handle hole in it
  - feet: a curved notch cut out of the bottom of every wall
  - a hidden floor that sits inside the walls; its tabs poke out through a
    row of slots in each wall (the dashed line along the bottom)
  - (optionally) a lattice of holes cut into the walls

Sarah Rawls - smr23a
Akram Idriss - ami22a
Isaac England - ile22a

*/
package jimothypackage;

import java.util.List;

import engraving.Bounds;
import engraving.EngravingPlan;

/**
 * Makes an open-top crate like the Boxes.py crate: four walls with a handle hole, a hidden floor
 * whose tabs push through slots in the walls, and, on crates 100 mm or taller, feet and a raised,
 * curved top. Walls can also get a lattice of holes ({@link LatticePattern}).
 */
public class CrateBox
{
    // panels that can be engraved (names used by the engraving menu and --on)
    public static final String FRONT = "front";
    public static final String BACK = "back";
    public static final String RIGHT_SIDE = "right side";
    public static final String LEFT_SIDE = "left side";
    public static final String BOTTOM = "bottom";
    public static final List<String> ENGRAVABLE_PANELS = List.of(FRONT, BACK, RIGHT_SIDE, LEFT_SIDE, BOTTOM);

    // material and handle defaults (mm)
    public static final double HANDLE_OFFSET = 10.0;   // gap between the top edge and the handle hole
    public static final double HANDLE_WIDTH = 100.0;   // widest the handle hole gets
    public static final double HANDLE_HEIGHT = 25.0;   // tallest the handle hole gets
    public static final double HANDLE_GAP = 3.0;       // space kept between the handle hole and any engraving

    // wall shape (mm)
    public static final double RISE = 10.0;            // how much higher the middle of the top edge is than the corners
    public static final double FEET = 8.0;             // how deep the notch between the feet is
    public static final double CURVE = 12.0;           // how wide each S-curve (top and feet) is
    public static final double FLOOR_ABOVE_FEET = 6.0; // wood between the feet notch and the floor slots
    public static final double SHAPED_HEIGHT = 100.0;  // crates this tall or taller get feet and a raised top

    // wood under the floor slots on a crate without feet: one thickness
    public static double slotEdge() { return Material.thickness(); }

    // the shape shared by all four walls of one crate (so the floor slots line up all the way round)
    // rise and feet are 0 when the crate is too small to have them
    public record WallShape(double rise, double feet, double shoulder, double curve, double lift)
    {
        // the shape for a crate whose shortest wall is shortestWall wide
        public static WallShape forCrate(double shortestWall, double height, double toothWidth)
        {
            if (toothWidth <= 0.0) toothWidth = 2.0;
            double shoulder = Math.max(15.0, 2 * toothWidth + Material.thickness() + 4.0); // corner "ears" and feet
            boolean room = shortestWall >= 2 * (shoulder + CURVE) + 40.0 && height >= SHAPED_HEIGHT;
            return room
                ? new WallShape(RISE, FEET, shoulder, CURVE, FEET + FLOOR_ABOVE_FEET)
                : new WallShape(0.0, 0.0, shoulder, CURVE, slotEdge());
        }

        public boolean shaped() { return rise > 0.0; }

        // top of the floor slots in a wall whose top is at y
        public double slotTop(double y, double height) { return y + height - lift - Material.thickness(); }
    }

    // the smallest crate height the floor slots fit in
    public static double minHeight() { return slotEdge() + Material.thickness() + 12.0; }

    // ---- slots and tabs that hold the floor ----

    // where the floor tabs (and the matching wall slots) start along an edge of the given length,
    // measured from the start of the edge; every tab is tabLength(...) long
    static double[] tabStarts(double edgeLength, double toothWidth)
    {
        double tab = tabLength(edgeLength, toothWidth);
        int count = Math.max(1, (int) Math.floor((edgeLength - tab) / (2 * tab)));
        double first = (edgeLength - (2 * count - 1) * tab) / 2.0;
        double[] starts = new double[count];
        for (int i = 0; i < count; i++) starts[i] = first + 2 * i * tab;
        return starts;
    }

    static double tabLength(double edgeLength, double toothWidth)
    {
        if (toothWidth <= 0.0) toothWidth = 2.0;
        return Math.min(toothWidth, edgeLength / 3.0);
    }

    // ---- walls ----

    // wall outline on its own (shape picked for this wall alone)
    public static String makeWallPanelPath(double x, double y, double width, double height, double toothWidth, boolean teethOut)
    {
        return makeWallPanelPath(x, y, width, height, toothWidth, teethOut, WallShape.forCrate(width, height, toothWidth));
    }

    // wall outline: raised rounded top, finger joints on the sides, feet on the bottom
    // teethOut = false -> front/back (side teeth cut INTO the panel)
    // teethOut = true  -> left/right (side teeth stick OUT past the panel)
    public static String makeWallPanelPath(double x, double y, double width, double height, double toothWidth,
                                           boolean teethOut, WallShape shape)
    {
        double toothDepth = Material.thickness();

        if (toothWidth <= 0.0) toothWidth = 2.0;
        if (width <= 0.0) width = 1.0;
        if (height <= 0.0) height = 1.0;

        double corner = toothWidth * 2;
        double sideToothX = teethOut ? toothDepth : -toothDepth; // which way the side teeth go from the right edge
        double rise = shape.rise();
        double sh = shape.shoulder();
        double c = shape.curve();
        double top = y + rise;           // the corners' top edge (the middle is RISE higher)
        double bottom = y + height;

        StringBuilder path = new StringBuilder();
        path.append(String.format("M %.3f %.3f ", x, top));

        // TOP EDGE - corner ears, then up an S-curve to the raised middle, and back down
        if (shape.shaped())
        {
            path.append(String.format("H %.3f ", x + sh));
            path.append(sCurve(x + sh, top, x + sh + c, y));
            path.append(String.format("H %.3f ", x + width - sh - c));
            path.append(sCurve(x + width - sh - c, y, x + width - sh, top));
        }
        path.append(String.format("H %.3f ", x + width));

        // RIGHT EDGE - finger joints
        double rightEdgeX = x + width;
        double currentY = top + corner;
        path.append(String.format("V %.3f ", currentY));

        double remainingHeight = (bottom - top) - corner - corner;
        int numTeethVertical = (int) Math.round(remainingHeight / (2.0 * toothWidth));
        if (numTeethVertical < 1) numTeethVertical = 1;
        int totalSegmentsVertical = 2 * numTeethVertical - 1;
        double segmentHeight = remainingHeight / totalSegmentsVertical;

        boolean isTooth = true;
        for (int i = 0; i < totalSegmentsVertical; i++) {
            if (isTooth) {
                path.append(String.format("H %.3f ", rightEdgeX + sideToothX));
                path.append(String.format("V %.3f ", currentY + segmentHeight));
                path.append(String.format("H %.3f ", rightEdgeX));
            } else {
                path.append(String.format("V %.3f ", currentY + segmentHeight));
            }
            currentY += segmentHeight;
            isTooth = !isTooth;
        }

        // BOTTOM EDGE - right foot, notch, left foot (just straight if the crate is too small for feet)
        path.append(String.format("V %.3f ", bottom));
        if (shape.feet() > 0.0)
        {
            double notchTop = bottom - shape.feet();
            path.append(String.format("H %.3f ", x + width - sh));
            path.append(sCurve(x + width - sh, bottom, x + width - sh - c, notchTop));
            path.append(String.format("H %.3f ", x + sh + c));
            path.append(sCurve(x + sh + c, notchTop, x + sh, bottom));
        }
        path.append(String.format("H %.3f ", x));

        // LEFT EDGE (mirror of the right edge)
        double leftEdgeX = x;
        currentY = bottom - corner;
        path.append(String.format("V %.3f ", currentY));

        isTooth = true;
        for (int i = 0; i < totalSegmentsVertical; i++) {
            if (isTooth) {
                path.append(String.format("H %.3f ", leftEdgeX - sideToothX));
                path.append(String.format("V %.3f ", currentY - segmentHeight));
                path.append(String.format("H %.3f ", leftEdgeX));
            } else {
                path.append(String.format("V %.3f ", currentY - segmentHeight));
            }
            currentY -= segmentHeight;
            isTooth = !isTooth;
        }

        path.append("Z");
        return path.toString();
    }

    // a smooth S from (x0, y0) to (x1, y1), flat at both ends
    private static String sCurve(double x0, double y0, double x1, double y1)
    {
        double mid = (x0 + x1) / 2.0;
        return String.format("C %.3f %.3f %.3f %.3f %.3f %.3f ", mid, y0, mid, y1, x1, y1);
    }

    // the row of slots the floor tabs push through, as closed paths, each Material.FIT_CLEARANCE
    // bigger than its tab so the floor slides in
    // front/back walls (teethOut = false) only hold the floor between the side walls' THICKNESS
    public static String makeFloorSlotsPath(double x, double y, double width, double height, double toothWidth,
                                            boolean teethOut, WallShape shape)
    {
        double start = teethOut ? x : x + Material.thickness();
        double length = teethOut ? width : width - 2 * Material.thickness();
        double tab = tabLength(length, toothWidth);
        double slotTop = shape.slotTop(y, height);
        double c = Material.fitClearance() / 2.0; // half the clearance on each side of the tab

        StringBuilder path = new StringBuilder();
        for (double s : tabStarts(length, toothWidth))
        {
            if (path.length() > 0) path.append(' ');
            path.append(String.format("M %.3f %.3f H %.3f V %.3f H %.3f Z",
                    start + s - c, slotTop - c, start + s + tab + c, slotTop + Material.thickness() + c, start + s - c));
        }
        return path.toString();
    }

    // where the handle hole goes on a wall of the given size, or null if the wall is too small for one
    public static Bounds handleHole(double x, double y, double wallWidth, double wallHeight, double toothWidth)
    {
        return handleHole(x, y, wallWidth, wallHeight, toothWidth, WallShape.forCrate(wallWidth, wallHeight, toothWidth));
    }

    // centred left to right, HANDLE_OFFSET below the raised top, kept inside the raised middle,
    // and shrinks to fit small walls
    public static Bounds handleHole(double x, double y, double wallWidth, double wallHeight, double toothWidth, WallShape shape)
    {
        if (toothWidth <= 0.0) toothWidth = 2.0;
        double sideMargin = shape.shaped()
                ? shape.shoulder() + shape.curve() + 6.0  // stay inside the raised middle
                : toothWidth * 2 + Material.thickness();             // stay clear of the corner teeth
        double holeWidth = Math.min(HANDLE_WIDTH, wallWidth - 2 * sideMargin);
        double holeHeight = Math.min(HANDLE_HEIGHT, wallHeight * 0.25);

        // a handle narrower than this will not fit fingers
        if (holeWidth < 30.0 || holeHeight < 10.0) return null;

        return new Bounds(x + (wallWidth - holeWidth) / 2.0, y + HANDLE_OFFSET, holeWidth, holeHeight);
    }

    // the handle hole as its own closed path: a rectangle with fully rounded ends
    public static String makeHandleHolePath(Bounds hole)
    {
        double r = Math.min(hole.width(), hole.height()) / 2.0;
        double x0 = hole.x();
        double y0 = hole.y();
        double x1 = hole.x() + hole.width();
        double y1 = hole.y() + hole.height();

        StringBuilder path = new StringBuilder();
        path.append(String.format("M %.3f %.3f ", x0 + r, y0));
        path.append(String.format("H %.3f ", x1 - r));
        path.append(String.format("A %.3f %.3f 0 0 1 %.3f %.3f ", r, r, x1, y0 + r));
        path.append(String.format("V %.3f ", y1 - r));
        path.append(String.format("A %.3f %.3f 0 0 1 %.3f %.3f ", r, r, x1 - r, y1));
        path.append(String.format("H %.3f ", x0 + r));
        path.append(String.format("A %.3f %.3f 0 0 1 %.3f %.3f ", r, r, x0, y1 - r));
        path.append(String.format("V %.3f ", y0 + r));
        path.append(String.format("A %.3f %.3f 0 0 1 %.3f %.3f ", r, r, x0 + r, y0));
        path.append("Z");
        return path.toString();
    }

    // front/back wall: outline (teeth cut in), handle hole and floor slots
    public static String makeFrontPanelPath(double x, double y, double width, double height, double toothWidth)
    {
        return makeFullWall(x, y, width, height, toothWidth, false, WallShape.forCrate(width, height, toothWidth));
    }

    // side wall: outline (teeth sticking out), handle hole and floor slots
    public static String makeSidePanelPath(double x, double y, double width, double height, double toothWidth)
    {
        return makeFullWall(x, y, width, height, toothWidth, true, WallShape.forCrate(width, height, toothWidth));
    }

    static String makeFullWall(double x, double y, double width, double height, double toothWidth, boolean teethOut, WallShape shape)
    {
        if (toothWidth <= 0.0) toothWidth = 2.0;
        StringBuilder wall = new StringBuilder(makeWallPanelPath(x, y, width, height, toothWidth, teethOut, shape));
        Bounds hole = handleHole(x, y, width, height, toothWidth, shape);
        if (hole != null) wall.append(' ').append(makeHandleHolePath(hole));
        wall.append(' ').append(makeFloorSlotsPath(x, y, width, height, toothWidth, teethOut, shape));
        return wall.toString();
    }

    // ---- floor ----

    // the hidden floor: (width - 2 x THICKNESS) by depth, with tabs on every edge that push
    // THICKNESS out through the wall slots; (x, y) is the top-left of the floor itself, not its tabs
    public static String makeFloorPanelPath(double x, double y, double width, double depth, double toothWidth)
    {
        double fw = width - 2 * Material.thickness();   // fits between the side walls
        double t = Material.thickness();
        double[] alongX = tabStarts(fw, toothWidth);
        double[] alongY = tabStarts(depth, toothWidth);
        double tabX = tabLength(fw, toothWidth);
        double tabY = tabLength(depth, toothWidth);

        StringBuilder path = new StringBuilder();
        path.append(String.format("M %.3f %.3f ", x, y));

        // front edge, left to right
        for (double s : alongX) {
            path.append(String.format("H %.3f V %.3f H %.3f V %.3f ", x + s, y - t, x + s + tabX, y));
        }
        path.append(String.format("H %.3f ", x + fw));

        // right edge, top to bottom
        for (double s : alongY) {
            path.append(String.format("V %.3f H %.3f V %.3f H %.3f ", y + s, x + fw + t, y + s + tabY, x + fw));
        }
        path.append(String.format("V %.3f ", y + depth));

        // back edge, right to left
        for (int i = alongX.length - 1; i >= 0; i--) {
            double s = alongX[i];
            path.append(String.format("H %.3f V %.3f H %.3f V %.3f ", x + s + tabX, y + depth + t, x + s, y + depth));
        }
        path.append(String.format("H %.3f ", x));

        // left edge, bottom to top
        for (int i = alongY.length - 1; i >= 0; i--) {
            double s = alongY[i];
            path.append(String.format("V %.3f H %.3f V %.3f H %.3f ", y + s + tabY, x - t, y + s, x));
        }
        path.append("Z");
        return path.toString();
    }

    // ---- where engravings and the lattice go ----

    // the part of a wall that can be engraved: below the handle hole, above the floor slots
    static Bounds wallEngravingArea(double x, double y, double width, double height, double toothWidth)
    {
        return wallEngravingArea(x, y, width, height, toothWidth, WallShape.forCrate(width, height, toothWidth));
    }

    static Bounds wallEngravingArea(double x, double y, double width, double height, double toothWidth, WallShape shape)
    {
        Bounds hole = handleHole(x, y, width, height, toothWidth, shape);
        double top = hole == null ? y + shape.rise() : hole.y() + hole.height() + HANDLE_GAP;
        double bottom = shape.slotTop(y, height) - HANDLE_GAP;
        return new Bounds(x, top, width, Math.max(0, bottom - top));
    }

    // the part of a wall the lattice can cut into: below the handle, above the floor slots,
    // clear of the corner joints, with a full strut of wood kept around it
    static Bounds wallPatternArea(double x, double y, double width, double height, double toothWidth, double strut)
    {
        return wallPatternArea(x, y, width, height, toothWidth, strut, WallShape.forCrate(width, height, toothWidth));
    }

    static Bounds wallPatternArea(double x, double y, double width, double height, double toothWidth, double strut, WallShape shape)
    {
        Bounds hole = handleHole(x, y, width, height, toothWidth, shape);
        double top = (hole == null ? y + shape.rise() : hole.y() + hole.height()) + strut;
        double bottom = shape.slotTop(y, height) - strut;
        double side = Material.thickness() + strut; // the corner teeth reach one thickness into the wall
        return new Bounds(x + side, top, Math.max(0, width - 2 * side), Math.max(0, bottom - top));
    }

    // the wall's lattice cut path, or "" if there is no pattern, the wall is engraved, or nothing fits
    private static String wallLattice(LatticePattern pattern, EngravingPlan engravings, String panel, int salt,
                                      double x, double y, double width, double height, double toothWidth, WallShape shape)
    {
        if (pattern == null) return "";
        if (!engravings.get(panel).isEmpty())
        {
            System.out.println("Note: no lattice on the " + panel + " wall, it is engraved.");
            return "";
        }
        String holes = pattern.holesPath(wallPatternArea(x, y, width, height, toothWidth, pattern.strut(), shape), salt);
        return holes.isEmpty() ? "" : "<path d='" + holes + "' class='cut' />\n";
    }

    // ---- the whole sheet ----

    // generates the SVG of the crate, engraving the text (if any) on the front and back walls
    public static String generateBoxSVG(double width, double height, double depth, double toothWidth, String engraving)
    {
        return generateBoxSVG(width, height, depth, toothWidth, EngravingPlan.fromText(engraving, FRONT, BACK));
    }

    // generates the SVG of the crate, engraving whatever the plan puts on each panel
    public static String generateBoxSVG(double width, double height, double depth, double toothWidth, EngravingPlan engravings)
    {
        return generateBoxSVG(width, height, depth, toothWidth, engravings, null);
    }

    // generates the SVG of the crate; with a pattern, every wall that isn't engraved gets a lattice of holes
    // (the floor stays solid so things don't fall through)
    public static String generateBoxSVG(double width, double height, double depth, double toothWidth, EngravingPlan engravings,
                                        LatticePattern pattern)
    {
        if (engravings == null) engravings = EngravingPlan.none();

        if (width <= 0 || height <= 0 || depth <= 0 || toothWidth <= 0)
        {
            System.out.println("Error: All values must be positive!");
            return "";
        }
        if (height < minHeight() || width <= 2 * Material.thickness() + toothWidth)
        {
            System.out.printf("Error: The crate is too small (height must be at least %.0f mm and width over %.0f mm).%n",
                    minHeight(), 2 * Material.thickness() + toothWidth);
            return "";
        }

        WallShape shape = WallShape.forCrate(Math.min(width, depth), height, toothWidth);
        StringBuilder svg = new StringBuilder();

        double padding = 50;
        double spacing = 50;

        // row 1: front, right side, left side
        double frontX = padding;
        double frontY = padding;
        double sideX = frontX + width + spacing;
        double sideY = padding;
        double side2X = sideX + depth + spacing;
        double side2Y = padding;

        // row 2: back, floor (its tabs stick out THICKNESS on every side)
        double backX = padding;
        double backY = frontY + height + spacing;
        double floorX = backX + width + spacing + Material.thickness();
        double floorY = backY + Material.thickness();

        double totalWidth = Math.max(side2X + depth, floorX + width) + padding;
        double totalHeight = Math.max(backY + height, floorY + depth + Material.thickness()) + padding;

        // SVG header
        svg.append("<?xml version='1.0' encoding='UTF-8'?>\n");
        svg.append(String.format("<svg width='%.0fmm' height='%.0fmm' viewBox='0 0 %.0f %.0f' ", totalWidth, totalHeight, totalWidth, totalHeight));
        svg.append("preserveAspectRatio='xMidYMid meet' ");
        svg.append("xmlns='http://www.w3.org/2000/svg'>\n");

        svg.append("<style>\n");
        svg.append("  .cut { fill: none; stroke: black; stroke-width: 0.2; }\n");
        svg.append("  .label { font-size: 12px; font-family: Arial, sans-serif; fill: #333; }\n");
        svg.append("</style>\n");

        // Front
        svg.append("<path d='").append(makeFullWall(frontX, frontY, width, height, toothWidth, false, shape)).append("' class='cut' />\n");
        svg.append(String.format("<text x='%.1f' y='%.1f' class='label' text-anchor='middle'>Front</text>\n",
                                frontX + width/2, frontY - 10));
        svg.append(engravings.render(FRONT, wallEngravingArea(frontX, frontY, width, height, toothWidth, shape)));
        svg.append(wallLattice(pattern, engravings, FRONT, 1, frontX, frontY, width, height, toothWidth, shape));

        // Side (right)
        svg.append("<path d='").append(makeFullWall(sideX, sideY, depth, height, toothWidth, true, shape)).append("' class='cut' />\n");
        svg.append(String.format("<text x='%.1f' y='%.1f' class='label' text-anchor='middle'>Side (Right)</text>\n",
                                sideX + depth/2, sideY - 10));
        svg.append(engravings.render(RIGHT_SIDE, wallEngravingArea(sideX, sideY, depth, height, toothWidth, shape)));
        svg.append(wallLattice(pattern, engravings, RIGHT_SIDE, 2, sideX, sideY, depth, height, toothWidth, shape));

        // Side (left)
        svg.append("<path d='").append(makeFullWall(side2X, side2Y, depth, height, toothWidth, true, shape)).append("' class='cut' />\n");
        svg.append(String.format("<text x='%.1f' y='%.1f' class='label' text-anchor='middle'>Side (Left)</text>\n",
                                side2X + depth/2, side2Y - 10));
        svg.append(engravings.render(LEFT_SIDE, wallEngravingArea(side2X, side2Y, depth, height, toothWidth, shape)));
        svg.append(wallLattice(pattern, engravings, LEFT_SIDE, 3, side2X, side2Y, depth, height, toothWidth, shape));

        // Back
        svg.append("<path d='").append(makeFullWall(backX, backY, width, height, toothWidth, false, shape)).append("' class='cut' />\n");
        svg.append(String.format("<text x='%.1f' y='%.1f' class='label' text-anchor='middle'>Back</text>\n",
                                backX + width/2, backY - 10));
        svg.append(engravings.render(BACK, wallEngravingArea(backX, backY, width, height, toothWidth, shape)));
        svg.append(wallLattice(pattern, engravings, BACK, 4, backX, backY, width, height, toothWidth, shape));

        // Bottom (the hidden floor; engraving goes on its top face)
        double floorWidth = width - 2 * Material.thickness();
        svg.append("<path d='").append(makeFloorPanelPath(floorX, floorY, width, depth, toothWidth)).append("' class='cut' />\n");
        svg.append(String.format("<text x='%.1f' y='%.1f' class='label' text-anchor='middle'>Bottom</text>\n",
                                floorX + floorWidth/2, floorY - Material.thickness() - 10));
        svg.append(engravings.render(BOTTOM, new Bounds(floorX, floorY, floorWidth, depth).inset(2.0)));

        svg.append("</svg>");
        return svg.toString();
    }
}
