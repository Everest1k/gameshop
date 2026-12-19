package shop.repository;

import shop.model.InventoryEntry;
import shop.model.Item;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventoryRepository {
    public void add(Connection db, long playerId, Item item) throws SQLException {
        try (var query = db.prepareStatement("""
                INSERT INTO INVENTORY (player_id, item_id, quantity) VALUES (?, ?, 1)
                ON CONFLICT(player_id, item_id) DO UPDATE SET quantity = quantity + 1
                """)) {
            query.setLong(1, playerId);
            query.setLong(2, item.id());
            query.executeUpdate();
        }
    }

    public List<InventoryEntry> list(Connection db, long playerId) throws SQLException {
        var result = new ArrayList<InventoryEntry>();
        try (var query = db.prepareStatement("""
                SELECT item_id, name, quantity FROM INVENTORY
                JOIN ITEM USING (item_id) WHERE player_id = ? ORDER BY item_id
                """)) {
            query.setLong(1, playerId);
            try (var rows = query.executeQuery()) {
                while (rows.next()) {
                    result.add(new InventoryEntry(playerId, rows.getLong("item_id"),
                            rows.getString("name"), rows.getLong("quantity")));
                }
            }
        }
        return result;
    }
}
