/*

SimpleBoxTest.java
tests the simple box type

Sarah Rawls - smr23a
Akram Idriss - ami22a
Isaac England - ile22a

*/
package jimothypackage;

import static org.junit.Assert.*;

import java.awt.geom.Rectangle2D;

import engraving.Bounds;
import engraving.EngravingPlan;
import engraving.SvgAssert;
import org.junit.Test;

public class SimpleBoxTest {

    /**
     * Non-positive inputs are clamped inside the panel methods:
     * toothWidth <= 0 becomes 2.0, and width/height <= 0 become 1.0.
     * So a bad value should produce exactly the same path as the clamped value.
     */
    @Test
    public void frontPanelClampsInvalidInputs() {
        String badTooth  = SimpleBox.makeFrontPanelPath(0, 0, 100, 60, 0);
        String goodTooth = SimpleBox.makeFrontPanelPath(0, 0, 100, 60, 2.0);
        assertEquals(goodTooth, badTooth);

        String badWidth  = SimpleBox.makeFrontPanelPath(0, 0, -5, 60, 5);
        String goodWidth = SimpleBox.makeFrontPanelPath(0, 0, 1.0, 60, 5);
        assertEquals(goodWidth, badWidth);

        assertTrue(badTooth.startsWith("M 0.000 0.000 "));
        assertTrue(badTooth.endsWith("Z"));
    }

    /**
     * A monogram should be engraved twice (top panel + back panel), trimmed of
     * surrounding whitespace. A blank monogram should add nothing.
     * The letters are cut as outlines; data-text keeps the words for the preview.
     */
    @Test
    public void generateBoxSvgHandlesMonogram() {
        String withName = SimpleBox.generateBoxSVG(100, 60, 80, 5, "  JDE  ");
        String blank    = SimpleBox.generateBoxSVG(100, 60, 80, 5, "   ");

        assertTrue(withName.startsWith("<?xml"));
        assertTrue(withName.endsWith("</svg>"));

        int count = withName.split("data-text='JDE'", -1).length - 1;
        assertEquals("Monogram should appear on top and back panels", 2, count);
        assertFalse(withName.contains("data-text='  JDE  '"));

        assertEquals(0, SvgAssert.countEngravings(blank));
    }

    /**
     * Front and side panels mate at the corners and must not both claim them.
     * Both are given their OUTER size and stay inside it (x = 0 .. 100), but
     * they are opposites: the front's body is full width, so it starts at the
     * corner (x = 0) and its teeth cut T INTO it; the side's body is 100 - 2T,
     * so it starts at x = T and its teeth stick OUT to x = 0 and x = 100.
     */
    @Test
    public void frontAndSidePanelsHaveOppositeVerticalTeeth() {
        String front = SimpleBox.makeFrontPanelPath(0, 0, 100, 60, 5);
        String side  = SimpleBox.makeSidePanelPath(0, 0, 100, 60, 5);

        assertTrue(front.startsWith("M 0.000 0.000 "));
        assertTrue(side.startsWith(String.format("M %.3f 0.000 ", T)));

        double[] frontX = xRange(front);
        double[] sideX  = xRange(side);
        assertEquals(0.0, frontX[0], 1e-9);
        assertEquals(100.0, frontX[1], 1e-9);
        assertEquals("side teeth reach the outer edge, no further", 0.0, sideX[0], 1e-9);
        assertEquals("side teeth reach the outer edge, no further", 100.0, sideX[1], 1e-9);
    }

    /**
     * The joints have to line up, not just the outlines. For a 100 x 80 box
     * with 5 mm teeth, the slots along the front's top edge must sit at the
     * same x as the top panel's teeth along its top edge, and the slots along
     * the side's top edge at the same positions as the top panel's teeth along
     * its right edge (both measured from the box's outer corner).
     */
    @Test
    public void topPanelTeethLineUpWithFrontAndSideSlots() {
        String front = SimpleBox.makeFrontPanelPath(0, 0, 100, 60, 5);
        String side  = SimpleBox.makeSidePanelPath(0, 0, 80, 60, 5);
        String top   = SimpleBox.makeTopPanelPath(0, 0, 100, 80, 5);

        // front's top edge: H moves until it reaches the far corner
        java.util.List<Double> frontSlots = movesUntil(front, 'H', 100.0);
        frontSlots.remove(frontSlots.size() - 1);
        // top's top edge: H moves until it reaches the body's far edge
        java.util.List<Double> topTeeth = movesUntil(top, 'H', 100.0 - T);
        topTeeth.remove(topTeeth.size() - 1);
        assertEquals(frontSlots, topTeeth);

        // side's top edge: H moves until it reaches its body's far edge
        java.util.List<Double> sideSlots = movesUntil(side, 'H', 80.0 - T);
        sideSlots.remove(sideSlots.size() - 1);
        // top's right edge: the V moves after the top edge, up to the body's bottom edge
        String rightEdge = top.substring(top.indexOf(String.format("H %.3f V", 100.0 - T)));
        java.util.List<Double> topRight = movesUntil(rightEdge, 'V', 80.0 - T);
        topRight.remove(topRight.size() - 1);
        assertEquals(sideSlots, topRight);
    }

    /** min and max x of every M/H move in a path */
    private static double[] xRange(String path) {
        double lo = Double.MAX_VALUE, hi = -Double.MAX_VALUE;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("[MH] (-?[\\d.]+)").matcher(path);
        while (m.find()) {
            double v = Double.parseDouble(m.group(1));
            lo = Math.min(lo, v);
            hi = Math.max(hi, v);
        }
        return new double[] { lo, hi };
    }

    /** values of each `cmd` move, in order, up to and including the first one equal to stop */
    private static java.util.List<Double> movesUntil(String path, char cmd, double stop) {
        java.util.List<Double> out = new java.util.ArrayList<>();
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(cmd + " (-?[\\d.]+)").matcher(path);
        while (m.find()) {
            double v = Double.parseDouble(m.group(1));
            out.add(v);
            if (Math.abs(v - stop) < 1e-6) break;
        }
        return out;
    }

    private static final double T = Material.thickness();

    /** "H 94.000 " for 94: a horizontal move in a path. */
    private static String h(double x) { return String.format("H %.3f ", x); }

    /** "V 86.000 " for 86: a vertical move in a path. */
    private static String v(double y) { return String.format("V %.3f ", y); }

    private static int count(String path, String move) { return path.split(java.util.regex.Pattern.quote(move), -1).length - 1; }

    /**
     * The bottom panel is a plain rectangle with a 6 mm brim on every side,
     * plus one closed slot per tooth. Slots start at the walls' inside faces,
     * so each end keeps a 2 * toothWidth + T corner. For 100 x 80 with 5 mm teeth:
     *   width  edges: (100 - 32) / 10 = 6.8, rounded to 7 slots each
     *   depth  edges: ( 80 - 32) / 10 = 4.8, rounded to 5 slots each
     * so 7 + 5 + 7 + 5 = 24 slots, each closed with its own Z.
     */
    @Test
    public void bottomPanelHasBrimAndOneSlotPerTooth() {
        String bottom = SimpleBox.makeBottomPanelPath(10, 10, 100, 80, 5);

        assertTrue(bottom.startsWith(
                "M 4.000 4.000 H 116.000 V 96.000 H 4.000 V 4.000 "));

        int slots = bottom.split("Z", -1).length - 1;
        assertEquals("One slot per tooth on all four edges", 24, slots);
    }

    /**
     * Every bottom slot is Material.fitClearance() longer and wider than the tab that goes
     * in it, half on each side, so the walls slide in even when the plywood is a little
     * thicker than nominal. Checked against the front panel's real bottom tabs: for a
     * 100 x 80 box, the front's tabs hang below its bottom edge (y = 60 .. 60 + T), and
     * the bottom's front row of slots must be each tab grown by half the clearance all round.
     */
    @Test
    public void bottomSlotsHaveFitClearanceAroundTheFrontTabs() {
        double c = Material.fitClearance();
        String front = SimpleBox.makeFrontPanelPath(0, 0, 100, 60, 5);
        String bottom = SimpleBox.makeBottomPanelPath(0, 0, 100, 80, 5);

        // the front's bottom tabs: horizontal runs along y = 60 + T, as [left, right]
        java.util.List<double[]> tabs = new java.util.ArrayList<>();
        double x = 0, y = 0;
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("([MHV]) (-?[\\d.]+)(?: (-?[\\d.]+))?").matcher(front);
        while (m.find()) {
            double px = x;
            switch (m.group(1)) {
                case "M" -> { x = Double.parseDouble(m.group(2)); y = Double.parseDouble(m.group(3)); }
                case "H" -> x = Double.parseDouble(m.group(2));
                default  -> y = Double.parseDouble(m.group(2));
            }
            if (m.group(1).equals("H") && Math.abs(y - (60 + T)) < 1e-6) {
                tabs.add(new double[] { Math.min(px, x), Math.max(px, x) });
            }
        }
        tabs.sort((a, b) -> Double.compare(a[0], b[0]));

        // the bottom's front row of slots: the closed paths that start near y = 0
        java.util.List<double[]> row = new java.util.ArrayList<>();
        for (String part : bottom.split("(?=M )")) {
            double[] b = xyBounds(part);
            if (part.contains("Z") && Math.abs(b[1] - (-c / 2)) < 1e-3) row.add(b);
        }
        row.sort((a, b) -> Double.compare(a[0], b[0]));

        assertEquals("one slot per front tab", tabs.size(), row.size());
        for (int i = 0; i < tabs.size(); i++) {
            double[] tab = tabs.get(i), slot = row.get(i);
            assertEquals(tab[0] - c / 2, slot[0], 1e-3);
            assertEquals(tab[1] + c / 2, slot[2], 1e-3);
            assertEquals(-c / 2, slot[1], 1e-3);       // the wall's outer face, less half the clearance
            assertEquals(T + c / 2, slot[3], 1e-3);    // the wall's inner face, plus half the clearance
        }
    }

    /** min x, min y, max x, max y of the points in a path made of M, H, V and Z commands */
    private static double[] xyBounds(String path) {
        double[] b = { Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE };
        double x = 0, y = 0;
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("([MHV]) (-?[\\d.]+)(?: (-?[\\d.]+))?").matcher(path);
        while (m.find()) {
            switch (m.group(1)) {
                case "M" -> { x = Double.parseDouble(m.group(2)); y = Double.parseDouble(m.group(3)); }
                case "H" -> x = Double.parseDouble(m.group(2));
                default  -> y = Double.parseDouble(m.group(2));
            }
            b[0] = Math.min(b[0], x); b[1] = Math.min(b[1], y);
            b[2] = Math.max(b[2], x); b[3] = Math.max(b[3], y);
        }
        return b;
    }

    /**
     * The top panel's teeth all point outward by one material thickness from
     * a (width - 2T) x (depth - 2T) body, reaching exactly the outer size it was
     * given. For 112 x 92 (a 100 x 80 body) with 5 mm teeth that is 8 teeth on
     * the top and bottom edges (y = 0 and y = 92) and 6 on the left and right
     * edges (x = 0 and x = 112).
     */
    @Test
    public void topPanelTeethProjectOutwardOnAllFourEdges() {
        String top = SimpleBox.makeTopPanelPath(0, 0, 112, 92, 5);

        assertTrue(top.startsWith(String.format("M %.3f %.3f ", T, T)));
        assertEquals(8, count(top, v(0)));
        assertEquals(8, count(top, v(92)));
        assertEquals(6, count(top, h(112)));
        assertEquals(6, count(top, h(0)));
        assertFalse("nothing sticks out past the outer size", top.contains(v(-T)) || top.contains(h(112 + T)));
        assertTrue(top.endsWith("Z"));
    }

    /**
     * Tooth count follows toothWidth: each edge of the body keeps a
     * 2 * toothWidth corner at both ends and fits round(remaining / (2 * toothWidth))
     * teeth in between. For 112 x 92 (a 100 x 80 body) with 10 mm teeth that is
     * (100 - 40) / 20 = 3 teeth on the width edges and (80 - 40) / 20 = 2 on the
     * depth edges.
     */
    @Test
    public void toothCountFollowsToothWidth() {
        String top = SimpleBox.makeTopPanelPath(0, 0, 112, 92, 10);

        assertEquals(3, count(top, v(0)));
        assertEquals(3, count(top, v(92)));
        assertEquals(2, count(top, h(112)));
        assertEquals(2, count(top, h(0)));
    }

    /**
     * generateBoxSVG refuses any non-positive dimension or tooth width
     * and returns an empty string instead of a broken file.
     */
    @Test
    public void generateBoxSvgRejectsNonPositiveInputs() {
        assertEquals("", SimpleBox.generateBoxSVG(0, 60, 80, 5, ""));
        assertEquals("", SimpleBox.generateBoxSVG(100, -1, 80, 5, ""));
        assertEquals("", SimpleBox.generateBoxSVG(100, 60, 0, 5, ""));
        assertEquals("", SimpleBox.generateBoxSVG(100, 60, 80, 0, ""));
    }

    /**
     * A simple box is six panels: front, back, two sides, top and bottom.
     * Each one is a cut path with its own label.
     */
    @Test
    public void generateBoxSvgHasSixLabelledPanels() {
        String svg = SimpleBox.generateBoxSVG(100, 60, 80, 5, "");

        assertEquals(6, svg.split("class='cut'", -1).length - 1);
        for (String label : new String[] {
                ">Front<", ">Back<", ">Side (Right)<", ">Side (Left)<", ">Top<", ">Bottom<" }) {
            assertTrue("Missing label " + label, svg.contains(label));
        }
    }

    /**
     * The monogram is centred on the top panel. For 100 x 60 x 80 the top
     * panel sits at (200, 160) and is 100 x 80, so its centre is (250, 200).
     */
    @Test
    public void monogramCentredOnTopPanel() {
        String svg = SimpleBox.generateBoxSVG(100, 60, 80, 5, EngravingPlan.fromText("JDE", SimpleBox.TOP));

        Rectangle2D box = SvgAssert.engravePathBounds(svg);
        assertEquals(250.0, box.getCenterX(), 0.5);
        assertEquals(200.0, box.getCenterY(), 0.5);
    }

    /**
     * A 30-letter monogram is shrunk until it fits, so it never runs off
     * the top panel (200, 160, 100 x 80) or the back panel (50, 302, 100 x 60).
     */
    @Test
    public void longMonogramStaysInsideTopAndBackPanels() {
        String name = "ABCDEFGHIJKLMNOPQRSTUVWXYZABCD";

        SvgAssert.assertPathsInside(SimpleBox.generateBoxSVG(100, 60, 80, 5,
                EngravingPlan.fromText(name, SimpleBox.TOP)), new Bounds(200, 160, 100, 80));
        SvgAssert.assertPathsInside(SimpleBox.generateBoxSVG(100, 60, 80, 5,
                EngravingPlan.fromText(name, SimpleBox.BACK)), new Bounds(50, 302, 100, 60));
    }
}