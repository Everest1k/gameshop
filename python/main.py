import sqlite3
from contextlib import closing

from init_db import connect_db, initialize


def get_player(db, player_id):
    row = db.execute("SELECT nickname, balance FROM PLAYER WHERE player_id = ?",
                     (player_id,)).fetchone()
    if row is None:
        raise ValueError("Игрок не найден")
    return row


def catalog(db):
    return db.execute("SELECT item_id, name, price, description FROM ITEM ORDER BY item_id").fetchall()


def inventory(db, player_id):
    return db.execute("""
        SELECT name, quantity FROM INVENTORY JOIN ITEM USING (item_id)
        WHERE player_id = ? ORDER BY item_id
    """, (player_id,)).fetchall()


def history(db, player_id):
    return db.execute("""
        SELECT purchase_id, name, p.price, purchase_date
        FROM PURCHASE p JOIN ITEM USING (item_id)
        WHERE player_id = ? ORDER BY purchase_id DESC
    """, (player_id,)).fetchall()


def deduct_currency(db, player_id, price):
    result = db.execute("""
        UPDATE PLAYER SET balance = balance - ?
        WHERE player_id = ? AND balance >= ?
    """, (price, player_id, price))
    if result.rowcount != 1:
        raise ValueError("Недостаточно средств")


def add_to_inventory(db, player_id, item_id):
    db.execute("""
        INSERT INTO INVENTORY (player_id, item_id, quantity) VALUES (?, ?, 1)
        ON CONFLICT(player_id, item_id) DO UPDATE SET quantity = quantity + 1
    """, (player_id, item_id))


def process_purchase(db, player_id, item_id):
    with db:
        db.execute("BEGIN IMMEDIATE")
        get_player(db, player_id)
        item = db.execute("SELECT name, price FROM ITEM WHERE item_id = ?",
                          (item_id,)).fetchone()
        if item is None:
            raise ValueError("Предмет не найден")
        name, price = item
        deduct_currency(db, player_id, price)
        add_to_inventory(db, player_id, item_id)
        db.execute("INSERT INTO PURCHASE (player_id, item_id, price) VALUES (?, ?, ?)",
                   (player_id, item_id, price))
        return name, price


def read_id():
    value = input("Введите ID предмета: ").strip()
    if not value.isascii() or not value.isdecimal() or len(value) > 19 or not 0 < int(value) < 2**63:
        raise ValueError("Некорректный ID предмета")
    return int(value)


def main(db, player_id=1):
    while True:
        nickname, balance = get_player(db, player_id)
        print(f"\n=== ИГРОВОЙ МАГАЗИН CS2 ===\nИгрок: {nickname}  Баланс: {balance}")
        print("1. Каталог и покупка\n2. Инвентарь\n3. История покупок\n0. Выход")
        choice = input("Выберите действие: ").strip()
        if choice == "0":
            break
        if choice == "1":
            for key, name, price, description in catalog(db):
                print(f"{key}. {name} ({description}) — {price}")
            try:
                name, price = process_purchase(db, player_id, read_id())
                print(f"Покупка успешна! {name}. Списано: {price}")
            except (ValueError, sqlite3.Error) as error:
                print("Ошибка:", error)
        elif choice == "2":
            entries = inventory(db, player_id)
            if not entries:
                print("Инвентарь пуст")
            for name, quantity in entries:
                print(f"{name} — {quantity} шт.")
        elif choice == "3":
            purchases = history(db, player_id)
            if not purchases:
                print("Покупок пока нет")
            for key, name, price, date in purchases:
                print(f"№{key}  {date} UTC  {name} — {price}")
        else:
            print("Неизвестное действие")


if __name__ == "__main__":
    try:
        with closing(connect_db()) as connection:
            initialize(connection)
            main(connection)
    except EOFError:
        print()
    except (sqlite3.Error, ValueError) as error:
        raise SystemExit(f"Ошибка: {error}")
