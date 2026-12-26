package var1;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Scanner;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UuidTest {

    UuidTest() {
    }

    @Test
    void uuidGeneratedAndUniqueAndShown() {
        ArrayList<UUID> ids = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            Clothes item = new BasicClothes("Coat", Size.M, 10, "Blue");
            assertNotNull(item.getUuid());
            assertTrue(ids.stream().noneMatch(id -> id.equals(item.getUuid())));
            ids.add(item.getUuid());
            assertTrue(item.toString().contains(item.getUuid().toString()));
        }
        HashSet<UUID> unique = new HashSet<>(ids);
        assertEquals(20, unique.size());
        assertInstanceOf(Identifiable.class, new Pants("P", Size.S, 1, "B", 10));
    }

    @Test
    void storeFindsByUuidStringAndHandlesInvalid() {
        Store store = new Store("Store");
        Clothes item = new Shirts("Top", Size.M, 50, "White", true);
        store.addNewClothes(item, 2);
        assertSame(item, store.findByUuid(item.getUuid().toString()));
        assertSame(item, store.findByUuid(item.getUuid()));
        assertNull(store.findByUuid("not-a-uuid"));
        assertNull(store.findByUuid(""));
        assertNull(store.findByUuid((String) null));
        assertNull(store.findByUuid(UUID.randomUUID()));
    }

    @Test
    void menuUuidSearchWorksWithoutCrashing() {
        ArrayList<Clothes> items = new ArrayList<>();
        Clothes item = new Pants("Trouser", Size.L, 120, "Black", 102);
        items.add(item);
        String id = item.getUuid().toString();

        String found = run("1\n5\n" + id + "\n5\n", items);
        assertTrue(found.contains("Trouser"));
        assertTrue(found.contains(id));

        String invalid = run("1\n5\nbroken\n5\n", items);
        assertTrue(invalid.contains("Invalid UUID format."));
        assertTrue(invalid.endsWith("Goodbye." + System.lineSeparator()));

        String missing = run("1\n5\n" + UUID.randomUUID() + "\n5\n", items);
        assertTrue(missing.contains("Not found."));
        assertEquals(1, items.size());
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
