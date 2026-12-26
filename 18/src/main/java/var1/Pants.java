package var1;

import java.util.Objects;

public class Pants extends Clothes {
    private double length;

    public Pants(String name, Size size, double price, String color, double length) {
        super(name, size, price, color);
        setLength(length);
    }

    public double getLength() {
        return length;
    }

    public void setLength(double length) {
        if (!Double.isFinite(length) || length <= 0) {
            throw new InvalidFieldValueException("Length must be a finite positive number");
        }
        this.length = length;
    }

    @Override
    public String toString() {
        return "Pants{" + super.toString() + ", length=" + length + "}";
    }

    @Override
    public boolean equals(Object object) {
        if (!super.equals(object)) return false;
        Pants other = (Pants) object;
        return Double.compare(length, other.length) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), length);
    }
}

