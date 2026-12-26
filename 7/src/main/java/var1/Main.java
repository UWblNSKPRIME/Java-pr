package var1;

import java.util.ArrayList;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {

    public Main() {
    }

    public static void main(String[] args) {
        // один список для всіх типів
        ArrayList<Clothes> clothes = new ArrayList<>();
        System.out.println("Practice 7. Inheritance and polymorphism.");
        try (Scanner scanner = new Scanner(System.in, "UTF-8")) {
            while (true) {
                System.out.println("1. Create Clothes\n2. Create Pants\n3. Create Shirts"
                        + "\n4. Show all\n0. Exit");
                System.out.print("Choice: ");
                String choice = readLine(scanner);
                try {
                    switch (choice) {
                        case "1", "2", "3":
                            Clothes item = readClothes(scanner, choice);
                            clothes.add(item);
                            System.out.println("Created: " + item);
                            break;
                        case "4":
                            showClothes(clothes);
                            break;
                        case "0":
                            System.out.println("Goodbye.");
                            return;
                        default:
                            System.out.println("Invalid choice. Enter 0, 1, 2, 3 or 4.");
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid data: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("Input ended. Goodbye.");
        }
    }

    private static Clothes readClothes(Scanner scanner, String choice) {
        System.out.print("Name: ");
        String name = readLine(scanner);
        System.out.print("Size (XS, S, M, L, XL, XXL): ");
        Size size = Size.valueOf(readLine(scanner).toUpperCase(Locale.ROOT));
        System.out.print("Price (use a dot): ");
        double price = Double.parseDouble(readLine(scanner));
        System.out.print("Color: ");
        String color = readLine(scanner);
        if (choice.equals("2")) {
            System.out.print("Length: ");
            double length = Double.parseDouble(readLine(scanner));
            return new Pants(name, size, price, color, length);
        }
        if (choice.equals("3")) {
            System.out.print("Long sleeve (true/false or yes/no): ");
            boolean longSleeve = readBoolean(scanner);
            return new Shirts(name, size, price, color, longSleeve);
        }
        return new Clothes(name, size, price, color);
    }

    private static boolean readBoolean(Scanner scanner) {
        return switch (readLine(scanner).toLowerCase(Locale.ROOT)) {
            case "true", "yes" -> true;
            case "false", "no" -> false;
            default -> throw new IllegalArgumentException("Enter true/false or yes/no");
        };
    }

    private static void showClothes(ArrayList<Clothes> clothes) {
        if (clothes.isEmpty()) {
            System.out.println("No clothes yet.");
        }
        for (Clothes item : clothes) {
            System.out.println(item);
        }
    }

    private static String readLine(Scanner scanner) {
        if (!scanner.hasNextLine()) {
            throw new NoSuchElementException("End of input");
        }
        return scanner.nextLine().strip();
    }
}

