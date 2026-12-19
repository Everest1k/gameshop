package shop.repository;

import shop.model.Item;
import shop.service.ItemNotFoundException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ItemRepository {
    private Item read(ResultSet row) throws SQLException {
        return new Item(row.getLong("item_id"), row.getString("name"),
                row.getLong("price"), row.getString("description"));
    }

    public Item find(Connection db, long id) throws SQLException {
        try (var query = db.prepareStatement("SELECT * FROM ITEM WHERE item_id = ?")) {
            query.setLong(1, id);
            try (var row = query.executeQuery()) {
                if (!row.next()) throw new ItemNotFoundException();
                return read(row);
            }
        }
    }

    public List<Item> list(Connection db) throws SQLException {
        var items = new ArrayList<Item>();
        try (var query = db.createStatement();
             var rows = query.executeQuery("SELECT * FROM ITEM ORDER BY item_id")) {
            while (rows.next()) items.add(read(rows));
        }
        return items;
    }
}
