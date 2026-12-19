package shop.service;

public final class ItemNotFoundException extends ShopException {
    public ItemNotFoundException() {
        super("Предмет не найден");
    }
}
