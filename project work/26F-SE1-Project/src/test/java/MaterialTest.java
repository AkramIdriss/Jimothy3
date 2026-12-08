/*

MaterialTest.java
every box cuts its teeth for the same material, and the material can be changed

Sarah Rawls - smr23a
Akram Idriss - ami22a
Isaac England - ile22a

*/
package jimothypackage;

import static org.junit.Assert.*;

import org.junit.After;
import org.junit.Test;

public class MaterialTest {

    @After
    public void backToDefault() {
        Material.reset();
    }

    /** Out of the box: 6 mm (1/4") plywood with 0.5 mm of room in every slot. */
    @Test
    public void defaultsAreSixMillimetrePlywood() {
        assertEquals(6.0, Material.thickness(), 0);
        assertEquals(0.5, Material.fitClearance(), 0);
    }

    /** The simple box's front panel teeth cut exactly one thickness in from the 100 mm edge. */
    @Test
    public void simpleBoxTeethAreOneThicknessDeep() {
        String front = SimpleBox.makeFrontPanelPath(0, 0, 100, 60, 5);
        assertTrue(front.contains(String.format("H %.3f ", 100 - Material.thickness())));
    }

    /**
     * Changing the material changes every box: with 3 mm wood the teeth are 3 mm deep
     * (simple and crate fronts cut in to x = 97, the flex and hinge side teeth stick out to -3).
     */
    @Test
    public void everyBoxFollowsTheMaterial() {
        Material.use(3.0, 0.2);
        assertTrue(SimpleBox.makeFrontPanelPath(0, 0, 100, 60, 5).contains("H 97.000 "));
        assertTrue(CrateBox.makeWallPanelPath(0, 0, 100, 60, 5, false).contains("H 97.000 "));
        assertTrue(FlexBox.makeSidePanelPath(0, 0, FlexBox.Layout.of(100, 100, 100, 15), 5, false).contains("L -3.000 "));
        assertTrue(HingeBox.makeBoxFrontBackWallPath(0, 0, 100, 50, 5).contains("L 103.000 "));
        assertEquals(1.5, FlexBox.flexDistance(), 1e-9);

        Material.reset();
        assertFalse(SimpleBox.makeFrontPanelPath(0, 0, 100, 60, 5).contains("H 97.000 "));
    }

    @Test
    public void badMaterialIsRefused() {
        for (double[] bad : new double[][] { { 0, 0.5 }, { -3, 0.5 }, { 25, 0.5 }, { 6, -0.1 }, { 6, 6 }, { Double.NaN, 0.5 } }) {
            try {
                Material.use(bad[0], bad[1]);
                fail("accepted thickness " + bad[0] + ", clearance " + bad[1]);
            } catch (IllegalArgumentException expected) {
                assertEquals("a refused setting changes nothing", 6.0, Material.thickness(), 0);
            }
        }
    }

    /** A box side must be more than 4 x the thickness, and at most 1000 mm for the laser. */
    @Test
    public void boxSizesMustFitTheWoodAndTheLaser() {
        String[] names = { "length", "width", "height" };
        Material.checkBoxSize(names, 100, 80, 60);   // fine

        String small = refusal(() -> Material.checkBoxSize(names, 100, 80, 24));
        assertTrue(small, small.startsWith("height must be over 24 mm for 6 mm material"));

        String huge = refusal(() -> Material.checkBoxSize(names, 99999, 80, 60));
        assertTrue(huge, huge.startsWith("length must be at most 1000 mm"));

        Material.use(10, 0.5);   // thicker wood needs a bigger box
        refusal(() -> Material.checkBoxSize(names, 100, 80, 40));
    }

    // JUnit 4.12 has no assertThrows: runs the action and returns the refusal's message
    private static String refusal(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
        fail("Expected IllegalArgumentException");
        return null;
    }
}
