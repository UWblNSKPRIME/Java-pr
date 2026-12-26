package var1;

import java.util.Objects;

public class Jeans extends Pants {
    private int denimDensity;

    public Jeans(String name, Size size, double price, String color, double length, int denimDensity) {
        super(name, size, price, color, length);
        setDenimDensity(denimDensity);
    }

    public int getDenimDensity() {
        return denimDensity;
    }

    public void setDenimDensity(int denimDensity) {
        if (denimDensity <= 0) {
            throw new InvalidFieldValueException("Denim density must be positive");
        }
        this.denimDensity = denimDensity;
    }

    @Override
    public boolean equals(Object object) {
        if (!super.equals(object)) return false;
        Jeans other = (Jeans) object;
        return denimDensity == other.denimDensity;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), denimDensity);
    }

    @Override
    public String toString() {
        return "Jeans{" + super.toString() + ", denimDensity=" + denimDensity + "}";
    }
}

