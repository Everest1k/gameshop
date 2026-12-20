"""Запуск из корня GameShop: python3 check_shop_db.py"""
from pathlib import Path
from tempfile import TemporaryDirectory
from contextlib import closing
import sqlite3
import sys
sys.path.insert(0, str(Path.cwd() / 'python'))
from init_db import connect_db, initialize
from main import process_purchase, get_player, inventory, history

def state(db, expected):
    result = (get_player(db, 1)[1], inventory(db, 1), len(history(db, 1)))
    if result != expected:
        raise AssertionError(result)
    print(result)

def rejected(db, operation, error):
    try:
        with db:
            operation()
    except sqlite3.Error as exc:
        if not isinstance(exc, error[0]) or error[1] not in str(exc):
            raise
        print(exc)
    else:
        raise AssertionError("Ожидался отказ")

def check(a, b):
    initialize(a)
    a.execute("BEGIN IMMEDIATE")
    b.execute("PRAGMA busy_timeout = 0")
    start = (10000, [], 0)
    state(b, start)
    rejected(b, lambda: process_purchase(b, 1, 1),
             (sqlite3.OperationalError, "database is locked"))
    state(b, start)
    a.rollback()
    process_purchase(b, 1, 1)
    end = (8500, [("AK-47 | Redline", 1)], 1)
    state(a, end)
    tests = [
        ("UPDATE PLAYER SET balance=-1", "CHECK constraint"),
        ("UPDATE PLAYER SET balance='abc'", "cannot store TEXT"),
        ("INSERT INTO INVENTORY VALUES (1,99,1)", "FOREIGN KEY"),
        ("INSERT INTO INVENTORY VALUES (1,1,1)", "UNIQUE constraint")
    ]
    for sql, reason in tests:
        rejected(a, lambda: a.execute(sql), (sqlite3.IntegrityError, reason))
        state(b, end)
    print("OK")

if __name__ == "__main__":
    with TemporaryDirectory() as tmp:
        path = Path(tmp) / "test.db"
        with closing(connect_db(path)) as a, closing(connect_db(path)) as b:
            check(a, b)
