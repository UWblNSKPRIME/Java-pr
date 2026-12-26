package var1;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class StoreTest {

    StoreTest() {
    }

    @Test
    void addNewClothesMergesExactMatches() {
        Store store = new Store("Store");
        Clothes first = new BasicClothes("Top", Size.S, 100.0, "Blue");
        Clothes copy = new BasicClothes("Top", Size.S, 100.0, "Blue");
        store.addNewClothes(first, 2);
        store.addNewClothes(copy, 3);
        assertEquals(1, store.size());
        assertSame(first, store.getClothes(0));
        assertEquals(5, store.getQuantity(0));

        store.addNewClothes(new Jeans("Top", Size.S, 100.0, "Blue", 100.0, 300), 1);
        assertEquals(2, store.size());
        assertEquals(1, store.getQuantity(1));
    }

    @Test
    void rejectsInvalidAdditions() {
        Store store = new Store("Store");
        assertThrows(IllegalArgumentException.class, () -> store.addNewClothes(null, 1));
        assertThrows(IllegalArgumentException.class,
                () -> store.addNewClothes(new BasicClothes("Top", Size.S, 1.0, "Blue"), 0));
        assertEquals(0, store.size());
    }

    @Test
    void searchesWithoutMutation() {
        Store store = new Store("Store");
        store.addNewClothes(new BasicClothes("Top", Size.S, 100.0, "Blue"), 2);
        store.addNewClothes(new Jeans("Denim", Size.XL, 400.0, "Navy", 108.0, 350), 4);
        ArrayList<Clothes> snapshot = new ArrayList<>();
        for (int i = 0; i < store.size(); i++) snapshot.add(store.getClothes(i));

        assertEquals(1, store.findByName("top").size());
        assertEquals(1, store.findBySize(Size.XL).size());
        assertEquals(1, store.findByMaxPrice(150.0).size());
        assertEquals(2, store.size());
        assertSame(snapshot.get(0), store.getClothes(0));
        assertSame(snapshot.get(1), store.getClothes(1));
    }

    @Test
    void savesAndLoadsQuantities(@TempDir Path directory) throws IOException {
        File file = directory.resolve("input.txt").toFile();
        Store store = new Store("Store");
        store.addNewClothes(new BasicClothes("Top", Size.S, 100.0, "Blue"), 2);
        store.addNewClothes(new BasicClothes("Top", Size.S, 100.0, "Blue"), 3);
        store.addNewClothes(new FormalShirt("Classic", Size.M, 700.0, "White", true, 40.0), 1);
        ClothesFile.saveStore(file, store);

        String text = Files.readString(file.toPath(), StandardCharsets.UTF_8);
        assertTrue(text.contains("BasicClothes\tTop\tS\t100.0\tBlue\t5"));
        assertTrue(text.contains("FormalShirt\tClassic\tM\t700.0\tWhite\ttrue\t40.0\t1"));

        Store loaded = ClothesFile.loadStore(file);
        assertEquals(2, loaded.size());
        assertEquals(5, loaded.getQuantity(0));
        assertEquals(1, loaded.getQuantity(1));
        assertEquals(40.0, ((FormalShirt) loaded.getClothes(1)).getCollarSize());
    }

    @Test
    void rejectsInvalidQuantityInFile(@TempDir Path directory) throws IOException {
        File file = directory.resolve("input.txt").toFile();
        Files.writeString(file.toPath(), "BasicClothes\tTop\tS\t100.0\tBlue\t0\n", StandardCharsets.UTF_8);
        IOException error = assertThrows(IOException.class, () -> ClothesFile.loadStore(file));
        assertTrue(error.getMessage().contains("Line 1"));
    }
}

