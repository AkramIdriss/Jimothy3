/*

MaterialTest.java
every box cuts its teeth for the same material thickness

Sarah Rawls - smr23a
Akram Idriss - ami22a
Isaac England - ile22a

*/
package jimothypackage;

import static org.junit.Assert.*;

import org.junit.Test;

public class MaterialTest {

    /** The boxes with their own THICKNESS constant all take it from Material, so they always match. */
    @Test
    public void everyBoxUsesTheSharedThickness() {
        assertEquals(Material.THICKNESS, CrateBox.THICKNESS, 0);
        assertEquals(Material.THICKNESS, FlexBox.THICKNESS, 0);
        assertEquals(Material.THICKNESS, HingeBox.THICKNESS, 0);
    }

    /**
     * The simple box's walls and floor mate, so the walls' teeth and the floor's slots are the same depth:
     * the front panel's side teeth cut exactly one thickness in.
     */
    @Test
    public void simpleBoxTeethAreOneThicknessDeep() {
        String front = SimpleBox.makeFrontPanelPath(0, 0, 100, 60, 5);
        assertTrue(front.contains(String.format("H %.3f ", 100 - Material.THICKNESS)));
    }
}
