/*

Material.java
the one material setting every box shares

Sarah Rawls - smr23a
Akram Idriss - ami22a
Isaac England - ile22a

*/
package jimothypackage;

/**
 * The wood every box is cut from. The finger joints' teeth are as deep as the wood is thick, so
 * each tooth goes all the way through the panel it plugs into and ends flush. Every box reads
 * {@link #thickness()} and {@link #fitClearance()} when it draws, so changing them here (for
 * example with {@code --thickness} on the command line) changes every box.
 */
public final class Material
{
    // the 1/4" plywood the boxes are cut from, in mm
    public static final double DEFAULT_THICKNESS = 6.0;

    // extra room (mm) added to every slot a tab pushes through, so the tab slides in:
    // plywood is rarely exactly its nominal thickness (1/4" is 6.35 mm) and the laser
    // isn't perfect. Raise it if tabs still jam, lower it if they wobble.
    public static final double DEFAULT_FIT_CLEARANCE = 0.5;

    public static final double MAX_THICKNESS = 20.0;          // thicker than this isn't laser-cut sheet
    public static final double MAX_BOX_SIZE = 1000.0;         // no laser bed takes a box side longer than this (mm)
    public static final double MIN_SIZE_IN_THICKNESSES = 4.0; // a box side must be over 4 x the thickness

    private static double thickness = DEFAULT_THICKNESS;
    private static double fitClearance = DEFAULT_FIT_CLEARANCE;

    private Material() { }

    /** Thickness of the wood in mm: how deep every tooth and slot is. */
    public static double thickness() { return thickness; }

    /** Extra room in mm added to every slot so its tab slides in. */
    public static double fitClearance() { return fitClearance; }

    /**
     * Uses this wood for every box drawn from now on.
     * @throws IllegalArgumentException if the thickness isn't over 0 and at most MAX_THICKNESS mm,
     *         or the clearance is negative or not smaller than the thickness
     */
    public static void use(double newThickness, double newClearance)
    {
        if (!(newThickness > 0) || newThickness > MAX_THICKNESS) {
            throw new IllegalArgumentException(String.format(
                    "thickness must be over 0 and at most %.0f mm, got: %s", MAX_THICKNESS, plain(newThickness)));
        }
        if (!(newClearance >= 0) || newClearance >= newThickness) {
            throw new IllegalArgumentException(
                    "clearance must be 0 or more and less than the thickness, got: " + plain(newClearance));
        }
        thickness = newThickness;
        fitClearance = newClearance;
    }

    /** Back to the 6 mm plywood and 0.5 mm clearance. */
    public static void reset()
    {
        thickness = DEFAULT_THICKNESS;
        fitClearance = DEFAULT_FIT_CLEARANCE;
    }

    /**
     * Checks a box's outside sizes fit the wood and the laser: each must be more than
     * MIN_SIZE_IN_THICKNESSES x the thickness (or the joints would take up the whole panel)
     * and at most MAX_BOX_SIZE mm.
     * @param names what each size is called, for the error message
     * @throws IllegalArgumentException naming the first size that doesn't fit
     */
    public static void checkBoxSize(String[] names, double... sizes)
    {
        double smallest = MIN_SIZE_IN_THICKNESSES * thickness;
        for (int i = 0; i < sizes.length; i++) {
            if (sizes[i] <= smallest) {
                throw new IllegalArgumentException(String.format(
                        "%s must be over %s mm for %s mm material (4 x the thickness), got: %s",
                        names[i], plain(smallest), plain(thickness), plain(sizes[i])));
            }
            if (sizes[i] > MAX_BOX_SIZE) {
                throw new IllegalArgumentException(String.format(
                        "%s must be at most %.0f mm to fit a laser cutter, got: %s", names[i], MAX_BOX_SIZE, plain(sizes[i])));
            }
        }
    }

    // 6 -> "6", 6.35 -> "6.35"
    private static String plain(double value)
    {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value);
    }
}
