package shop;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import shop.service.*;

import java.nio.file.Path;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class ShopServiceTest {
    @TempDir Path directory;
    private DatabaseManager database;
    private ShopService shop;

    @BeforeEach
    void prepare() throws Exception {
        database = new DatabaseManager(directory.resolve("test.db"));
        database.initialize();
        shop = new ShopServiceImpl(database);
    }

    private void execute(String sql) throws SQLException {
        try (var db = database.connect(); var statement = db.createStatement()) {
            statement.execute(sql);
        }
    }

    private void checkUnchanged() throws SQLException {
        assertEquals(10000, shop.player(1).balance());
        assertTrue(shop.history(1).isEmpty());
        assertTrue(shop.inventory(1).isEmpty());
    }

    @Test
    void repeatedPurchaseSurvivesRestart() throws Exception {
        assertEquals(5, shop.catalog().size());
        shop.processPurchase(1, 1);
        shop.processPurchase(1, 1);
        database.initialize();
        assertEquals(7000, shop.player(1).balance());
        assertEquals(1, shop.inventory(1).size());
        assertEquals(2, shop.inventory(1).getFirst().quantity());
        assertEquals(2, shop.history(1).size());
    }

    @Test
    void historyKeepsOriginalPrice() throws SQLException {
        shop.processPurchase(1, 1);
        execute("UPDATE ITEM SET price = 100 WHERE item_id = 1");
        shop.processPurchase(1, 1);
        assertEquals(100, shop.history(1).getFirst().price());
        assertEquals(1500, shop.history(1).getLast().price());
    }

    @Test
    void exactBalanceThenInsufficientFunds() throws SQLException {
        execute("UPDATE PLAYER SET balance = 600");
        shop.processPurchase(1, 5);
        assertThrows(InsufficientFundsException.class, () -> shop.processPurchase(1, 5));
        assertEquals(0, shop.player(1).balance());
        assertEquals(1, shop.history(1).size());
        assertEquals(1, shop.inventory(1).getFirst().quantity());
    }

    @Test
    void missingPlayer() throws SQLException {
        assertThrows(PlayerNotFoundException.class, () -> shop.processPurchase(99, 1));
        checkUnchanged();
    }

    @Test
    void missingItem() throws SQLException {
        assertThrows(ItemNotFoundException.class, () -> shop.processPurchase(1, 99));
        checkUnchanged();
    }

    @Test
    void failedHistoryInsertRollsBackPurchase() throws SQLException {
        execute("CREATE TRIGGER reject BEFORE INSERT ON PURCHASE BEGIN SELECT RAISE(ABORT,'test'); END");
        assertThrows(SQLException.class, () -> shop.processPurchase(1, 1));
        checkUnchanged();
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "", "0", "-1", "9223372036854775808"})
    void invalidInput(String input) {
        assertThrows(NumberFormatException.class, () -> Main.parseId(input));
    }
}
