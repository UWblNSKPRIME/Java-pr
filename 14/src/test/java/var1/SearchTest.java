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

class SearchTest {

    SearchTest() {
    }

    @Test
    void searchesByFourCriteria() {
        ArrayList<Clothes> clothes = sample();
        String name = run("1\n1\ndenim\n5\n", clothes);
        assertTrue(name.contains("Jeans{"));
        assertFalse(name.contains("Shirts{"));

        String size = run("1\n2\nm\n5\n", clothes);
        assertTrue(size.contains("name='Classic'"));
        assertFalse(size.contains("name='Denim'"));

        String price = run("1\n3\n350\n5\n", clothes);
        assertTrue(price.contains("name='Top'"));
        assertTrue(price.contains("name='Denim'"));
        assertFalse(price.contains("name='Classic'"));

        String color = run("1\n4\nBLU\n5\n", clothes);
        assertTrue(color.contains("name='Top'"));
        assertTrue(color.contains("name='Casual'"));
        assertFalse(color.contains("name='Classic'"));
        assertEquals(5, clothes.size());
    }

    @Test
    void reportsEmptyResultsAndBack() {
        String missing = run("1\n1\nabsent\n1\n2\nXS\n5\n", sample());
        assertEquals(2, missing.split("No matching clothes found\\.", -1).length - 1);
        String back = run("1\n0\n3\n5\n", sample());
        assertTrue(back.contains("No clothes yet.") == false);
        assertFalse(back.contains("No matching clothes found."));
    }

    @Test
    void invalidSearchInputKeepsCollection() {
        ArrayList<Clothes> clothes = sample();
        String output = run("1\n9\n1\n3\nNaN\n1\n3\n-1\n5\n", clothes);
        assertEquals(3, output.split("Invalid data:", -1).length - 1);
        assertEquals(5, clothes.size());
    }

    @Test
    void searchDoesNotMutateCollection() {
        ArrayList<Clothes> clothes = sample();
        ArrayList<Clothes> before = new ArrayList<>(clothes);
        run("1\n1\n\n1\n3\n0\n5\n", clothes);
        assertEquals(before.size(), clothes.size());
        for (int i = 0; i < before.size(); i++) {
            assertSame(before.get(i), clothes.get(i));
        }
    }

    private ArrayList<Clothes> sample() {
        ArrayList<Clothes> clothes = new ArrayList<>();
        clothes.add(new BasicClothes("Top", Size.S, 200.0, "Blue"));
        clothes.add(new Pants("Chino", Size.L, 500.0, "Black", 104.0));
        clothes.add(new Shirts("Casual", Size.M, 300.0, "Blue", false));
        clothes.add(new Jeans("Denim", Size.XL, 350.0, "Navy", 108.0, 350));
        clothes.add(new FormalShirt("Classic", Size.M, 700.0, "White", true, 40.0));
        return clothes;
    }

    private String run(String input, ArrayList<Clothes> clothes) {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(capture);
            try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
                Main.run(clothes, scanner);
            }
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        return output.toString(StandardCharsets.UTF_8);
    }
}

