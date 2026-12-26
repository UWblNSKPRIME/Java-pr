package var1;

import java.io.File;
import java.io.IOException;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainApp extends Application {

    private final Store store = new Store("Store");
    private final ListView<String> shortList = new ListView<>();
    private final TextArea fullInfo = new TextArea();

    public MainApp() {
    }

    @Override
    public void start(Stage stage) {
        try {
            Store loaded = ClothesFile.loadStore(new File("input.txt"));
            for (int i = 0; i < loaded.size(); i++) {
                store.addNewClothes(loaded.getClothes(i), loaded.getQuantity(i));
            }
        } catch (IOException ignored) {
        }

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("BasicClothes", "Pants", "Shirts", "Jeans", "FormalShirt");
        typeBox.setValue("Shirts");

        ComboBox<Size> sizeBox = new ComboBox<>();
        sizeBox.getItems().addAll(Size.values());
        sizeBox.setValue(Size.M);

        TextField nameField = new TextField();
        nameField.setPromptText("Назва");
        TextField priceField = new TextField();
        priceField.setPromptText("Ціна");
        TextField colorField = new TextField();
        colorField.setPromptText("Колір");

        Button addButton = new Button("Додати");
        Label addStatus = new Label();

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.add(new Label("Тип:"), 0, 0);
        form.add(typeBox, 1, 0);
        form.add(new Label("Назва:"), 0, 1);
        form.add(nameField, 1, 1);
        form.add(new Label("Розмір:"), 0, 2);
        form.add(sizeBox, 1, 2);
        form.add(new Label("Ціна:"), 0, 3);
        form.add(priceField, 1, 3);
        form.add(new Label("Колір:"), 0, 4);
        form.add(colorField, 1, 4);
        form.add(addButton, 1, 5);
        form.add(addStatus, 0, 6, 2, 1);

        refreshShortList();
        addButton.setOnAction(event -> {
            try {
                double price = Double.parseDouble(priceField.getText().strip());
                String name = nameField.getText();
                String color = colorField.getText();
                Size size = sizeBox.getValue();
                Clothes item = switch (typeBox.getValue()) {
                    case "Pants" -> new Pants(name, size, price, color, 100.0);
                    case "Shirts" -> new Shirts(name, size, price, color, true);
                    case "Jeans" -> new Jeans(name, size, price, color, 100.0, 300);
                    case "FormalShirt" -> new FormalShirt(name, size, price, color, true, 40.0);
                    default -> new BasicClothes(name, size, price, color);
                };
                store.addNewClothes(item, 1);
                refreshShortList();
                addStatus.setText("Додано з UUID: " + item.getUuid());
            } catch (RuntimeException e) {
                addStatus.setText("Помилка: " + e.getMessage());
            }
        });

        TextField uuidField = new TextField();
        uuidField.setPromptText("Введіть UUID");
        Button findButton = new Button("Знайти");
        fullInfo.setEditable(false);
        fullInfo.setPrefRowCount(5);

        findButton.setOnAction(event -> {
            String raw = uuidField.getText();
            if (raw == null || raw.isBlank() || !isValidUuid(raw.strip())) {
                fullInfo.setText("Помилка: некоректний формат UUID.");
                return;
            }
            Clothes found = store.findByUuid(raw.strip());
            if (found == null) {
                fullInfo.setText("Не знайдено");
            } else {
                fullInfo.setText(found.getClass().getSimpleName() + ": " + found);
            }
        });
        HBox searchBox = new HBox(10, uuidField, findButton);

        VBox root = new VBox(12,
                new Label("Додати одяг"), form,
                new Label("Колекція (назва | UUID):"), shortList,
                new Label("Пошук за UUID:"), searchBox, fullInfo);
        root.setPadding(new Insets(16));

        stage.setTitle("Lab 16 - Clothes UUID");
        stage.setScene(new Scene(root, 720, 720));
        stage.show();
    }

    private void refreshShortList() {
        shortList.getItems().clear();
        for (int i = 0; i < store.size(); i++) {
            Clothes item = store.getClothes(i);
            shortList.getItems().add(item.getName() + " | UUID: " + item.getUuid());
        }
    }

    private static boolean isValidUuid(String text) {
        try {
            java.util.UUID.fromString(text);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
