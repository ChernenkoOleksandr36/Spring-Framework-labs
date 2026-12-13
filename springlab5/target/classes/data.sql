INSERT INTO categories (name, parent_id) VALUES
     ('Побутова техніка', NULL),
     ('Крупна побутова техніка', 1),
     ('Холодильники', 2),
     ('Пральні машини', 2),
     ('Електроніка', NULL);

INSERT INTO products (name, price, category_id) VALUES
    ('BOSCH KGN39VI306', 28999.00, 3),
    ('SAMSUNG RB38T676FSA', 26499.00, 3),
    ('LG F2V5HS0W', 18999.00, 4);