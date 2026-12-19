package shop.service;

import shop.model.*;

import java.sql.SQLException;
import java.util.List;

public interface ShopService {
    Player player(long id) throws SQLException;
    List<Item> catalog() throws SQLException;
    Item processPurchase(long playerId, long itemId) throws SQLException;
    List<InventoryEntry> inventory(long playerId) throws SQLException;
    List<Purchase> history(long playerId) throws SQLException;
}
