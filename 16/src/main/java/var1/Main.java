package var1;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {

    public Main() {
    }

    public static void main(String[] args) {
        File file = new File("input.txt");
        Store store;
        try {
            store = ClothesFile.loadStore(file);
        } catch (IOException e) {
            System.err.println("Load failed; file unchanged: " + e.getMessage());
            System.exit(1);
            return;
        }
        try (Scanner scanner = new Scanner(System.in, "UTF-8")) {
            run(store, scanner);
        }
        try {
            ClothesFile.saveStore(file, store);
        } catch (IOException e) {
            System.err.println("Save failed: " + e.getMessage());
            System.exit(1);
        }
    }

    public static void run(ArrayList<Clothes> clothes, Scanner scanner) {
        Store store = new Store("Store");
        for (Clothes item : clothes) {
            store.addNewClothes(item, 1);
        }
        run(store, scanner);
        clothes.clear();
        for (int i = 0; i < store.size(); i++) {
            clothes.add(store.getClothes(i));
        }
    }

    public static void run(Store store, Scanner scanner) {
        System.out.println("Practice 16. UUID and Identifiable.");
        try {
            while (true) {
                System.out.println("1. Search\n2. Create\n3. Show all\n4. Sorted\n5. Exit");
                System.out.print("Choice: ");
                String choice = readLine(scanner);
                try {
                    switch (choice) {
                        case "1":
                            searchMenu(store, scanner);
                            break;
                        case "2":
                            System.out.println("1. BasicClothes\n2. Pants\n3. Shirts\n4. Jeans\n5. FormalShirt\n0. Back");
                            String type = readLine(scanner);
                            if (type.equals("0")) break;
                            if (!type.matches("[1-5]")) {
                                throw new IllegalArgumentException("Choose a type from 0 to 5");
                            }
                            Clothes item = readClothes(scanner, type);
                            store.addNewClothes(item, 1);
                            System.out.println("Created: " + item);
                            break;
                        case "3":
                            showStore(store);
                            break;
                        case "4":
                            sortMenu(store, scanner);
                            break;
                        case "5":
                            System.out.println("Goodbye.");
                            return;
                        default:
                            System.out.println("Invalid choice. Enter 1, 2, 3, 4 or 5.");
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid data: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("Input ended. Goodbye.");
        }
    }

    private static void sortMenu(Store store, Scanner scanner) {
        System.out.println("1. By name\n2. By price\n3. By size\n0. Back");
        String criterion = readLine(scanner);
        Comparator<Clothes> comparator;
        switch (criterion) {
            case "0":
                return;
            case "1":
                comparator = (left, right) -> left.compareTo(right);
                break;
            case "2":
                comparator = (left, right) -> {
                    int result = Double.compare(left.getPrice(), right.getPrice());
                    return result != 0 ? result : left.compareTo(right);
                };
                break;
            case "3":
                comparator = (left, right) -> {
                    int result = Integer.compare(left.getSize().ordinal(), right.getSize().ordinal());
                    return result != 0 ? result : left.compareTo(right);
                };
                break;
            default:
                throw new IllegalArgumentException("Choose a criterion from 0 to 3");
        }
        ArrayList<Clothes> sorted = store.getAllClothes();
        Collections.sort(sorted, comparator);
        if (sorted.isEmpty()) {
            System.out.println("No clothes yet.");
            return;
        }
        for (Clothes item : sorted) {
            System.out.println(item);
        }
    }

    private static void searchMenu(Store store, Scanner scanner) {
        System.out.println("1. By name\n2. By size\n3. By max price\n4. By color\n5. By UUID\n0. Back");
        String criterion = readLine(scanner);
        ArrayList<Clothes> found;
        switch (criterion) {
            case "0":
                return;
            case "1":
                System.out.print("Name substring: ");
                found = store.findByName(readLine(scanner));
                break;
            case "2":
                System.out.print("Size (XS, S, M, L, XL, XXL): ");
                Size size = Size.valueOf(readLine(scanner).toUpperCase(Locale.ROOT));
                found = store.findBySize(size);
                break;
            case "3":
                System.out.print("Max price: ");
                double maxPrice = Double.parseDouble(readLine(scanner));
                if (!Double.isFinite(maxPrice) || maxPrice < 0) {
                    throw new IllegalArgumentException("Max price must be a finite nonnegative number");
                }
                found = store.findByMaxPrice(maxPrice);
                break;
            case "4":
                System.out.print("Color substring: ");
                found = store.findByColor(readLine(scanner));
                break;
            case "5":
                System.out.print("UUID: ");
                String rawUuid = readLine(scanner);
                if (!isUuid(rawUuid)) {
                    System.out.println("Invalid UUID format.");
                    return;
                }
                Clothes byUuid = store.findByUuid(rawUuid);
                if (byUuid == null) {
                    System.out.println("Not found.");
                } else {
                    System.out.println(byUuid);
                }
                return;
            default:
                throw new IllegalArgumentException("Choose a criterion from 0 to 5");
        }
        printResults(found);
    }

    private static boolean isUuid(String text) {
        if (text == null || text.strip().isEmpty()) return false;
        try {
            java.util.UUID.fromString(text.strip());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static void printResults(ArrayList<Clothes> found) {
        if (found.isEmpty()) {
            System.out.println("No matching clothes found.");
        }
        for (Clothes item : found) {
            System.out.println(item);
        }
    }

    private static void showStore(Store store) {
        if (store.size() == 0) System.out.println("No clothes yet.");
        for (int i = 0; i < store.size(); i++) {
            System.out.println(store.getQuantity(i) + " x " + store.getClothes(i));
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
        return new BasicClothes(name, size, price, color);
    }

    private static boolean readBoolean(Scanner scanner) {
        return switch (readLine(scanner).toLowerCase(Locale.ROOT)) {
            case "true", "yes" -> true;
            case "false", "no" -> false;
            default -> throw new IllegalArgumentException("Enter true/false or yes/no");
        };
    }

    private static String readLine(Scanner scanner) {
        if (!scanner.hasNextLine()) throw new NoSuchElementException("End of input");
        return scanner.nextLine().strip();
    }
}

