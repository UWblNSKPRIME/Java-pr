package var1;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExtendedClothesTest {

    ExtendedClothesTest() {
    }

    @Test
    void validatesDenimDensity() {
        Jeans jeans = new Jeans("Jeans", Size.M, 1, "Blue", 100, 12);
        assertEquals(12, jeans.getDenimDensity());
        jeans.setDenimDensity(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, jeans.getDenimDensity());
        for (int invalid : new int[]{0, -1, Integer.MIN_VALUE}) {
            assertThrows(IllegalArgumentException.class,
                    () -> new Jeans("Jeans", Size.M, 1, "Blue", 100, invalid));
            assertThrows(IllegalArgumentException.class, () -> jeans.setDenimDensity(invalid));
            assertEquals(Integer.MAX_VALUE, jeans.getDenimDensity());
        }
        jeans.setDenimDensity(1);
        assertEquals(1, jeans.getDenimDensity());
    }

    @Test
    void validatesCollarSize() {
        FormalShirt shirt = new FormalShirt("Shirt", Size.M, 1, "White", true, 40);
        assertEquals(40, shirt.getCollarSize());
        for (double invalid : new double[]{0, -0.0, -1, Double.NaN,
                Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class,
                    () -> new FormalShirt("Shirt", Size.M, 1, "White", true, invalid));
            assertThrows(IllegalArgumentException.class, () -> shirt.setCollarSize(invalid));
            assertEquals(40, shirt.getCollarSize());
        }
        shirt.setCollarSize(0.5);
        assertEquals(0.5, shirt.getCollarSize());
    }

    @Test
    void equalityIncludesSpecializedFields() {
        Jeans jeans = new Jeans("Item", Size.M, 10, "Blue", 100, 12);
        assertNotEquals(jeans, new Jeans("Item", Size.M, 10, "Blue", 101, 12));
        assertNotEquals(jeans, new Jeans("Item", Size.M, 10, "Blue", 100, 13));
        FormalShirt shirt = new FormalShirt("Item", Size.M, 10, "Blue", true, 40);
        assertNotEquals(shirt, new FormalShirt("Item", Size.M, 10, "Blue", false, 40));
        assertNotEquals(shirt, new FormalShirt("Item", Size.M, 10, "Blue", true, 41));
    }

    @Test
    void preservesInheritedValidation() {
        assertThrows(IllegalArgumentException.class, () -> new Jeans("", Size.M, 1, "B", 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Jeans("J", null, 1, "B", 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Jeans("J", Size.M, -1, "B", 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Jeans("J", Size.M, 1, "", 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Jeans("J", Size.M, 1, "B", 0, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new FormalShirt("", Size.M, 1, "B", true, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new FormalShirt("S", null, 1, "B", true, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new FormalShirt("S", Size.M, Double.NaN, "B", true, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new FormalShirt("S", Size.M, 1, " ", true, 1));
    }
}

