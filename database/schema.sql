CREATE TABLE IF NOT EXISTS PLAYER (
    player_id INTEGER PRIMARY KEY,
    nickname TEXT NOT NULL UNIQUE,
    balance INTEGER NOT NULL CHECK (balance >= 0)
) STRICT;

CREATE TABLE IF NOT EXISTS ITEM (
    item_id INTEGER PRIMARY KEY,
    name TEXT NOT NULL UNIQUE,
    price INTEGER NOT NULL CHECK (price > 0),
    description TEXT NOT NULL
) STRICT;

CREATE TABLE IF NOT EXISTS INVENTORY (
    player_id INTEGER NOT NULL REFERENCES PLAYER(player_id),
    item_id INTEGER NOT NULL REFERENCES ITEM(item_id),
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    PRIMARY KEY (player_id, item_id)
) STRICT;

CREATE TABLE IF NOT EXISTS PURCHASE (
    purchase_id INTEGER PRIMARY KEY,
    player_id INTEGER NOT NULL REFERENCES PLAYER(player_id),
    item_id INTEGER NOT NULL REFERENCES ITEM(item_id),
    price INTEGER NOT NULL CHECK (price > 0),
    purchase_date TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
) STRICT;

CREATE INDEX IF NOT EXISTS purchase_by_player ON PURCHASE(player_id, purchase_id DESC);

INSERT INTO PLAYER VALUES (1, 'Kirill', 10000) ON CONFLICT(player_id) DO NOTHING;
INSERT INTO ITEM VALUES
    (1, 'AK-47 | Redline', 1500, 'Винтовка'),
    (2, 'AWP | Asiimov', 3200, 'Снайперская винтовка'),
    (3, 'M4A1-S | Decimator', 1200, 'Винтовка'),
    (4, 'Glock-18 | Water Elemental', 850, 'Пистолет'),
    (5, 'USP-S | Cortex', 600, 'Пистолет')
ON CONFLICT(item_id) DO NOTHING;
