package var1;

import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {

    public Main() {
    }

    public static void main(String[] args) {
        ArrayList<Clothes> clothes = new ArrayList<>();
        try (Scanner scanner = new Scanner(System.in, "UTF-8")) {
            while (true) {
                System.out.println("1. Create clothes\n2. Show all clothes\n3. Exit");
                System.out.print("Choice: ");
                String choice = readLine(scanner);
                switch (choice) {
                    case "1":
                        try {
                            System.out.print("Name: ");
                            String name = readLine(scanner);
                            System.out.print("Size: ");
                            String size = readLine(scanner);
                            System.out.print("Price (use a dot): ");
                            double price = Double.parseDouble(readLine(scanner));
                            System.out.print("Color: ");
                            String color = readLine(scanner);
                            clothes.add(new Clothes(name, size, price, color));
                            System.out.println("Clothes created.");
                        } catch (IllegalArgumentException e) {
                            System.out.println("Invalid data: " + e.getMessage());
                        }
                        break;
                    case "2":
                        if (clothes.isEmpty()) {
                            System.out.println("No clothes yet.");
                        }
                        for (Clothes item : clothes) {
                            System.out.println(item);
                        }
                        break;
                    case "3":
                        System.out.println("Goodbye.");
                        return;
                    default:
                        System.out.println("Invalid choice. Enter 1, 2 or 3.");
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("Input ended. Goodbye.");
        }
    }

    private static String readLine(Scanner scanner) {
        if (!scanner.hasNextLine()) {
            throw new NoSuchElementException("End of input");
        }
        return scanner.nextLine().strip();
    }
}

