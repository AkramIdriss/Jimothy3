/*

MainAppOptionsTest.java
the one-line options every box shares: --thickness, --clearance and --output

Sarah Rawls - smr23a
Akram Idriss - ami22a
Isaac England - ile22a

*/
package jimothypackage;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

public class MainAppOptionsTest {

    private static List<String> args(String... a) {
        return new ArrayList<>(List.of(a));
    }

    /** The option and its value come out of the list; everything else stays in order. */
    @Test
    public void optionIsTakenOutWithItsValue() {
        List<String> a = args("100", "80", "--thickness", "3", "60", "5");
        assertEquals("3", MainApp.takeOption(a, "--thickness"));
        assertEquals(List.of("100", "80", "60", "5"), a);
    }

    @Test
    public void missingOptionGivesNullAndChangesNothing() {
        List<String> a = args("100", "80", "60", "5");
        assertNull(MainApp.takeOption(a, "--output"));
        assertEquals(4, a.size());
    }

    @Test
    public void optionWithoutAValueIsAnError() {
        for (List<String> a : List.of(args("1", "--output"), args("1", "--output", "--no-preview"))) {
            try {
                MainApp.takeOption(a, "--output");
                fail("accepted " + a);
            } catch (IllegalArgumentException e) {
                assertEquals("--output needs a value after it", e.getMessage());
            }
        }
    }

    @Test
    public void numbersAreChecked() {
        assertEquals(6.35, MainApp.number("--thickness", "6.35"), 0);
        try {
            MainApp.number("--thickness", "abc");
            fail("accepted abc");
        } catch (IllegalArgumentException e) {
            assertEquals("--thickness needs a number after it, got: abc", e.getMessage());
        }
    }

    /** A bare name goes to Downloads; a path with a folder is used as given; ~/ is the home folder. */
    @Test
    public void outputPathsResolve() {
        String home = System.getProperty("user.home");
        assertEquals(home + "/Downloads/box.svg", MainApp.resolveOutputPath("box.svg"));
        assertEquals("/tmp/cuts/box.svg", MainApp.resolveOutputPath("/tmp/cuts/box.svg"));
        assertEquals("cuts/box.svg", MainApp.resolveOutputPath("cuts/box.svg"));
        assertEquals(home + "/Desktop/box.svg", MainApp.resolveOutputPath("~/Desktop/box.svg"));
    }
}
