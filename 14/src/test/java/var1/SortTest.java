package var1;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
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
    void menuSortsByNamePriceAndSize() {
        ArrayList<Clothes> items = sample();
        ArrayList<Clothes> before = new ArrayList<>(items);

        String byName = run("4\n1\n5\n", items);
        assertTrue(indexOf(byName, "name='apple'") < indexOf(byName, "name='Beta'"));
        assertTrue(indexOf(byName, "name='Beta'") < indexOf(byName, "name='Zebra'"));

        String byPrice = run("4\n2\n5\n", items);
        assertTrue(indexOf(byPrice, "price=10.0") < indexOf(byPrice, "price=20.0"));
        assertTrue(indexOf(byPrice, "price=20.0") < indexOf(byPrice, "price=50.0"));

        String bySize = run("4\n3\n5\n", items);
        assertTrue(indexOf(bySize, "size='XS'") < indexOf(bySize, "size='M'"));
        assertTrue(indexOf(bySize, "size='M'") < indexOf(bySize, "size='L'"));

        assertEquals(before.size(), items.size());
        for (int i = 0; i < before.size(); i++) assertSame(before.get(i), items.get(i));
    }

    @Test
    void handlesEmptyOneAndEqualValues() {
        String empty = run("4\n1\n5\n", new ArrayList<>());
        assertTrue(empty.contains("No clothes yet."));
        assertTrue(empty.endsWith("Goodbye." + System.lineSeparator()));

        ArrayList<Clothes> one = new ArrayList<>();
        one.add(new BasicClothes("Only", Size.M, 10, "Blue"));
        String single = run("4\n2\n5\n", one);
        assertTrue(single.contains("name='Only'"));
        assertEquals(1, one.size());

        ArrayList<Clothes> equal = new ArrayList<>();
        equal.add(new BasicClothes("Same", Size.M, 10, "Blue"));
        equal.add(new Pants("Same", Size.M, 10, "Blue", 100));
        equal.add(new Shirts("Same", Size.M, 10, "Blue", false));
        String ties = run("4\n1\n5\n", equal);
        assertEquals(3, ties.split("name='Same'", -1).length - 1);
        assertFalse(ties.contains("Invalid data:"));
    }

    @Test
    void backAndInvalidInputKeepMenuAlive() {
        String back = run("4\n0\n5\n", sample());
        assertFalse(back.contains("name='Zebra'"));
        assertFalse(back.contains("Invalid data:"));
        assertTrue(back.endsWith("Goodbye." + System.lineSeparator()));

        String invalid = run("9\n4\n9\n5\n", new ArrayList<>());
        assertEquals(2, invalid.split("Invalid", -1).length - 1);
        assertTrue(invalid.endsWith("Goodbye." + System.lineSeparator()));
    }

    @Test
    void comparatorsAreDeterministic() {
        ArrayList<Clothes> items = sample();
        Collections.shuffle(items);
        ArrayList<Clothes> first = new ArrayList<>(items);
        ArrayList<Clothes> second = new ArrayList<>(items);
        Collections.sort(first, new Comparator<Clothes>() {
            @Override
            public int compare(Clothes left, Clothes right) {
                int result = Double.compare(left.getPrice(), right.getPrice());
                return result != 0 ? result : left.compareTo(right);
            }
        });
        Collections.sort(second, new Comparator<Clothes>() {
            @Override
            public int compare(Clothes left, Clothes right) {
                int result = Double.compare(left.getPrice(), right.getPrice());
                return result != 0 ? result : left.compareTo(right);
            }
        });
        assertEquals(first, second);
    }

    private int indexOf(String text, String needle) {
        int at = text.indexOf(needle);
        assertTrue(at >= 0, "Missing " + needle + " in " + text);
        return at;
    }

    private ArrayList<Clothes> sample() {
        ArrayList<Clothes> items = new ArrayList<>();
        items.add(new Jeans("Zebra", Size.L, 50, "Black", 100, 300));
        items.add(new Pants("apple", Size.M, 20, "Blue", 100));
        items.add(new FormalShirt("Moon", Size.S, 40, "White", true, 40));
        items.add(new Shirts("Beta", Size.XS, 10, "Red", false));
        return items;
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
