/*

HingeBoxEngravingTest.java
tests that every panel the hinge box offers can actually be engraved

Sarah Rawls - smr23a
Akram Idriss - ami22a
Isaac England - ile22a

*/
package jimothypackage;

import static org.junit.Assert.*;

import engraving.EngravingPlan;
import engraving.SvgAssert;
import org.junit.Test;

public class HingeBoxEngravingTest {

    /** Every panel on the hinge box's list (the one the menus and --on use) gets its engraving. */
    @Test
    public void everyListedPanelCanBeEngraved() {
        for (String panel : HingeBox.ENGRAVABLE_PANELS) {
            String svg = HingeBox.generateBoxSVG(120, 60, 80, 5, EngravingPlan.fromText("AB", panel));
            assertEquals("Nothing engraved on " + panel, 1, SvgAssert.countEngravings(svg));
        }
    }

    /** The hinge box has a lid, not a top or bottom. */
    @Test
    public void panelsAreTheHingeBoxsOwn() {
        assertTrue(HingeBox.ENGRAVABLE_PANELS.contains("lid"));
        assertFalse(HingeBox.ENGRAVABLE_PANELS.contains("top"));
        assertFalse(HingeBox.ENGRAVABLE_PANELS.contains("bottom"));
    }
}
