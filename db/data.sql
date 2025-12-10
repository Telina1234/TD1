

INSERT INTO product (id, name, price, creation_datetime) OVERRIDING SYSTEM VALUE VALUES
                                                                                     (1, 'Laptop Dell XPS', 4500.00, '2024-01-15 09:30:00'),
                                                                                     (2, 'iPhone 13', 5200.00, '2024-02-01 14:10:00'),
                                                                                     (3, 'Casque Sony WH1000', 890.50, '2024-02-10 16:45:00'),
                                                                                     (4, 'Clavier Logitech', 180.00, '2024-03-05 11:20:00'),
                                                                                     (5, 'Ecran Samsung 27"', 1200.00, '2024-03-18 08:00:00');
SELECT setval(pg_get_serial_sequence('product','id'), COALESCE((SELECT MAX(id) FROM product), 0));


INSERT INTO product_category (id, name, product_id) OVERRIDING SYSTEM VALUE VALUES
                                                                                (1, 'Informatique', 1),
                                                                                (2, 'Téléphonie', 2),
                                                                                (3, 'Audio', 3),
                                                                                (4, 'Accessoires', 4),
                                                                                (5, 'Informatique', 5),
                                                                                (6, 'Bureau', 5),
                                                                                (7, 'Mobile', 2);

SELECT setval(pg_get_serial_sequence('product_category','id'), COALESCE((SELECT MAX(id) FROM product_category), 0));
