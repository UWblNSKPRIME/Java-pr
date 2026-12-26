package var1;

import java.util.Objects;
import java.util.UUID;

public abstract class Clothes implements Comparable<Clothes>, Identifiable {
    private String name;
    private Size size;
    private double price;
    private String color;
    private UUID uuid;

    protected Clothes(String name, Size size, double price, String color) {
        this.uuid = UUID.randomUUID();
        setName(name);
        setSize(size);
        setPrice(price);
        setColor(color);
    }

    protected Clothes(Clothes other) {
        if (other == null) {
            throw new IllegalArgumentException("Original cannot be null");
        }
        this.uuid = UUID.randomUUID();
        setName(other.name);
        setSize(other.size);
        setPrice(other.price);
        setColor(other.color);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.name = name.strip();
    }

    public Size getSize() {
        return size;
    }

    public void setSize(Size size) {
        if (size == null) {
            throw new IllegalArgumentException("Size cannot be null");
        }
        this.size = size;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Price must be a finite nonnegative number");
        }
        this.price = price == 0 ? 0 : price;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        if (color == null || color.isBlank()) {
            throw new IllegalArgumentException("Color cannot be empty");
        }
        this.color = color.strip();
    }

    @Override
    public UUID getUuid() {
        return uuid;
    }

    @Override
    public int compareTo(Clothes other) {
        if (other == null) throw new IllegalArgumentException("Comparison target cannot be null");
        // назва - основний критерій, решта полів дають повний порядок
        int result = name.compareToIgnoreCase(other.name);
        if (result != 0) return result;
        result = name.compareTo(other.name);
        if (result != 0) return result;
        result = Integer.compare(size.ordinal(), other.size.ordinal());
        if (result != 0) return result;
        result = Double.compare(price, other.price);
        if (result != 0) return result;
        result = color.compareTo(other.color);
        if (result != 0) return result;
        return getClass().getName().compareTo(other.getClass().getName());
    }

    @Override
    public String toString() {
        return "Clothes{name='" + name + "', size='" + size + "', price=" + price
                + ", color='" + color + "', uuid=" + uuid + "}";
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        Clothes other = (Clothes) object;
        return name.equals(other.name) && size == other.size
                && Double.compare(price, other.price) == 0 && color.equals(other.color);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, size, price, color);
    }
}

