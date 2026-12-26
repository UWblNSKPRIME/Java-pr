package var1;

import java.util.Objects;

public class Shirts extends Clothes {
    private boolean longSleeve;

    public Shirts(String name, Size size, double price, String color, boolean longSleeve) {
        super(name, size, price, color);
        setLongSleeve(longSleeve);
    }

    public boolean isLongSleeve() {
        return longSleeve;
    }

    public void setLongSleeve(boolean longSleeve) {
        this.longSleeve = longSleeve;
    }

    @Override
    public String toString() {
        return "Shirts{" + super.toString() + ", longSleeve=" + longSleeve + "}";
    }

    @Override
    public boolean equals(Object object) {
        if (!super.equals(object)) return false;
        Shirts other = (Shirts) object;
        return longSleeve == other.longSleeve;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), longSleeve);
    }
}

