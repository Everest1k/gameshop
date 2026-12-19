package shop.repository;

import shop.model.Purchase;
import shop.model.Item;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PurchaseRepository {
    public void add(Connection db, long playerId, Item item) throws SQLException {
        try (var query = db.prepareStatement("""
                INSERT INTO PURCHASE (player_id, item_id, price) VALUES (?, ?, ?)
                """)) {
            query.setLong(1, playerId);
            query.setLong(2, item.id());
            query.setLong(3, item.price());
            query.executeUpdate();
        }
    }

    public List<Purchase> list(Connection db, long playerId) throws SQLException {
        var result = new ArrayList<Purchase>();
        try (var query = db.prepareStatement("""
                SELECT purchase_id, item_id, name, p.price, purchase_date FROM PURCHASE p
                JOIN ITEM USING (item_id) WHERE player_id = ? ORDER BY purchase_id DESC
                """)) {
            query.setLong(1, playerId);
            try (var rows = query.executeQuery()) {
                while (rows.next()) {
                    result.add(new Purchase(rows.getLong("purchase_id"), playerId, rows.getLong("item_id"),
                            rows.getString("name"), rows.getLong("price"), rows.getString("purchase_date")));
                }
            }
        }
        return result;
    }
}
