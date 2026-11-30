/*

CrateBox.java
makes an open-top crate with a handle hole in every wall

Sarah Rawls - smr23a
Akram Idriss - ami22a
Isaac England - ile22a

*/
package jimothypackage;

import java.util.List;

import engraving.Bounds;
import engraving.EngravingPlan;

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
    public static final double THICKNESS = 3.0;
    public static final double HANDLE_OFFSET = 10.0;   // gap between the top edge and the handle hole
    public static final double HANDLE_WIDTH = 100.0;   // widest the handle hole gets
    public static final double HANDLE_HEIGHT = 25.0;   // tallest the handle hole gets
    public static final double HANDLE_GAP = 3.0;       // space kept between the handle hole and any engraving

    // wall panel: flat top (no lid), teeth on the sides, slots on the bottom
    // teethOut = false -> front/back (side teeth cut INTO the panel)
    // teethOut = true  -> left/right (side teeth stick OUT past the panel)
    public static String makeWallPanelPath(double x, double y, double width, double height, double toothWidth, boolean teethOut)
    {
        double toothDepth = THICKNESS;

        if (toothWidth <= 0.0) toothWidth = 2.0;
        if (width <= 0.0) width = 1.0;
        if (height <= 0.0) height = 1.0;

        double corner = toothWidth * 2;
        double sideToothX = teethOut ? toothDepth : -toothDepth; // which way the side teeth go from the right edge

        StringBuilder path = new StringBuilder();
        path.append(String.format("M %.3f %.3f ", x, y));

        // TOP EDGE - flat, the crate is open
        path.append(String.format("H %.3f ", x + width));

        // RIGHT EDGE
        double rightEdgeX = x + width;
        double currentY = y + corner;
        path.append(String.format("V %.3f ", currentY));

        double remainingHeight = height - corner - corner;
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

        // BOTTOM EDGE - FEMALE (fits the slots in the bottom panel)
        double bottomEdgeY = y + height;
        double currentX = x + width - corner;
        path.append(String.format("V %.3f ", bottomEdgeY));
        path.append(String.format("H %.3f ", currentX));

        double remainingWidth = width - corner - corner;
        if (remainingWidth < toothWidth) remainingWidth = toothWidth;
        int numTeethHorizontal = (int) Math.round(remainingWidth / (2.0 * toothWidth));
        if (numTeethHorizontal < 1) numTeethHorizontal = 1;
        int totalSegmentsHorizontal = 2 * numTeethHorizontal - 1;
        double segmentWidth = remainingWidth / totalSegmentsHorizontal;

        boolean isHole = true;
        for (int i = 0; i < totalSegmentsHorizontal; i++) {
            if (isHole) {
                path.append(String.format("V %.3f ", bottomEdgeY + toothDepth));
                path.append(String.format("H %.3f ", currentX - segmentWidth));
                path.append(String.format("V %.3f ", bottomEdgeY));
            } else {
                path.append(String.format("H %.3f ", currentX - segmentWidth));
            }
            currentX -= segmentWidth;
            isHole = !isHole;
        }

        // LEFT EDGE (mirror of the right edge)
        double leftEdgeX = x;
        currentY = y + height - corner;
        path.append(String.format("H %.3f ", leftEdgeX));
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

    // where the handle hole goes on a side wall of the given size, or null if the wall is too small for one
    // it is centred left to right, HANDLE_OFFSET below the top, and shrinks to fit small walls
    public static Bounds handleHole(double x, double y, double wallWidth, double wallHeight, double toothWidth)
    {
        double sideMargin = toothWidth * 2 + THICKNESS; // stay clear of the corner teeth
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

    // front/back wall: side teeth cut in, plus the handle hole (if it fits)
    public static String makeFrontPanelPath(double x, double y, double width, double height, double toothWidth)
    {
        return withHandle(makeWallPanelPath(x, y, width, height, toothWidth, false), x, y, width, height, toothWidth);
    }

    // side wall: side teeth sticking out, plus the handle hole (if it fits)
    public static String makeSidePanelPath(double x, double y, double width, double height, double toothWidth)
    {
        return withHandle(makeWallPanelPath(x, y, width, height, toothWidth, true), x, y, width, height, toothWidth);
    }

    private static String withHandle(String wall, double x, double y, double width, double height, double toothWidth)
    {
        Bounds hole = handleHole(x, y, width, height, toothWidth <= 0.0 ? 2.0 : toothWidth);
        return hole == null ? wall : wall + " " + makeHandleHolePath(hole);
    }

    // the part of a wall that can be engraved: everything below the handle hole
    static Bounds wallEngravingArea(double x, double y, double width, double height, double toothWidth)
    {
        Bounds hole = handleHole(x, y, width, height, toothWidth);
        if (hole == null) return new Bounds(x, y, width, height);
        double top = hole.y() + hole.height() + HANDLE_GAP;
        return new Bounds(x, top, width, y + height - top);
    }

    // generates the SVG of the crate, engraving the text (if any) on the front and back walls
    public static String generateBoxSVG(double width, double height, double depth, double toothWidth, String engraving)
    {
        return generateBoxSVG(width, height, depth, toothWidth, EngravingPlan.fromText(engraving, FRONT, BACK));
    }

    // generates the SVG of the crate, engraving whatever the plan puts on each panel
    public static String generateBoxSVG(double width, double height, double depth, double toothWidth, EngravingPlan engravings)
    {
        if (engravings == null) engravings = EngravingPlan.none();

        if (width <= 0 || height <= 0 || depth <= 0 || toothWidth <= 0)
        {
            System.out.println("Error: All values must be positive!");
            return "";
        }

        StringBuilder svg = new StringBuilder();

        double padding = 50;
        double spacing = 50;
        double brim = 6.0; // the bottom panel sticks out this far on every side

        // row 1: front, right side, left side
        double frontX = padding;
        double frontY = padding;
        double sideX = frontX + width + spacing;
        double sideY = padding;
        double side2X = sideX + depth + spacing;
        double side2Y = padding;

        // row 2: back, bottom
        double backX = padding;
        double backY = frontY + height + spacing;
        double bottomX = backX + width + spacing + brim;
        double bottomY = backY + brim;

        double totalWidth = Math.max(side2X + depth, bottomX + width + brim) + padding;
        double totalHeight = Math.max(backY + height, bottomY + depth + brim) + padding;

        // SVG header
        svg.append("<?xml version='1.0' encoding='UTF-8'?>\n");
        svg.append(String.format("<svg viewBox='0 0 %.0f %.0f' ", totalWidth, totalHeight));
        svg.append("preserveAspectRatio='xMidYMid meet' ");
        svg.append("xmlns='http://www.w3.org/2000/svg'>\n");

        svg.append("<style>\n");
        svg.append("  .cut { fill: none; stroke: black; stroke-width: 0.2; }\n");
        svg.append("  .label { font-size: 12px; font-family: Arial, sans-serif; fill: #333; }\n");
        svg.append("</style>\n");

        // Front
        svg.append("<path d='").append(makeFrontPanelPath(frontX, frontY, width, height, toothWidth)).append("' class='cut' />\n");
        svg.append(String.format("<text x='%.1f' y='%.1f' class='label' text-anchor='middle'>Front</text>\n",
                                frontX + width/2, frontY - 10));
        svg.append(engravings.render(FRONT, wallEngravingArea(frontX, frontY, width, height, toothWidth)));

        // Side (right)
        svg.append("<path d='").append(makeSidePanelPath(sideX, sideY, depth, height, toothWidth)).append("' class='cut' />\n");
        svg.append(String.format("<text x='%.1f' y='%.1f' class='label' text-anchor='middle'>Side (Right)</text>\n",
                                sideX + depth/2, sideY - 10));
        svg.append(engravings.render(RIGHT_SIDE, wallEngravingArea(sideX, sideY, depth, height, toothWidth)));

        // Side (left)
        svg.append("<path d='").append(makeSidePanelPath(side2X, side2Y, depth, height, toothWidth)).append("' class='cut' />\n");
        svg.append(String.format("<text x='%.1f' y='%.1f' class='label' text-anchor='middle'>Side (Left)</text>\n",
                                side2X + depth/2, side2Y - 10));
        svg.append(engravings.render(LEFT_SIDE, wallEngravingArea(side2X, side2Y, depth, height, toothWidth)));

        // Back
        svg.append("<path d='").append(makeFrontPanelPath(backX, backY, width, height, toothWidth)).append("' class='cut' />\n");
        svg.append(String.format("<text x='%.1f' y='%.1f' class='label' text-anchor='middle'>Back</text>\n",
                                backX + width/2, backY - 10));
        svg.append(engravings.render(BACK, wallEngravingArea(backX, backY, width, height, toothWidth)));

        // Bottom (same slotted floor as the simple box; engraving goes on the inside face)
        svg.append("<path d='").append(SimpleBox.makeBottomPanelPath(bottomX, bottomY, width, depth, toothWidth)).append("' class='cut' />\n");
        svg.append(String.format("<text x='%.1f' y='%.1f' class='label' text-anchor='middle'>Bottom</text>\n",
                                bottomX + width/2, bottomY - brim - 10));
        svg.append(engravings.render(BOTTOM, new Bounds(bottomX, bottomY, width, depth).inset(THICKNESS + 2.0)));

        svg.append("</svg>");
        return svg.toString();
    }
}
