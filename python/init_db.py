import sqlite3
from pathlib import Path

DATABASE = Path(__file__).resolve().parents[1] / "database"


def connect_db(path=DATABASE / "shop.db"):
    db = sqlite3.connect(path)
    db.execute("PRAGMA foreign_keys = ON")
    return db


def initialize(db):
    schema = (DATABASE / "schema.sql").read_text(encoding="utf-8")
    with db:
        db.executescript("BEGIN IMMEDIATE;\n" + schema + "\nCOMMIT;")


if __name__ == "__main__":
    from contextlib import closing

    with closing(connect_db()) as connection:
        initialize(connection)
        print("База данных подготовлена. Предметов в каталоге:",
              connection.execute("SELECT COUNT(*) FROM ITEM").fetchone()[0])
