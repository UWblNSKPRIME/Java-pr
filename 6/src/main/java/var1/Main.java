package var1;

import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {

    public Main() {
    }

    public static void main(String[] args) {
        System.out.println("Practice 6. Classes, static members, aggregation, enum.");
        System.out.println("Variant 1: Clothes and Wardrobe.");
        Wardrobe wardrobe = new Wardrobe();
        try (Scanner scanner = new Scanner(System.in, "UTF-8")) {
            while (true) {
                System.out.println("1. Create clothes\n2. Show all clothes\n3. Exit"
                        + "\n4. Copy selected\n5. Remove selected\n6. Show counter");
                System.out.print("Choice: ");
                String choice = readLine(scanner);
                try {
                    switch (choice) {
                        case "1":
                            Clothes item = readClothes(scanner);
                            wardrobe.add(item);
                            System.out.println("Clothes created. Same reference: "
                                    + (wardrobe.get(wardrobe.size() - 1) == item));
                            break;
                        case "2":
                            showClothes(wardrobe);
                            break;
                        case "3":
                            System.out.println("Goodbye.");
                            return;
                        case "4":
                            Clothes copy = new Clothes(wardrobe.get(readIndex(scanner)));
                            wardrobe.add(copy);
                            System.out.println("Copy created. Total created: " + Clothes.getCount());
                            break;
                        case "5":
                            int index = readIndex(scanner);
                            Clothes external = wardrobe.get(index);
                            wardrobe.remove(index);
                            System.out.println("Removed from wardrobe. External object still available: "
                                    + external);
                            System.out.println("Total created: " + Clothes.getCount());
                            break;
                        case "6":
                            System.out.println("Total created: " + Clothes.getCount()
                                    + "; in wardrobe: " + wardrobe.size());
                            break;
                        default:
                            System.out.println("Invalid choice. Enter a number from 1 to 6.");
                    }
                } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
                    System.out.println("Invalid data: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("Input ended. Goodbye.");
        }
    }

    private static Clothes readClothes(Scanner scanner) {
        System.out.print("Name: ");
        String name = readLine(scanner);
        System.out.print("Size (XS, S, M, L, XL, XXL): ");
        Size size = Size.valueOf(readLine(scanner).toUpperCase(Locale.ROOT));
        System.out.print("Price (use a dot): ");
        double price = Double.parseDouble(readLine(scanner));
        System.out.print("Color: ");
        String color = readLine(scanner);
        return new Clothes(name, size, price, color);
    }

    private static void showClothes(Wardrobe wardrobe) {
        if (wardrobe.size() == 0) {
            System.out.println("No clothes yet.");
        }
        for (int i = 0; i < wardrobe.size(); i++) {
            System.out.println((i + 1) + ". " + wardrobe.get(i));
        }
    }

    private static int readIndex(Scanner scanner) {
        System.out.print("Clothes number (from 1): ");
        int number = Integer.parseInt(readLine(scanner));
        if (number < 1) {
            throw new IllegalArgumentException("Number must be positive");
        }
        return number - 1;
    }

    private static String readLine(Scanner scanner) {
        if (!scanner.hasNextLine()) {
            throw new NoSuchElementException("End of input");
        }
        return scanner.nextLine().strip();
    }
}

