package shop.repository;

import shop.model.Player;
import shop.service.InsufficientFundsException;
import shop.service.PlayerNotFoundException;

import java.sql.*;

public class PlayerRepository {
    public Player find(Connection db, long id) throws SQLException {
        try (var query = db.prepareStatement("SELECT nickname, balance FROM PLAYER WHERE player_id = ?")) {
            query.setLong(1, id);
            try (var row = query.executeQuery()) {
                if (!row.next()) throw new PlayerNotFoundException();
                return new Player(id, row.getString("nickname"), row.getLong("balance"));
            }
        }
    }

    public void deduct(Connection db, long id, long price) throws SQLException {
        try (var query = db.prepareStatement("""
                UPDATE PLAYER SET balance = balance - ?
                WHERE player_id = ? AND balance >= ?
                """)) {
            query.setLong(1, price);
            query.setLong(2, id);
            query.setLong(3, price);
            if (query.executeUpdate() != 1) throw new InsufficientFundsException();
        }
    }
}
