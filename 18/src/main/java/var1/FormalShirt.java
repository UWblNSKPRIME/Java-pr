package var1;

import java.util.Objects;

public class FormalShirt extends Shirts {
    private double collarSize;

    public FormalShirt(String name, Size size, double price, String color,
                       boolean longSleeve, double collarSize) {
        super(name, size, price, color, longSleeve);
        setCollarSize(collarSize);
    }

    public double getCollarSize() {
        return collarSize;
    }

    public void setCollarSize(double collarSize) {
        if (!Double.isFinite(collarSize) || collarSize <= 0) {
            throw new InvalidFieldValueException("Collar size must be a finite positive number");
        }
        this.collarSize = collarSize;
    }

    @Override
    public boolean equals(Object object) {
        if (!super.equals(object)) return false;
        FormalShirt other = (FormalShirt) object;
        return Double.compare(collarSize, other.collarSize) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), collarSize);
    }

    @Override
    public String toString() {
        return "FormalShirt{" + super.toString() + ", collarSize=" + collarSize + "}";
    }
}

