/*

CrateBoxTest.java
tests the crate box type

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

public class CrateBoxTest {

    private static final double T = Material.thickness();   // material thickness (Material.thickness())

    private static String mm(double v) { return String.format("%.3f", v); }

    private static int count(String path, String text) { return path.split(java.util.regex.Pattern.quote(text), -1).length - 1; }

    /**
     * A short crate (under 100 mm) has no lid and no raised top, so the walls' top edge
     * is one straight line from the top-left corner to the top-right corner.
     */
    @Test
    public void wallTopEdgeIsFlat() {
        String front = CrateBox.makeWallPanelPath(0, 0, 100, 60, 5, false);
        assertTrue(front, front.startsWith("M 0.000 0.000 H 100.000 V 10.000 "));
        assertTrue(front.endsWith("Z"));
    }

    /**
     * Front/back and side walls mate at the corners, so their side teeth are
     * opposites: front teeth cut T in (x = 100 - T, x = T), side teeth stick
     * T out (x = 100 + T, x = -T).
     */
    @Test
    public void frontAndSideWallsHaveOppositeTeeth() {
        String front = CrateBox.makeWallPanelPath(0, 0, 100, 60, 5, false);
        String side  = CrateBox.makeWallPanelPath(0, 0, 100, 60, 5, true);

        assertTrue(front.contains("H " + mm(100 - T) + " "));
        assertTrue(front.contains("H " + mm(T) + " "));
        assertFalse(front.contains("H " + mm(100 + T) + " "));
        assertFalse(front.contains("H " + mm(-T) + " "));

        assertTrue(side.contains("H " + mm(100 + T) + " "));
        assertTrue(side.contains("H " + mm(-T) + " "));
        assertFalse(side.contains("H " + mm(100 - T) + " "));
        assertFalse(side.contains("H " + mm(T) + " "));
    }

    /**
     * The floor is hidden inside the walls, so a short wall's bottom edge is straight
     * (no tabs) and the floor's tabs push through a row of slots just above it instead.
     */
    @Test
    public void shortWallBottomEdgeIsStraight() {
        String front = CrateBox.makeWallPanelPath(0, 0, 100, 60, 5, false);
        assertFalse(front.contains("V " + mm(60 + T) + " "));
        assertFalse(front.contains("C "));
        assertTrue(front.contains("V 60.000 H 0.000 "));
    }

    /**
     * Every floor edge has exactly as many tabs as its wall has slots, the same length,
     * so the floor drops in. 200 wide x 300 deep: front/back hold the 200 - 2T floor edge,
     * the sides hold the full 300 mm edge.
     */
    @Test
    public void floorTabsMatchWallSlots() {
        CrateBox.WallShape shape = CrateBox.WallShape.forCrate(200, 200, 10);
        String frontSlots = CrateBox.makeFloorSlotsPath(0, 0, 200, 200, 10, false, shape);
        String sideSlots  = CrateBox.makeFloorSlotsPath(0, 0, 300, 200, 10, true, shape);
        String floor = CrateBox.makeFloorPanelPath(0, 0, 200, 300, 10);

        double floorEdge = 200 - 2 * T;
        int frontTabs = CrateBox.tabStarts(floorEdge, 10).length;
        int sideTabs = CrateBox.tabStarts(300, 10).length;
        assertEquals(frontTabs, count(frontSlots, "M "));
        assertEquals(sideTabs, count(sideSlots, "M "));
        // front edge tabs reach up to y = -T, right edge tabs out to x = floorEdge + T
        assertEquals(frontTabs, count(floor, "V " + mm(-T) + " "));
        assertEquals(sideTabs, count(floor, "H " + mm(floorEdge + T) + " "));
        // front wall slots start THICKNESS in, where the floor edge starts once the sides are on,
        // less half the fit clearance (the slot is a little bigger than the tab all round)
        double c = Material.fitClearance() / 2;
        assertTrue(frontSlots.startsWith("M " + mm(T + CrateBox.tabStarts(floorEdge, 10)[0] - c) + " "));
    }

    /**
     * Every floor slot is Material.fitClearance() longer and taller than the tab that goes in it,
     * so the floor slides in even when the plywood is a little thicker than 6 mm.
     */
    @Test
    public void floorSlotsHaveFitClearance() {
        CrateBox.WallShape shape = CrateBox.WallShape.forCrate(200, 200, 10);
        String slots = CrateBox.makeFloorSlotsPath(0, 0, 300, 200, 10, true, shape);
        double c = Material.fitClearance();
        double tab = CrateBox.tabLength(300, 10);
        double top = shape.slotTop(0, 200);

        // first slot: M x0 y0 H x1 V y1 ...
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("M (-?[\\d.]+) (-?[\\d.]+) H (-?[\\d.]+) V (-?[\\d.]+) ").matcher(slots);
        assertTrue(m.find());
        double x0 = Double.parseDouble(m.group(1)), y0 = Double.parseDouble(m.group(2));
        double x1 = Double.parseDouble(m.group(3)), y1 = Double.parseDouble(m.group(4));
        assertEquals(tab + c, x1 - x0, 1e-3);
        assertEquals(T + c, y1 - y0, 1e-3);
        assertEquals(top - c / 2, y0, 1e-3);   // centred on where the floor sits
    }

    /** The floor fits between the side walls: 2 x THICKNESS narrower than the crate. */
    @Test
    public void floorFitsBetweenSideWalls() {
        String floor = CrateBox.makeFloorPanelPath(0, 0, 200, 300, 10);
        assertTrue(floor.contains("H " + mm(200 - 2 * T) + " "));
        assertFalse(floor.contains("H 200.000 "));
    }

    /**
     * A crate 100 mm or taller gets the Boxes.py look: a raised middle on the top edge
     * (10 mm above the corners) and feet (an 8 mm notch along the bottom), both with S-curves.
     * 300 x 200 wall, 10 mm teeth: shoulders 2 x 10 + T + 4 wide, curves 12 mm.
     */
    @Test
    public void tallWallHasRaisedTopAndFeet() {
        double sh = 2 * 10 + T + 4;
        String wall = CrateBox.makeWallPanelPath(0, 0, 300, 200, 10, false);
        assertTrue(wall, wall.startsWith("M 0.000 10.000 H " + mm(sh) + " C "));
        assertTrue("raised middle reaches the top", wall.contains(" " + mm(sh + 12) + " 0.000 H " + mm(300 - sh - 12) + " "));
        assertTrue("feet notch", wall.contains(" " + mm(300 - sh - 12) + " 192.000 H " + mm(sh + 12) + " "));
        assertEquals(4, wall.split("C ", -1).length - 1);
    }

    /** On a tall wall the handle sits inside the raised middle, clear of the S-curves. */
    @Test
    public void handleSitsInRaisedMiddle() {
        double sh = 2 * 10 + T + 4;
        Bounds hole = CrateBox.handleHole(0, 0, 160, 200, 10);
        assertTrue(hole.x() >= sh + 12);
        assertTrue(hole.x() + hole.width() <= 160 - sh - 12);
    }

    /** The floor slots sit above the feet notch with wood to spare. */
    @Test
    public void floorSlotsSitAboveFeet() {
        CrateBox.WallShape shape = CrateBox.WallShape.forCrate(200, 200, 10);
        double slotBottom = shape.slotTop(0, 200) + Material.thickness();
        assertEquals(200 - CrateBox.FEET - CrateBox.FLOOR_ABOVE_FEET, slotBottom, 1e-9);
    }

    @Test
    public void tooShortCrateIsRejected() {
        assertEquals("", CrateBox.generateBoxSVG(100, 10, 80, 5, ""));
    }

    /**
     * Invalid tooth width / size values fall back the same way as SimpleBox.
     */
    @Test
    public void wallClampsInvalidInputs() {
        assertEquals(CrateBox.makeWallPanelPath(0, 0, 100, 60, 2.0, false),
                     CrateBox.makeWallPanelPath(0, 0, 100, 60, 0, false));
        assertEquals(CrateBox.makeWallPanelPath(0, 0, 1.0, 60, 5, false),
                     CrateBox.makeWallPanelPath(0, 0, -5, 60, 5, false));
    }

    /**
     * The handle hole is centred, 10 mm below the top, and limited to
     * 100 mm wide and a quarter of the wall height.
     * 150 x 60 wall: 100 wide, 15 tall, at x = 25.
     * 300 x 200 wall: full-size 100 x 25 hole at x = 100.
     */
    @Test
    public void handleHoleSizeAndPlacement() {
        Bounds small = CrateBox.handleHole(0, 0, 150, 60, 5);
        assertEquals(25.0, small.x(), 1e-9);
        assertEquals(10.0, small.y(), 1e-9);
        assertEquals(100.0, small.width(), 1e-9);
        assertEquals(15.0, small.height(), 1e-9);

        Bounds big = CrateBox.handleHole(0, 0, 300, 200, 5);
        assertEquals(100.0, big.x(), 1e-9);
        assertEquals(100.0, big.width(), 1e-9);
        assertEquals(25.0, big.height(), 1e-9);
    }

    /**
     * A wall too narrow or too short for fingers gets no handle hole at all,
     * rather than a sliver.
     */
    @Test
    public void tinyWallsGetNoHandle() {
        assertNull(CrateBox.handleHole(0, 0, 40, 60, 5));
        assertNull(CrateBox.handleHole(0, 0, 150, 30, 5));
        assertFalse(CrateBox.makeSidePanelPath(0, 0, 40, 60, 5).contains(" A "));
    }

    /**
     * The handle hole is a closed rounded slot: four arcs, inside the wall.
     */
    @Test
    public void handleHoleIsRoundedAndClosed() {
        String hole = CrateBox.makeHandleHolePath(new Bounds(25, 10, 100, 20));
        assertTrue(hole.startsWith("M 35.000 10.000 "));
        assertEquals(4, hole.split(" A ", -1).length - 1);
        assertTrue(hole.endsWith("Z"));
    }

    /**
     * Every wall carries a handle, like the Boxes.py crate: front/back and both sides.
     * The plain wall shape (no handle) has no arcs.
     */
    @Test
    public void allFourWallsHaveHandles() {
        assertTrue(CrateBox.makeSidePanelPath(0, 0, 150, 60, 5).contains(" A "));
        assertTrue(CrateBox.makeFrontPanelPath(0, 0, 100, 60, 5).contains(" A "));
        assertFalse(CrateBox.makeWallPanelPath(0, 0, 100, 60, 5, false).contains(" A "));

        String svg = CrateBox.generateBoxSVG(100, 60, 150, 5, "");
        int handles = 0;
        for (String line : svg.split("\n")) {
            if (line.contains("class='cut'") && line.contains(" A ")) handles++;
        }
        assertEquals("One handle per wall", 4, handles);
    }

    /**
     * The front wall keeps its teeth facing in once the handle is added,
     * so it still mates with the side walls.
     */
    @Test
    public void frontWallWithHandleKeepsItsJoints() {
        String front = CrateBox.makeFrontPanelPath(0, 0, 100, 60, 5);
        assertTrue(front.startsWith(CrateBox.makeWallPanelPath(0, 0, 100, 60, 5, false)));
    }

    /**
     * A crate is five labelled panels: front, back, two sides and bottom. No top.
     */
    @Test
    public void generateBoxSvgHasFivePanelsAndNoTop() {
        String svg = CrateBox.generateBoxSVG(100, 60, 150, 5, "");

        assertTrue(svg.startsWith("<?xml"));
        assertTrue(svg.endsWith("</svg>"));
        assertEquals(5, svg.split("class='cut'", -1).length - 1);
        for (String label : new String[] { ">Front<", ">Back<", ">Side (Right)<", ">Side (Left)<", ">Bottom<" }) {
            assertTrue("Missing label " + label, svg.contains(label));
        }
        assertFalse(svg.contains(">Top<"));
    }

    @Test
    public void generateBoxSvgRejectsNonPositiveInputs() {
        assertEquals("", CrateBox.generateBoxSVG(0, 60, 80, 5, ""));
        assertEquals("", CrateBox.generateBoxSVG(100, -1, 80, 5, ""));
        assertEquals("", CrateBox.generateBoxSVG(100, 60, 0, 5, ""));
        assertEquals("", CrateBox.generateBoxSVG(100, 60, 80, 0, ""));
    }

    // ---- engraving (week 2) ----

    /**
     * Plain text goes on the front and back walls, trimmed and in capitals; blank text adds nothing.
     */
    @Test
    public void textEngravesFrontAndBack() {
        String withName = CrateBox.generateBoxSVG(100, 60, 150, 5, "  Toys  ");
        String blank    = CrateBox.generateBoxSVG(100, 60, 150, 5, "   ");

        assertEquals(2, withName.split("data-text='TOYS'", -1).length - 1);
        assertEquals(0, SvgAssert.countEngravings(blank));
    }

    /**
     * Every panel on the list can actually be engraved.
     */
    @Test
    public void everyListedPanelCanBeEngraved() {
        for (String panel : CrateBox.ENGRAVABLE_PANELS) {
            String svg = CrateBox.generateBoxSVG(100, 60, 150, 5, EngravingPlan.fromText("AB", panel));
            assertEquals("Nothing engraved on " + panel, 1, SvgAssert.countEngravings(svg));
        }
    }

    /**
     * On a side wall the engraving goes below the handle hole, never over it.
     * For 100 x 60 x 150 the right side wall is at (200, 50), 150 x 60, and the
     * hole is 15 mm tall starting 10 mm down, so the engraving must stay
     * inside y = 78 .. 110.
     */
    @Test
    public void sideEngravingStaysBelowHandle() {
        String svg = CrateBox.generateBoxSVG(100, 60, 150, 5,
                EngravingPlan.fromText("ABCDEFGHIJKLMNOP", CrateBox.RIGHT_SIDE));

        SvgAssert.assertPathsInside(svg, new Bounds(200, 78, 150, 32));
        Rectangle2D box = SvgAssert.engravePathBounds(svg);
        assertTrue("Engraving overlaps the handle hole", box.getMinY() > 75.0);
    }

    /**
     * The front and back walls have handles too, so their engraving also goes
     * below the hole. For 100 x 60 x 150 the front wall is at (50, 50), 100 x 60,
     * and its 74 x 15 hole starts 10 mm down, leaving y = 78 .. 110.
     * The back wall is the same, one row lower at y = 160.
     */
    @Test
    public void frontAndBackEngravingStaysBelowHandle() {
        String name = "ABCDEFGHIJKLMNOPQRSTUVWXYZABCD";

        SvgAssert.assertPathsInside(CrateBox.generateBoxSVG(100, 60, 150, 5,
                EngravingPlan.fromText(name, CrateBox.FRONT)), new Bounds(50, 78, 100, 32));
        SvgAssert.assertPathsInside(CrateBox.generateBoxSVG(100, 60, 150, 5,
                EngravingPlan.fromText(name, CrateBox.BACK)), new Bounds(50, 188, 100, 32));
    }

    /**
     * On a wall too small for a handle, the whole wall above the floor slots is free for engraving.
     * 40 x 60 x 40 crate: front wall at (50, 50), 40 x 60, no hole; slots start at
     * 110 - T - T (a slot one T tall, T above the bottom edge), and the area stops
     * 3 mm above them, so it runs y = 50 .. 107 - 2T.
     */
    @Test
    public void wallWithoutHandleUsesWholeWallForEngraving() {
        String svg = CrateBox.generateBoxSVG(40, 60, 40, 5, EngravingPlan.fromText("AB", CrateBox.FRONT));
        Rectangle2D box = SvgAssert.engravePathBounds(svg);
        assertEquals((50 + 107 - 2 * T) / 2, box.getCenterY(), 1.0);
    }
}
