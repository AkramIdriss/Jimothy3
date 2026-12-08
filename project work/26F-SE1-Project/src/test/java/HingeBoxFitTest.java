/*

HingeBoxFitTest.java
tests that the hinge box's lid joints are big enough and its slots leave room for the tabs

Sarah Rawls - smr23a
Akram Idriss - ami22a
Isaac England - ile22a

*/
package jimothypackage;

import static org.junit.Assert.*;

import java.util.List;

import org.junit.Test;

public class HingeBoxFitTest {

    private static final double T = Material.thickness();

    /**
     * The lid walls are short (20 mm lid - T), so their end joint is one big tooth over the
     * middle three fifths of the edge, not the usual one-third-long tooth.
     */
    @Test
    public void shortLidEndsGetOneBigTooth() {
        double h = HingeBox.DEFAULT_LID_HEIGHT - T;
        List<double[]> teeth = HingeBox.lidEndTeeth(h, 5);
        assertEquals(1, teeth.size());
        assertEquals(h / 5, teeth.get(0)[0], 1e-9);
        assertEquals(h - h / 5, teeth.get(0)[1], 1e-9);
        assertTrue("bigger than the old third-long tooth", teeth.get(0)[1] - teeth.get(0)[0] > h / 3);
    }

    /** A tall edge keeps the normal pattern of several teeth. */
    @Test
    public void tallEdgesKeepTheUsualTeeth() {
        assertEquals(HingeBox.teeth(100, 5).size(), HingeBox.lidEndTeeth(100, 5).size());
    }

    /**
     * The lid side's end tooth and the lid front's slot line up, and the slot is
     * Material.fitClearance() taller than the tooth so it slides in.
     */
    @Test
    public void lidFrontSlotFitsTheLidSideTooth() {
        double h = HingeBox.DEFAULT_LID_HEIGHT - T;
        double[] tooth = HingeBox.lidEndTeeth(h, 5).get(0);
        double c = Material.fitClearance() / 2;

        String side = HingeBox.makeLidSideWallPath(0, 0, 100, h, 5, false);
        String front = HingeBox.makeLidFrontBackWallPath(0, 0, 120, h, 5);

        // the side's front-end tooth sticks out to x = -T between the tooth's two heights
        assertTrue(side.contains(String.format("L %.3f %.3f", -T, h - tooth[0])));
        assertTrue(side.contains(String.format("L %.3f %.3f", -T, h - tooth[1])));
        // the front's left slot spans the tooth plus the clearance
        assertTrue(front, front.contains(String.format("M %.3f %.3f L %.3f %.3f", T, tooth[0] - c, 3 * T, tooth[0] - c)));
        assertTrue(front.contains(String.format("L %.3f %.3f L %.3f %.3f Z", 3 * T, tooth[1] + c, T, tooth[1] + c)));
    }
}
