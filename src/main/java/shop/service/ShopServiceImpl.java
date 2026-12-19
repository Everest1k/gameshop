package shop.service;

import shop.DatabaseManager;
import shop.model.*;
import shop.repository.*;

import java.sql.SQLException;
import java.util.List;

public class ShopServiceImpl implements ShopService {
    private final DatabaseManager database;
    private final PlayerRepository players = new PlayerRepository();
    private final ItemRepository items = new ItemRepository();
    private final InventoryRepository inventory = new InventoryRepository();
    private final PurchaseRepository purchases = new PurchaseRepository();

    public ShopServiceImpl(DatabaseManager database) {
        this.database = database;
    }

    @Override
    public Player player(long id) throws SQLException {
        try (var db = database.connect()) {
            return players.find(db, id);
        }
    }

    @Override
    public List<Item> catalog() throws SQLException {
        try (var db = database.connect()) {
            return items.list(db);
        }
    }

    @Override
    public Item processPurchase(long playerId, long itemId) throws SQLException {
        return database.transaction(db -> {
            players.find(db, playerId);
            Item item = items.find(db, itemId);
            players.deduct(db, playerId, item.price());
            inventory.add(db, playerId, item);
            purchases.add(db, playerId, item);
            return item;
        });
    }

    @Override
    public List<InventoryEntry> inventory(long playerId) throws SQLException {
        try (var db = database.connect()) {
            return inventory.list(db, playerId);
        }
    }

    @Override
    public List<Purchase> history(long playerId) throws SQLException {
        try (var db = database.connect()) {
            return purchases.list(db, playerId);
        }
    }
}
