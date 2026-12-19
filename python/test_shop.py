import sqlite3
from contextlib import closing

import pytest

from init_db import connect_db, initialize
from main import catalog, get_player, history, inventory, process_purchase, read_id


@pytest.fixture
def db(tmp_path):
    with closing(connect_db(tmp_path / "test.db")) as connection:
        initialize(connection)
        yield connection


def check_unchanged(db):
    assert get_player(db, 1)[1] == 10000
    assert not inventory(db, 1)
    assert not history(db, 1)


def test_repeated_purchase(db):
    assert len(catalog(db)) == 5
    process_purchase(db, 1, 1)
    process_purchase(db, 1, 1)
    initialize(db)
    assert get_player(db, 1)[1] == 7000
    assert inventory(db, 1) == [("AK-47 | Redline", 2)]
    assert len(history(db, 1)) == 2


def test_price_history(db):
    process_purchase(db, 1, 1)
    with db:
        db.execute("UPDATE ITEM SET price = 100 WHERE item_id = 1")
    process_purchase(db, 1, 1)
    assert [row[2] for row in history(db, 1)] == [100, 1500]


def test_exact_balance_then_insufficient_funds(db):
    with db:
        db.execute("UPDATE PLAYER SET balance = 600")
    process_purchase(db, 1, 5)
    with pytest.raises(ValueError, match="Недостаточно средств"):
        process_purchase(db, 1, 5)
    assert get_player(db, 1)[1] == 0
    assert len(history(db, 1)) == 1
    assert inventory(db, 1) == [("USP-S | Cortex", 1)]


@pytest.mark.parametrize("player,item,message", [
    (99, 1, "Игрок не найден"), (1, 99, "Предмет не найден")
])
def test_missing_record(db, player, item, message):
    with pytest.raises(ValueError, match=message):
        process_purchase(db, player, item)
    check_unchanged(db)


def test_failed_history_insert_rolls_back_purchase(db):
    db.execute("CREATE TRIGGER reject BEFORE INSERT ON PURCHASE BEGIN SELECT RAISE(ABORT,'test'); END")
    with pytest.raises(sqlite3.IntegrityError, match="test"):
        process_purchase(db, 1, 1)
    check_unchanged(db)


@pytest.mark.parametrize("value", ["abc", "", "0", "-1", "9223372036854775808"])
def test_invalid_input(value, monkeypatch):
    monkeypatch.setattr("builtins.input", lambda _: value)
    with pytest.raises(ValueError, match="Некорректный ID"):
        read_id()
