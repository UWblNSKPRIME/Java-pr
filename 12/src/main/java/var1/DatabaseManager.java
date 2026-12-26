package var1;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseManager implements AutoCloseable {

    // один запит на всю ієрархію, type показує точний клас
    public static final String INSERT_SQL = "INSERT INTO clothes "
            + "(type, name, size, price, color, quantity, length, long_sleeve, denim_density, collar_size) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private final Connection connection;

    public DatabaseManager(Properties properties) throws SQLException {
        String url = require(properties, "db.url");
        String user = require(properties, "db.user");
        String password = require(properties, "db.password");
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("PostgreSQL JDBC driver not found", e);
        }
        this.connection = DriverManager.getConnection(url, user, password);
    }

    public DatabaseManager(Connection connection) {
        if (connection == null) throw new IllegalArgumentException("Connection cannot be null");
        this.connection = connection;
    }

    public static Properties loadConfig(String path) throws IOException {
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(Path.of(path))) {
            properties.load(input);
        }
        return properties;
    }

    public void insert(Clothes item, int quantity) throws SQLException {
        if (item == null) throw new SQLException("Clothes cannot be null");
        if (quantity <= 0) throw new SQLException("Quantity must be positive");
        try (PreparedStatement statement = connection.prepareStatement(INSERT_SQL)) {
            // дискримінатор типу
            statement.setString(1, item.getClass().getSimpleName());
            statement.setString(2, item.getName());
            statement.setString(3, item.getSize().name());
            statement.setDouble(4, item.getPrice());
            statement.setString(5, item.getColor());
            statement.setInt(6, quantity);
            // поля підкласів, яких немає, лишаємо NULL
            if (item.getClass() == Jeans.class) {
                Jeans jeans = (Jeans) item;
                statement.setDouble(7, jeans.getLength());
                statement.setNull(8, java.sql.Types.BOOLEAN);
                statement.setInt(9, jeans.getDenimDensity());
                statement.setNull(10, java.sql.Types.DOUBLE);
            } else if (item.getClass() == FormalShirt.class) {
                FormalShirt shirt = (FormalShirt) item;
                statement.setNull(7, java.sql.Types.DOUBLE);
                statement.setBoolean(8, shirt.isLongSleeve());
                statement.setNull(9, java.sql.Types.INTEGER);
                statement.setDouble(10, shirt.getCollarSize());
            } else if (item.getClass() == Pants.class) {
                statement.setDouble(7, ((Pants) item).getLength());
                statement.setNull(8, java.sql.Types.BOOLEAN);
                statement.setNull(9, java.sql.Types.INTEGER);
                statement.setNull(10, java.sql.Types.DOUBLE);
            } else if (item.getClass() == Shirts.class) {
                statement.setNull(7, java.sql.Types.DOUBLE);
                statement.setBoolean(8, ((Shirts) item).isLongSleeve());
                statement.setNull(9, java.sql.Types.INTEGER);
                statement.setNull(10, java.sql.Types.DOUBLE);
            } else if (item.getClass() == Clothes.class) {
                statement.setNull(7, java.sql.Types.DOUBLE);
                statement.setNull(8, java.sql.Types.BOOLEAN);
                statement.setNull(9, java.sql.Types.INTEGER);
                statement.setNull(10, java.sql.Types.DOUBLE);
            } else {
                throw new SQLException("Unsupported type: " + item.getClass().getName());
            }
            statement.executeUpdate();
        }
    }

    @Override
    public void close() throws SQLException {
        connection.close();
    }

    private static String require(Properties properties, String key) throws SQLException {
        String value = properties == null ? null : properties.getProperty(key);
        if (value == null || value.isBlank()) throw new SQLException("Missing property: " + key);
        return value.strip();
    }
}

