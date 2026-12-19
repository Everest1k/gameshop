package shop.model;

public record InventoryEntry(long playerId, long itemId, String name, long quantity) {}
