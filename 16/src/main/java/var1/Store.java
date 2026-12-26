package var1;

import java.util.ArrayList;
import java.util.Locale;
import java.util.UUID;

public class Store {
    private final String name;
    private final ArrayList<Clothes> clothes;
    private final ArrayList<Integer> quantities;

    public Store(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Store name cannot be empty");
        }
        this.name = name.strip();
        this.clothes = new ArrayList<>();
        this.quantities = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public int size() {
        return clothes.size();
    }

    public Clothes getClothes(int index) {
        return clothes.get(index);
    }

    public int getQuantity(int index) {
        return quantities.get(index);
    }

    public Clothes findByUuid(String text) {
        if (text == null) return null;
        try {
            return findByUuid(UUID.fromString(text.strip()));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public Clothes findByUuid(UUID id) {
        if (id == null) return null;
        for (Clothes item : clothes) {
            if (item.getUuid().equals(id)) return item;
        }
        return null;
    }

    public ArrayList<Clothes> getAllClothes() {
        return new ArrayList<>(clothes);
    }

    public void addNewClothes(Clothes cl, int quantity) {
        if (cl == null) throw new IllegalArgumentException("Clothes cannot be null");
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        Class<?> type = cl.getClass();
        if (type != BasicClothes.class && type != Pants.class && type != Shirts.class
                && type != Jeans.class && type != FormalShirt.class) {
            throw new IllegalArgumentException("Unsupported clothes type: " + type.getName());
        }
        for (int i = 0; i < clothes.size(); i++) {
            if (clothes.get(i).getClass() == type && clothes.get(i).equals(cl)) {
                // той самий точний клас і поля - просто додаємо кількість
                quantities.set(i, quantities.get(i) + quantity);
                return;
            }
        }
        clothes.add(cl);
        quantities.add(quantity);
    }

    public ArrayList<Clothes> findByName(String query) {
        ArrayList<Clothes> found = new ArrayList<>();
        String needle = query.toLowerCase(Locale.ROOT);
        for (Clothes item : clothes) {
            if (item.getName().toLowerCase(Locale.ROOT).contains(needle)) {
                found.add(item);
            }
        }
        return found;
    }

    public ArrayList<Clothes> findBySize(Size size) {
        ArrayList<Clothes> found = new ArrayList<>();
        for (Clothes item : clothes) {
            if (item.getSize() == size) {
                found.add(item);
            }
        }
        return found;
    }

    public ArrayList<Clothes> findByMaxPrice(double maxPrice) {
        ArrayList<Clothes> found = new ArrayList<>();
        for (Clothes item : clothes) {
            if (item.getPrice() <= maxPrice) {
                found.add(item);
            }
        }
        return found;
    }

    public ArrayList<Clothes> findByColor(String query) {
        ArrayList<Clothes> found = new ArrayList<>();
        String needle = query.toLowerCase(Locale.ROOT);
        for (Clothes item : clothes) {
            if (item.getColor().toLowerCase(Locale.ROOT).contains(needle)) {
                found.add(item);
            }
        }
        return found;
    }
}

