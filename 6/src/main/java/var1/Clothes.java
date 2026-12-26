package var1;

import java.util.Objects;

public class Clothes {
    private String name;
    private Size size;
    // спільний лічильник для всіх об'єктів
    private static int count;
    private double price;
    private String color;

    public Clothes(String name, Size size, double price, String color) {
        setName(name);
        setSize(size);
        setPrice(price);
        setColor(color);
        count++;
    }

    public Clothes(Clothes other) {
        if (other == null) {
            throw new IllegalArgumentException("Original cannot be null");
        }
        setName(other.name);
        setSize(other.size);
        setPrice(other.price);
        setColor(other.color);
        count++;
    }

    public static int getCount() {
        return count;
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
    public String toString() {
        return "Clothes{name='" + name + "', size='" + size + "', price=" + price
                + ", color='" + color + "'}";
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

