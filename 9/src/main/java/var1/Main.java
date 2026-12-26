package var1;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {

    public Main() {
    }

    public static void main(String[] args) {
        File file = new File("input.txt");
        ArrayList<Clothes> clothes;
        try {
            clothes = ClothesFile.load(file);
        } catch (IOException e) {
            System.err.println("Load failed; file unchanged: " + e.getMessage());
            System.exit(1);
            return;
        }
        try (Scanner scanner = new Scanner(System.in, "UTF-8")) {
            run(clothes, scanner);
        }
        try {
            ClothesFile.save(file, clothes);
        } catch (IOException e) {
            System.err.println("Save failed: " + e.getMessage());
            System.exit(1);
        }
    }

    public static void run(ArrayList<Clothes> clothes, Scanner scanner) {
        System.out.println("Practice 9. File storage.");
        try {
            while (true) {
                System.out.println("1. Create\n2. Show all\n3. Exit");
                System.out.print("Choice: ");
                String choice = readLine(scanner);
                try {
                    switch (choice) {
                        case "1":
                            System.out.println("1. Clothes\n2. Pants\n3. Shirts\n4. Jeans\n5. FormalShirt\n0. Back");
                            String type = readLine(scanner);
                            if (type.equals("0")) break;
                            if (!type.matches("[1-5]")) {
                                throw new IllegalArgumentException("Choose a type from 0 to 5");
                            }
                            Clothes item = readClothes(scanner, type);
                            clothes.add(item);
                            System.out.println("Created: " + item);
                            break;
                        case "2":
                            showClothes(clothes);
                            break;
                        case "3":
                            System.out.println("Goodbye.");
                            return;
                        default:
                            System.out.println("Invalid choice. Enter 1, 2 or 3.");
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid data: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("Input ended. Goodbye.");
        }
    }

    private static Clothes readClothes(Scanner scanner, String type) {
        System.out.print("Name: ");
        String name = readLine(scanner);
        System.out.print("Size (XS, S, M, L, XL, XXL): ");
        Size size = Size.valueOf(readLine(scanner).toUpperCase(Locale.ROOT));
        System.out.print("Price (use a dot): ");
        double price = Double.parseDouble(readLine(scanner));
        System.out.print("Color: ");
        String color = readLine(scanner);
        if (type.equals("2") || type.equals("4")) {
            System.out.print("Length: ");
            double length = Double.parseDouble(readLine(scanner));
            if (type.equals("4")) {
                System.out.print("Denim density (integer): ");
                int density = Integer.parseInt(readLine(scanner));
                return new Jeans(name, size, price, color, length, density);
            }
            return new Pants(name, size, price, color, length);
        }
        if (type.equals("3") || type.equals("5")) {
            System.out.print("Long sleeve (true/false or yes/no): ");
            boolean longSleeve = readBoolean(scanner);
            if (type.equals("5")) {
                System.out.print("Collar size: ");
                double collar = Double.parseDouble(readLine(scanner));
                return new FormalShirt(name, size, price, color, longSleeve, collar);
            }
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
        if (clothes.isEmpty()) System.out.println("No clothes yet.");
        for (Clothes item : clothes) System.out.println(item);
    }

    private static String readLine(Scanner scanner) {
        if (!scanner.hasNextLine()) throw new NoSuchElementException("End of input");
        return scanner.nextLine().strip();
    }
}

