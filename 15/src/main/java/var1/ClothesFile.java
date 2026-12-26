package var1;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Scanner;

public final class ClothesFile {

    private ClothesFile() {
    }

    public static ArrayList<Clothes> load(File file) throws IOException {
        ArrayList<Clothes> result = new ArrayList<>();
        Scanner source;
        try {
            source = new Scanner(file.toPath(), StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            return result;
        }
        try (Scanner scanner = source) {
            int line = 0;
            while (scanner.hasNextLine()) {
                line++;
                try {
                    result.add(parse(scanner.nextLine()));
                } catch (IllegalArgumentException e) {
                    throw new IOException("Line " + line + ": " + e.getMessage(), e);
                }
            }
            if (scanner.ioException() != null) {
                throw new IOException("Read failed after line " + line, scanner.ioException());
            }
        }
        return result;
    }

    public static void save(File file, ArrayList<Clothes> clothes) throws IOException {
        Path target = file.toPath().toAbsolutePath();
        Path temporary = Files.createTempFile(target.getParent(), "clothes-", ".tmp");
        try {
            try (PrintWriter writer = new PrintWriter(temporary.toFile(), StandardCharsets.UTF_8)) {
                for (Clothes item : clothes) writer.println(format(item));
                writer.flush();
                if (writer.checkError()) throw new IOException("Cannot write " + temporary);
            }
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    public static Store loadStore(File file) throws IOException {
        Store store = new Store("Store");
        Scanner source;
        try {
            source = new Scanner(file.toPath(), StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            return store;
        }
        try (Scanner scanner = source) {
            int line = 0;
            while (scanner.hasNextLine()) {
                line++;
                try {
                    Record entry = parseEntry(scanner.nextLine());
                    store.addNewClothes(entry.clothes, entry.quantity);
                } catch (IllegalArgumentException e) {
                    throw new IOException("Line " + line + ": " + e.getMessage(), e);
                }
            }
            if (scanner.ioException() != null) {
                throw new IOException("Read failed after line " + line, scanner.ioException());
            }
        }
        return store;
    }

    public static void saveStore(File file, Store store) throws IOException {
        Path target = file.toPath().toAbsolutePath();
        Path temporary = Files.createTempFile(target.getParent(), "clothes-", ".tmp");
        try {
            try (PrintWriter writer = new PrintWriter(temporary.toFile(), StandardCharsets.UTF_8)) {
                for (int i = 0; i < store.size(); i++) {
                    writer.println(format(store.getClothes(i)) + "\t" + store.getQuantity(i));
                }
                writer.flush();
                if (writer.checkError()) throw new IOException("Cannot write " + temporary);
            }
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private record Record(Clothes clothes, int quantity) {
    }

    private static Clothes parse(String line) {
        return parseEntry(line).clothes;
    }

    private static Record parseEntry(String line) {
        String[] fields = line.split("\t", -1);
        int count = switch (fields[0]) {
            case "BasicClothes" -> 5;
            case "Pants", "Shirts" -> 6;
            case "Jeans", "FormalShirt" -> 7;
            default -> throw new IllegalArgumentException("Unknown type: " + fields[0]);
        };
        if (fields.length != count && fields.length != count + 1) {
            throw new IllegalArgumentException("Wrong field count");
        }
        // останнє поле - кількість; для старого формату беремо 1
        int quantity = 1;
        if (fields.length == count + 1) {
            quantity = Integer.parseInt(fields[count]);
            if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        }
        String name = unescape(fields[1]);
        Size size = Size.valueOf(fields[2]);
        double price = Double.parseDouble(fields[3]);
        String color = unescape(fields[4]);
        Clothes item = switch (fields[0]) {
            case "Jeans" -> new Jeans(name, size, price, color,
                    Double.parseDouble(fields[5]), Integer.parseInt(fields[6]));
            case "FormalShirt" -> new FormalShirt(name, size, price, color,
                    parseBoolean(fields[5]), Double.parseDouble(fields[6]));
            case "Pants" -> new Pants(name, size, price, color, Double.parseDouble(fields[5]));
            case "Shirts" -> new Shirts(name, size, price, color, parseBoolean(fields[5]));
            default -> new BasicClothes(name, size, price, color);
        };
        return new Record(item, quantity);
    }

    private static boolean parseBoolean(String value) {
        return switch (value) {
            case "true" -> true;
            case "false" -> false;
            default -> throw new IllegalArgumentException("Invalid boolean: " + value);
        };
    }

    private static String format(Clothes item) throws IOException {
        if (item == null) throw new IOException("Null clothes item");
        String extra;
        if (item.getClass() == Jeans.class) {
            Jeans jeans = (Jeans) item;
            extra = "\t" + jeans.getLength() + "\t" + jeans.getDenimDensity();
        } else if (item.getClass() == FormalShirt.class) {
            FormalShirt shirt = (FormalShirt) item;
            extra = "\t" + shirt.isLongSleeve() + "\t" + shirt.getCollarSize();
        } else if (item.getClass() == Pants.class) {
            extra = "\t" + ((Pants) item).getLength();
        } else if (item.getClass() == Shirts.class) {
            extra = "\t" + ((Shirts) item).isLongSleeve();
        } else if (item.getClass() == BasicClothes.class) {
            extra = "";
        } else {
            throw new IOException("Unsupported type: " + item.getClass().getName());
        }
        return item.getClass().getSimpleName() + "\t" + escape(item.getName()) + "\t"
                + item.getSize() + "\t" + item.getPrice() + "\t" + escape(item.getColor()) + extra;
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("\t", "\\t")
                .replace("\n", "\\n").replace("\r", "\\r");
    }

    private static String unescape(String text) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char character = text.charAt(i);
            if (character == '\\') {
                if (++i == text.length()) throw new IllegalArgumentException("Incomplete escape");
                character = switch (text.charAt(i)) {
                    case '\\' -> '\\';
                    case 't' -> '\t';
                    case 'n' -> '\n';
                    case 'r' -> '\r';
                    default -> throw new IllegalArgumentException("Unknown escape");
                };
            }
            result.append(character);
        }
        return result.toString();
    }
}

