package var1;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SortTest {

    SortTest() {
    }

    @Test
    void parentIsAbstractAndComparable() {
        assertTrue(java.lang.reflect.Modifier.isAbstract(Clothes.class.getModifiers()));
        assertTrue(Comparable.class.isAssignableFrom(Clothes.class));
    }

    @Test
    void compareToUsesNameAndIsAntisymmetric() {
        BasicClothes first = new BasicClothes("Alpha", Size.M, 10, "Blue");
        BasicClothes second = new BasicClothes("Beta", Size.S, 1, "Red");
        assertTrue(first.compareTo(second) < 0);
        assertTrue(second.compareTo(first) > 0);
        assertEquals(0, first.compareTo(new BasicClothes("Alpha", Size.M, 10, "Blue")));
        assertThrows(IllegalArgumentException.class, () -> first.compareTo(null));
    }

    @Test
    void sortsEmptyOneAndSeveralItems() {
        ArrayList<Clothes> items = new ArrayList<>();
        Collections.sort(items);
        assertTrue(items.isEmpty());
        String empty = run("4\n5\n", items);
        assertTrue(empty.contains("No clothes yet."));
        assertTrue(empty.endsWith("Goodbye." + System.lineSeparator()));

        items.add(new BasicClothes("Only", Size.M, 1, "Blue"));
        Collections.sort(items);
        assertEquals("Only", items.get(0).getName());

        items.clear();
        items.add(new Jeans("Zebra", Size.L, 50, "Black", 100, 300));
        items.add(new Pants("apple", Size.M, 20, "Blue", 100));
        items.add(new FormalShirt("Moon", Size.S, 40, "White", true, 40));
        items.add(new Shirts("Beta", Size.XS, 10, "Red", false));
        Collections.sort(items);
        assertEquals("apple", items.get(0).getName());
        assertEquals("Beta", items.get(1).getName());
        assertEquals("Moon", items.get(2).getName());
        assertEquals("Zebra", items.get(3).getName());
    }

    @Test
    void menuOptionFourPrintsSortedWithoutMutation() {
        ArrayList<Clothes> items = new ArrayList<>();
        items.add(new Jeans("Zebra", Size.L, 50, "Black", 100, 300));
        items.add(new Pants("apple", Size.M, 20, "Blue", 100));
        items.add(new Shirts("Beta", Size.XS, 10, "Red", false));
        ArrayList<Clothes> before = new ArrayList<>(items);

        String output = run("4\n5\n", items);
        int apple = output.indexOf("name='apple'");
        int beta = output.indexOf("name='Beta'");
        int zebra = output.indexOf("name='Zebra'");
        assertTrue(apple > 0 && beta > apple && zebra > beta, output);
        assertSame(before.get(0), items.get(0));
        assertSame(before.get(1), items.get(1));
        assertSame(before.get(2), items.get(2));
    }

    @Test
    void invalidInputKeepsMenuAlive() {
        String output = run("9\n4\n5\n", new ArrayList<>());
        assertTrue(output.contains("Invalid choice."));
        assertTrue(output.contains("No clothes yet."));
        assertTrue(output.endsWith("Goodbye." + System.lineSeparator()));
    }

    private String run(String input, ArrayList<Clothes> items) {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(capture);
            try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
                Main.run(items, scanner);
            }
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        return output.toString(StandardCharsets.UTF_8);
    }
}
