/*

HingeBox.java
makes a box with rounded corners and a living hinge (like FlexBox on boxes.py)

Sarah Rawls - smr23a
Akram Idriss - ami22a
Isaac England - ile22a

*/
package jimothypackage;

import java.util.ArrayList;
import java.util.List;

import engraving.Bounds;
import engraving.EngravingPlan;

/*
Needs (metal) pins as hinge axles. Pieces of nails will do fine.
They need to be cut to length as they are captured as soon as the
hinges are assembled.
Assemble the box and the lid separately. Then insert the axle into the hinges.
Then attach the hinges on the inside of the box and then connect them to lid.
*/

public class HingeBox
{
    // panels that can be engraved (names used by the engraving menu and --on)
    public static final String LID = "lid";
    public static final String FRONT = "front";
    public static final String BACK = "back";
    public static final String RIGHT_SIDE = "right side";
    public static final String LEFT_SIDE = "left side";
    public static final List<String> ENGRAVABLE_PANELS = List.of(LID, FRONT, BACK, RIGHT_SIDE, LEFT_SIDE);

    // material and cabinet hinge defaults (mm)
    public static final double THICKNESS = 3.0;
    public static final double DEFAULT_LID_HEIGHT = 20.0;   // height of lid in mm (boxes.py: --lidheight)
    public static final double PIN_DIAMETER = 1.5;          // metal nail/pin axle diameter
    public static final double HINGE_OUTER_RADIUS = 3.5;    // outer radius of hinge knuckle
    public static final int HINGE_SEGMENTS = 5;             // alternating knuckles across the back

    /**
     * All the sizes that the bottom box, lid, and hinge knuckles have to agree on.
     *
     * width     - outside width of the box (left to right, x)
     * height    - outside height of the bottom box (h)
     * depth     - outside depth of the box (front to back, y)
     * lidHeight - outside height of the lid (hl)
     * splitLid  - split position in y direction (0.0 for single solid lid)
     */
    public record Layout(
            double width,
            double height,
            double depth,
            double lidHeight,
            double splitLid,
            double innerWidth,
            double innerDepth,
            double innerHeight,
            double innerLidHeight)
    {
        public static Layout of(double width, double height, double depth, double lidHeight, double splitLid)
        {
            if (lidHeight <= 0) lidHeight = DEFAULT_LID_HEIGHT;
            if (splitLid > depth || splitLid < 0.0) splitLid = 0.0;

            double innerWidth = width - 2 * THICKNESS;
            double innerDepth = depth - 2 * THICKNESS;
            double innerHeight = height - THICKNESS;       // open top, bottom panel sits inside
            double innerLidHeight = lidHeight - THICKNESS; // open bottom, top panel sits inside

            return new Layout(
                    width, height, depth, lidHeight, splitLid,
                    innerWidth, innerDepth, innerHeight, innerLidHeight);
        }

        public boolean hasSplit() { return splitLid > 0.0; }
    }

    /**
     * Finger-joint teeth along one straight edge of length {@code length}.
     * Same rule as FlexBox: an odd number of equal pieces, tooth first and last.
     */
    public static List<double[]> teeth(double length, double toothWidth)
    {
        List<double[]> teeth = new ArrayList<>();
        if (toothWidth <= 0.0) toothWidth = 2.0 * THICKNESS;
        int count = (int) Math.round(length / (2.0 * toothWidth));
        if (count < 1) return teeth;

        int pieces = 2 * count - 1;
        double piece = length / pieces;
        for (int i = 0; i < pieces; i += 2) {
            teeth.add(new double[] { i * piece, (i + 1) * piece });
        }
        return teeth;
    }

    // ------------------------------------------------------------------------------------------------
    // walls & plates
    // ------------------------------------------------------------------------------------------------

    /**
     * Front or back wall (innerWidth x wallHeight).
     * Top edge is plain ("FFeF") or has hinge mounting slots ("FFuF").
     */
    public static String makeFrontBackWallPath(double x, double y, double innerWidth, double wallHeight, double toothWidth, boolean hasHingeSlots)
    {
        double t = THICKNESS;
        Pen pen = new Pen(x, y, innerWidth, false);

        pen.moveTo(0, 0);

        // TOP EDGE - plain or hinge attachment slots
        if (hasHingeSlots) {
            addHingeSlots(pen, 0, 0, innerWidth, true);
        } else {
            pen.lineTo(innerWidth, 0);
        }

        // RIGHT EDGE - protruding finger joints
        for (double[] tooth : teeth(wallHeight, toothWidth)) {
            pen.lineTo(innerWidth, tooth[0]);
            pen.lineTo(innerWidth + t, tooth[0]);
            pen.lineTo(innerWidth + t, tooth[1]);
            pen.lineTo(innerWidth, tooth[1]);
        }
        pen.lineTo(innerWidth, wallHeight);

        // BOTTOM EDGE - protruding finger joints into bottom/top plate
        for (double[] tooth : teeth(innerWidth, toothWidth)) {
            pen.lineTo(innerWidth - tooth[0], wallHeight);
            pen.lineTo(innerWidth - tooth[0], wallHeight + t);
            pen.lineTo(innerWidth - tooth[1], wallHeight + t);
            pen.lineTo(innerWidth - tooth[1], wallHeight);
        }
        pen.lineTo(0, wallHeight);

        // LEFT EDGE - protruding finger joints
        for (double[] tooth : teeth(wallHeight, toothWidth)) {
            pen.lineTo(0, wallHeight - tooth[0]);
            pen.lineTo(-t, wallHeight - tooth[0]);
            pen.lineTo(-t, wallHeight - tooth[1]);
            pen.lineTo(0, wallHeight - tooth[1]);
        }
        pen.lineTo(0, 0);

        return pen.close();
    }

    /**
     * Side wall (depth x wallHeight).
     * Left/right edges have recessed slots to receive the front/back wall teeth;
     * bottom edge has protruding teeth into the bottom/top plate.
     */
    public static String makeSideWallPath(double x, double y, double depth, double wallHeight, double toothWidth)
    {
        double t = THICKNESS;
        Pen pen = new Pen(x, y, depth, false);

        pen.moveTo(0, 0);
        pen.lineTo(depth, 0); // top meeting edge is plain

        // RIGHT EDGE - recessed slots
        for (double[] tooth : teeth(wallHeight, toothWidth)) {
            pen.lineTo(depth, tooth[0]);
            pen.lineTo(depth - t, tooth[0]);
            pen.lineTo(depth - t, tooth[1]);
            pen.lineTo(depth, tooth[1]);
        }
        pen.lineTo(depth, wallHeight);

        // BOTTOM EDGE - protruding teeth
        for (double[] tooth : teeth(depth, toothWidth)) {
            pen.lineTo(depth - tooth[0], wallHeight);
            pen.lineTo(depth - tooth[0], wallHeight + t);
            pen.lineTo(depth - tooth[1], wallHeight + t);
            pen.lineTo(depth - tooth[1], wallHeight);
        }
        pen.lineTo(0, wallHeight);

        // LEFT EDGE - recessed slots
        for (double[] tooth : teeth(wallHeight, toothWidth)) {
            pen.lineTo(0, wallHeight - tooth[0]);
            pen.lineTo(t, wallHeight - tooth[0]);
            pen.lineTo(t, wallHeight - tooth[1]);
            pen.lineTo(0, wallHeight - tooth[1]);
        }
        pen.lineTo(0, 0);

        return pen.close();
    }

    /**
     * Bottom or lid plate (innerWidth x depth) with recessed slots on finger-jointed edges.
     */
    public static String makePlatePath(double x, double y, double innerWidth, double depth, double toothWidth, boolean openTopEdge, boolean openBottomEdge)
    {
        double t = THICKNESS;
        Pen pen = new Pen(x, y, innerWidth, false);

        pen.moveTo(0, 0);

        // TOP EDGE
        if (openTopEdge) {
            pen.lineTo(innerWidth, 0);
        } else {
            for (double[] tooth : teeth(innerWidth, toothWidth)) {
                pen.lineTo(tooth[0], 0);
                pen.lineTo(tooth[0], t);
                pen.lineTo(tooth[1], t);
                pen.lineTo(tooth[1], 0);
            }
            pen.lineTo(innerWidth, 0);
        }

        // RIGHT EDGE
        for (double[] tooth : teeth(depth, toothWidth)) {
            pen.lineTo(innerWidth, tooth[0]);
            pen.lineTo(innerWidth - t, tooth[0]);
            pen.lineTo(innerWidth - t, tooth[1]);
            pen.lineTo(innerWidth, tooth[1]);
        }
        pen.lineTo(innerWidth, depth);

        // BOTTOM EDGE
        if (openBottomEdge) {
            pen.lineTo(0, depth);
        } else {
            for (double[] tooth : teeth(innerWidth, toothWidth)) {
                pen.lineTo(innerWidth - tooth[0], depth);
                pen.lineTo(innerWidth - tooth[0], depth - t);
                pen.lineTo(innerWidth - tooth[1], depth - t);
                pen.lineTo(innerWidth - tooth[1], depth);
            }
            pen.lineTo(0, depth);
        }

        // LEFT EDGE
        for (double[] tooth : teeth(depth, toothWidth)) {
            pen.lineTo(0, depth - tooth[0]);
            pen.lineTo(t, depth - tooth[0]);
            pen.lineTo(t, depth - tooth[1]);
            pen.lineTo(0, depth - tooth[1]);
        }
        pen.lineTo(0, 0);

        return pen.close();
    }

    // ------------------------------------------------------------------------------------------------
    // cabinet hinge knuckles & axle holes (replaces boxes.py edges['u'].parts())
    // ------------------------------------------------------------------------------------------------

    private static void addHingeSlots(Pen pen, double startX, double y, double width, boolean topEdge)
    {
        double segWidth = width / HINGE_SEGMENTS;
        double dir = topEdge ? 1.0 : -1.0;

        for (int i = 0; i < HINGE_SEGMENTS; i++) {
            double x0 = startX + i * segWidth;
            double x1 = x0 + segWidth;
            if (i % 2 == 1) {
                pen.lineTo(x0, y);
                pen.lineTo(x0, y + dir * THICKNESS);
                pen.lineTo(x1, y + dir * THICKNESS);
                pen.lineTo(x1, y);
            } 
            else 
            {
                pen.lineTo(x1, y);
            }
        }
    }
/**
* Generates one internal hinge bracket part (equivalent to boxes.py edges['u'].parts()),
* featuring a rounded knuckle end and a circular cutout for the metal nail/pin axle.
*/
public static String makeHingeBracketPart(double x, double y, double armLength)
{
    double r = HINGE_OUTER_RADIUS;
    double pinR = PIN_DIAMETER / 2.0;
    Pen pen = new Pen(x, y, armLength + r, false);
    pen.moveTo(0, 0);
    pen.lineTo(armLength, 0);
    pen.arcTo(r, armLength + r, r);
    pen.arcTo(r, armLength, 2 * r);
    pen.lineTo(0, 2 * r);
    pen.lineTo(0, 0);
    String outer = pen.close();
    // Axle pin hole centered at (armLength, r)
    Pen hole = new Pen(x + armLength, y + r, PIN_DIAMETER, false);
    hole.moveTo(0, -pinR);
    hole.arcTo(pinR, pinR, 0);
    hole.arcTo(pinR, 0, pinR);
    hole.arcTo(pinR, -pinR, 0);
    hole.arcTo(pinR, 0, -pinR);
    return outer + " " + hole.close();
    }
    
    // put all together
    public static String generateBoxSVG(double width, double height, double depth, double toothWidth, String engraving)
    {
        return generateBoxSVG(width, height, depth, toothWidth, DEFAULT_LID_HEIGHT, 0.0, EngravingPlan.fromText(engraving, LID, FRONT));
    }
    public static String generateBoxSVG(double width, double height, double depth, double toothWidth, EngravingPlan engravings)
    {
        return generateBoxSVG(width, height, depth, toothWidth, DEFAULT_LID_HEIGHT, 0.0, engravings);
    }
    public static String generateBoxSVG(double width, double height, double depth, double toothWidth, double lidHeight, double splitLid, EngravingPlan engravings)
    {
        if (engravings == null) engravings = EngravingPlan.none();
        if (width <= 0 || height <= 0 || depth <= 0 || toothWidth <= 0)
        {
            System.out.println("Error: All values must be positive!");
            return "";
        }
        double t = THICKNESS;
        if (width <= 2 * t + 2 || depth <= 2 * t + 2 || height <= t + 2)
        {
            System.out.println("Error: The box is too small for a hinge box.");
            return "";
        }
        Layout box = Layout.of(width, height, depth, lidHeight, splitLid);
        double iw = box.innerWidth();
        double id = box.innerDepth();
        double ih = box.innerHeight();
        double ilh = box.innerLidHeight();
        double padding = 50;
        double spacing = 50;
        // Row 1: Bottom walls (Front, Back, Left Side, Right Side)
        double r1Y = padding;
        double frontX = padding + t;
        double backX = frontX + iw + t + spacing + t;
        double leftX = backX + iw + t + spacing;
        double rightX = leftX + id + spacing;
        // Row 2: Lid walls (Front, Back, Left Side, Right Side)
        double r2Y = r1Y + ih + t + spacing;
        double lidFrontX = padding + t;
        double lidBackX = lidFrontX + iw + t + spacing + t;
        double lidLeftX = lidBackX + iw + t + spacing;
        double lidRightX = lidLeftX + id + spacing;
        
        // Row 3: Bottom plate, Lid plate(s), and Hinge bracket parts
        double r3Y = r2Y + ilh + t + spacing;
        double bottomPlateX = padding;
        double lidPlateX = bottomPlateX + iw + spacing;
        double hingePartsX = lidPlateX + iw + spacing;
        double totalWidth = Math.max(rightX + id, hingePartsX + 40) + padding;
        double totalHeight = r3Y + id + padding;
        StringBuilder svg = new StringBuilder();
        svg.append("\n");
        svg.append(String.format("\n",
        totalWidth, totalHeight, totalWidth, totalHeight));
        svg.append("  \n");
        
        // Bottom walls
        svg.append(String.format("    \n", makeFrontBackWallPath(frontX, r1Y, iw, ih, toothWidth, box.hasSplit())));
        svg.append(String.format("    \n", makeFrontBackWallPath(backX, r1Y, iw, ih, toothWidth, true)));
        svg.append(String.format("    \n", makeSideWallPath(leftX, r1Y, id, ih, toothWidth)));
        svg.append(String.format("    \n", makeSideWallPath(rightX, r1Y, id, ih, toothWidth)));
        
        // Lid walls
        svg.append(String.format("    \n", makeFrontBackWallPath(lidFrontX, r2Y, iw, ilh, toothWidth, box.hasSplit())));
        svg.append(String.format("    \n", makeFrontBackWallPath(lidBackX, r2Y, iw, ilh, toothWidth, true)));
        svg.append(String.format("    \n", makeSideWallPath(lidLeftX, r2Y, id, ilh, toothWidth)));
        svg.append(String.format("    \n", makeSideWallPath(lidRightX, r2Y, id, ilh, toothWidth)));
        
        // Bottom plate
        svg.append(String.format("    \n", makePlatePath(bottomPlateX, r3Y, iw, id, toothWidth, false, false)));
        
        // Lid plate (single or split)
        if (box.hasSplit()) 
        {
            double s = box.splitLid();
            svg.append(String.format("    \n", makePlatePath(lidPlateX, r3Y, iw, s, toothWidth, false, true)));
            svg.append(String.format("    \n", makePlatePath(lidPlateX, r3Y + s + spacing / 2.0, iw, id - s, toothWidth, true, false)));
        } 
        else 
        {
            svg.append(String.format("    \n", makePlatePath(lidPlateX, r3Y, iw, id, toothWidth, false, false)));
        }
        
        // Hinge bracket parts (4 brackets per hinge set)
        int hingeSets = box.hasSplit() ? 2 : 1;
        double hy = r3Y;
        for (int set = 0; set < hingeSets; set++) 
        {
            for (int i = 0; i < 4; i++) 
            {
                svg.append(String.format("    \n", makeHingeBracketPart(hingePartsX, hy, 12.0)));
                hy += 2 * HINGE_OUTER_RADIUS + 6.0;
            }
        }
        svg.append("  \n");
        // Engravings on selectable panels
        svg.append("  \n");
        appendEngraving(svg, engravings, FRONT, new Bounds(frontX, r1Y, iw, ih));
        appendEngraving(svg, engravings, BACK, new Bounds(backX, r1Y, iw, ih));
        appendEngraving(svg, engravings, LEFT_SIDE, new Bounds(leftX, r1Y, id, ih));
        appendEngraving(svg, engravings, RIGHT_SIDE, new Bounds(rightX, r1Y, id, ih));
        appendEngraving(svg, engravings, LID, new Bounds(lidPlateX, r3Y, iw, box.hasSplit() ? box.splitLid() : id));
        svg.append("  \n");
        svg.append("\n");
        return svg.toString();
    }
    private static void appendEngraving(StringBuilder svg, EngravingPlan engravings, String panel, Bounds bounds)
    {
        String rendered = engravings.render(panel, bounds);
        if (rendered != null && !rendered.isEmpty()) 
        {
            svg.append("    ").append(rendered).append("\n");
        }
    }

    private static class Pen
    {
        private final double originX;
        private final double originY;
        private final double width;
        private final boolean mirror;
        private final StringBuilder path = new StringBuilder();

        Pen(double originX, double originY, double width, boolean mirror)
        {
            this.originX = originX;
            this.originY = originY;
            this.width = width;
            this.mirror = mirror;
        }

        private double tx(double x) { return originX + (mirror ? width - x : x); }
        private double ty(double y) { return originY + y; }

        void moveTo(double x, double y)
        {
            path.append(String.format("M %.3f %.3f ", tx(x), ty(y)));
        }

        void lineTo(double x, double y)
        {
            path.append(String.format("L %.3f %.3f ", tx(x), ty(y)));
        }

        void arcTo(double r, double x, double y)
        {
            int sweep = mirror ? 1 : 0;
            path.append(String.format("A %.3f %.3f 0 0 %d %.3f %.3f ", r, r, sweep, tx(x), ty(y)));
        }

        String close()
        {
            return path.append("Z").toString();
        }
    }

}