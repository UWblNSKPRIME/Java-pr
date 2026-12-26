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

class UpdateDeleteTest {

    UpdateDeleteTest() {
    }

    @Test
    void updateReplacesObjectKeepsQuantityAndReturnsFalseWhenMissing() {
        Store store = new Store("Store");
        Clothes oldItem = new Pants("Chino", Size.M, 100, "Black", 100);
        store.addNewClothes(oldItem, 3);
        Clothes fresh = new Pants("JeansCut", Size.L, 200, "Blue", 110);

        assertTrue(store.update(oldItem, fresh));
        assertEquals(1, store.size());
        assertSame(fresh, store.getClothes(0));
        assertEquals(3, store.getQuantity(0));

        Clothes missing = new Shirts("Absent", Size.S, 10, "Red", true);
        assertThrows(ObjectNotFoundException.class, () -> store.update(missing, fresh));
        assertThrows(ObjectNotFoundException.class, () -> store.update(null, fresh));
        assertThrows(InvalidFieldValueException.class, () -> store.update(fresh, null));
    }

    @Test
    void deleteRemovesObjectAndKeepsQuantitiesAligned() {
        Store store = new Store("Store");
        Clothes first = new BasicClothes("Top", Size.S, 50, "Blue");
        Clothes second = new Jeans("Denim", Size.XL, 300, "Navy", 108, 350);
        store.addNewClothes(first, 2);
        store.addNewClothes(second, 5);

        assertTrue(store.delete(first));
        assertEquals(1, store.size());
        assertSame(second, store.getClothes(0));
        assertEquals(5, store.getQuantity(0));
        assertThrows(ObjectNotFoundException.class, () -> store.delete(first));
        assertTrue(store.delete(second));
        assertEquals(0, store.size());
        assertThrows(ObjectNotFoundException.class, () -> store.delete(null));
    }

    @Test
    void menuModifyAndDeleteWorkAndReportNotFound() {
        ArrayList<Clothes> items = new ArrayList<>();
        items.add(new BasicClothes("Coat", Size.M, 100, "Black"));
        items.add(new Pants("Trouser", Size.L, 200, "Gray", 102));

        String modified = run("3\n1\n1\nJacket\n5\n7\n", items);
        assertTrue(modified.contains("Updated."));
        assertTrue(modified.contains("name='Jacket'"));

        String badIndex = run("3\n99\n4\n99\n5\n7\n", items);
        assertEquals(2, badIndex.split("Number out of range", -1).length - 1);

        String badValue = run("3\n1\n3\n-50\n5\n7\n", items);
        assertTrue(badValue.contains("Error:"));

        String deleted = run("4\n1\nyes\n5\n7\n", items);
        assertTrue(deleted.contains("Deleted."));
        assertEquals(1, items.size());

        String cancelled = run("4\n1\nno\n5\n7\n", items);
        assertTrue(cancelled.contains("Cancelled."));
        assertEquals(1, items.size());
    }

    @Test
    void emptyCollectionHandledGracefully() {
        String output = run("3\n4\n5\n7\n", new ArrayList<>());
        assertEquals(3, output.split("No clothes yet\\.", -1).length - 1);
        assertFalse(output.contains("Exception"));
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
