package shop;

import shop.service.*;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    private static final long PLAYER_ID = 1;

    public static void main(String[] args) {
        var database = new DatabaseManager(Path.of("database/shop.db"));
        try (var input = new Scanner(System.in)) {
            database.initialize();
            run(new ShopServiceImpl(database), input);
        } catch (SQLException | IOException | ShopException error) {
            System.err.println("Ошибка: " + error.getMessage());
        }
    }

    static long parseId(String value) {
        if (!value.matches("[0-9]{1,19}")) throw new NumberFormatException();
        long id = Long.parseLong(value);
        if (id == 0) throw new NumberFormatException();
        return id;
    }

    static void run(ShopService shop, Scanner input) throws SQLException {
        while (true) {
            var player = shop.player(PLAYER_ID);
            System.out.printf("%n=== ИГРОВОЙ МАГАЗИН CS2 ===%nИгрок: %s  Баланс: %d%n",
                    player.nickname(), player.balance());
            System.out.println("1. Каталог и покупка\n2. Инвентарь\n3. История покупок\n0. Выход");
            System.out.print("Выберите действие: ");
            if (!input.hasNextLine()) return;
            switch (input.nextLine().strip()) {
                case "0" -> { return; }
                case "1" -> {
                    for (var item : shop.catalog()) {
                        System.out.printf("%d. %s (%s) — %d%n", item.id(), item.name(),
                                item.description(), item.price());
                    }
                    System.out.print("Введите ID предмета: ");
                    if (!input.hasNextLine()) return;
                    try {
                        var item = shop.processPurchase(PLAYER_ID, parseId(input.nextLine().strip()));
                        System.out.printf("Покупка успешна! %s. Списано: %d%n", item.name(), item.price());
                    } catch (NumberFormatException error) {
                        System.out.println("Ошибка: Некорректный ID предмета");
                    } catch (ShopException | SQLException error) {
                        System.out.println("Ошибка: " + error.getMessage());
                    }
                }
                case "2" -> {
                    var entries = shop.inventory(PLAYER_ID);
                    if (entries.isEmpty()) System.out.println("Инвентарь пуст");
                    entries.forEach(e -> System.out.printf("%s — %d шт.%n", e.name(), e.quantity()));
                }
                case "3" -> {
                    var history = shop.history(PLAYER_ID);
                    if (history.isEmpty()) System.out.println("Покупок пока нет");
                    history.forEach(p -> System.out.printf("№%d  %s UTC  %s — %d%n",
                            p.id(), p.date(), p.name(), p.price()));
                }
                default -> System.out.println("Неизвестное действие");
            }
        }
    }
}
