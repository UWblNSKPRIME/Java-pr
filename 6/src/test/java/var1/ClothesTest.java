package var1;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClothesTest {

    ClothesTest() {
    }

    @Test
    void rejectsInvalidTextAndNullSize() {
        Clothes item = new Clothes("Shirt", Size.M, 100, "Blue");
        for (String invalid : new String[]{null, "", " \t ", "\u2003"}) {
            assertThrows(IllegalArgumentException.class,
                    () -> new Clothes(invalid, Size.M, 100, "Blue"));
            assertThrows(IllegalArgumentException.class,
                    () -> new Clothes("Shirt", Size.M, 100, invalid));
            assertThrows(IllegalArgumentException.class, () -> item.setName(invalid));
            assertThrows(IllegalArgumentException.class, () -> item.setColor(invalid));
        }
        assertThrows(IllegalArgumentException.class,
                () -> new Clothes("Shirt", null, 100, "Blue"));
        assertThrows(IllegalArgumentException.class, () -> item.setSize(null));
        assertEquals("Shirt", item.getName());
        assertEquals("Blue", item.getColor());
        assertEquals(Size.M, item.getSize());
    }

    @Test
    void rejectsInvalidPrices() {
        Clothes item = new Clothes("Shirt", Size.M, 100, "Blue");
        for (double invalid : new double[]{-1, Double.NaN,
                Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class,
                    () -> new Clothes("Shirt", Size.M, invalid, "Blue"));
            assertThrows(IllegalArgumentException.class, () -> item.setPrice(invalid));
            assertEquals(100, item.getPrice());
        }
    }

    @Test
    void acceptsValidValues() {
        Clothes item = new Clothes(" Shirt ", Size.M, 12.5, " Blue ");
        assertEquals("Shirt", item.getName());
        assertEquals(Size.M, item.getSize());
        assertEquals(12.5, item.getPrice());
        assertEquals("Blue", item.getColor());
        item.setName(" Coat ");
        item.setSize(Size.L);
        item.setPrice(-0.0);
        item.setColor(" Black ");
        assertEquals(new Clothes("Coat", Size.L, 0, "Black"), item);
        assertEquals(0.0, item.getPrice());
        item.setPrice(200.5);
        assertEquals(200.5, item.getPrice());
    }

    @Test
    void equalityAndRepresentationUseAllFields() {
        Clothes item = new Clothes("Shirt", Size.M, 100, "Blue");
        Clothes equal = new Clothes("Shirt", Size.M, 100, "Blue");
        assertEquals(item, item);
        assertEquals(item, equal);
        assertEquals(equal, item);
        assertEquals(item.hashCode(), equal.hashCode());
        assertNotEquals(item, null);
        assertNotEquals(item, "Shirt");
        assertNotEquals(item, new Clothes("Coat", Size.M, 100, "Blue"));
        assertNotEquals(item, new Clothes("Shirt", Size.L, 100, "Blue"));
        assertNotEquals(item, new Clothes("Shirt", Size.M, 101, "Blue"));
        assertNotEquals(item, new Clothes("Shirt", Size.M, 100, "Red"));
        assertEquals("Clothes{name='Shirt', size='M', price=100.0, color='Blue'}",
                item.toString());
    }

    @Test
    void copyIsIndependent() {
        Clothes original = new Clothes("Shirt", Size.M, 100, "Blue");
        Clothes copy = new Clothes(original);
        assertEquals(original, copy);
        assertNotSame(original, copy);
        copy.setName("Coat");
        copy.setSize(Size.XL);
        copy.setPrice(200);
        copy.setColor("Black");
        assertEquals("Shirt", original.getName());
        assertEquals(Size.M, original.getSize());
        assertEquals(100, original.getPrice());
        assertEquals("Blue", original.getColor());
        original.setColor("Red");
        assertEquals("Black", copy.getColor());
    }

    @Test
    void countsSuccessfulConstructionOnly() {
        int before = Clothes.getCount();
        Clothes original = new Clothes("Shirt", Size.M, 100, "Blue");
        assertEquals(before + 1, Clothes.getCount());
        Clothes copy = new Clothes(original);
        assertEquals(before + 2, Clothes.getCount());
        assertNotSame(original, copy);
        assertThrows(IllegalArgumentException.class, () -> new Clothes((Clothes) null));
        assertThrows(IllegalArgumentException.class,
                () -> new Clothes(null, Size.M, 100, "Blue"));
        assertThrows(IllegalArgumentException.class,
                () -> new Clothes("Shirt", null, 100, "Blue"));
        assertThrows(IllegalArgumentException.class,
                () -> new Clothes("Shirt", Size.M, -1, "Blue"));
        assertThrows(IllegalArgumentException.class,
                () -> new Clothes("Shirt", Size.M, 100, " "));
        original.setName("Coat");
        assertEquals(before + 2, Clothes.getCount());
    }

    @Test
    void enumContainsRequiredSizes() {
        assertArrayEquals(new Size[]{Size.XS, Size.S, Size.M, Size.L, Size.XL, Size.XXL},
                Size.values());
        for (Size size : Size.values()) {
            Clothes item = new Clothes("Shirt", size, 0, "Blue");
            assertSame(size, item.getSize());
            assertSame(size, Size.valueOf(size.name()));
        }
        assertThrows(IllegalArgumentException.class, () -> Size.valueOf("XXXL"));
    }
}

