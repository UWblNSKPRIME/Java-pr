package var1;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    MainTest() {
    }

    @Test
    void createsAndShowsAllTypes() {
        String output = run("4\n1\nCoat\nm\n10\nBlue\n2\nJeans\nL\n20\nBlack\n100"
                + "\n3\nShirt\nS\n30\nWhite\nyes\n4\n0\n");
        assertTrue(output.contains("No clothes yet."));
        assertTrue(output.contains("Clothes{name='Coat', size='M', price=10.0, color='Blue'}"));
        assertTrue(output.contains("Pants{Clothes{name='Jeans'"));
        assertTrue(output.contains("length=100.0"));
        assertTrue(output.contains("Shirts{Clothes{name='Shirt'"));
        assertTrue(output.contains("longSleeve=true"));
        assertEquals(3, output.split("Created:", -1).length - 1);
        assertTrue(output.endsWith("Goodbye." + System.lineSeparator()));
    }

    @Test
    void invalidInputKeepsMenuAlive() {
        String[] inputs = {"abc\n", "\n", "1\nItem\nBAD\n", "1\nItem\nM\nabc\n",
                "1\nItem\nM\n\n", "1\n\nM\n1\nBlue\n", "1\nItem\nM\n1\n\n",
                "1\nItem\nM\nNaN\nBlue\n", "1\nItem\nM\nInfinity\nBlue\n",
                "1\nItem\nM\n-1\nBlue\n", "2\nItem\nM\n1\nBlue\n0\n",
                "2\nItem\nM\n1\nBlue\noops\n", "3\nItem\nM\n1\nBlue\nmaybe\n",
                "3\nItem\nM\n1\nBlue\n\n"};
        for (String input : inputs) {
            String output = run(input + "4\n0\n");
            assertTrue(output.contains("Invalid"), input);
            assertTrue(output.contains("No clothes yet."), input);
            assertFalse(output.contains("Created:"), input);
            assertTrue(output.endsWith("Goodbye." + System.lineSeparator()), input);
        }
    }

    @Test
    void acceptsOnlyExplicitBooleans() {
        for (String value : new String[]{"true", "YES", "false", "No"}) {
            String output = run("3\nShirt\nM\n0\nWhite\n" + value + "\n0\n");
            boolean expected = value.equals("true") || value.equals("YES");
            assertTrue(output.contains("longSleeve=" + expected));
            assertFalse(output.contains("Invalid data:"));
        }
    }

    @Test
    void endOfInputIsGraceful() {
        String[] inputs = {"", "1\n", "2\nItem\n", "2\nItem\nM\n",
                "2\nItem\nM\n1\n", "2\nItem\nM\n1\nBlue\n",
                "3\nItem\nM\n1\nBlue\n"};
        for (String input : inputs) {
            String output = run(input);
            assertTrue(output.contains("Input ended. Goodbye."));
            assertFalse(output.contains("Created:"));
        }
    }

    private String run(String input) {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(capture);
            Main.main(new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        return output.toString(StandardCharsets.UTF_8);
    }
}

