package shop.service;

public final class InsufficientFundsException extends ShopException {
    public InsufficientFundsException() {
        super("Недостаточно средств");
    }
}
