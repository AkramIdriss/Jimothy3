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
     * Front and side panels mate at the corners, so their vertical edges
     * must be opposites: the front panel's teeth cut one material thickness
     * (T = 6 mm) INTO the panel (x = 100 - T and x = T on a 100 mm panel),
     * while the side panel's teeth stick T OUT past it (x = 100 + T and x = -T).
     */
    @Test
    public void frontAndSidePanelsHaveOppositeVerticalTeeth() {
        String front = SimpleBox.makeFrontPanelPath(0, 0, 100, 60, 5);
        String side  = SimpleBox.makeSidePanelPath(0, 0, 100, 60, 5);

        assertTrue(front.contains(h(100 - T)));
        assertTrue(front.contains(h(T)));
        assertFalse(front.contains(h(100 + T)));
        assertFalse(front.contains(h(-T)));

        assertTrue(side.contains(h(100 + T)));
        assertTrue(side.contains(h(-T)));
        assertFalse(side.contains(h(100 - T)));
        assertFalse(side.contains(h(T)));
    }

    private static final double T = Material.THICKNESS;

    /** "H 94.000 " for 94: a horizontal move in a path. */
    private static String h(double x) { return String.format("H %.3f ", x); }

    /** "V 86.000 " for 86: a vertical move in a path. */
    private static String v(double y) { return String.format("V %.3f ", y); }

    private static int count(String path, String move) { return path.split(java.util.regex.Pattern.quote(move), -1).length - 1; }

    /**
     * The bottom panel is a plain rectangle with a 6 mm brim on every side,
     * plus one closed slot per tooth. For 100 x 80 with 5 mm teeth:
     *   width  edges: (100 - 20) / 10 = 8 slots each
     *   depth  edges: ( 80 - 20) / 10 = 6 slots each
     * so 8 + 6 + 8 + 6 = 28 slots, each closed with its own Z.
     */
    @Test
    public void bottomPanelHasBrimAndOneSlotPerTooth() {
        String bottom = SimpleBox.makeBottomPanelPath(10, 10, 100, 80, 5);

        assertTrue(bottom.startsWith(
                "M 4.000 4.000 H 116.000 V 96.000 H 4.000 V 4.000 "));

        int slots = bottom.split("Z", -1).length - 1;
        assertEquals("One slot per tooth on all four edges", 28, slots);
    }

    /**
     * The top panel's teeth all point outward by one material thickness, and
     * opposite edges must match. For 100 x 80 with 5 mm teeth that is 8 teeth
     * on the top and bottom edges (y = -T and y = 80 + T) and 6 on the left
     * and right edges (x = -T and x = 100 + T).
     */
    @Test
    public void topPanelTeethProjectOutwardOnAllFourEdges() {
        String top = SimpleBox.makeTopPanelPath(0, 0, 100, 80, 5);

        assertEquals(8, count(top, v(-T)));
        assertEquals(8, count(top, v(80 + T)));
        assertEquals(6, count(top, h(100 + T)));
        assertEquals(6, count(top, h(-T)));
        assertTrue(top.endsWith("Z"));
    }

    /**
     * Tooth count follows toothWidth: each edge keeps a 2 * toothWidth corner
     * at both ends and fits round(remaining / (2 * toothWidth)) teeth in
     * between. For 100 x 80 with 10 mm teeth that is (100 - 40) / 20 = 3
     * teeth on the width edges and (80 - 40) / 20 = 2 on the depth edges.
     */
    @Test
    public void toothCountFollowsToothWidth() {
        String top = SimpleBox.makeTopPanelPath(0, 0, 100, 80, 10);

        assertEquals(3, count(top, v(-T)));
        assertEquals(3, count(top, v(80 + T)));
        assertEquals(2, count(top, h(100 + T)));
        assertEquals(2, count(top, h(-T)));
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