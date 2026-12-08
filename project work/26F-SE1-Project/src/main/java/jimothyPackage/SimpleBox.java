/*

SimpleBox.java
makes a simple box

Sarah Rawls - smr23a
Akram Idriss - ami22a
Isaac England - ile22a

*/
package jimothypackage;

import java.util.List;

import engraving.Bounds;
import engraving.EngravingPlan;

/**
 * Makes a simple (based) box: six finger-jointed panels (front, back, two sides, top and bottom)
 * laid out on one laser-ready SVG sheet. The sides, top and bottom sit inside the front and back,
 * and every tooth is as deep as the material is thick ({@link Material#thickness()}).
 */
public class SimpleBox
{
    // panels that can be engraved (names used by the engraving menu and --on)
    public static final String TOP = "top";
    public static final String FRONT = "front";
    public static final String BACK = "back";
    public static final String RIGHT_SIDE = "right side";
    public static final String LEFT_SIDE = "left side";
    public static final List<String> ENGRAVABLE_PANELS = List.of(TOP, FRONT, BACK, RIGHT_SIDE, LEFT_SIDE);

    //front panel
    public static String makeFrontPanelPath(double x, double y, double width, double height, double toothWidth) 
    {
        double thickness = Material.thickness();
        double toothDepth = thickness;
        
        if (toothWidth <= 0.0) toothWidth = 2.0;
        if (width <= 0.0) width = 1.0;
        if (height <= 0.0) height = 1.0;
        
        double corner = toothWidth * 2;
        // the top/bottom edges run the full box width, but the outer T at each end is the side
        // panel's thickness, so their joints start one thickness further in (matching the top,
        // bottom and side panels, whose own corners start at the inside face of the walls)
        double topLeftCorner = corner + thickness;
        double topRightCorner = corner + thickness;
        double bottomRightCorner = corner + thickness;
        double bottomLeftCorner = corner + thickness;
        double sideTopCorner = corner;        // along the left/right edges (must match the side panel)
        double sideBottomCorner = corner;

        StringBuilder path = new StringBuilder();
        path.append(String.format("M %.3f %.3f ", x, y));

        // TOP EDGE - FEMALE
        double remainingWidth = width - topLeftCorner - topRightCorner;
        if (remainingWidth < toothWidth) remainingWidth = Math.max(remainingWidth, toothWidth);

        int numTeethHorizontal = (int) Math.round(remainingWidth / (2.0 * toothWidth));
        if (numTeethHorizontal < 1) numTeethHorizontal = 1;
        int totalSegmentsHorizontal = 2 * numTeethHorizontal - 1;
        double segmentWidth = remainingWidth / totalSegmentsHorizontal;

        boolean isHoleIn = true;
        double currentX = x;

        path.append(String.format("H %.3f ", currentX + topLeftCorner));
        currentX += topLeftCorner;

        for (int i = 0; i < totalSegmentsHorizontal; i++) {
            if (isHoleIn) {
                path.append(String.format("V %.3f ", y + toothDepth));
                path.append(String.format("H %.3f ", currentX + segmentWidth));
                path.append(String.format("V %.3f ", y));
            } else {
                path.append(String.format("H %.3f ", currentX + segmentWidth));
            }
            currentX += segmentWidth;
            isHoleIn = !isHoleIn;
        }

        path.append(String.format("H %.3f ", x + width));

        // RIGHT EDGE - MALE
        double rightEdgeX = x + width;
        double rightEdgeY = y + sideTopCorner;
        path.append(String.format("H %.3f ", rightEdgeX));
        path.append(String.format("V %.3f ", rightEdgeY));

        double remainingHeight = height - sideTopCorner - sideBottomCorner;
        int numTeethVertical = (int) Math.round(remainingHeight / (2.0 * toothWidth));
        if (numTeethVertical < 1) numTeethVertical = 1;
        int totalSegmentsVertical = 2 * numTeethVertical - 1;
        double segmentHeight = remainingHeight / totalSegmentsVertical;
        
        boolean isToothIn = true;
        double currentY = rightEdgeY;
        
        for (int i = 0; i < totalSegmentsVertical; i++) {
            if (isToothIn) {
                path.append(String.format("H %.3f ", rightEdgeX - toothDepth));
                path.append(String.format("V %.3f ", currentY + segmentHeight));
                path.append(String.format("H %.3f ", rightEdgeX));
            } else {
                path.append(String.format("V %.3f ", currentY + segmentHeight));
            }
            currentY += segmentHeight;
            isToothIn = !isToothIn;
        }
        
        // BOTTOM EDGE - FEMALE
        double bottomEdgeY = y + height;
        double bottomEdgeX = x + width - bottomRightCorner;
        path.append(String.format("V %.3f ", bottomEdgeY));
        path.append(String.format("H %.3f ", bottomEdgeX));
        
        remainingWidth = width - bottomLeftCorner - bottomRightCorner;
        if (remainingWidth < toothWidth) remainingWidth = Math.max(remainingWidth, toothWidth);
        
        numTeethHorizontal = (int) Math.round(remainingWidth / (2.0 * toothWidth));
        if (numTeethHorizontal < 1) numTeethHorizontal = 1;
        totalSegmentsHorizontal = 2 * numTeethHorizontal - 1;
        segmentWidth = remainingWidth / totalSegmentsHorizontal;
        
        isHoleIn = true;
        currentX = bottomEdgeX;
        
        for (int i = 0; i < totalSegmentsHorizontal; i++) {
            if (isHoleIn) {
                path.append(String.format("V %.3f ", bottomEdgeY + toothDepth));
                path.append(String.format("H %.3f ", currentX - segmentWidth));
                path.append(String.format("V %.3f ", bottomEdgeY));
            } else {
                path.append(String.format("H %.3f ", currentX - segmentWidth));
            }
            currentX -= segmentWidth;
            isHoleIn = !isHoleIn;
        }
        
        // LEFT EDGE - MALE
        double leftEdgeX = x;
        double leftEdgeY = y + height - sideBottomCorner;
        path.append(String.format("H %.3f ", leftEdgeX));
        path.append(String.format("V %.3f ", leftEdgeY));

        remainingHeight = height - sideTopCorner - sideBottomCorner;
        numTeethVertical = (int) Math.round(remainingHeight / (2.0 * toothWidth));
        if (numTeethVertical < 1) numTeethVertical = 1;
        totalSegmentsVertical = 2 * numTeethVertical - 1;
        segmentHeight = remainingHeight / totalSegmentsVertical;
        
        isToothIn = true;
        currentY = leftEdgeY;
        
        for (int i = 0; i < totalSegmentsVertical; i++) {
            if (isToothIn) {
                path.append(String.format("H %.3f ", leftEdgeX + toothDepth));
                path.append(String.format("V %.3f ", currentY - segmentHeight));
                path.append(String.format("H %.3f ", leftEdgeX));
            } else {
                path.append(String.format("V %.3f ", currentY - segmentHeight));
            }
            currentY -= segmentHeight;
            isToothIn = !isToothIn;
        }
        
        path.append("Z");
        return path.toString();
    }
    
    // side panel
    // width is the panel's OUTER size (the box depth), teeth included. The front and back span the
    // full box width, so at each corner the side's teeth sit inside the front/back's thickness: the
    // body is width - 2T, starting T in from x, and the vertical-edge teeth reach back out to x and x + width.
    // Its top/bottom edge corners are measured from the body (the inside face of the front/back), which
    // is where the front/back and bottom slots start too.
    public static String makeSidePanelPath(double x, double y, double width, double height, double toothWidth)
    {
        double thickness = Material.thickness();
        double toothDepth = thickness;

        if (toothWidth <= 0.0) toothWidth = 2.0;
        if (width <= 0.0) width = 1.0;
        if (height <= 0.0) height = 1.0;

        // outer size -> body
        x += thickness;
        width -= 2 * thickness;
        if (width <= 0.0) width = 1.0;

        double corner = toothWidth * 2;
        double topLeftCorner = corner;        // along the top/bottom edges
        double topRightCorner = corner;
        double bottomRightCorner = corner;
        double bottomLeftCorner = corner;
        double sideTopCorner = corner;        // along the left/right edges (must match the front panel)
        double sideBottomCorner = corner;

        StringBuilder path = new StringBuilder();
        path.append(String.format("M %.3f %.3f ", x, y));

        // TOP EDGE - FEMALE
        double remainingWidth = width - topLeftCorner - topRightCorner;
        if (remainingWidth < toothWidth) remainingWidth = Math.max(remainingWidth, toothWidth);
        
        int numTeethHorizontal = (int) Math.round(remainingWidth / (2.0 * toothWidth));
        if (numTeethHorizontal < 1) numTeethHorizontal = 1;
        int totalSegmentsHorizontal = 2 * numTeethHorizontal - 1;
        double segmentWidth = remainingWidth / totalSegmentsHorizontal;
        
        boolean isHoleIn = true;
        double currentX = x;
        
        path.append(String.format("H %.3f ", currentX + topLeftCorner));
        currentX += topLeftCorner;
        
        for (int i = 0; i < totalSegmentsHorizontal; i++) {
            if (isHoleIn) {
                path.append(String.format("V %.3f ", y + toothDepth));
                path.append(String.format("H %.3f ", currentX + segmentWidth));
                path.append(String.format("V %.3f ", y));
            } else {
                path.append(String.format("H %.3f ", currentX + segmentWidth));
            }
            currentX += segmentWidth;
            isHoleIn = !isHoleIn;
        }
        
        path.append(String.format("H %.3f ", x + width));
        
        // RIGHT EDGE - FEMALE (INVERTED from front panel)
        double rightEdgeX = x + width;
        double rightEdgeY = y + sideTopCorner;
        path.append(String.format("H %.3f ", rightEdgeX));
        path.append(String.format("V %.3f ", rightEdgeY));

        double remainingHeight = height - sideTopCorner - sideBottomCorner;
        int numTeethVertical = (int) Math.round(remainingHeight / (2.0 * toothWidth));
        if (numTeethVertical < 1) numTeethVertical = 1;
        int totalSegmentsVertical = 2 * numTeethVertical - 1;
        double segmentHeight = remainingHeight / totalSegmentsVertical;
        
        boolean isToothIn = true; // FEMALE (inverted)
        double currentY = rightEdgeY;
        
        for (int i = 0; i < totalSegmentsVertical; i++) {
            if (isToothIn) {
                path.append(String.format("H %.3f ", rightEdgeX + toothDepth)); // OUT instead of IN
                path.append(String.format("V %.3f ", currentY + segmentHeight));
                path.append(String.format("H %.3f ", rightEdgeX));
            } else {
                path.append(String.format("V %.3f ", currentY + segmentHeight));
            }
            currentY += segmentHeight;
            isToothIn = !isToothIn;
        }
        
        // BOTTOM EDGE - FEMALE
        double bottomEdgeY = y + height;
        double bottomEdgeX = x + width - bottomRightCorner;
        path.append(String.format("V %.3f ", bottomEdgeY));
        path.append(String.format("H %.3f ", bottomEdgeX));
        
        remainingWidth = width - bottomLeftCorner - bottomRightCorner;
        if (remainingWidth < toothWidth) remainingWidth = Math.max(remainingWidth, toothWidth);
        
        numTeethHorizontal = (int) Math.round(remainingWidth / (2.0 * toothWidth));
        if (numTeethHorizontal < 1) numTeethHorizontal = 1;
        totalSegmentsHorizontal = 2 * numTeethHorizontal - 1;
        segmentWidth = remainingWidth / totalSegmentsHorizontal;
        
        isHoleIn = true;
        currentX = bottomEdgeX;
        
        for (int i = 0; i < totalSegmentsHorizontal; i++) {
            if (isHoleIn) {
                path.append(String.format("V %.3f ", bottomEdgeY + toothDepth));
                path.append(String.format("H %.3f ", currentX - segmentWidth));
                path.append(String.format("V %.3f ", bottomEdgeY));
            } else {
                path.append(String.format("H %.3f ", currentX - segmentWidth));
            }
            currentX -= segmentWidth;
            isHoleIn = !isHoleIn;
        }
        
        // LEFT EDGE - FEMALE (INVERTED from front panel)
        double leftEdgeX = x;
        double leftEdgeY = y + height - sideBottomCorner;
        path.append(String.format("H %.3f ", leftEdgeX));
        path.append(String.format("V %.3f ", leftEdgeY));

        remainingHeight = height - sideTopCorner - sideBottomCorner;
        numTeethVertical = (int) Math.round(remainingHeight / (2.0 * toothWidth));
        if (numTeethVertical < 1) numTeethVertical = 1;
        totalSegmentsVertical = 2 * numTeethVertical - 1;
        segmentHeight = remainingHeight / totalSegmentsVertical;
        
        isToothIn = true; // FEMALE (inverted)
        currentY = leftEdgeY;
        
        for (int i = 0; i < totalSegmentsVertical; i++) {
            if (isToothIn) {
                path.append(String.format("H %.3f ", leftEdgeX - toothDepth)); // OUT instead of IN
                path.append(String.format("V %.3f ", currentY - segmentHeight));
                path.append(String.format("H %.3f ", leftEdgeX));
            } else {
                path.append(String.format("V %.3f ", currentY - segmentHeight));
            }
            currentY -= segmentHeight;
            isToothIn = !isToothIn;
        }
        
        path.append("Z");
        return path.toString();
    }
    
    // bottom panel
    public static String makeBottomPanelPath(double x, double y, double width, double depth, double toothWidth) 
    {
        double thickness = Material.thickness();
        double toothDepth = thickness;
        double brim = 6.0;
        
        if (toothWidth <= 0.0) toothWidth = 2.0;
        if (width <= 0.0) width = 1.0;
        if (depth <= 0.0) depth = 1.0;

        // slots start one thickness further in than the joint corner, at the walls' inside faces,
        // to match the tabs on the front/back and side panels
        double corner = toothWidth * 2 + thickness;

        // each slot is Material.fitClearance() bigger than its tab so the walls slide in,
        // half the clearance on each side of the tab (like the crate's floor slots)
        double c = Material.fitClearance() / 2.0;

        double topLeftCorner = corner;
        double topRightCorner = corner;
        double bottomRightCorner = corner;
        double bottomLeftCorner = corner;
        double rightTopCorner = corner;
        double rightBottomCorner = corner;
        double leftTopCorner = corner;
        double leftBottomCorner = corner;
        
        // Outer rectangle (with brim)
        double ox = x - brim;
        double oy = y - brim;
        double owidth = width + 2.0 * brim;
        double odepth = depth + 2.0 * brim;
        
        // Calculate teeth for FRONT/BACK edges (width dimension)
        double remainingWidth = width - corner - corner;
        if (remainingWidth < toothWidth) remainingWidth = Math.max(remainingWidth, toothWidth);
        
        int numTeethWidth = (int) Math.round(remainingWidth / (2.0 * toothWidth));
        if (numTeethWidth < 1) numTeethWidth = 1;
        int totalSegmentsWidth = 2 * numTeethWidth - 1;
        double segmentWidth = remainingWidth / totalSegmentsWidth;
        
        // Calculate teeth for LEFT/RIGHT edges (depth dimension)
        double remainingDepth = depth - corner - corner;
        if (remainingDepth < toothWidth) remainingDepth = Math.max(remainingDepth, toothWidth);
        
        int numTeethDepth = (int) Math.round(remainingDepth / (2.0 * toothWidth));
        if (numTeethDepth < 1) numTeethDepth = 1;
        int totalSegmentsDepth = 2 * numTeethDepth - 1;
        double segmentDepth = remainingDepth / totalSegmentsDepth;
        
        StringBuilder path = new StringBuilder();
        
        // Outer rectangle
        path.append(String.format("M %.3f %.3f ", ox, oy));
        path.append(String.format("H %.3f ", ox + owidth));
        path.append(String.format("V %.3f ", oy + odepth));
        path.append(String.format("H %.3f ", ox));
        path.append(String.format("V %.3f ", oy));
        
        // TOP EDGE HOLES (matches front panel bottom edge)
        double holeY = y;     // the walls' outer faces are flush with the box's edge; the brim is outside it
        double holeX = x + topLeftCorner;
        boolean isHole = true;
        
        for (int i = 0; i < totalSegmentsWidth; i++) {
            if (isHole) {
                path.append(String.format("M %.3f %.3f ", holeX - c, holeY - c));
                path.append(String.format("V %.3f ", holeY + toothDepth + c));
                path.append(String.format("H %.3f ", holeX + segmentWidth + c));
                path.append(String.format("V %.3f ", holeY - c));
                path.append("Z ");
            }
            holeX += segmentWidth;
            isHole = !isHole;
        }
        
        // RIGHT EDGE HOLES (matches side panel bottom edge)
        holeX = x + width;
        holeY = y + rightTopCorner;
        isHole = true;
        
        for (int i = 0; i < totalSegmentsDepth; i++) {
            if (isHole) {
                path.append(String.format("M %.3f %.3f ", holeX - toothDepth - c, holeY - c));
                path.append(String.format("H %.3f ", holeX + c));
                path.append(String.format("V %.3f ", holeY + segmentDepth + c));
                path.append(String.format("H %.3f ", holeX - toothDepth - c));
                path.append("Z ");
            }
            holeY += segmentDepth;
            isHole = !isHole;
        }
        
        // BOTTOM EDGE HOLES
        holeY = y + depth;
        holeX = x + width - bottomRightCorner;
        isHole = true;
        
        for (int i = 0; i < totalSegmentsWidth; i++) {
            if (isHole) {
                path.append(String.format("M %.3f %.3f ", holeX - segmentWidth - c, holeY - toothDepth - c));
                path.append(String.format("H %.3f ", holeX + c));
                path.append(String.format("V %.3f ", holeY + c));
                path.append(String.format("H %.3f ", holeX - segmentWidth - c));
                path.append("Z ");
            }
            holeX -= segmentWidth;
            isHole = !isHole;
        }
        
        // LEFT EDGE HOLES
        holeX = x;
        holeY = y + depth - leftBottomCorner;
        isHole = true;
        
        for (int i = 0; i < totalSegmentsDepth; i++) {
            if (isHole) {
                path.append(String.format("M %.3f %.3f ", holeX - c, holeY - segmentDepth - c));
                path.append(String.format("H %.3f ", holeX + toothDepth + c));
                path.append(String.format("V %.3f ", holeY + c));
                path.append(String.format("H %.3f ", holeX - c));
                path.append("Z ");
            }
            holeY -= segmentDepth;
            isHole = !isHole;
        }
        
        return path.toString();
    }

    // top panel
    // width and depth are the panel's OUTER size (the box's width and depth), teeth included. The top sits
    // inside the four walls, so its body is (width - 2T) x (depth - 2T), starting T in from (x, y), and its
    // teeth reach back out into the walls' thickness. Its corners are measured from the body (the inside
    // face of the walls), which is where the front/back and side slots start too.
    public static String makeTopPanelPath(double x, double y, double width, double depth, double toothWidth)
    {
        double toothDepth = Material.thickness();

        if (toothWidth <= 0.0) toothWidth = 2.0;
        if (width <= 0.0) width = 1.0;
        if (depth <= 0.0) depth = 1.0;

        // outer size -> body
        x += toothDepth;
        y += toothDepth;
        width -= 2 * toothDepth;
        depth -= 2 * toothDepth;
        if (width <= 0.0) width = 1.0;
        if (depth <= 0.0) depth = 1.0;

        double corner = toothWidth * 2;

        double topLeftCorner = corner;      
        double topRightCorner = corner;     
        double rightTopCorner = corner;      
        double rightBottomCorner = corner;  
        double bottomRightCorner = corner;  
        double bottomLeftCorner = corner;   
        double leftBottomCorner = corner;   
        double leftTopCorner = corner;       
        
        double remainingDepthLeft = depth - leftTopCorner - leftBottomCorner;
        if (remainingDepthLeft < toothWidth) remainingDepthLeft = Math.max(remainingDepthLeft, toothWidth);
        
        int numTeethVertical = (int) Math.round(remainingDepthLeft / (2.0 * toothWidth));
        if (numTeethVertical < 1) numTeethVertical = 1;
        int totalSegmentsVertical = 2 * numTeethVertical - 1;
        double segmentDepth = remainingDepthLeft / (double) totalSegmentsVertical;
        
        double remainingWidthTop = width - topLeftCorner - topRightCorner;
        if (remainingWidthTop < toothWidth) remainingWidthTop = Math.max(remainingWidthTop, toothWidth);
        
        int numTeethHorizontal = (int) Math.round(remainingWidthTop / (2.0 * toothWidth));
        if (numTeethHorizontal < 1) numTeethHorizontal = 1;
        int totalSegmentsHorizontal = 2 * numTeethHorizontal - 1;
        double segmentWidth = remainingWidthTop / (double) totalSegmentsHorizontal;
        
        StringBuilder path = new StringBuilder();
        
        path.append(String.format("M %.3f %.3f ", x, y));
        
        // TOP EDGE - Teeth project UP
        double curX = x + topLeftCorner;
        path.append(String.format("H %.3f ", curX));
        
        boolean toothOut = true;
        for (int i = 0; i < totalSegmentsHorizontal; i++) {
            if (toothOut) {
                path.append(String.format("V %.3f ", y - toothDepth));
                path.append(String.format("H %.3f ", curX + segmentWidth));
                path.append(String.format("V %.3f ", y));
            } else {
                path.append(String.format("H %.3f ", curX + segmentWidth));
            }
            curX += segmentWidth;
            toothOut = !toothOut;
        }
        curX += topRightCorner;
        path.append(String.format("H %.3f ", curX));
        
        // RIGHT EDGE - Teeth project RIGHT
        double curY = y + rightTopCorner;
        path.append(String.format("V %.3f ", curY));
        
        toothOut = true;
        for (int i = 0; i < totalSegmentsVertical; i++) {
            if (toothOut) {
                path.append(String.format("H %.3f ", curX + toothDepth));
                path.append(String.format("V %.3f ", curY + segmentDepth));
                path.append(String.format("H %.3f ", curX));
            } else {
                path.append(String.format("V %.3f ", curY + segmentDepth));
            }
            curY += segmentDepth;
            toothOut = !toothOut;
        }
        curY += rightBottomCorner;
        path.append(String.format("V %.3f ", curY));
        
        // BOTTOM EDGE - Teeth project DOWN
        curX -= bottomRightCorner;
        path.append(String.format("H %.3f ", curX));
        
        toothOut = true;
        for (int i = 0; i < totalSegmentsHorizontal; i++) {
            if (toothOut) {
                path.append(String.format("V %.3f ", curY + toothDepth));
                path.append(String.format("H %.3f ", curX - segmentWidth));
                path.append(String.format("V %.3f ", curY));
            } else {
                path.append(String.format("H %.3f ", curX - segmentWidth));
            }
            curX -= segmentWidth;
            toothOut = !toothOut;
        }
        curX -= bottomLeftCorner;
        path.append(String.format("H %.3f ", curX));
        
        // LEFT EDGE - Teeth project LEFT
        curY -= leftBottomCorner;
        path.append(String.format("V %.3f ", curY));
        
        toothOut = true;
        for (int i = 0; i < totalSegmentsVertical; i++) {
            if (toothOut) {
                path.append(String.format("H %.3f ", x - toothDepth));
                path.append(String.format("V %.3f ", curY - segmentDepth));
                path.append(String.format("H %.3f ", x));
            } else {
                path.append(String.format("V %.3f ", curY - segmentDepth));
            }
            curY -= segmentDepth;
            toothOut = !toothOut;
        }
        curY -= leftTopCorner;
        path.append(String.format("V %.3f ", curY));
        
        path.append("Z");
        
        return path.toString();
    }


    // generates the SVG of the box, engraving the text (if any) on the top and back panels
    public static String generateBoxSVG(double width, double height, double depth, double toothWidth, String engraving)
    {
        return generateBoxSVG(width, height, depth, toothWidth, EngravingPlan.fromText(engraving, TOP, BACK));
    }

    // generates the SVG of the box, engraving whatever the plan puts on each panel
    public static String generateBoxSVG(double width, double height, double depth, double toothWidth, EngravingPlan engravings)
    {
        if (engravings == null) engravings = EngravingPlan.none();

        // Validate inputs
        if (width <= 0 || height <= 0 || depth <= 0 || toothWidth <= 0) 
        {
            System.out.println("Error: All values must be positive!");
            return "";
        }

        double thickness = Material.thickness();
        if (width <= 2 * thickness || depth <= 2 * thickness)
        {
            System.out.println("Error: Width and depth must be more than twice the material thickness!");
            return "";
        }

        StringBuilder svg = new StringBuilder();
        
        double padding = 50;
        double spacing = 50;
        double brim = 6.0;
        
        // Calculate positions
        double frontX = padding;
        double frontY = padding;
        
        double sideX = frontX + width + spacing;
        double sideY = padding;
        
        double bottomX = padding;
        double bottomY = frontY + height + spacing;
        
        double topX = sideX;
        double topY = sideY + height + spacing;
        
        double backX = padding;
        double backY = bottomY + (depth + 2*brim) + spacing;
        
        double side2X = sideX + depth + spacing;
        double side2Y = padding;
        
        // Calculate total canvas size
        double totalWidth = Math.max(side2X + depth, frontX + width) + padding;
        double totalHeight = Math.max(backY + height, topY + width) + padding;
        
        // SVG header
        svg.append("<?xml version='1.0' encoding='UTF-8'?>\n");
        svg.append(String.format("<svg width='%.0fmm' height='%.0fmm' viewBox='0 0 %.0f %.0f' ", totalWidth, totalHeight, totalWidth, totalHeight));
        svg.append("preserveAspectRatio='xMidYMid meet' ");
        svg.append("xmlns='http://www.w3.org/2000/svg'>\n");
        
        // Style
        svg.append("<style>\n");
        svg.append("  .cut { fill: none; stroke: black; stroke-width: 0.2; }\n");
        svg.append("  .label { font-size: 12px; font-family: Arial, sans-serif; fill: #333; }\n");
        svg.append("</style>\n");
        


        // Generate panels with labels

        // Front
        svg.append("<path d='").append(makeFrontPanelPath(frontX, frontY, width, height, toothWidth)).append("' class='cut' />\n");
        svg.append(String.format("<text x='%.1f' y='%.1f' class='label' text-anchor='middle'>Front</text>\n",
                                frontX + width/2, frontY - 10));
        svg.append(engravings.render(FRONT, new Bounds(frontX, frontY, width, height)));

        // Side (right) - engraving goes on the body, not over the corner teeth
        svg.append("<path d='").append(makeSidePanelPath(sideX, sideY, depth, height, toothWidth)).append("' class='cut' />\n");
        svg.append(String.format("<text x='%.1f' y='%.1f' class='label' text-anchor='middle'>Side (Right)</text>\n",
                                sideX + depth/2, sideY - 10));
        svg.append(engravings.render(RIGHT_SIDE, new Bounds(sideX + thickness, sideY, depth - 2 * thickness, height)));

        // Side (left)
        svg.append("<path d='").append(makeSidePanelPath(side2X, side2Y, depth, height, toothWidth)).append("' class='cut' />\n");
        svg.append(String.format("<text x='%.1f' y='%.1f' class='label' text-anchor='middle'>Side (Left)</text>\n",
                                side2X + depth/2, side2Y - 10));
        svg.append(engravings.render(LEFT_SIDE, new Bounds(side2X + thickness, side2Y, depth - 2 * thickness, height)));

        // Bottom
        svg.append("<path d='").append(makeBottomPanelPath(bottomX, bottomY, width, depth, toothWidth)).append("' class='cut' />\n");
        svg.append(String.format("<text x='%.1f' y='%.1f' class='label' text-anchor='middle'>Bottom</text>\n",
                                bottomX + width/2, bottomY - 10));
        
        // Top  
        svg.append("<path d='").append(makeTopPanelPath(topX, topY, width, depth, toothWidth)).append("' class='cut' />\n");
        svg.append(String.format("<text x='%.1f' y='%.1f' class='label' text-anchor='middle'>Top</text>\n",
                                topX + width/2, topY - 10));
        svg.append(engravings.render(TOP, new Bounds(topX + thickness, topY + thickness, width - 2 * thickness, depth - 2 * thickness)));

        // Back
        svg.append("<path d='").append(makeFrontPanelPath(backX, backY, width, height, toothWidth)).append("' class='cut' />\n");
        svg.append(String.format("<text x='%.1f' y='%.1f' class='label' text-anchor='middle'>Back</text>\n",
                                backX + width/2, backY - 10));
        svg.append(engravings.render(BACK, new Bounds(backX, backY, width, height)));

        svg.append("</svg>");
        return svg.toString();
    }
}