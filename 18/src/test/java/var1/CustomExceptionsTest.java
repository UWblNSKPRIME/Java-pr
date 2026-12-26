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

class CustomExceptionsTest {

    CustomExceptionsTest() {
    }

    @Test
    void shouldThrowInvalidFieldValueExceptionOnInvalidFields() {
        assertThrows(InvalidFieldValueException.class,
                () -> new BasicClothes("", Size.M, 10, "Blue"));
        assertThrows(InvalidFieldValueException.class,
                () -> new BasicClothes("Coat", Size.M, -5, "Blue"));
        Clothes item = new Shirts("Shirt", Size.M, 10, "White", true);
        assertThrows(InvalidFieldValueException.class, () -> item.setColor(" "));
        assertThrows(InvalidFieldValueException.class, () -> item.setSize(null));
        assertThrows(InvalidFieldValueException.class,
                () -> new Pants("P", Size.M, 10, "Black", 0));
    }

    @Test
    void shouldThrowObjectNotFoundExceptionWhenDeletingNonExistingObject() {
        Store store = new Store("Store");
        Clothes cl = new Pants("Missing", Size.M, 100, "Blue", 100);
        assertThrows(ObjectNotFoundException.class, () -> store.delete(cl));
    }

    @Test
    void shouldThrowObjectNotFoundExceptionWhenUpdatingNonExistingObject() {
        Store store = new Store("Store");
        Clothes oldItem = new Shirts("Old", Size.S, 50, "Red", false);
        Clothes newItem = new Shirts("New", Size.S, 60, "Red", true);
        assertThrows(ObjectNotFoundException.class, () -> store.update(oldItem, newItem));
    }

    @Test
    void customExceptionsAreHandledInMenuAndReturnToMenu() {
        Store store = new Store("Store");
        store.addNewClothes(new BasicClothes("Coat", Size.M, 100, "Black"), 1);

        String output = run(store, "2\n1\nBadName\nM\n-10\nBlack\n3\n1\n3\n-5\n3\n1\n1\nValidCoat\n5\n7\n");
        assertEquals(2, output.split("Error: ", -1).length - 1);
        assertTrue(output.contains("Updated."));
        assertTrue(output.endsWith("Goodbye." + System.lineSeparator()));
        assertEquals("ValidCoat", store.getClothes(0).getName());
    }

    private String run(Store store, String input) {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(capture);
            try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
                Main.run(store, scanner);
            }
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        return output.toString(StandardCharsets.UTF_8);
    }
}
