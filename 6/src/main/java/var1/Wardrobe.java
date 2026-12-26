package var1;

import java.util.ArrayList;

public class Wardrobe {
    // агрегація: тримаємо посилання на вже створені речі
    private final ArrayList<Clothes> clothes = new ArrayList<>();

    public Wardrobe() {
    }

    public void add(Clothes item) {
        if (item == null) {
            throw new IllegalArgumentException("Clothes cannot be null");
        }
        clothes.add(item);
    }

    public Clothes get(int index) {
        checkIndex(index);
        return clothes.get(index);
    }

    public Clothes remove(int index) {
        checkIndex(index);
        return clothes.remove(index);
    }

    public int size() {
        return clothes.size();
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= clothes.size()) {
            throw new IndexOutOfBoundsException("No clothes with this number");
        }
    }
}

