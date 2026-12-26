package var1;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class ClothesFileTest {
    @TempDir
    Path directory;

    ClothesFileTest() {
    }

    @Test
    void mixedRoundTrip() throws IOException {
        ArrayList<Clothes> expected = new ArrayList<>(List.of(
                new BasicClothes("Одяг\\t\tтест\nрядок\rкінець", Size.XS, 0, "синій\tі\\білий"),
                new Pants("Pants", Size.S, 2.5, "black", 101.5),
                new Shirts("Shirts", Size.M, 3.5, "red", false),
                new Jeans("Jeans", Size.XL, 4.5, "blue", 105.5, 350),
                new FormalShirt("Formal", Size.XXL, 5.5, "white", true, 40.5)));
        File file = directory.resolve("input.txt").toFile();
        ClothesFile.save(file, expected);
        ArrayList<Clothes> actual = ClothesFile.load(file);
        assertEquals(expected, actual);
        for (int i = 0; i < expected.size(); i++) {
            Clothes left = expected.get(i);
            Clothes right = actual.get(i);
            assertEquals(left.getClass(), right.getClass());
            assertEquals(left.getName(), right.getName());
            assertEquals(left.getSize(), right.getSize());
            assertEquals(left.getPrice(), right.getPrice());
            assertEquals(left.getColor(), right.getColor());
            if (left instanceof Pants pants) assertEquals(pants.getLength(), ((Pants) right).getLength());
            if (left instanceof Shirts shirt) assertEquals(shirt.isLongSleeve(), ((Shirts) right).isLongSleeve());
            if (left instanceof Jeans jeans) assertEquals(jeans.getDenimDensity(), ((Jeans) right).getDenimDensity());
            if (left instanceof FormalShirt shirt) assertEquals(shirt.getCollarSize(), ((FormalShirt) right).getCollarSize());
        }
    }

    @Test
    void missingFile() throws IOException {
        File file = directory.resolve("missing.txt").toFile();
        assertTrue(ClothesFile.load(file).isEmpty());
        assertFalse(file.exists());
    }

    @Test
    void emptyRoundTrip() throws IOException {
        Path path = directory.resolve("input.txt");
        Files.writeString(path, "old");
        ClothesFile.save(path.toFile(), new ArrayList<>());
        assertEquals(0, Files.size(path));
        assertTrue(ClothesFile.load(path.toFile()).isEmpty());
    }

    @Test
    void malformedRecords() throws IOException {
        String[] invalid = {
            "Unknown\tx\tM\t1\tblue", "BasicClothes\tx\tBAD\t1\tblue",
            "BasicClothes\tx\tM\tbad\tblue", "BasicClothes\tx\tM\t-1\tblue",
            "BasicClothes\tx\tM\tNaN\tblue", "BasicClothes\tx\tM\tInfinity\tblue",
            "Shirts\tx\tM\t1\tblue\tyes", "Shirts\tx\tM\t1\tblue\tTRUE",
            "Pants\tx\tM\t1\tblue\t0", "Jeans\tx\tM\t1\tblue\t10\t2147483648",
            "Jeans\tx\tM\t1\tblue\t10\t0", "FormalShirt\tx\tM\t1\tblue\ttrue\tNaN",
            "BasicClothes\tx\tM\t1", "BasicClothes\tx\tM\t1\tblue\textra",
            "BasicClothes\tx\\q\tM\t1\tblue", "BasicClothes\tx\tM\t1\tblue\\",
            "BasicClothes\t\tM\t1\tblue", ""
        };
        Path path = directory.resolve("input.txt");
        for (String record : invalid) {
            String original = "BasicClothes\tValid\tM\t1\tblue\n" + record + "\n";
            Files.writeString(path, original, StandardCharsets.UTF_8);
            IOException error = assertThrows(IOException.class, () -> ClothesFile.load(path.toFile()), record);
            assertTrue(error.getMessage().contains("Line 2"), error.getMessage());
            assertEquals(original, Files.readString(path));
        }
    }

    @Test
    void readIoFailure() {
        assertThrows(IOException.class, () -> ClothesFile.load(directory.toFile()));
    }

    @Test
    void failedSavePreservesOriginal() throws IOException {
        Path path = directory.resolve("input.txt");
        Files.writeString(path, "original");
        ArrayList<Clothes> items = new ArrayList<>();
        items.add(new BasicClothes("Valid", Size.M, 1, "blue"));
        items.add(null);
        assertThrows(IOException.class, () -> ClothesFile.save(path.toFile(), items));
        assertEquals("original", Files.readString(path));
        assertEquals(List.of("input.txt"), List.of(directory.toFile().list()));
    }

    @Test
    void failedMovePreservesDirectory() throws IOException {
        Path target = Files.createDirectory(directory.resolve("input.txt"));
        Files.writeString(target.resolve("keep"), "original");
        assertThrows(IOException.class, () -> ClothesFile.save(target.toFile(), new ArrayList<>()));
        assertEquals("original", Files.readString(target.resolve("keep")));
        assertEquals(List.of("input.txt"), List.of(directory.toFile().list()));
    }
}

