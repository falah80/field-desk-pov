INSERT INTO products (sku, name, list_price) VALUES
  ('TENT-2P', 'Two-person ridge tent', 420.00),
  ('STOVE-1', 'Canister stove', 86.00),
  ('PACK-60', '60 litre pack', 240.00),
  ('SLEEP-REG', 'Regular sleeping bag', 160.00),
  ('LAMP-HD', 'Headlamp', 38.00)
ON DUPLICATE KEY UPDATE name = VALUES(name), list_price = VALUES(list_price);

INSERT INTO buyers (buyer_code, display_name, tier_name) VALUES
  ('north-trade', 'North Trade Outfitters', 'trade'),
  ('harbor-dealer', 'Harbor Dealer Co-op', 'dealer'),
  ('staff-sample', 'Marlowe Staff Shop', 'staff')
ON DUPLICATE KEY UPDATE display_name = VALUES(display_name), tier_name = VALUES(tier_name);

INSERT INTO orders (buyer_code, notes) VALUES
  ('north-trade', 'rush Monday replenishment'),
  ('harbor-dealer', 'standing order'),
  ('north-trade', 'rush tent allocation');

INSERT INTO order_items (order_id, sku, quantity, unit_price)
SELECT o.id, 'TENT-2P', 4, 294.00 FROM orders o WHERE o.notes = 'rush Monday replenishment';
INSERT INTO order_items (order_id, sku, quantity, unit_price)
SELECT o.id, 'STOVE-1', 6, 60.20 FROM orders o WHERE o.notes = 'rush Monday replenishment';
INSERT INTO order_items (order_id, sku, quantity, unit_price)
SELECT o.id, 'PACK-60', 2, 148.80 FROM orders o WHERE o.notes = 'standing order';
INSERT INTO order_items (order_id, sku, quantity, unit_price)
SELECT o.id, 'TENT-2P', 2, 294.00 FROM orders o WHERE o.notes = 'rush tent allocation';
