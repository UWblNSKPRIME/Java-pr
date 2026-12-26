package var1;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    MainTest() {
    }

    @Test
    void createsAndShowsAllTypes() {
        String output = run("5\n2\n0\n2\n1\nCoat\nm\n10\nBlue\n"
                + "2\n2\nPants\nL\n20\nBlack\n100\n"
                + "2\n3\nShirt\nS\n30\nWhite\nyes\n"
                + "2\n4\nJeans\nXL\n40\nBlue\n105\n12\n"
                + "2\n5\nFormal\nM\n50\nWhite\nfalse\n40\n5\n7\n");
        assertTrue(output.contains("No clothes yet."));
        assertTrue(output.contains("Clothes{name='Coat', size='M', price=10.0, color='Blue'}"));
        assertTrue(output.contains("Pants{Clothes{name='Pants'"));
        assertTrue(output.contains("Shirts{Clothes{name='Shirt'"));
        assertTrue(output.contains("Jeans{Pants{Clothes{name='Jeans'"));
        assertTrue(output.contains("denimDensity=12"));
        assertTrue(output.contains("FormalShirt{Shirts{Clothes{name='Formal'"));
        assertTrue(output.contains("collarSize=40.0"));
        assertEquals(5, output.split("Created:", -1).length - 1);
        assertTrue(output.endsWith("Goodbye." + System.lineSeparator()));
    }

    @Test
    void invalidInputKeepsMenuAlive() {
        String[] inputs = {"abc\n", "\n", "2\n9\n", "2\n\n",
                "2\n1\nItem\nBAD\n", "2\n1\nItem\nM\nabc\n",
                "2\n1\nItem\nM\n\n", "2\n1\n\nM\n1\nBlue\n",
                "2\n1\nItem\nM\n1\n\n", "2\n1\nItem\nM\nNaN\nBlue\n",
                "2\n1\nItem\nM\nInfinity\nBlue\n", "2\n1\nItem\nM\n-1\nBlue\n",
                "2\n2\nItem\nM\n1\nBlue\n0\n", "2\n2\nItem\nM\n1\nBlue\noops\n",
                "2\n3\nItem\nM\n1\nBlue\nmaybe\n", "2\n3\nItem\nM\n1\nBlue\n\n",
                "2\n4\nItem\nM\n1\nBlue\n100\n0\n",
                "2\n4\nItem\nM\n1\nBlue\n100\n1.5\n",
                "2\n4\nItem\nM\n1\nBlue\n100\n2147483648\n",
                "2\n5\nItem\nM\n1\nBlue\ntrue\nNaN\n",
                "2\n5\nItem\nM\n1\nBlue\ntrue\nInfinity\n",
                "2\n5\nItem\nM\n1\nBlue\ntrue\n0\n"};
        for (String input : inputs) {
            String output = run(input + "5\n7\n");
            assertTrue(output.contains("Invalid") || output.contains("Error:"), input);
            assertTrue(output.contains("No clothes yet."), input);
            assertFalse(output.contains("Created:"), input);
            assertTrue(output.endsWith("Goodbye." + System.lineSeparator()), input);
        }
    }

    @Test
    void acceptsOnlyExplicitBooleans() {
        for (String value : new String[]{"true", "YES", "false", "No"}) {
            String output = run("2\n3\nShirt\nM\n0\nWhite\n" + value + "\n7\n");
            boolean expected = value.equals("true") || value.equals("YES");
            assertTrue(output.contains("longSleeve=" + expected));
            assertFalse(output.contains("Invalid data:"));
        }
    }

    @Test
    void endOfInputIsGraceful() {
        assertTrue(run("").contains("Input ended. Goodbye."));
        assertTrue(run("2\n").contains("Input ended. Goodbye."));
        for (String type : new String[]{"1", "2", "3", "4", "5"}) {
            String complete = "2\n" + type + "\nItem\nM\n1\nBlue\n";
            if (type.equals("2") || type.equals("4")) complete += "100\n";
            if (type.equals("3") || type.equals("5")) complete += "true\n";
            if (type.equals("4")) complete += "12\n";
            if (type.equals("5")) complete += "40\n";
            for (int end = 0; end < complete.length(); end++) {
                if (complete.charAt(end) != '\n') continue;
                String output = run(complete.substring(0, end + 1));
                assertTrue(output.contains("Input ended. Goodbye."));
                if (end < complete.length() - 1) assertFalse(output.contains("Created:"));
            }
        }
    }

    @Test
    void runPreservesCollectionAndDoesNotCloseScanner() {
        ArrayList<Clothes> clothes = new ArrayList<>();
        try (Scanner scanner = new Scanner("2\n4\nJeans\nM\n1\nBlue\n100\n12\n7\nremaining\n")) {
            Main.run(clothes, scanner);
            assertEquals(1, clothes.size());
            assertInstanceOf(Jeans.class, clothes.get(0));
            assertEquals("remaining", scanner.nextLine());
        }
        try (Scanner scanner = new Scanner("2\n5\nIncomplete\n")) {
            Main.run(clothes, scanner);
            assertEquals(1, clothes.size());
            assertFalse(scanner.hasNextLine());
        }
    }

    private String run(String input) {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(capture);
            try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
                Main.run(new ArrayList<>(), scanner);
            }
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        return output.toString(StandardCharsets.UTF_8);
    }
}

