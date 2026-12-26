package var1;

import java.util.Objects;

public class Clothes {
    private String name;
    private String size;
    private double price;
    private String color;

    public Clothes(String name, String size, double price, String color) {
        setName(name);
        setSize(size);
        setPrice(price);
        setColor(color);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        // порожню назву не беремо
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.name = name.strip();
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        if (size == null || size.isBlank()) {
            throw new IllegalArgumentException("Size cannot be empty");
        }
        this.size = size.strip();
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
        return name.equals(other.name) && size.equals(other.size)
                && Double.compare(price, other.price) == 0 && color.equals(other.color);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, size, price, color);
    }
}

