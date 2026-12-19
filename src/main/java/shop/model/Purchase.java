package shop.model;

public record Purchase(long id, long playerId, long itemId, String name, long price, String date) {}
