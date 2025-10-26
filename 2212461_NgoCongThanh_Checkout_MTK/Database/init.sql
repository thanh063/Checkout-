-- === Database init script ===
-- Tables: products, vouchers, region_shipping

DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS vouchers;
DROP TABLE IF EXISTS region_shipping;

CREATE TABLE products (
  sku         VARCHAR(20) PRIMARY KEY,
  name        VARCHAR(100) NOT NULL,
  unit_price  INTEGER NOT NULL      -- VND
);

CREATE TABLE vouchers (
  code          VARCHAR(20) PRIMARY KEY,
  percent_off   INTEGER,            -- 0..100 (nullable)
  amount_off    INTEGER,            -- VND (nullable)
  expiry        DATE,
  min_subtotal  INTEGER,            -- VND (nullable)
  applies_sku   VARCHAR(20)         -- nullable: áp cho 1 SKU
);

CREATE TABLE region_shipping (
  region   VARCHAR(20) PRIMARY KEY,
  fee      INTEGER NOT NULL         -- VND
);

-- Seed data
INSERT INTO products (sku, name, unit_price) VALUES
('A', 'Shampoo', 70000),
('B', 'Soap', 15000),
('C', 'Toothpaste', 32000);

INSERT INTO vouchers (code, percent_off, amount_off, expiry, min_subtotal, applies_sku) VALUES
('WELCOME10', 10, NULL, DATE('now', '+30 day'), 100000, NULL),
('BF2025', 35, NULL, '2025-11-30', 0, NULL),
('SOAPFREE', NULL, NULL, DATE('now', '+15 day'), 0, 'B');

INSERT INTO region_shipping (region, fee) VALUES
('HN', 15000),
('HCM', 20000),
('DN', 25000);
