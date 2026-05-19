-- =========================================
-- Smart Inventory System — Seed Data
-- Run: mysql -u inventory_user -p smart_inventory < scripts/seed_data.sql
-- =========================================

-- Categories
INSERT INTO categories (name, description) VALUES
('Electronics', 'Electronic devices and accessories'),
('Office Supplies', 'Stationery, paper, and office essentials'),
('Furniture', 'Office and workspace furniture'),
('Networking', 'Network hardware and cables');

-- Products
INSERT INTO products (name, description, sku, price, stock_quantity, reorder_threshold, category_id) VALUES
('Wireless Keyboard', 'USB and Bluetooth compatible keyboard', 'WKB-001', 1299.99, 50, 10, 1),
('Optical Mouse', 'Ergonomic wireless optical mouse', 'MSE-001', 699.99, 75, 15, 1),
('27-inch Monitor', 'Full HD IPS display, 75Hz', 'MON-001', 12999.00, 20, 5, 1),
('USB-C Hub 7-in-1', 'USB-C hub with HDMI, USB3.0, SD card slots', 'HUB-001', 2499.99, 8, 10, 1),
('A4 Printer Paper (500 sheets)', 'Premium white 80gsm printer paper', 'PPR-001', 299.00, 200, 50, 2),
('Blue Ballpoint Pen (Box)', 'Box of 10 blue ballpoint pens', 'PEN-001', 149.00, 4, 20, 2),
('Sticky Notes Pack', '6 pads of 100 sheets each, assorted colors', 'STK-001', 199.00, 60, 15, 2),
('Ergonomic Chair', 'Mesh back ergonomic office chair with lumbar support', 'CHR-001', 14999.00, 12, 3, 3),
('Standing Desk', 'Height-adjustable standing desk 140x70cm', 'DSK-001', 22999.00, 5, 2, 3),
('Cat6 Network Cable 5m', 'Cat6 UTP patch cable, RJ45', 'CAB-001', 399.00, 100, 25, 4);

-- Stock Transactions
INSERT INTO stock_transactions (product_id, transaction_type, quantity, notes) VALUES
(1, 'IN', 50, 'Initial stock — supplier delivery'),
(2, 'IN', 75, 'Initial stock — supplier delivery'),
(3, 'IN', 20, 'Initial stock'),
(4, 'IN', 15, 'Initial stock'),
(4, 'OUT', 7, 'Dispatched to Bengaluru office'),
(4, 'OUT', 5, 'Project team accessory request'),
(6, 'IN', 50, 'Initial stock'),
(6, 'OUT', 46, 'Issued to all departments'),
(6, 'OUT', 8, 'New employee onboarding kit'),
(8, 'IN', 12, 'Initial stock'),
(8, 'OUT', 2, 'Chair replacement request'),
(9, 'IN', 5, 'Initial stock'),
(10, 'IN', 100, 'Initial stock'),
(10, 'OUT', 30, 'Network upgrade batch'),
(10, 'OUT', 4, 'Routine cable issue'),
(10, 'OUT', 3, 'Maintenance desk request');
