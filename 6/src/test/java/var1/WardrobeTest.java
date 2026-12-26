package var1;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WardrobeTest {

    WardrobeTest() {
    }

    @Test
    void aggregatesExistingReferencesWithoutCreatingClothes() {
        Clothes item = new Clothes("Shirt", Size.M, 100, "Blue");
        int before = Clothes.getCount();
        Wardrobe first = new Wardrobe();
        Wardrobe second = new Wardrobe();
        assertEquals(0, first.size());
        first.add(item);
        second.add(item);
        assertSame(item, first.get(0));
        assertSame(item, second.get(0));
        item.setColor("Red");
        assertEquals("Red", first.get(0).getColor());
        first.get(0).setName("Coat");
        assertEquals("Coat", item.getName());
        assertEquals(1, first.size());
        assertEquals(before, Clothes.getCount());
    }

    @Test
    void removalDoesNotDestroyExternalObject() {
        Clothes item = new Clothes("Shirt", Size.M, 100, "Blue");
        Clothes other = new Clothes("Coat", Size.L, 200, "Black");
        Wardrobe wardrobe = new Wardrobe();
        wardrobe.add(item);
        wardrobe.add(other);
        int before = Clothes.getCount();
        assertSame(item, wardrobe.remove(0));
        assertEquals(1, wardrobe.size());
        assertSame(other, wardrobe.get(0));
        item.setColor("Red");
        assertEquals("Red", item.getColor());
        wardrobe.add(item);
        assertSame(item, wardrobe.get(1));
        assertEquals(before, Clothes.getCount());
    }

    @Test
    void rejectsNullAndInvalidIndices() {
        Wardrobe wardrobe = new Wardrobe();
        assertThrows(IllegalArgumentException.class, () -> wardrobe.add(null));
        assertThrows(IndexOutOfBoundsException.class, () -> wardrobe.get(0));
        assertThrows(IndexOutOfBoundsException.class, () -> wardrobe.remove(0));
        wardrobe.add(new Clothes("Shirt", Size.M, 100, "Blue"));
        for (int index : new int[]{-1, 1, Integer.MAX_VALUE}) {
            assertThrows(IndexOutOfBoundsException.class, () -> wardrobe.get(index));
            assertThrows(IndexOutOfBoundsException.class, () -> wardrobe.remove(index));
        }
        assertEquals(1, wardrobe.size());
    }
}

