package var1;

public class BasicClothes extends Clothes {

    public BasicClothes(String name, Size size, double price, String color) {
        super(name, size, price, color);
    }

    public BasicClothes(Clothes other) {
        super(other);
    }
}
