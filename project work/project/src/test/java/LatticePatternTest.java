/*

LatticePatternTest.java
tests the lattice of holes cut into crate walls

Sarah Rawls - smr23a
Akram Idriss - ami22a
Isaac England - ile22a

*/
package jimothypackage;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

import engraving.Bounds;
import engraving.EngravingPlan;
import org.junit.Test;

public class LatticePatternTest {

    private static final Bounds WALL = new Bounds(0, 0, 280, 140);

    /** Every corner of every hole stays inside the area it was given. */
    @Test
    public void holesStayInsideTheArea() {
        List<List<double[]>> holes = LatticePattern.standard().holes(WALL, 1);
        assertTrue("expected several holes", holes.size() >= 10);
        for (List<double[]> hole : holes) {
            for (double[] p : hole) {
                assertTrue("hole corner outside the wall: " + p[0] + "," + p[1], WALL.contains(p[0], p[1], 1e-6));
            }
        }
    }

    /** Neighbouring holes always leave at least one strut of wood between them. */
    @Test
    public void holesKeepAFullStrutApart() {
        for (long seed = 1; seed <= 5; seed++) {
            LatticePattern pattern = new LatticePattern(6, 35, seed);
            List<List<double[]>> holes = pattern.holes(WALL, 0);
            for (int i = 0; i < holes.size(); i++) {
                for (int j = i + 1; j < holes.size(); j++) {
                    assertTrue("holes " + i + " and " + j + " too close (seed " + seed + ")",
                            distance(holes.get(i), holes.get(j)) >= 6 - 1e-6);
                }
            }
        }
    }

    /** No hole is a sliver: each is at least 1.5 struts square in area. */
    @Test
    public void tinyHolesAreDropped() {
        for (List<double[]> hole : LatticePattern.standard().holes(WALL, 3)) {
            assertTrue(LatticePattern.area(hole) >= 9 * 9 - 1e-6);
        }
    }

    /** The same seed always makes the same crate; another seed makes another one. */
    @Test
    public void seedPicksThePattern() {
        assertEquals(new LatticePattern(6, 35, 7).holesPath(WALL, 1), new LatticePattern(6, 35, 7).holesPath(WALL, 1));
        assertNotEquals(new LatticePattern(6, 35, 7).holesPath(WALL, 1), new LatticePattern(6, 35, 8).holesPath(WALL, 1));
        assertNotEquals("walls should differ", LatticePattern.standard().holesPath(WALL, 1), LatticePattern.standard().holesPath(WALL, 2));
    }

    /** Each hole is a closed path with rounded (arc) corners. */
    @Test
    public void holesAreRoundedAndClosed() {
        String path = LatticePattern.standard().holesPath(WALL, 1);
        int holes = path.split("M ", -1).length - 1;
        assertEquals(holes, path.split("Z", -1).length - 1);
        assertTrue(path.split(" A ", -1).length - 1 >= 3 * holes);
    }

    /** A strip too small for a hole gets none, rather than slivers. */
    @Test
    public void smallAreaGetsNoHoles() {
        assertEquals("", LatticePattern.standard().holesPath(new Bounds(0, 0, 10, 10), 1));
        assertEquals("", LatticePattern.standard().holesPath(new Bounds(0, 0, 200, 0), 1));
    }

    @Test(expected = IllegalArgumentException.class)
    public void strutTooThinIsRefused() {
        new LatticePattern(1, 35, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void cellTooSmallForStrutIsRefused() {
        new LatticePattern(6, 15, 1);
    }

    /** The lattice options are taken out of the argument list, leaving the rest for engraving. */
    @Test
    public void readsItsOptionsOffTheCommandLine() {
        List<String> args = new ArrayList<>(List.of("300", "200", "--lattice", "--strut", "5", "--text", "Hi", "--seed", "9"));
        LatticePattern pattern = LatticePattern.takeFromArgs(args);
        assertEquals(List.of("300", "200", "--text", "Hi"), args);
        assertEquals(5.0, pattern.strut(), 0);
        assertEquals(LatticePattern.DEFAULT_CELL, pattern.cellSize(), 0);
        assertEquals(9, pattern.seed());

        assertNull(LatticePattern.takeFromArgs(new ArrayList<>(List.of("300", "--text", "Hi"))));
    }

    // ---- on the crate ----

    /** Without a pattern the crate is unchanged; with one, each of the 4 walls gains a cut path. */
    @Test
    public void crateGetsOneLatticePerWall() {
        String plain = CrateBox.generateBoxSVG(300, 200, 200, 10, EngravingPlan.none());
        String lattice = CrateBox.generateBoxSVG(300, 200, 200, 10, EngravingPlan.none(), LatticePattern.standard());
        assertEquals(plain, CrateBox.generateBoxSVG(300, 200, 200, 10, EngravingPlan.none(), null));
        assertEquals(5, plain.split("class='cut'", -1).length - 1);
        assertEquals(9, lattice.split("class='cut'", -1).length - 1);
    }

    /** An engraved wall stays solid so the engraving has somewhere to go. */
    @Test
    public void engravedWallHasNoLattice() {
        String svg = CrateBox.generateBoxSVG(300, 200, 200, 10, EngravingPlan.fromText("TOYS", CrateBox.FRONT), LatticePattern.standard());
        assertEquals(8, svg.split("class='cut'", -1).length - 1);
    }

    /** The lattice area sits below the handle and clear of the corner joints and the floor slots. */
    @Test
    public void patternAreaAvoidsHandleAndJoints() {
        // 300 x 200 wall: handle is 25 tall starting 10 down, so the area starts at 10 + 25 + 6 = 41
        Bounds area = CrateBox.wallPatternArea(0, 0, 300, 200, 10, 6);
        assertEquals(41, area.y(), 1e-9);
        double t = Material.thickness();
        assertEquals(t + 6, area.x(), 1e-9);              // teeth reach T in, then a 6 mm strut
        assertEquals(300 - 2 * (t + 6), area.width(), 1e-9);
        // floor slots start at 200 - 14 (feet + wood) - T, then a strut
        assertEquals(200 - 14 - t - 6, area.y() + area.height(), 1e-9);
    }

    /** A crate too small for any hole still generates, just without a lattice. */
    @Test
    public void tinyCrateStillGenerates() {
        String svg = CrateBox.generateBoxSVG(25, 25, 25, 3, EngravingPlan.none(), LatticePattern.standard());
        assertEquals(5, svg.split("class='cut'", -1).length - 1);
    }

    // shortest distance between two non-overlapping convex polygons
    private static double distance(List<double[]> a, List<double[]> b) {
        double best = Double.MAX_VALUE;
        for (double[] p : a) best = Math.min(best, pointToPolygon(p, b));
        for (double[] p : b) best = Math.min(best, pointToPolygon(p, a));
        return best;
    }

    private static double pointToPolygon(double[] p, List<double[]> poly) {
        double best = Double.MAX_VALUE;
        for (int k = 0; k < poly.size(); k++) {
            double[] s = poly.get(k), e = poly.get((k + 1) % poly.size());
            double dx = e[0] - s[0], dy = e[1] - s[1];
            double t = Math.max(0, Math.min(1, ((p[0] - s[0]) * dx + (p[1] - s[1]) * dy) / (dx * dx + dy * dy)));
            best = Math.min(best, Math.hypot(p[0] - s[0] - t * dx, p[1] - s[1] - t * dy));
        }
        return best;
    }
}
