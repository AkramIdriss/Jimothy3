/*

SvgUnitsTest.java
every box's SVG is laser-ready: real-world size in mm, clean markup, holes inside their panels

Sarah Rawls - smr23a
Akram Idriss - ami22a
Isaac England - ile22a

*/
package jimothypackage;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.Test;

public class SvgUnitsTest {

    private static final Pattern ROOT = Pattern.compile(
            "<svg width='([\\d.]+)mm' height='([\\d.]+)mm' viewBox='0 0 ([\\d.]+) ([\\d.]+)'");

    private static Map<String, String> everyBox() {
        return Map.of(
                "simple", SimpleBox.generateBoxSVG(100, 60, 80, 5, ""),
                "sliding", SlidingBox.generateBoxSVG(100, 60, 80, 5, ""),
                "note", NoteHolderBox.generateBoxSVG(1, ""),
                "crate", CrateBox.generateBoxSVG(200, 200, 300, 10, ""),
                "hinge", HingeBox.generateBoxSVG(120, 60, 80, 5, ""),
                "flex", FlexBox.generateBoxSVG(120, 100, 80, 5, ""));
    }

    /**
     * Laser software reads an SVG with no units as pixels and cuts it too small. Every box says its
     * size in mm, and that size matches the viewBox, so one SVG unit is exactly one millimetre.
     */
    @Test
    public void everyBoxIsSizedInMillimetres() {
        everyBox().forEach((box, svg) -> {
            Matcher m = ROOT.matcher(svg);
            assertTrue(box + " has no mm size: " + svg.substring(0, Math.min(200, svg.length())), m.find());
            assertEquals(box + " width", m.group(3), m.group(1));
            assertEquals(box + " height", m.group(4), m.group(2));
        });
    }

    /** No loose text (like CSS outside a style tag) sits directly inside the svg element. */
    @Test
    public void noStrayTextInTheSvg() {
        everyBox().forEach((box, svg) -> {
            for (String line : svg.split("\n")) {
                String l = line.trim();
                assertTrue(box + " has stray text: " + l, l.isEmpty() || l.startsWith("<") || l.endsWith(">")
                        || insideStyle(svg, line));
            }
        });
    }

    private static boolean insideStyle(String svg, String line) {
        int at = svg.indexOf(line);
        int open = svg.lastIndexOf("<style>", at);
        int close = svg.lastIndexOf("</style>", at);
        return open >= 0 && open > close;
    }

    /**
     * The slots in the hinge box's walls sit on a panel edge; with the fit clearance they must still
     * stay inside the panel, never poke past its edge.
     */
    @Test
    public void hingeSlotsStayInsideTheirPanels() {
        List<String> panels = List.of(
                HingeBox.makeBoxFrontBackWallPath(0, 0, 100, 50, 5),
                HingeBox.makeBoxSideWallPath(0, 0, 80, 50, 5, false),
                HingeBox.makeLidFrontBackWallPath(0, 0, 120, 14, 5),
                HingeBox.makeLidSideWallPath(0, 0, 80, 14, 5, false));
        for (String panel : panels) {
            String[] parts = panel.split("(?=M )");
            double[] outline = bounds(parts[0]);
            for (int i = 1; i < parts.length; i++) {
                double[] hole = bounds(parts[i]);
                String where = parts[i].substring(0, Math.min(60, parts[i].length()));
                assertTrue("hole past the left edge: " + where, hole[0] >= outline[0] - 1e-6);
                assertTrue("hole past the top edge: " + where, hole[1] >= outline[1] - 1e-6);
                assertTrue("hole past the right edge: " + where, hole[2] <= outline[2] + 1e-6);
                assertTrue("hole past the bottom edge: " + where, hole[3] <= outline[3] + 1e-6);
            }
        }
    }

    // min x, min y, max x, max y of the end points in a path made of M, L, A and Z commands
    private static double[] bounds(String path) {
        Matcher m = Pattern.compile("([MLAZ])([^MLAZ]*)").matcher(path);
        List<double[]> points = new ArrayList<>();
        while (m.find()) {
            String[] n = m.group(2).trim().split("\\s+");
            switch (m.group(1)) {
                case "M", "L" -> points.add(new double[] { Double.parseDouble(n[0]), Double.parseDouble(n[1]) });
                case "A" -> points.add(new double[] { Double.parseDouble(n[5]), Double.parseDouble(n[6]) });
                default -> { }
            }
        }
        double[] b = { Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE };
        for (double[] p : points) {
            b[0] = Math.min(b[0], p[0]);
            b[1] = Math.min(b[1], p[1]);
            b[2] = Math.max(b[2], p[0]);
            b[3] = Math.max(b[3], p[1]);
        }
        return b;
    }
}
