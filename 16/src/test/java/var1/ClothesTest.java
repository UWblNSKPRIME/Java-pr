package var1;

import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ClothesTest {

    ClothesTest() {
    }

    @Test
    void rejectsInvalidTextAndSize() {
        Clothes item = new BasicClothes("Coat", Size.M, 10, "Blue");
        for (String invalid : new String[]{null, "", " \t ", "\u2003"}) {
            assertThrows(IllegalArgumentException.class,
                    () -> new BasicClothes(invalid, Size.M, 10, "Blue"));
            assertThrows(IllegalArgumentException.class,
                    () -> new BasicClothes("Coat", Size.M, 10, invalid));
            assertThrows(IllegalArgumentException.class, () -> item.setName(invalid));
            assertThrows(IllegalArgumentException.class, () -> item.setColor(invalid));
        }
        assertThrows(IllegalArgumentException.class,
                () -> new BasicClothes("Coat", null, 10, "Blue"));
        assertThrows(IllegalArgumentException.class, () -> item.setSize(null));
        assertEquals(new BasicClothes("Coat", Size.M, 10, "Blue"), item);
    }

    @Test
    void validatesPrice() {
        Clothes item = new BasicClothes("Coat", Size.M, 10, "Blue");
        for (double invalid : new double[]{-1, Double.NaN,
                Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class,
                    () -> new BasicClothes("Coat", Size.M, invalid, "Blue"));
            assertThrows(IllegalArgumentException.class, () -> item.setPrice(invalid));
            assertEquals(10, item.getPrice());
        }
        item.setPrice(-0.0);
        assertEquals(0.0, item.getPrice());
        assertEquals(new BasicClothes("Coat", Size.M, 0, "Blue").hashCode(), item.hashCode());
    }

    @Test
    void acceptsValuesAndCopies() {
        Clothes item = new BasicClothes(" Coat ", Size.M, 10, " Blue ");
        Clothes copy = new BasicClothes(item);
        assertEquals(item, copy);
        assertNotSame(item, copy);
        item.setName(" Pants ");
        item.setSize(Size.L);
        item.setPrice(12.5);
        item.setColor(" Black ");
        assertEquals("Pants", item.getName());
        assertEquals(Size.L, item.getSize());
        assertEquals(12.5, item.getPrice());
        assertEquals("Black", item.getColor());
        assertEquals(new BasicClothes("Coat", Size.M, 10, "Blue"), copy);
        assertThrows(IllegalArgumentException.class, () -> new BasicClothes((Clothes) null));
    }

    @Test
    void preservesSizeEnum() {
        assertArrayEquals(new Size[]{Size.XS, Size.S, Size.M, Size.L, Size.XL, Size.XXL},
                Size.values());
        for (Size size : Size.values()) {
            assertSame(size, new BasicClothes("Coat", size, 0, "Blue").getSize());
        }
        assertThrows(IllegalArgumentException.class, () -> Size.valueOf("XXXL"));
    }

    @Test
    void validatesLength() {
        Pants pants = new Pants("Pants", Size.L, 20, "Black", 100);
        for (double invalid : new double[]{0, -0.0, -1, Double.NaN,
                Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class,
                    () -> new Pants("Pants", Size.L, 20, "Black", invalid));
            assertThrows(IllegalArgumentException.class, () -> pants.setLength(invalid));
            assertEquals(100, pants.getLength());
        }
        pants.setLength(0.5);
        assertEquals(0.5, pants.getLength());
    }

    @Test
    void validatesSubtypesAndChangesSleeve() {
        Shirts shirt = new Shirts("Shirt", Size.S, 0, "White", true);
        assertTrue(shirt.isLongSleeve());
        shirt.setLongSleeve(false);
        assertFalse(shirt.isLongSleeve());
        assertThrows(IllegalArgumentException.class, () -> new Pants("", Size.M, 0, "B", 1));
        assertThrows(IllegalArgumentException.class, () -> new Pants("P", null, 0, "B", 1));
        assertThrows(IllegalArgumentException.class, () -> new Pants("P", Size.M, -1, "B", 1));
        assertThrows(IllegalArgumentException.class, () -> new Pants("P", Size.M, 0, "", 1));
        assertThrows(IllegalArgumentException.class, () -> new Shirts("", Size.M, 0, "B", true));
        assertThrows(IllegalArgumentException.class, () -> new Shirts("S", null, 0, "B", true));
        assertThrows(IllegalArgumentException.class, () -> new Shirts("S", Size.M, -1, "B", true));
        assertThrows(IllegalArgumentException.class, () -> new Shirts("S", Size.M, 0, "", true));
    }

    @Test
    void equalityUsesExactClassAndEveryField() {
        for (int type = 1; type <= 5; type++) {
            Clothes first = make(type, "Item", Size.M, 10, "Blue");
            Clothes second = make(type, "Item", Size.M, 10, "Blue");
            Clothes third = make(type, "Item", Size.M, 10, "Blue");
            assertEquals(first, first);
            assertEquals(first, second);
            assertEquals(second, first);
            assertEquals(second, third);
            assertEquals(first, third);
            assertEquals(first.hashCode(), second.hashCode());
            assertNotEquals(first, null);
            assertNotEquals(first, "Item");
            assertNotEquals(first, make(type, "Other", Size.M, 10, "Blue"));
            assertNotEquals(first, make(type, "Item", Size.L, 10, "Blue"));
            assertNotEquals(first, make(type, "Item", Size.M, 11, "Blue"));
            assertNotEquals(first, make(type, "Item", Size.M, 10, "Red"));
            for (int other = 1; other <= 5; other++) {
                if (type != other) {
                    Clothes different = make(other, "Item", Size.M, 10, "Blue");
                    assertNotEquals(first, different);
                    assertNotEquals(different, first);
                }
            }
        }
        assertNotEquals(new Pants("Item", Size.M, 10, "Blue", 1),
                new Pants("Item", Size.M, 10, "Blue", 2));
        assertNotEquals(new Shirts("Item", Size.M, 10, "Blue", true),
                new Shirts("Item", Size.M, 10, "Blue", false));
    }

    @Test
    void polymorphicOutputIncludesEveryField() {
        ArrayList<Clothes> items = new ArrayList<>();
        for (int type = 1; type <= 5; type++) {
            items.add(make(type, "Item", Size.M, 10, "Blue"));
        }
        for (int i = 0; i < items.size(); i++) {
            Clothes reference = items.get(i);
            String uuidSuffix = ", uuid=" + reference.getUuid();
            String expected = switch (reference.getClass().getSimpleName()) {
                case "Pants" -> "Pants{Clothes{name='Item', size='M', price=10.0, color='Blue'" + uuidSuffix + "}, length=1.0}";
                case "Shirts" -> "Shirts{Clothes{name='Item', size='M', price=10.0, color='Blue'" + uuidSuffix + "}, longSleeve=true}";
                case "Jeans" -> "Jeans{Pants{Clothes{name='Item', size='M', price=10.0, color='Blue'" + uuidSuffix + "}, length=1.0}, denimDensity=12}";
                case "FormalShirt" -> "FormalShirt{Shirts{Clothes{name='Item', size='M', price=10.0, color='Blue'" + uuidSuffix + "}, longSleeve=true}, collarSize=40.0}";
                default -> "Clothes{name='Item', size='M', price=10.0, color='Blue'" + uuidSuffix + "}";
            };
            assertEquals(expected, reference.toString());
        }
    }

    private Clothes make(int type, String name, Size size, double price, String color) {
        return switch (type) {
            case 2 -> new Pants(name, size, price, color, 1);
            case 3 -> new Shirts(name, size, price, color, true);
                        case 4 -> new Jeans(name, size, price, color, 1, 12);
                        case 5 -> new FormalShirt(name, size, price, color, true, 40);
            default -> new BasicClothes(name, size, price, color);
        };
    }
}

