/*

LatticePattern.java
cuts a random lattice of rounded holes into a crate wall (a Voronoi pattern)

Sarah Rawls - smr23a
Akram Idriss - ami22a
Isaac England - ile22a

How it works:
  1. scatter one seed point per grid cell, nudged randomly so the grid doesn't show
  2. each seed's hole is the part of the wall closer to it than to any other seed
     (its Voronoi cell), pulled back by half a strut from every neighbour, so a
     strut of wood is left between every pair of holes
  3. holes that end up too small to cut cleanly are dropped
  4. every corner is rounded, then each hole becomes a closed cut path

Every Voronoi cell is convex, so step 2 is just the wall rectangle cut down by
one straight line per neighbour, and no geometry library is needed.

*/
package jimothypackage;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import engraving.Bounds;

/**
 * A random lattice of rounded holes (a Voronoi pattern) for cutting into a crate wall. The same
 * strut, cell size and seed always give the same pattern; see the comment at the top of this file
 * for how the holes are made.
 */
public final class LatticePattern
{
    public static final double DEFAULT_STRUT = 6.0; // mm of wood between holes (2x the 3 mm material)
    public static final double DEFAULT_CELL = 35.0; // mm, roughly how big each hole is
    public static final long DEFAULT_SEED = 1;

    public static final double MIN_STRUT = 2.0;    // thinner than this burns through or snaps

    private static final double JITTER = 0.35;     // how far a seed may wander from its grid spot (fraction of a cell)
    private static final double EPS = 1e-9;

    private final double strut;
    private final double cellSize;
    private final long seed;

    public LatticePattern(double strut, double cellSize, long seed)
    {
        if (strut < MIN_STRUT)
        {
            throw new IllegalArgumentException("strut must be at least " + MIN_STRUT + " mm, got " + strut);
        }
        if (cellSize < 3 * strut)
        {
            throw new IllegalArgumentException("cell size must be at least 3x the strut (" + (3 * strut) + " mm), got " + cellSize);
        }
        this.strut = strut;
        this.cellSize = cellSize;
        this.seed = seed;
    }

    public static LatticePattern standard()
    {
        return new LatticePattern(DEFAULT_STRUT, DEFAULT_CELL, DEFAULT_SEED);
    }

    public double strut() { return strut; }
    public double cellSize() { return cellSize; }
    public long seed() { return seed; }

    public String describe()
    {
        return String.format("lattice (strut %.1f mm, cell %.1f mm, seed %d)", strut, cellSize, seed);
    }

    // ---- reading the options off the command line ----

    // pulls --lattice, --strut, --cell and --seed (and their values) out of args
    // returns the pattern, or null if none of them were given
    public static LatticePattern takeFromArgs(List<String> args)
    {
        boolean wanted = false;
        double strutMm = DEFAULT_STRUT;
        double cellMm = DEFAULT_CELL;
        long seedValue = DEFAULT_SEED;

        Iterator<String> it = args.iterator();
        while (it.hasNext())
        {
            String arg = it.next();
            switch (arg)
            {
                case "--lattice" -> { it.remove(); wanted = true; }
                case "--strut" -> { it.remove(); strutMm = number(it, arg); wanted = true; }
                case "--cell" -> { it.remove(); cellMm = number(it, arg); wanted = true; }
                case "--seed" ->
                {
                    it.remove();
                    double s = number(it, arg);
                    if (s != Math.rint(s)) throw new IllegalArgumentException("--seed must be a whole number");
                    seedValue = (long) s;
                    wanted = true;
                }
                default -> { }
            }
        }
        return wanted ? new LatticePattern(strutMm, cellMm, seedValue) : null;
    }

    private static double number(Iterator<String> it, String option)
    {
        if (!it.hasNext()) throw new IllegalArgumentException(option + " needs a number after it");
        String value = it.next();
        it.remove();
        try
        {
            return Double.parseDouble(value);
        }
        catch (NumberFormatException e)
        {
            throw new IllegalArgumentException(option + " needs a number after it, got: " + value);
        }
    }

    // ---- the pattern ----

    // one closed cut path holding every hole in the area, or "" if no hole fits
    // salt makes each wall different while the same seed always gives the same crate
    public String holesPath(Bounds area, long salt)
    {
        StringBuilder path = new StringBuilder();
        for (List<double[]> hole : holes(area, salt))
        {
            if (path.length() > 0) path.append(' ');
            path.append(roundedPath(hole, strut * 0.75));
        }
        return path.toString();
    }

    // the holes as polygons (corners not yet rounded), each listed clockwise on the page
    List<List<double[]>> holes(Bounds area, long salt)
    {
        List<List<double[]>> holes = new ArrayList<>();
        if (area == null || area.width() < cellSize * 0.5 || area.height() < cellSize * 0.5) return holes;

        List<double[]> seeds = seeds(area, new Random(seed * 1_000_003L + salt));
        double minArea = (1.5 * strut) * (1.5 * strut);

        for (int i = 0; i < seeds.size(); i++)
        {
            double[] me = seeds.get(i);
            List<double[]> cell = rectangle(area);

            for (int j = 0; j < seeds.size() && cell.size() >= 3; j++)
            {
                if (i == j) continue;
                double[] other = seeds.get(j);
                double nx = other[0] - me[0];
                double ny = other[1] - me[1];
                double len = Math.hypot(nx, ny);
                if (len < EPS) continue;
                nx /= len;
                ny /= len;
                // keep points at least half a strut on my side of the line halfway to the other seed
                double limit = ((me[0] + other[0]) / 2 * nx + (me[1] + other[1]) / 2 * ny) - strut / 2;
                cell = clip(cell, nx, ny, limit);
            }

            if (cell.size() >= 3 && area(cell) >= minArea) holes.add(cell);
        }
        return holes;
    }

    // a jittered grid: evenly spread, but not in rows
    private List<double[]> seeds(Bounds area, Random random)
    {
        int cols = Math.max(1, (int) Math.round(area.width() / cellSize));
        int rows = Math.max(1, (int) Math.round(area.height() / cellSize));
        double cw = area.width() / cols;
        double ch = area.height() / rows;

        List<double[]> seeds = new ArrayList<>();
        for (int r = 0; r < rows; r++)
        {
            for (int c = 0; c < cols; c++)
            {
                double x = area.x() + (c + 0.5) * cw + (random.nextDouble() * 2 - 1) * JITTER * cw;
                double y = area.y() + (r + 0.5) * ch + (random.nextDouble() * 2 - 1) * JITTER * ch;
                seeds.add(new double[] { x, y });
            }
        }
        return seeds;
    }

    // clockwise on the page (SVG y points down)
    private static List<double[]> rectangle(Bounds b)
    {
        List<double[]> poly = new ArrayList<>();
        poly.add(new double[] { b.x(), b.y() });
        poly.add(new double[] { b.x() + b.width(), b.y() });
        poly.add(new double[] { b.x() + b.width(), b.y() + b.height() });
        poly.add(new double[] { b.x(), b.y() + b.height() });
        return poly;
    }

    // keeps the part of a convex polygon where x*nx + y*ny <= limit (Sutherland-Hodgman, one edge)
    static List<double[]> clip(List<double[]> poly, double nx, double ny, double limit)
    {
        List<double[]> out = new ArrayList<>();
        int n = poly.size();
        for (int k = 0; k < n; k++)
        {
            double[] a = poly.get(k);
            double[] b = poly.get((k + 1) % n);
            double da = a[0] * nx + a[1] * ny - limit;
            double db = b[0] * nx + b[1] * ny - limit;

            if (da <= 0) out.add(a);
            if ((da < 0 && db > 0) || (da > 0 && db < 0))
            {
                double t = da / (da - db);
                out.add(new double[] { a[0] + t * (b[0] - a[0]), a[1] + t * (b[1] - a[1]) });
            }
        }
        return withoutDuplicates(out);
    }

    private static List<double[]> withoutDuplicates(List<double[]> poly)
    {
        List<double[]> out = new ArrayList<>();
        for (double[] p : poly)
        {
            if (out.isEmpty() || Math.hypot(p[0] - out.get(out.size() - 1)[0], p[1] - out.get(out.size() - 1)[1]) > 1e-6)
            {
                out.add(p);
            }
        }
        while (out.size() > 1 && Math.hypot(out.get(0)[0] - out.get(out.size() - 1)[0], out.get(0)[1] - out.get(out.size() - 1)[1]) <= 1e-6)
        {
            out.remove(out.size() - 1);
        }
        return out;
    }

    static double area(List<double[]> poly)
    {
        double twice = 0;
        for (int k = 0; k < poly.size(); k++)
        {
            double[] a = poly.get(k);
            double[] b = poly.get((k + 1) % poly.size());
            twice += a[0] * b[1] - b[0] * a[1];
        }
        return Math.abs(twice) / 2;
    }

    // the polygon as a closed path with every corner rounded off by an arc of (up to) radius
    static String roundedPath(List<double[]> poly, double radius)
    {
        int n = poly.size();
        StringBuilder path = new StringBuilder();

        for (int k = 0; k < n; k++)
        {
            double[] prev = poly.get((k + n - 1) % n);
            double[] v = poly.get(k);
            double[] next = poly.get((k + 1) % n);

            double ax = prev[0] - v[0], ay = prev[1] - v[1];
            double bx = next[0] - v[0], by = next[1] - v[1];
            double la = Math.hypot(ax, ay), lb = Math.hypot(bx, by);
            ax /= la; ay /= la;
            bx /= lb; by /= lb;

            double angle = Math.acos(Math.max(-1, Math.min(1, ax * bx + ay * by))); // inside angle at v
            double tanHalf = Math.tan(angle / 2);
            double t = radius / tanHalf;                 // how far back along each edge the arc starts
            double maxT = Math.min(la, lb) / 2;          // never eat more than half an edge
            double r = radius;
            if (t > maxT)
            {
                t = maxT;
                r = t * tanHalf;
            }

            double sx = v[0] + ax * t, sy = v[1] + ay * t; // arc start (on the edge coming in)
            double ex = v[0] + bx * t, ey = v[1] + by * t; // arc end (on the edge going out)

            path.append(String.format(k == 0 ? "M %.3f %.3f " : "L %.3f %.3f ", sx, sy));
            path.append(String.format("A %.3f %.3f 0 0 1 %.3f %.3f ", r, r, ex, ey));
        }
        path.append("Z");
        return path.toString();
    }
}
