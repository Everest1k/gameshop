package shop.service;

public final class PlayerNotFoundException extends ShopException {
    public PlayerNotFoundException() {
        super("Игрок не найден");
    }
}
