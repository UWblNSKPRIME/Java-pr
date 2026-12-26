package var1;

import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class DatabaseManagerTest {

    DatabaseManagerTest() {
    }

    @Test
    void loadsConfigurationFromFile(@TempDir Path directory) throws Exception {
        Path file = directory.resolve("db.properties");
        Files.writeString(file,
                "db.url=jdbc:postgresql://localhost:5432/shop\ndb.user=student\ndb.password=secret\n",
                StandardCharsets.UTF_8);
        Properties properties = DatabaseManager.loadConfig(file.toString());
        assertEquals("jdbc:postgresql://localhost:5432/shop", properties.getProperty("db.url"));
        assertEquals("student", properties.getProperty("db.user"));
        assertThrows(Exception.class,
                () -> DatabaseManager.loadConfig(directory.resolve("missing.properties").toString()));
    }

    @Test
    void bindsTypeAndFieldsForAllFiveClasses() throws SQLException {
        Clothes[] items = {
            new Clothes("Top", Size.S, 100.0, "Blue"),
            new Pants("Chino", Size.L, 200.0, "Black", 104.0),
            new Shirts("Casual", Size.M, 300.0, "White", false),
            new Jeans("Denim", Size.XL, 400.0, "Navy", 108.0, 350),
            new FormalShirt("Classic", Size.M, 700.0, "White", true, 40.0)
        };
        String[] expectedTypes = {"Clothes", "Pants", "Shirts", "Jeans", "FormalShirt"};
        for (int i = 0; i < items.length; i++) {
            Recorder recorder = new Recorder();
            DatabaseManager manager = new DatabaseManager(recorder.connection());
            manager.insert(items[i], 3);
            assertEquals(1, recorder.executions);
            assertEquals(DatabaseManager.INSERT_SQL, recorder.sql);
            assertFalse(recorder.sql.toLowerCase().contains("insert into clothes values ("));
            assertEquals(expectedTypes[i], recorder.values.get(1));
            assertEquals(items[i].getName(), recorder.values.get(2));
            assertEquals(items[i].getSize().name(), recorder.values.get(3));
            assertEquals(items[i].getPrice(), recorder.values.get(4));
            assertEquals(items[i].getColor(), recorder.values.get(5));
            assertEquals(3, recorder.values.get(6));
        }
    }

    @Test
    void propagatesSqlException() {
        Recorder recorder = new Recorder();
        recorder.fail = true;
        DatabaseManager manager = new DatabaseManager(recorder.connection());
        assertThrows(SQLException.class,
                () -> manager.insert(new Clothes("Top", Size.S, 1.0, "Blue"), 1));
    }

    private static final class Recorder {
        private final Map<Integer, Object> values = new HashMap<>();
        private String sql;
        private int executions;
        private boolean fail;

        private Connection connection() {
            return (Connection) Proxy.newProxyInstance(
                    Connection.class.getClassLoader(),
                    new Class<?>[]{Connection.class},
                    (proxy, method, args) -> {
                        if (method.getName().equals("prepareStatement")) {
                            sql = (String) args[0];
                            return statement();
                        }
                        if (method.getName().equals("close")) return null;
                        throw new UnsupportedOperationException(method.getName());
                    });
        }

        private PreparedStatement statement() {
            return (PreparedStatement) Proxy.newProxyInstance(
                    PreparedStatement.class.getClassLoader(),
                    new Class<?>[]{PreparedStatement.class},
                    (proxy, method, args) -> {
                        switch (method.getName()) {
                            case "setString", "setDouble", "setInt", "setBoolean", "setNull":
                                values.put((Integer) args[0],
                                        method.getName().equals("setNull") ? null : args[1]);
                                return null;
                            case "executeUpdate":
                                executions++;
                                if (fail) throw new SQLException("Simulated failure");
                                return 1;
                            case "close":
                                return null;
                            default:
                                throw new UnsupportedOperationException(method.getName());
                        }
                    });
        }
    }
}

