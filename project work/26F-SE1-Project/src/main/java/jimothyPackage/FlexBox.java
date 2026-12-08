/*

FlexBox.java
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

/**
 * Makes a box with rounded corners: two side panels and one long wall strip whose rows of short
 * cuts (a living hinge) let it bend around them, like the FlexBox on boxes.py.
 */
public class FlexBox
{
    // panels that can be engraved (names used by the engraving menu and --on)
    public static final String LID = "lid";
    public static final String FRONT = "front";
    public static final String RIGHT_SIDE = "right side";
    public static final String LEFT_SIDE = "left side";
    public static final List<String> ENGRAVABLE_PANELS = List.of(LID, FRONT, RIGHT_SIDE, LEFT_SIDE);

    // material, corner and latch defaults (mm)
    // corner radius: 5 x thickness. boxes.py's fixed 15 mm is 5 x its usual 3 mm sheet; on 6 mm plywood
    // 15 mm was too tight and the hinge snapped, so it scales with the wood like the hinge cuts do.
    // Still capped by the box size (see Layout.of).
    public static double defaultRadius() { return 5.0 * Material.thickness(); }
    // length of the latch flap: boxes.py's 8 x 3 mm. A fixed size, not 8 x thickness, because on 6 mm
    // plywood 48 mm of latch left no room on the front for the bigger corners the hinge needs.
    public static final double LATCH_SIZE = 24.0;
    public static double latchSize() { return LATCH_SIZE; }

    // shortest straight bit the corners may leave on an edge with teeth (front, bottom, back):
    // always room for at least one tooth, so the strip is held there
    public static double minStraight() { return 2 * Material.thickness(); }

    // living hinge (boxes.py defaults: 0.5, 1 and 5 x thickness)
    public static double flexDistance() { return 0.5 * Material.thickness(); }  // gap between rows of hinge cuts
    public static double flexConnection() { return 1.0 * Material.thickness(); }  // uncut bridge between cuts in a row
    public static double flexCut() { return 5.0 * Material.thickness(); }  // longest a single hinge cut gets

    /**
     * All the sizes that the side panels and the strip have to agree on.
     * Worked out once from the box size so both are made from the same numbers.
     *
     * width  - outside width of the box (left to right) = width of the wall strip
     * height - outside height, depth - outside depth (front to back)
     * The side panels sit inside the strip, so they are 2 x THICKNESS smaller than the outside.
     */
    public record Layout(double width, double sideDepth, double sideHeight, double radius, double latch)
    {
        public static Layout of(double width, double height, double depth, double radius)
        {
            double sideDepth = depth - 2 * Material.thickness();
            double sideHeight = height - 2 * Material.thickness();
            if (radius <= 0) radius = defaultRadius();

            // the latch can never take more than a third of the front
            double latch = Math.min(latchSize(), sideHeight / 3.0);
            // the corners have to fit: two per side, the front also has to hold the latch, and the
            // front and bottom keep at least minStraight() for their teeth
            double r = Math.min(radius, Math.min((sideDepth - minStraight()) / 2.0,
                                                 (sideHeight - latch - minStraight()) / 2.0));
            r = Math.max(0.0, r);
            return new Layout(width, sideDepth, sideHeight, r, latch);
        }

        public double corner() { return Math.PI * radius / 2.0; }           // strip length that bends round one corner
        public double front()  { return sideHeight - 2 * radius - latch; }   // joined part of the front
        public double bottom() { return sideDepth - 2 * radius; }
        public double back()   { return sideHeight - 2 * radius; }
        public double lid()    { return sideDepth - 2 * radius; }

        // where each part starts along the strip (0 = the end just under the latch)
        public double frontStart()   { return 0; }
        public double corner1Start() { return front(); }
        public double bottomStart()  { return corner1Start() + corner(); }
        public double corner2Start() { return bottomStart() + bottom(); }
        public double backStart()    { return corner2Start() + corner(); }
        public double corner3Start() { return backStart() + back(); }
        public double lidStart()     { return corner3Start() + corner(); }
        public double corner4Start() { return lidStart() + lid(); }
        public double latchStart()   { return corner4Start() + corner(); }
        public double stripLength()  { return latchStart() + latch; }

        public double[] cornerStarts() { return new double[] { corner1Start(), corner2Start(), corner3Start(), corner4Start() }; }
    }

    /**
     * The teeth along one straight edge of length {@code length}, as {start, end} pairs measured from the start
     * of the edge. Same rule as the other boxes: an odd number of equal pieces, tooth first and last.
     * The side panels and the strip both use this, so the teeth always line up with the slots.
     * Returns no teeth if the edge is too short for one.
     */
    public static List<double[]> teeth(double length, double toothWidth)
    {
        List<double[]> teeth = new ArrayList<>();
        if (toothWidth <= 0.0) toothWidth = 2.0;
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
    // side panels
    // ------------------------------------------------------------------------------------------------

    /**
     * One side panel: a rounded rectangle sideDepth x sideHeight with its top-left at (x, y).
     * Front is on the left. Teeth stick out THICKNESS on the front, bottom and back; the lid edge is plain;
     * the top of the front has the latch bump.
     * mirror = true flips it left to right (front on the right) for the other side of the box.
     */
    public static String makeSidePanelPath(double x, double y, Layout box, double toothWidth, boolean mirror)
    {
        double t = Material.thickness();
        double r = box.radius();
        double d = box.sideDepth();
        double h = box.sideHeight();
        Pen pen = new Pen(x, y, d, mirror);

        // start on the front, just under the latch, going down
        double frontTop = r + box.latch();
        pen.moveTo(0, frontTop);

        // FRONT - teeth stick out to the left
        for (double[] tooth : teeth(box.front(), toothWidth)) {
            pen.lineTo(0, frontTop + tooth[0]);
            pen.lineTo(-t, frontTop + tooth[0]);
            pen.lineTo(-t, frontTop + tooth[1]);
            pen.lineTo(0, frontTop + tooth[1]);
        }
        pen.lineTo(0, h - r);
        pen.arcTo(r, r, h);

        // BOTTOM - teeth stick out downwards
        for (double[] tooth : teeth(box.bottom(), toothWidth)) {
            pen.lineTo(r + tooth[0], h);
            pen.lineTo(r + tooth[0], h + t);
            pen.lineTo(r + tooth[1], h + t);
            pen.lineTo(r + tooth[1], h);
        }
        pen.lineTo(d - r, h);
        pen.arcTo(r, d, h - r);

        // BACK - teeth stick out to the right, going up
        for (double[] tooth : teeth(box.back(), toothWidth)) {
            pen.lineTo(d, h - r - tooth[0]);
            pen.lineTo(d + t, h - r - tooth[0]);
            pen.lineTo(d + t, h - r - tooth[1]);
            pen.lineTo(d, h - r - tooth[1]);
        }
        pen.lineTo(d, r);
        pen.arcTo(r, d - r, 0);

        // LID - plain, so the lid can lift off
        pen.lineTo(r, 0);
        pen.arcTo(r, 0, r);

        // LATCH - a bump on the half next to the corner; the flap's notch clicks over it
        pen.lineTo(-t, r);
        pen.lineTo(-t, r + box.latch() / 2.0);
        pen.lineTo(0, r + box.latch() / 2.0);
        pen.lineTo(0, frontTop);

        return pen.close();
    }

    // ------------------------------------------------------------------------------------------------
    // wall strip
    // ------------------------------------------------------------------------------------------------

    /**
     * Where the strip has slots, as {start, end} pairs along its length. The same slots are cut into both
     * long edges, THICKNESS deep (the side panels sit in that band).
     * One slot per side-panel tooth on the front, bottom and back, plus the latch notch.
     */
    public static List<double[]> stripSlots(Layout box, double toothWidth)
    {
        List<double[]> slots = new ArrayList<>();
        addSlots(slots, box.frontStart(), teeth(box.front(), toothWidth));
        addSlots(slots, box.bottomStart(), teeth(box.bottom(), toothWidth));
        addSlots(slots, box.backStart(), teeth(box.back(), toothWidth));
        // latch notch: the half of the flap next to the corner, matching the bump on the side panels
        slots.add(new double[] { box.latchStart(), box.latchStart() + box.latch() / 2.0 });
        return slots;
    }

    private static void addSlots(List<double[]> slots, double offset, List<double[]> teeth)
    {
        for (double[] tooth : teeth) {
            slots.add(new double[] { offset + tooth[0], offset + tooth[1] });
        }
    }

    /**
     * Outline of the wall strip: stripLength long (left to right), width tall, top-left at (x, y),
     * with the slots cut into the top and bottom edges.
     */
    public static String makeStripOutlinePath(double x, double y, Layout box, double toothWidth)
    {
        double t = Material.thickness();
        double length = box.stripLength();
        double w = box.width();
        List<double[]> slots = stripSlots(box, toothWidth);
        List<double[]> points = new ArrayList<>();

        // top edge, left to right, slots dip down
        points.add(new double[] { x, y });
        for (double[] slot : slots) {
            points.add(new double[] { x + slot[0], y });
            points.add(new double[] { x + slot[0], y + t });
            points.add(new double[] { x + slot[1], y + t });
            points.add(new double[] { x + slot[1], y });
        }
        points.add(new double[] { x + length, y });

        // bottom edge, right to left, slots go up
        points.add(new double[] { x + length, y + w });
        for (int i = slots.size() - 1; i >= 0; i--) {
            double[] slot = slots.get(i);
            points.add(new double[] { x + slot[1], y + w });
            points.add(new double[] { x + slot[1], y + w - t });
            points.add(new double[] { x + slot[0], y + w - t });
            points.add(new double[] { x + slot[0], y + w });
        }
        points.add(new double[] { x, y + w });

        // a slot right at the end of the strip would otherwise leave doubled lines there
        points = simplify(points);

        StringBuilder path = new StringBuilder();
        for (int i = 0; i < points.size(); i++) {
            path.append(String.format("%s %.3f %.3f ", i == 0 ? "M" : "L", points.get(i)[0], points.get(i)[1]));
        }
        path.append("Z");
        return path.toString();
    }

    /**
     * Living-hinge cuts for the four corners of the strip (strip top-left at (x, y)).
     * Rows of cuts across the strip, FLEX_DISTANCE apart. Rows take turns:
     *  - even rows: cuts with a bridge at each edge and between cuts
     *  - odd rows:  run out to both edges, with bridges in the middle of the even rows' cuts
     * so the wood zig-zags and can bend.
     */
    public static String makeLivingHingePath(double x, double y, Layout box)
    {
        StringBuilder path = new StringBuilder();
        double w = box.width();
        double c = flexConnection();

        // even-row cuts, spread evenly across the strip
        int cuts = (int) Math.max(1, Math.ceil((w - c) / (flexCut() + c)));
        double cutLength = (w - (cuts + 1) * c) / cuts;
        if (cutLength <= 0) return "";

        for (double start : box.cornerStarts()) {
            int row = 0;
            for (double s = start + flexDistance() / 2.0; s < start + box.corner(); s += flexDistance(), row++) {
                double px = x + s;
                if (row % 2 == 0) {
                    for (int i = 0; i < cuts; i++) {
                        double top = c + i * (cutLength + c);
                        line(path, px, y + top, y + top + cutLength);
                    }
                } else {
                    double from = 0;
                    for (int i = 0; i < cuts; i++) {
                        double middle = c + i * (cutLength + c) + cutLength / 2.0;
                        line(path, px, y + from, y + middle - c / 2.0);
                        from = middle + c / 2.0;
                    }
                    line(path, px, y + from, y + w);
                }
            }
        }
        return path.toString().trim();
    }

    private static void line(StringBuilder path, double x, double y1, double y2)
    {
        path.append(String.format("M %.3f %.3f L %.3f %.3f ", x, y1, x, y2));
    }

    /**
     * Drops repeated points and points in the middle of a straight line, treating the outline as a loop.
     * Also removes "there and back" spikes, which have no width and would only make the laser cut twice.
     */
    static List<double[]> simplify(List<double[]> points)
    {
        List<double[]> result = new ArrayList<>(points);
        boolean changed = true;
        while (changed && result.size() > 3) {
            changed = false;
            for (int i = 0; i < result.size() && result.size() > 3; i++) {
                double[] prev = result.get((i - 1 + result.size()) % result.size());
                double[] here = result.get(i);
                double[] next = result.get((i + 1) % result.size());
                double cross = (here[0] - prev[0]) * (next[1] - prev[1]) - (here[1] - prev[1]) * (next[0] - prev[0]);
                if (Math.abs(cross) < 1e-9) {
                    result.remove(i);
                    changed = true;
                    i--;
                }
            }
        }
        return result;
    }

    // whole sheet

    // generates the SVG of the box, engraving the text (if any) on the lid and the front
    public static String generateBoxSVG(double width, double height, double depth, double toothWidth, String engraving)
    {
        return generateBoxSVG(width, height, depth, toothWidth, defaultRadius(), EngravingPlan.fromText(engraving, LID, FRONT));
    }

    // generates the SVG of the box with the default corner radius
    public static String generateBoxSVG(double width, double height, double depth, double toothWidth, EngravingPlan engravings)
    {
        return generateBoxSVG(width, height, depth, toothWidth, defaultRadius(), engravings);
    }

    // generates the SVG of the box, engraving whatever the plan puts on each panel
    public static String generateBoxSVG(double width, double height, double depth, double toothWidth, double radius, EngravingPlan engravings)
    {
        if (engravings == null) engravings = EngravingPlan.none();

        if (width <= 0 || height <= 0 || depth <= 0 || toothWidth <= 0)
        {
            System.out.println("Error: All values must be positive!");
            return "";
        }

        double t = Material.thickness();
        if (depth <= 2 * t + 2 || height <= 2 * t + 2)
        {
            System.out.println("Error: The box is too small for a flex box (height and depth must be over " + (2 * t + 2) + " mm).");
            return "";
        }

        Layout box = Layout.of(width, height, depth, radius);
        double d = box.sideDepth();
        double h = box.sideHeight();

        StringBuilder svg = new StringBuilder();
        double padding = 50;
        double spacing = 50;

        // row 1: the two side panels (their teeth and latch bump stick out THICKNESS)
        double rightX = padding + t;
        double rightY = padding;
        double leftX = rightX + d + t + spacing + t;
        double leftY = padding;

        // row 2: the wall strip
        double stripX = padding;
        double stripY = padding + h + t + spacing;

        double totalWidth = Math.max(leftX + d + t, stripX + box.stripLength()) + padding;
        double totalHeight = stripY + box.width() + padding;

        // SVG header
        svg.append("<?xml version='1.0' encoding='UTF-8'?>\n");
        svg.append(String.format("<svg width='%.0fmm' height='%.0fmm' viewBox='0 0 %.0f %.0f' ", totalWidth, totalHeight, totalWidth, totalHeight));
        svg.append("preserveAspectRatio='xMidYMid meet' ");
        svg.append("xmlns='http://www.w3.org/2000/svg'>\n");

        svg.append("<style>\n");
        svg.append("  .cut { fill: none; stroke: black; stroke-width: 0.2; }\n");
        svg.append("  .label { font-size: 12px; font-family: Arial, sans-serif; fill: #333; }\n");
        svg.append("</style>\n");

        // Side (right) - seen from outside, the front is on the left
        svg.append("<path d='").append(makeSidePanelPath(rightX, rightY, box, toothWidth, false)).append("' class='cut' />\n");
        svg.append(String.format("<text x='%.1f' y='%.1f' class='label' text-anchor='middle'>Side (Right)</text>\n",
                                rightX + d/2, rightY - 10));
        svg.append(engravings.render(RIGHT_SIDE, new Bounds(rightX, rightY, d, h).inset(box.radius() * 0.3)));

        // Side (left) - mirror image
        svg.append("<path d='").append(makeSidePanelPath(leftX, leftY, box, toothWidth, true)).append("' class='cut' />\n");
        svg.append(String.format("<text x='%.1f' y='%.1f' class='label' text-anchor='middle'>Side (Left)</text>\n",
                                leftX + d/2, leftY - 10));
        svg.append(engravings.render(LEFT_SIDE, new Bounds(leftX, leftY, d, h).inset(box.radius() * 0.3)));

        // Wall strip with the living hinges
        svg.append("<path d='").append(makeStripOutlinePath(stripX, stripY, box, toothWidth)).append("' class='cut' />\n");
        String hinges = makeLivingHingePath(stripX, stripY, box);
        if (!hinges.isEmpty()) {
            svg.append("<path d='").append(hinges).append("' class='cut' />\n");
        }
        svg.append(String.format("<text x='%.1f' y='%.1f' class='label' text-anchor='middle'>Wall (wraps around)</text>\n",
                                stripX + box.stripLength()/2, stripY - 10));

        // the strip runs front-to-back over the lid and top-to-bottom down the front,
        // so turn those engravings a quarter turn to read the right way up on the finished box
        svg.append(renderTurned(engravings, LID, new Bounds(stripX + box.lidStart(), stripY, box.lid(), box.width()).inset(t)));
        // the front only keeps clear of the slots along the strip's edges, not of the hinge: with corners big
        // enough to bend 6 mm plywood, a small box's flat front is only minStraight() long. The engraving
        // code takes PANEL_MARGIN_MM off every side, so the area is that much longer along the strip:
        // what's left is exactly the flat front, and the margin across the strip keeps it off the slots.
        double m = engraving.EngraveStyle.PANEL_MARGIN_MM;
        svg.append(renderTurned(engravings, FRONT, new Bounds(stripX + box.frontStart() - m, stripY, box.front() + 2 * m, box.width())));

        svg.append("</svg>");
        return svg.toString();
    }

    // renders a panel's engravings into the area turned 90 degrees anticlockwise
    static String renderTurned(EngravingPlan engravings, String panel, Bounds area)
    {
        double cx = area.centerX();
        double cy = area.centerY();
        Bounds upright = new Bounds(cx - area.height() / 2.0, cy - area.width() / 2.0, area.height(), area.width());
        String inner = engravings.render(panel, upright);
        if (inner.isEmpty()) return "";
        return String.format("<g transform='rotate(-90 %.3f %.3f)'>\n", cx, cy) + inner + "</g>\n";
    }

    /**
     * Writes path commands in panel coordinates (0,0 = the panel's top-left) and moves them onto the sheet,
     * optionally mirrored left to right. Mirroring also flips which way the arcs turn.
     */
    private static class Pen
    {
        private final double originX, originY, panelWidth;
        private final boolean mirror;
        private final StringBuilder path = new StringBuilder();

        Pen(double originX, double originY, double panelWidth, boolean mirror)
        {
            this.originX = originX;
            this.originY = originY;
            this.panelWidth = panelWidth;
            this.mirror = mirror;
        }

        private double sheetX(double px) { return originX + (mirror ? panelWidth - px : px); }
        private double sheetY(double py) { return originY + py; }

        void moveTo(double px, double py) { path.append(String.format("M %.3f %.3f ", sheetX(px), sheetY(py))); }
        void lineTo(double px, double py) { path.append(String.format("L %.3f %.3f ", sheetX(px), sheetY(py))); }

        // quarter-circle corner; the panel is drawn anticlockwise, so the arcs turn anticlockwise (sweep 0)
        void arcTo(double radius, double px, double py)
        {
            if (radius <= 0) { lineTo(px, py); return; }
            path.append(String.format("A %.3f %.3f 0 0 %d %.3f %.3f ", radius, radius, mirror ? 1 : 0, sheetX(px), sheetY(py)));
        }

        String close() { return path.append("Z").toString(); }
    }
}
