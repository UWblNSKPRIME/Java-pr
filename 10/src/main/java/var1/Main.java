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
        System.out.println("Practice 10. Search in collection.");
        try {
            while (true) {
                System.out.println("1. Search\n2. Create\n3. Show all\n4. Exit");
                System.out.print("Choice: ");
                String choice = readLine(scanner);
                try {
                    switch (choice) {
                        case "1":
                            searchMenu(clothes, scanner);
                            break;
                        case "2":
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
                        case "3":
                            showClothes(clothes);
                            break;
                        case "4":
                            System.out.println("Goodbye.");
                            return;
                        default:
                            System.out.println("Invalid choice. Enter 1, 2, 3 or 4.");
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid data: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("Input ended. Goodbye.");
        }
    }

    private static void searchMenu(ArrayList<Clothes> clothes, Scanner scanner) {
        System.out.println("1. By name\n2. By size\n3. By max price\n4. By color\n0. Back");
        // пошук тільки читає список, не міняє його
        String criterion = readLine(scanner);
        ArrayList<Clothes> found;
        switch (criterion) {
            case "0":
                return;
            case "1":
                System.out.print("Name substring: ");
                found = findByName(clothes, readLine(scanner));
                break;
            case "2":
                System.out.print("Size (XS, S, M, L, XL, XXL): ");
                Size size = Size.valueOf(readLine(scanner).toUpperCase(Locale.ROOT));
                found = findBySize(clothes, size);
                break;
            case "3":
                System.out.print("Max price: ");
                double maxPrice = Double.parseDouble(readLine(scanner));
                if (!Double.isFinite(maxPrice) || maxPrice < 0) {
                    throw new IllegalArgumentException("Max price must be a finite nonnegative number");
                }
                found = findByMaxPrice(clothes, maxPrice);
                break;
            case "4":
                System.out.print("Color substring: ");
                found = findByColor(clothes, readLine(scanner));
                break;
            default:
                throw new IllegalArgumentException("Choose a criterion from 0 to 4");
        }
        printResults(found);
    }

    private static ArrayList<Clothes> findByName(ArrayList<Clothes> clothes, String query) {
        ArrayList<Clothes> found = new ArrayList<>();
        String needle = query.toLowerCase(Locale.ROOT);
        for (Clothes item : clothes) {
            if (item.getName().toLowerCase(Locale.ROOT).contains(needle)) {
                found.add(item);
            }
        }
        return found;
    }

    private static ArrayList<Clothes> findBySize(ArrayList<Clothes> clothes, Size size) {
        ArrayList<Clothes> found = new ArrayList<>();
        for (Clothes item : clothes) {
            if (item.getSize() == size) {
                found.add(item);
            }
        }
        return found;
    }

    private static ArrayList<Clothes> findByMaxPrice(ArrayList<Clothes> clothes, double maxPrice) {
        ArrayList<Clothes> found = new ArrayList<>();
        for (Clothes item : clothes) {
            if (item.getPrice() <= maxPrice) {
                found.add(item);
            }
        }
        return found;
    }

    private static ArrayList<Clothes> findByColor(ArrayList<Clothes> clothes, String query) {
        ArrayList<Clothes> found = new ArrayList<>();
        String needle = query.toLowerCase(Locale.ROOT);
        for (Clothes item : clothes) {
            if (item.getColor().toLowerCase(Locale.ROOT).contains(needle)) {
                found.add(item);
            }
        }
        return found;
    }

    private static void printResults(ArrayList<Clothes> found) {
        if (found.isEmpty()) {
            System.out.println("No matching clothes found.");
        }
        for (Clothes item : found) {
            System.out.println(item);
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

