/*

FlexBoxTest.java
tests the flex box type

Sarah Rawls - smr23a
Akram Idriss - ami22a
Isaac England - ile22a

*/
package jimothypackage;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import engraving.EngravingPlan;
import engraving.SvgAsciiPreview;
import org.junit.Test;

public class FlexBoxTest {

    private static final double EPS = 1e-6;
    private static final double T = Material.thickness();   // material thickness: how far the teeth stick out

    private static String mm(double v) { return String.format("%.3f", v); }
    private static final Pattern NUMBER = Pattern.compile("-?\\d+\\.\\d+");

    // the default test box: 100 wide, 100 tall, 100 deep, 5 mm teeth, 15 mm corners
    private static FlexBox.Layout box() {
        return FlexBox.Layout.of(100, 100, 100, 15);
    }

    /**
     * The side panels sit inside the strip, so they are 2 x T smaller than the outside size.
     * The strip is as wide as the box. The latch is LATCH_SIZE (24 mm) long, but at most a third of the side.
     */
    @Test
    public void sidePanelsAreInsideTheWall() {
        FlexBox.Layout box = box();
        assertEquals(100 - 2 * T, box.sideDepth(), EPS);
        assertEquals(100 - 2 * T, box.sideHeight(), EPS);
        assertEquals(100.0, box.width(), EPS);
        assertEquals(15.0, box.radius(), EPS);
        assertEquals(Math.min(FlexBox.LATCH_SIZE, (100 - 2 * T) / 3.0), box.latch(), EPS);
    }

    /**
     * The strip has to go exactly once around a side panel, so its length is the panel's perimeter:
     * 2 straight sides + 2 straight ends + 4 quarter circles. Same as boxes.py: 2y + 2h - 8r + 4 * (pi r / 2).
     */
    @Test
    public void stripIsAsLongAsTheSidePerimeter() {
        FlexBox.Layout box = box();
        double r = box.radius();
        double perimeter = 2 * (box.sideDepth() - 2 * r) + 2 * (box.sideHeight() - 2 * r) + 2 * Math.PI * r;
        assertEquals(perimeter, box.stripLength(), EPS);
    }

    /**
     * Corners shrink to fit: the front must still hold the latch, and the front and bottom keep at
     * least minStraight() (2T) of straight edge so they still have a tooth holding the strip.
     */
    @Test
    public void radiusShrinksToFitSmallBoxes() {
        // 30 mm deep -> side panel 30 - 2T deep -> radius at most half of what's left after 2T of bottom
        assertEquals((30 - 2 * T - 2 * T) / 2.0, FlexBox.Layout.of(100, 100, 30, 15).radius(), EPS);
        // 40 mm tall -> side panel s = 40 - 2T tall -> latch s/3, radius at most (s - s/3 - 2T) / 2
        double s = 40 - 2 * T;
        FlexBox.Layout shortBox = FlexBox.Layout.of(100, 40, 100, 15);
        assertEquals(s / 3.0, shortBox.latch(), EPS);
        assertEquals((s - s / 3.0 - 2 * T) / 2.0, shortBox.radius(), EPS);
        // no radius given -> 5 x thickness (30 mm on 6 mm plywood), here still capped:
        // a 100 mm tall box has an 88 mm side; the latch and 2T of front take their share, the two corners split the rest
        double side = 100 - 2 * T;
        double latch = Math.min(FlexBox.LATCH_SIZE, side / 3.0);
        assertEquals(Math.min(5 * T, (side - latch - 2 * T) / 2.0), FlexBox.Layout.of(100, 100, 100, 0).radius(), EPS);
        // and on a box tall enough for it, the full 5 x thickness
        assertEquals(5 * T, FlexBox.Layout.of(100, 200, 200, 0).radius(), EPS);
    }

    /**
     * However big the corners get, the front and the bottom keep at least one tooth, so the strip is
     * held there (with 30 mm corners a 100 mm box used to have no straight front left at all).
     */
    @Test
    public void cornersNeverEatTheLastTooth() {
        for (double height : new double[] { 40, 60, 80, 100, 150 }) {
            for (double depth : new double[] { 40, 60, 80, 100, 150 }) {
                for (double tooth : new double[] { 5, 8, 10 }) {
                    FlexBox.Layout box = FlexBox.Layout.of(100, height, depth, 0);
                    String size = height + " tall, " + depth + " deep, " + tooth + " mm teeth";
                    assertFalse("no front tooth: " + size, FlexBox.teeth(box.front(), tooth).isEmpty());
                    assertFalse("no bottom tooth: " + size, FlexBox.teeth(box.bottom(), tooth).isEmpty());
                }
            }
        }
    }

    /**
     * Teeth use the same rule as the other boxes: an odd number of equal pieces, tooth first and last.
     * 64 mm with 5 mm teeth -> round(6.4) = 6 teeth in 11 pieces.
     */
    @Test
    public void teethAreEvenlySpacedAndStartAndEndWithATooth() {
        List<double[]> teeth = FlexBox.teeth(64, 5);
        assertEquals(6, teeth.size());
        assertEquals(0.0, teeth.get(0)[0], EPS);
        assertEquals(64.0, teeth.get(5)[1], EPS);
        assertEquals(64.0 / 11, teeth.get(0)[1], EPS);
        assertTrue(FlexBox.teeth(3, 5).isEmpty());   // too short for a tooth
    }

    /**
     * Every side-panel tooth needs a slot in the strip: one slot per tooth on the front, bottom and back,
     * plus one for the latch. The lid has none, so it can open.
     */
    @Test
    public void everyToothHasASlot() {
        FlexBox.Layout box = box();
        int teeth = FlexBox.teeth(box.front(), 5).size()
                  + FlexBox.teeth(box.bottom(), 5).size()
                  + FlexBox.teeth(box.back(), 5).size();
        List<double[]> slots = FlexBox.stripSlots(box, 5);
        assertEquals(teeth + 1, slots.size());

        for (double[] slot : slots) {
            boolean inLid = slot[1] > box.lidStart() + EPS && slot[0] < box.lidStart() + box.lid() - EPS;
            assertFalse("slot in the lid at " + slot[0], inLid);
            for (double corner : box.cornerStarts()) {
                boolean inCorner = slot[1] > corner + EPS && slot[0] < corner + box.corner() - EPS;
                assertFalse("slot in a bending corner at " + slot[0], inCorner);
            }
        }
    }

    /**
     * The teeth on the side panel stick out T past the panel, and the right side panel
     * (unmirrored, at 0,0) has four quarter-circle corners.
     */
    @Test
    public void sidePanelShape() {
        FlexBox.Layout box = box();
        double reach = box.sideDepth() + T;                           // teeth reach past the panel's far edge
        String side = FlexBox.makeSidePanelPath(0, 0, box, 5, false);
        assertTrue(side, side.startsWith("M 0.000 " + mm(15 + box.latch()) + " "));  // under the corner + latch
        assertTrue(side.contains("L " + mm(-T) + " "));               // front teeth and latch bump
        assertTrue(side.contains(" " + mm(reach) + " "));             // bottom teeth
        assertTrue(side.contains("L " + mm(reach) + " "));            // back teeth
        assertEquals(4, count(side, " A "));
        assertEquals(4, count(side, " 0 0 0 "));                       // anticlockwise arcs
        assertTrue(side.endsWith("Z"));
    }

    /**
     * The left side is the right side flipped left to right: every x is mirrored about the panel's middle
     * and the corners turn the other way.
     */
    @Test
    public void leftSideIsAMirrorImage() {
        FlexBox.Layout box = box();
        double[] right = numbers(FlexBox.makeSidePanelPath(0, 0, box, 5, false));
        double[] left = numbers(FlexBox.makeSidePanelPath(0, 0, box, 5, true));
        assertEquals(right.length, left.length);

        String mirrored = FlexBox.makeSidePanelPath(0, 0, box, 5, true);
        assertEquals(4, count(mirrored, " 0 0 1 "));

        // first point: x mirrored (0 -> the panel's width), y the same
        assertEquals(0.0, right[0], EPS);
        assertEquals(box.sideDepth(), left[0], EPS);
        assertEquals(right[1], left[1], EPS);
    }

    /**
     * The strip outline is one closed loop: T-deep slots on both long edges, no zero-length or doubled lines
     * (a slot right at the end of the strip used to leave a doubled line there).
     */
    @Test
    public void stripOutlineIsClean() {
        FlexBox.Layout box = box();
        String strip = FlexBox.makeStripOutlinePath(0, 0, box, 5);
        assertTrue(strip.startsWith("M "));
        assertTrue(strip.endsWith("Z"));
        assertTrue(strip.contains(" " + mm(T) + " "));         // top slots
        assertTrue(strip.contains(" " + mm(100 - T) + " "));   // bottom slots

        double[] n = numbers(strip);
        for (int i = 0; i + 3 < n.length; i += 2) {
            boolean same = Math.abs(n[i] - n[i + 2]) < EPS && Math.abs(n[i + 1] - n[i + 3]) < EPS;
            assertFalse("repeated point at " + n[i] + "," + n[i + 1], same);
        }
    }

    /**
     * Living-hinge cuts only go where the strip bends, and every row keeps at least one bridge,
     * so the strip never gets cut in two. Cuts in the middle rows are never longer than FLEX_CUT.
     */
    @Test
    public void livingHingeStaysInTheCornersAndHoldsTogether() {
        FlexBox.Layout box = box();
        String hinge = FlexBox.makeLivingHingePath(0, 0, box);
        double[] n = numbers(hinge);
        assertEquals(0, n.length % 4);

        java.util.Map<Double, Double> cutPerRow = new java.util.TreeMap<>();
        for (int i = 0; i < n.length; i += 4) {
            double x = n[i];
            double length = n[i + 3] - n[i + 1];
            assertEquals("cuts go straight across", x, n[i + 2], EPS);
            assertTrue(length > 0);

            boolean inCorner = false;
            for (double corner : box.cornerStarts()) {
                inCorner |= x > corner && x < corner + box.corner();
            }
            assertTrue("hinge cut outside a corner at x = " + x, inCorner);

            boolean touchesEdge = n[i + 1] < EPS || n[i + 3] > box.width() - EPS;
            if (!touchesEdge) {
                assertTrue("cut too long: " + length, length <= FlexBox.flexCut() + EPS);
            }
            cutPerRow.merge(x, length, Double::sum);
        }
        assertFalse(cutPerRow.isEmpty());
        for (double total : cutPerRow.values()) {
            assertTrue("a row is cut right through", total < box.width() - FlexBox.flexConnection() + EPS);
        }
    }

    /**
     * Bad sizes give an empty sheet instead of a broken one.
     */
    @Test
    public void invalidSizesMakeNothing() {
        assertEquals("", FlexBox.generateBoxSVG(0, 100, 100, 5, ""));
        assertEquals("", FlexBox.generateBoxSVG(100, 100, 100, -1, ""));
        assertEquals("", FlexBox.generateBoxSVG(100, 7, 100, 5, ""));   // no room for a side panel
    }

    /**
     * The whole sheet: both sides, the strip, the hinges, and text turned to read right on the lid and front.
     */
    @Test
    public void fullSheet() {
        String svg = FlexBox.generateBoxSVG(100, 100, 100, 5, "Hi");
        assertTrue(svg.startsWith("<?xml"));
        assertTrue(svg.endsWith("</svg>"));
        assertTrue(svg.contains("Side (Right)"));
        assertTrue(svg.contains("Side (Left)"));
        assertTrue(svg.contains("Wall (wraps around)"));
        assertEquals(4, count(svg, "class='cut'"));                    // 2 sides, strip outline, hinges
        assertEquals(2, count(svg, "rotate(-90 "));                    // lid and front
    }

    /**
     * Engravings can go on any of the four panels; with no engraving there is no turned group.
     */
    @Test
    public void engravingOnTheSides() {
        String plain = FlexBox.generateBoxSVG(100, 100, 100, 5, EngravingPlan.none());
        assertFalse(plain.contains("rotate("));
        String sides = FlexBox.generateBoxSVG(100, 100, 100, 5,
                EngravingPlan.fromText("AB", FlexBox.LEFT_SIDE, FlexBox.RIGHT_SIDE));
        assertFalse(sides.contains("rotate("));
        assertTrue(sides.length() > plain.length());
    }

    /**
     * The terminal preview copes with the arcs, the hinge cuts and the turned text.
     */
    @Test
    public void terminalPreview() {
        String text = SvgAsciiPreview.render(FlexBox.generateBoxSVG(100, 100, 100, 5, "Box"), 80, 60);
        assertTrue(text, text.contains("Side (Right)"));
        for (String line : text.split("\n")) {
            assertTrue("Too wide: " + line, line.length() <= 80);
        }
    }

    private static int count(String text, String part) {
        return text.split(Pattern.quote(part), -1).length - 1;
    }

    private static double[] numbers(String path) {
        List<Double> list = new ArrayList<>();
        Matcher m = NUMBER.matcher(path);
        while (m.find()) list.add(Double.parseDouble(m.group()));
        double[] out = new double[list.size()];
        for (int i = 0; i < out.length; i++) out[i] = list.get(i);
        return out;
    }
}
