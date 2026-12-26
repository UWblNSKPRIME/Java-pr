package var1;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClothesTest {

    ClothesTest() {
    }

    @Test
    void constructorRejectsInvalidText() {
        for (String invalid : new String[]{null, "", " \t ", "\u2003"}) {
            assertThrows(IllegalArgumentException.class,
                    () -> new Clothes(invalid, "M", 100, "Blue"));
            assertThrows(IllegalArgumentException.class,
                    () -> new Clothes("Shirt", invalid, 100, "Blue"));
            assertThrows(IllegalArgumentException.class,
                    () -> new Clothes("Shirt", "M", 100, invalid));
        }
    }

    @Test
    void constructorAndSetterRejectInvalidPrices() {
        Clothes item = new Clothes("Shirt", "M", 100, "Blue");
        for (double invalid : new double[]{-1, Double.NaN,
                Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class,
                    () -> new Clothes("Shirt", "M", invalid, "Blue"));
            assertThrows(IllegalArgumentException.class, () -> item.setPrice(invalid));
            assertEquals(100, item.getPrice());
        }
    }

    @Test
    void settersRejectInvalidText() {
        Clothes item = new Clothes("Shirt", "M", 100, "Blue");
        for (String invalid : new String[]{null, "", " \t ", "\u2003"}) {
            assertThrows(IllegalArgumentException.class, () -> item.setName(invalid));
            assertThrows(IllegalArgumentException.class, () -> item.setSize(invalid));
            assertThrows(IllegalArgumentException.class, () -> item.setColor(invalid));
        }
        assertEquals(new Clothes("Shirt", "M", 100, "Blue"), item);
    }

    @Test
    void acceptsValidValues() {
        Clothes item = new Clothes(" Shirt ", " M ", 12.5, " Blue ");
        assertEquals("Shirt", item.getName());
        assertEquals("M", item.getSize());
        assertEquals(12.5, item.getPrice());
        assertEquals("Blue", item.getColor());
        item.setName(" Coat ");
        item.setSize(" L ");
        item.setPrice(-0.0);
        item.setColor(" Black ");
        assertEquals("Coat", item.getName());
        assertEquals("L", item.getSize());
        assertEquals(0.0, item.getPrice());
        assertEquals("Black", item.getColor());
        assertEquals(new Clothes("Coat", "L", 0, "Black"), item);
        item.setPrice(200.5);
        assertEquals(200.5, item.getPrice());
    }

    @Test
    void equalityAndRepresentationUseAllFields() {
        Clothes item = new Clothes("Shirt", "M", 100, "Blue");
        Clothes equal = new Clothes("Shirt", "M", 100, "Blue");
        assertEquals(item, item);
        assertEquals(item, equal);
        assertEquals(equal, item);
        assertEquals(item.hashCode(), equal.hashCode());
        assertNotEquals(item, null);
        assertNotEquals(item, "Shirt");
        assertNotEquals(item, new Clothes("Coat", "M", 100, "Blue"));
        assertNotEquals(item, new Clothes("Shirt", "L", 100, "Blue"));
        assertNotEquals(item, new Clothes("Shirt", "M", 101, "Blue"));
        assertNotEquals(item, new Clothes("Shirt", "M", 100, "Red"));
        assertEquals("Clothes{name='Shirt', size='M', price=100.0, color='Blue'}",
                item.toString());
    }
}

