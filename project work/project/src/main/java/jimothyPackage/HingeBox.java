/*

HingeBox.java
makes a hinged box (this requires metal pieces to make the hinges work)

Sarah Rawls - smr23a
Akram Idriss - ami22a
Isaac England - ile22a

*/
package jimothypackage;

import java.util.ArrayList;
import java.util.List;

import engraving.Bounds;
import engraving.EngravingPlan;

/*
Integrated Hinge Box:
- Assemble the bottom box (Bottom Plate + Front + Back + Left Side + Right Side).
- Assemble the lid (Lid Plate + Lid Front + Lid Back + Lid Side Left + Lid Side Right).
  The lid side walls tuck inside the box side walls via inset mortise slots on Lid Front/Back.
- Align the pivot holes on the lid side walls with the pivot holes on the box side walls,
  then slide the 2 laser-cut wooden Hinge Pins through from the outside.
*/

public class HingeBox
{
    public static final String LID = "lid";
    public static final String FRONT = "front";
    public static final String BACK = "back";
    public static final String RIGHT_SIDE = "right side";
    public static final String LEFT_SIDE = "left side";
    public static final List<String> ENGRAVABLE_PANELS = List.of(LID, FRONT, BACK, RIGHT_SIDE, LEFT_SIDE);

    public static final double DEFAULT_LID_HEIGHT = 20.0;
    public static final double PIN_RADIUS = 2.5; // radius of laser-cut wooden axle pin (5 mm diameter)

    public record Layout(
            double width,
            double height,
            double depth,
            double lidHeight,
            double splitLid,
            double innerWidth,
            double innerDepth,
            double innerHeight,
            double innerLidHeight)
    {
        public static Layout of(double width, double height, double depth, double lidHeight, double splitLid)
        {
            if (lidHeight <= 0) lidHeight = DEFAULT_LID_HEIGHT;
            if (splitLid > depth || splitLid < 0.0) splitLid = 0.0;

            double innerWidth = width - 2 * Material.thickness();
            double innerDepth = depth - 2 * Material.thickness();
            double innerHeight = height - Material.thickness();
            double innerLidHeight = lidHeight - Material.thickness();

            return new Layout(
                    width, height, depth, lidHeight, splitLid,
                    innerWidth, innerDepth, innerHeight, innerLidHeight);
        }

        public boolean hasSplit() { return splitLid > 0.0; }
    }

    /**
     * Interior finger-joint slots/teeth along an edge (always leaves solid corners at start and end).
     */
    public static List<double[]> teeth(double length, double toothWidth)
    {
        List<double[]> teeth = new ArrayList<>();
        if (toothWidth <= 0.0) toothWidth = 2.0 * Material.thickness();
        int count = (int) Math.round(length / (2.0 * toothWidth));
        if (count < 2) count = 2;

        int pieces = 2 * count - 1;
        double piece = length / pieces;
        for (int i = 1; i < pieces; i += 2) {
            teeth.add(new double[] { i * piece, (i + 1) * piece });
        }
        return teeth;
    }

    /**
     * Teeth for the short ends of the lid walls. The lid walls are only (lid height - thickness) tall,
     * so the usual pattern would leave one small tooth a third of the edge long. Here a lone tooth
     * becomes one big tooth covering the middle of the edge, with a fifth of the edge left solid
     * above and below it. The lid side walls' end teeth and the lid front/back slots both use this,
     * so they always match.
     */
    public static List<double[]> lidEndTeeth(double length, double toothWidth)
    {
        List<double[]> teeth = teeth(length, toothWidth);
        if (teeth.size() > 1) return teeth;
        double margin = length / 5.0;
        return List.of(new double[] { margin, length - margin });
    }

    // Rectangular mortise hole subpaths inside a wall where the bottom/top plate teeth plug in
    // (each hole is Material.FIT_CLEARANCE bigger than its tooth, so the tooth slides in).
    // The holes sit right on the wall's top or bottom edge, so the extra room in that direction
    // goes into the wall, never past its edge.
    private static String appendMortiseHoles(double originX, double originY, double length, double holeCenterY, double toothWidth)
    {
        double t = Material.thickness();
        double c = Material.fitClearance() / 2.0;
        boolean onTopEdge = holeCenterY < t;
        double y0 = originY + holeCenterY - t / 2.0 - (onTopEdge ? 0.0 : 2 * c);
        double y1 = originY + holeCenterY + t / 2.0 + (onTopEdge ? 2 * c : 0.0);
        StringBuilder sb = new StringBuilder();
        for (double[] tooth : teeth(length, toothWidth)) {
            double x0 = originX + tooth[0] - c;
            double x1 = originX + tooth[1] + c;
            sb.append(String.format(" M %.3f %.3f L %.3f %.3f L %.3f %.3f L %.3f %.3f Z",
                    x0, y0, x1, y0, x1, y1, x0, y1));
        }
        return sb.toString();
    }

    // Circular hole subpath
    private static String circleSubpath(double cx, double cy, double r)
    {
        return String.format(
                " M %.3f %.3f A %.3f %.3f 0 1 0 %.3f %.3f A %.3f %.3f 0 1 0 %.3f %.3f Z",
                cx - r, cy, r, r, cx + r, cy, r, r, cx - r, cy);
    }

    // Bottom Box Front or Back Wall
    public static String makeBoxFrontBackWallPath(double x, double y, double innerWidth, double wallHeight, double toothWidth)
    {
        double t = Material.thickness();
        Pen pen = new Pen(x, y, innerWidth, false);

        pen.moveTo(0, 0);
        pen.lineTo(innerWidth, 0);

        // RIGHT EDGE - protruding finger joints
        for (double[] tooth : teeth(wallHeight, toothWidth)) {
            pen.lineTo(innerWidth, tooth[0]);
            pen.lineTo(innerWidth + t, tooth[0]);
            pen.lineTo(innerWidth + t, tooth[1]);
            pen.lineTo(innerWidth, tooth[1]);
        }
        pen.lineTo(innerWidth, wallHeight);

        // BOTTOM EDGE
        pen.lineTo(0, wallHeight);

        // LEFT EDGE - protruding finger joints
        for (double[] tooth : teeth(wallHeight, toothWidth)) {
            pen.lineTo(0, wallHeight - tooth[0]);
            pen.lineTo(-t, wallHeight - tooth[0]);
            pen.lineTo(-t, wallHeight - tooth[1]);
            pen.lineTo(0, wallHeight - tooth[1]);
        }
        pen.lineTo(0, 0);

        return pen.close() + appendMortiseHoles(x, y, innerWidth, wallHeight - t * 0.5, toothWidth);
    }

    // Lid Front or Back Wall (inset vertical mortise slots 1 thickness inward so lid side walls tuck inside box side walls)
    public static String makeLidFrontBackWallPath(double x, double y, double width, double lidWallHeight, double toothWidth)
    {
        double t = Material.thickness();
        double lidPlateWidth = width - 4 * t;
        Pen pen = new Pen(x, y, width, false);

        pen.moveTo(0, 0);
        pen.lineTo(width, 0);
        pen.lineTo(width, lidWallHeight);
        pen.lineTo(0, lidWallHeight);
        pen.lineTo(0, 0);

        StringBuilder holes = new StringBuilder();

        // Top horizontal mortise slots for Lid Plate
        holes.append(appendMortiseHoles(x + 2 * t, y, lidPlateWidth, t * 0.5, toothWidth));

        // Left & Right vertical mortise slots (inset by 1*t, doubled width to 2*t),
        // matching the lid side walls' big end teeth, plus the fit clearance top and bottom
        double c = Material.fitClearance() / 2.0;
        for (double[] tooth : lidEndTeeth(lidWallHeight, toothWidth)) 
        {
            double y0 = y + tooth[0] - c;
            double y1 = y + tooth[1] + c;
            
            // Left slot: spans from (x + t) to (x + 3 * t)
            holes.append(String.format(" M %.3f %.3f L %.3f %.3f L %.3f %.3f L %.3f %.3f Z", 
                x + t, y0, x + 3 * t, y0, x + 3 * t, y1, x + t, y1));
                
            // Right slot: spans from (x + width - 3 * t) to (x + width - t)
            holes.append(String.format(" M %.3f %.3f L %.3f %.3f L %.3f %.3f L %.3f %.3f Z", 
                x + width - 3 * t, y0, x + width - t, y0, x + width - t, y1, x + width - 3 * t, y1));
        }

        return pen.close() + holes;
    }

    // Bottom Box Side Wall (with circular pivot hole near top-back corner)
    public static String makeBoxSideWallPath(double x, double y, double depth, double wallHeight, double toothWidth, boolean mirror)
    {
        double t = Material.thickness();
        double r = PIN_RADIUS;
        Pen pen = new Pen(x, y, depth, mirror);

        pen.moveTo(0, 0);
        pen.lineTo(depth, 0);

        // RIGHT EDGE (back of box) - recessed finger slots
        for (double[] tooth : teeth(wallHeight, toothWidth)) {
            pen.lineTo(depth, tooth[0]);
            pen.lineTo(depth - t, tooth[0]);
            pen.lineTo(depth - t, tooth[1]);
            pen.lineTo(depth, tooth[1]);
        }
        pen.lineTo(depth, wallHeight);

        // BOTTOM EDGE
        pen.lineTo(0, wallHeight);

        // LEFT EDGE (front of box) - recessed finger slots
        for (double[] tooth : teeth(wallHeight, toothWidth)) {
            pen.lineTo(0, wallHeight - tooth[0]);
            pen.lineTo(t, wallHeight - tooth[0]);
            pen.lineTo(t, wallHeight - tooth[1]);
            pen.lineTo(0, wallHeight - tooth[1]);
        }
        pen.lineTo(0, 0);

        double localCx = depth - t - r - 2.0;
        double cx = x + (mirror ? depth - localCx : localCx);
        double cy = y + r + 2.0;

        return pen.close()
                + circleSubpath(cx, cy, r)
                + appendMortiseHoles(x + t, y, depth - 2 * t, wallHeight - t * 0.5, toothWidth);
    }

    // Lid Side Wall (sits inside box side wall; extends down at back with matching pivot hole & rounded swing corner)
    public static String makeLidSideWallPath(double x, double y, double depth, double lidWallHeight, double toothWidth, boolean mirror)
    {
        double t = Material.thickness();
        double r = PIN_RADIUS;
        double earDrop = 2 * r + 4.0;
        double localCx = depth - t - r - 2.0;
        double localCy = lidWallHeight + r + 2.0;

        Pen pen = new Pen(x, y, depth, mirror);

        pen.moveTo(0, 0);
        pen.lineTo(depth, 0);

        // RIGHT EDGE (back of lid) - protruding finger teeth down to lid rim
        for (double[] tooth : lidEndTeeth(lidWallHeight, toothWidth)) {
            pen.lineTo(depth, tooth[0]);
            pen.lineTo(depth + t, tooth[0]);
            pen.lineTo(depth + t, tooth[1]);
            pen.lineTo(depth, tooth[1]);
        }

        // Hinge ear extending downward at back-bottom with rounded clearance corner
        pen.lineTo(depth, lidWallHeight + earDrop - r - 2.0);
        pen.arcTo(r + 2.0, depth - r - 2.0, lidWallHeight + earDrop);
        pen.lineTo(localCx - r - 2.0, lidWallHeight + earDrop);
        pen.lineTo(localCx - r - 2.0, lidWallHeight);

        // BOTTOM EDGE (frontward meeting edge of lid)
        pen.lineTo(0, lidWallHeight);

        // LEFT EDGE (front of lid) - protruding finger teeth
        for (double[] tooth : lidEndTeeth(lidWallHeight, toothWidth)) {
            pen.lineTo(0, lidWallHeight - tooth[0]);
            pen.lineTo(-t, lidWallHeight - tooth[0]);
            pen.lineTo(-t, lidWallHeight - tooth[1]);
            pen.lineTo(0, lidWallHeight - tooth[1]);
        }
        pen.lineTo(0, 0);

        double cx = x + (mirror ? depth - localCx : localCx);
        double cy = y + localCy;

        return pen.close()
                + circleSubpath(cx, cy, r)
                + appendMortiseHoles(x + t, y, depth - 2 * t, t * 0.5, toothWidth);
    }

    // Bottom Plate or Lid Top Plate
    public static String makePlatePath(double x, double y, double plateWidth, double innerDepth, double toothWidth)
{
double t = Material.thickness();
Pen pen = new Pen(x, y, plateWidth, false);
pen.moveTo(0, 0);
// TOP EDGE - outward finger teeth
for (double[] tooth : teeth(plateWidth, toothWidth)) {
pen.lineTo(tooth[0], 0);
pen.lineTo(tooth[0], -t);
pen.lineTo(tooth[1], -t);
pen.lineTo(tooth[1], 0);
}
pen.lineTo(plateWidth, 0);
// RIGHT EDGE - outward finger teeth
for (double[] tooth : teeth(innerDepth, toothWidth)) {
pen.lineTo(plateWidth, tooth[0]);
pen.lineTo(plateWidth + t, tooth[0]);
pen.lineTo(plateWidth + t, tooth[1]);
pen.lineTo(plateWidth, tooth[1]);
}
pen.lineTo(plateWidth, innerDepth);
// BOTTOM EDGE - outward finger teeth
for (double[] tooth : teeth(plateWidth, toothWidth)) {
pen.lineTo(plateWidth - tooth[0], innerDepth);
pen.lineTo(plateWidth - tooth[0], innerDepth + t);
pen.lineTo(plateWidth - tooth[1], innerDepth + t);
pen.lineTo(plateWidth - tooth[1], innerDepth);
}
pen.lineTo(0, innerDepth);
// LEFT EDGE - outward finger teeth
for (double[] tooth : teeth(innerDepth, toothWidth)) {
pen.lineTo(0, innerDepth - tooth[0]);
pen.lineTo(-t, innerDepth - tooth[0]);
pen.lineTo(-t, innerDepth - tooth[1]);
pen.lineTo(0, innerDepth - tooth[1]);
}
pen.lineTo(0, 0);
return pen.close();
}
// Laser-cut Wooden Hinge Axle Pin (slides sideways through Box Side Wall + Lid Side Wall pivot holes)
public static String makeHingePinPath(double x, double y)
{
double t = Material.thickness();
double shaftDiameter = PIN_RADIUS * 2.0 - 0.15;
double headDiameter = shaftDiameter + 4.0;
double headThickness = t;
double shaftLength = 2.0 * t + 1.0;
double headY = (headDiameter - shaftDiameter) / 2.0;
Pen pen = new Pen(x, y, headThickness + shaftLength, false);
pen.moveTo(0, 0);
pen.lineTo(headThickness, 0);
pen.lineTo(headThickness, headY);
pen.lineTo(headThickness + shaftLength, headY);
pen.lineTo(headThickness + shaftLength, headY + shaftDiameter);
pen.lineTo(headThickness, headY + shaftDiameter);
pen.lineTo(headThickness, headDiameter);
pen.lineTo(0, headDiameter);
pen.lineTo(0, 0);
return pen.close();
}
public static String generateBoxSVG(double width, double height, double depth, double toothWidth, String engraving)
{
return generateBoxSVG(width, height, depth, toothWidth, DEFAULT_LID_HEIGHT, 0.0, EngravingPlan.fromText(engraving, LID, FRONT));
}
public static String generateBoxSVG(double width, double height, double depth, double toothWidth, EngravingPlan engravings)
{
return generateBoxSVG(width, height, depth, toothWidth, DEFAULT_LID_HEIGHT, 0.0, engravings);
}
public static String generateBoxSVG(double width, double height, double depth, double toothWidth, double lidHeight, double splitLid, EngravingPlan engravings)
{
if (engravings == null) engravings = EngravingPlan.none();
if (width <= 0 || height <= 0 || depth <= 0 || toothWidth <= 0) {
System.out.println("Error: All values must be positive!");
return "";
}
double t = Material.thickness();
if (width <= 4 * t + 4 || depth <= 2 * t + 4 || height <= t + 4) {
System.out.println("Error: The box is too small for an integrated hinge box.");
return "";
}
Layout box = Layout.of(width, height, depth, lidHeight, splitLid);
double iw = box.innerWidth();
double id = box.innerDepth();
double ih = box.innerHeight();
double ilh = box.innerLidHeight();
double lidPlateW = width - 4 * t;
double padding = 40;
double spacing = 35;
// Row 1: Bottom Box Walls (Front, Back, Left Side, Right Side)
double r1Y = padding;
double frontX = padding + t;
double backX = frontX + iw + t + spacing + t;
double leftX = backX + iw + t + spacing;
double rightX = leftX + depth + spacing;
// Row 2: Lid Walls (Lid Front, Lid Back, Lid Side Left, Lid Side Right)
double r2Y = r1Y + ih + spacing;
double lidFrontX = padding;
double lidBackX = lidFrontX + width + spacing;
double lidLeftX = lidBackX + width + spacing + t;
double lidRightX = lidLeftX + depth + t + spacing + t;
// Row 3: Bottom Plate, Lid Plate, and 2 Wooden Hinge Pins
double r3Y = r2Y + ilh + PIN_RADIUS * 2 + 10 + spacing;
double bottomPlateX = padding + t;
double lidPlateX = bottomPlateX + iw + t + spacing + t;
double pinsX = lidPlateX + lidPlateW + t + spacing;
double totalWidth = Math.max(rightX + depth, Math.max(lidRightX + depth + t, pinsX + 30)) + padding;
double totalHeight = r3Y + id + t + padding;
StringBuilder svg = new StringBuilder();
svg.append("<?xml version='1.0' encoding='UTF-8'?>\n");
svg.append(String.format("<svg width='%.0fmm' height='%.0fmm' viewBox='0 0 %.0f %.0f' ", totalWidth, totalHeight, totalWidth, totalHeight));
svg.append("preserveAspectRatio='xMidYMid meet' ");
svg.append("xmlns='http://www.w3.org/2000/svg'>\n");
svg.append("<style>\n");
svg.append("  .label { font-size: 12px; font-family: Arial, sans-serif; fill: #333; }\n");
svg.append("</style>\n");
svg.append("  <g id='cuts' fill='none' stroke='black' stroke-width='0.2'>\n");

// Bottom walls
svg.append(String.format("    <path d='%s'/>\n", makeBoxFrontBackWallPath(frontX, r1Y, iw, ih, toothWidth)));
svg.append(String.format("    <path d='%s'/>\n", makeBoxFrontBackWallPath(backX, r1Y, iw, ih, toothWidth)));
svg.append(String.format("    <path d='%s'/>\n", makeBoxSideWallPath(leftX, r1Y, depth, ih, toothWidth, true)));
svg.append(String.format("    <path d='%s'/>\n", makeBoxSideWallPath(rightX, r1Y, depth, ih, toothWidth, false)));

// Lid walls
svg.append(String.format("    <path d='%s'/>\n", makeLidFrontBackWallPath(lidFrontX, r2Y, width, ilh, toothWidth)));
svg.append(String.format("    <path d='%s'/>\n", makeLidFrontBackWallPath(lidBackX, r2Y, width, ilh, toothWidth)));
svg.append(String.format("    <path d='%s'/>\n", makeLidSideWallPath(lidLeftX, r2Y, depth, ilh, toothWidth, true)));
svg.append(String.format("    <path d='%s'/>\n", makeLidSideWallPath(lidRightX, r2Y, depth, ilh, toothWidth, false)));
// Bottom & Lid plates
svg.append(String.format("    <path d='%s'/>\n", makePlatePath(bottomPlateX, r3Y, iw, id, toothWidth)));
svg.append(String.format("    <path d='%s'/>\n", makePlatePath(lidPlateX, r3Y, lidPlateW, id, toothWidth)));
// 2 Wooden Hinge Pins
svg.append(String.format("    <path d='%s'/>\n", makeHingePinPath(pinsX, r3Y)));
svg.append(String.format("    <path d='%s'/>\n", makeHingePinPath(pinsX, r3Y + 20)));
svg.append("  \n");

svg.append("  </g>\n");

// Labels
svg.append("  <g id='labels' fill='#333' stroke='none' style='fill:#333; stroke:none; font-family:Arial, sans-serif; font-size:12px;'>\n");
svg.append(String.format("    <text x='%.1f' y='%.1f' text-anchor='middle'>Front</text>\n", frontX + iw / 2, r1Y - 10));
svg.append(String.format("    <text x='%.1f' y='%.1f' text-anchor='middle'>Back</text>\n", backX + iw / 2, r1Y - 10));
svg.append(String.format("    <text x='%.1f' y='%.1f' text-anchor='middle'>Side (Left)</text>\n", leftX + depth / 2, r1Y - 10));
svg.append(String.format("    <text x='%.1f' y='%.1f' text-anchor='middle'>Side (Right)</text>\n", rightX + depth / 2, r1Y - 10));

svg.append(String.format("    <text x='%.1f' y='%.1f' text-anchor='middle'>Lid Front</text>\n", lidFrontX + width / 2, r2Y - 10));
svg.append(String.format("    <text x='%.1f' y='%.1f' text-anchor='middle'>Lid Back</text>\n", lidBackX + width / 2, r2Y - 10));
svg.append(String.format("    <text x='%.1f' y='%.1f' text-anchor='middle'>Lid Side (Left)</text>\n", lidLeftX + depth / 2, r2Y - 10));
svg.append(String.format("    <text x='%.1f' y='%.1f' text-anchor='middle'>Lid Side (Right)</text>\n", lidRightX + depth / 2, r2Y - 10));

svg.append(String.format("    <text x='%.1f' y='%.1f' text-anchor='middle'>Bottom</text>\n", bottomPlateX + iw / 2, r3Y - 10));
svg.append(String.format("    <text x='%.1f' y='%.1f' text-anchor='middle'>Lid</text>\n", lidPlateX + lidPlateW / 2, r3Y - 10));
svg.append(String.format("    <text x='%.1f' y='%.1f' text-anchor='middle'>Hinge Pins (x2)</text>\n", pinsX + 8, r3Y - 10));
svg.append("  </g>\n");

// Engravings
svg.append("  <g id='engravings'>\n");
appendEngraving(svg, engravings, FRONT, new Bounds(frontX, r1Y, iw, ih).inset(t));
appendEngraving(svg, engravings, BACK, new Bounds(backX, r1Y, iw, ih).inset(t));
appendEngraving(svg, engravings, LEFT_SIDE, new Bounds(leftX + t, r1Y, id, ih).inset(t));
appendEngraving(svg, engravings, RIGHT_SIDE, new Bounds(rightX + t, r1Y, id, ih).inset(t));
appendEngraving(svg, engravings, LID, new Bounds(lidPlateX, r3Y, lidPlateW, id).inset(t));
svg.append("  \n");
svg.append("\n");
svg.append("  </g>\n");
svg.append("</svg>\n");
return svg.toString();
}
private static void appendEngraving(StringBuilder svg, EngravingPlan engravings, String panel, Bounds bounds)
{
String rendered = engravings.render(panel, bounds);
if (rendered != null && !rendered.isEmpty()) {
svg.append("    ").append(rendered).append("\n");
}
}
private static class Pen
{
private final double originX;
private final double originY;
private final double width;
private final boolean mirror;
private final StringBuilder path = new StringBuilder();
Pen(double originX, double originY, double width, boolean mirror)
{
this.originX = originX;
this.originY = originY;
this.width = width;
this.mirror = mirror;
}
private double tx(double x) { return originX + (mirror ? width - x : x); }
private double ty(double y) { return originY + y; }
void moveTo(double x, double y) { path.append(String.format("M %.3f %.3f ", tx(x), ty(y))); }
void lineTo(double x, double y) { path.append(String.format("L %.3f %.3f ", tx(x), ty(y))); }
void arcTo(double r, double x, double y)
{
int sweep = mirror ? 1 : 0;
path.append(String.format("A %.3f %.3f 0 0 %d %.3f %.3f ", r, r, sweep, tx(x), ty(y)));
}
String close() { return path.append("Z").toString(); }
}
}