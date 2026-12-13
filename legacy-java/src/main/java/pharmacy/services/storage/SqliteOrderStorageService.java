package pharmacy.services.storage;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import pharmacy.domain.Customer;
import pharmacy.domain.OrderItem;
import pharmacy.domain.PharmacyOrder;

public class SqliteOrderStorageService implements IOrderStorageService {
    private final Path databasePath;

    public SqliteOrderStorageService() {
        this(Path.of("target", "pharmacy.db"));
    }

    public SqliteOrderStorageService(Path databasePath) {
        this.databasePath = databasePath;
    }

    private Connection connection() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:" + databasePath);
    }

    @Override
    public void initialize() {
        try {
            Files.createDirectories(databasePath.toAbsolutePath().getParent());
        } catch (Exception exception) {
            throw new IllegalStateException("Не вдалося створити теку сховища", exception);
        }

        try (Connection connection = connection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS pharmacy_orders (
                        id TEXT PRIMARY KEY,
                        customer_name TEXT NOT NULL,
                        state TEXT NOT NULL
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS order_items (
                        id TEXT PRIMARY KEY,
                        order_id TEXT NOT NULL,
                        medication_name TEXT NOT NULL,
                        prescription_required INTEGER NOT NULL,
                        FOREIGN KEY(order_id) REFERENCES pharmacy_orders(id)
                            ON DELETE CASCADE
                    )
                    """);
        } catch (SQLException exception) {
            throw new IllegalStateException("Не вдалося ініціалізувати SQLite", exception);
        }
    }

    @Override
    public void resetDemonstrationData() {
        try (Connection connection = connection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM order_items");
            statement.executeUpdate("DELETE FROM pharmacy_orders");
        } catch (SQLException exception) {
            throw new IllegalStateException("Не вдалося очистити демонстраційні дані", exception);
        }
    }

    @Override
    public void saveOrder(PharmacyOrder order) {
        if (order == null) {
            throw new IllegalArgumentException("Замовлення не може бути null");
        }
        if (order.getCustomerName() == null || order.getCustomerName().isBlank()) {
            throw new IllegalArgumentException("Ім’я клієнта має бути задане");
        }

        try (Connection connection = connection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement orderStatement = connection.prepareStatement("""
                    INSERT INTO pharmacy_orders(id, customer_name, state)
                    VALUES (?, ?, ?)
                    ON CONFLICT(id) DO UPDATE SET
                        customer_name = excluded.customer_name,
                        state = excluded.state
                    """)) {
                orderStatement.setString(1, order.getId());
                orderStatement.setString(2, order.getCustomerName());
                orderStatement.setString(3, order.getState().name());
                orderStatement.executeUpdate();
            }

            try (PreparedStatement deleteItems = connection.prepareStatement(
                    "DELETE FROM order_items WHERE order_id = ?")) {
                deleteItems.setString(1, order.getId());
                deleteItems.executeUpdate();
            }

            try (PreparedStatement itemStatement = connection.prepareStatement("""
                    INSERT INTO order_items(
                        id, order_id, medication_name, prescription_required
                    ) VALUES (?, ?, ?, ?)
                    """)) {
                for (OrderItem item : order.getItems()) {
                    if (item.getMedicationName() == null || item.getMedicationName().isBlank()) {
                        throw new IllegalArgumentException("Назва ліків не може бути порожньою");
                    }
                    itemStatement.setString(1, item.getId());
                    itemStatement.setString(2, order.getId());
                    itemStatement.setString(3, item.getMedicationName());
                    itemStatement.setInt(4, item.isPrescriptionRequired() ? 1 : 0);
                    itemStatement.addBatch();
                }
                itemStatement.executeBatch();
            }
            connection.commit();
        } catch (SQLException | RuntimeException exception) {
            throw new IllegalStateException("Не вдалося атомарно зберегти замовлення", exception);
        }
    }

    @Override
    public List<PharmacyOrder> readOrders() {
        Map<String, PharmacyOrder> orders = new LinkedHashMap<>();

        try (Connection connection = connection()) {
            try (Statement statement = connection.createStatement();
                 ResultSet orderRows = statement.executeQuery(
                         "SELECT id, customer_name, state FROM pharmacy_orders ORDER BY id")) {
                while (orderRows.next()) {
                    String id = orderRows.getString("id");
                    Customer customer = new Customer(orderRows.getString("customer_name"));
                    PharmacyOrder order = new PharmacyOrder(id, customer, this);
                    try {
                        order.setState(PharmacyOrder.State.valueOf(orderRows.getString("state")));
                    } catch (IllegalArgumentException exception) {
                        throw new IllegalStateException("Невідомий стан замовлення: "
                                + orderRows.getString("state"), exception);
                    }
                    orders.put(id, order);
                }
            }

            try (Statement statement = connection.createStatement();
                 ResultSet itemRows = statement.executeQuery("""
                         SELECT id, order_id, medication_name, prescription_required
                         FROM order_items
                         ORDER BY order_id, id
                         """)) {
                while (itemRows.next()) {
                    String orderId = itemRows.getString("order_id");
                    PharmacyOrder order = orders.get(orderId);
                    if (order == null) {
                        throw new IllegalStateException(
                                "Позиція посилається на відсутнє замовлення: " + orderId);
                    }
                    order.addPersistedItem(new OrderItem(
                            itemRows.getString("id"),
                            orderId,
                            itemRows.getString("medication_name"),
                            itemRows.getInt("prescription_required") == 1));
                }
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Не вдалося прочитати дані SQLite", exception);
        }

        return new ArrayList<>(orders.values());
    }

    @Override
    public Optional<PharmacyOrder> findOrder(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return readOrders().stream()
                .filter(order -> id.equals(order.getId()))
                .findFirst();
    }

    @Override
    public void deleteOrder(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("R1: ID замовлення є обов'язковим");
        }
        try (Connection connection = connection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement deleteItems = connection.prepareStatement(
                    "DELETE FROM order_items WHERE order_id = ?")) {
                deleteItems.setString(1, id);
                deleteItems.executeUpdate();
            }
            try (PreparedStatement deleteOrder = connection.prepareStatement(
                    "DELETE FROM pharmacy_orders WHERE id = ?")) {
                deleteOrder.setString(1, id);
                int deleted = deleteOrder.executeUpdate();
                if (deleted == 0) {
                    connection.rollback();
                    throw new IllegalArgumentException("R2: Замовлення не знайдено");
                }
            }
            connection.commit();
        } catch (SQLException exception) {
            throw new IllegalStateException("Не вдалося видалити замовлення", exception);
        }
    }
}
