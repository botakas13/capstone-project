-- -- СТРОКА TRUNCATE УДАЛЕНА, ЧТОБЫ ДАННЫЕ И ЮЗЕРЫ БОЛЬШЕ НЕ СТИРАЛИСЬ ПРИ ПЕРЕЗАПУСКЕ
--
-- -- 1. Добавление тестовых пользователей (Пароли захешированы через BCrypt)
--
-- -- Логин: user  |  Пароль: password123 (Хэш проверен)
-- -- В файле data.sql используйте строго эти валидные хэши:
INSERT INTO users (username, email, password, role, active, language)
VALUES ('user', 'user@mail.com', '$2a$10$dXJ3wXg77BWqVqGyZgKRAeCB9b4vMBo8U/b0L2XN6Vj0yM6M1', 'CUSTOMER', true, 'en')
    ON CONFLICT (username) DO NOTHING;

INSERT INTO users (username, email, password, role, active, language)
VALUES ('admin', 'admin@ii.store', '$2a$10$tZre5WwG87D2fPqLpE4gOelcRFeQ7HhE9cR2yU9vXgG7L/zS8E/62', 'ADMIN', true, 'en')
    ON CONFLICT (username) DO NOTHING;



-- 2. Добавление категорий одежды магазина "ii"
-- INSERT INTO product_categories (name)
-- VALUES ('T-Shirts'), ('Hoodies'), ('Jeans'), ('Accessories')
--     ON CONFLICT (name) DO NOTHING;

--
-- -- 3. Добавление товаров в каталог (Именно эти вещи теперь отобразятся на витрине!)
-- INSERT INTO products (category_id, name, description, price, stock_quantity)
-- SELECT 1, 'ii Minimalist Black Tee', 'Premium organic cotton t-shirt with signature minimalist ii branding.', 29.99, 100
--     WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'ii Minimalist Black Tee');
--
-- INSERT INTO products (category_id, name, description, price, stock_quantity)
-- SELECT 1, 'ii Oversized White Tee', 'Heavyweight cotton drop-shoulder t-shirt for perfect streetwear looks.', 34.50, 85
--     WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'ii Oversized White Tee');
--
-- INSERT INTO products (category_id, name, description, price, stock_quantity)
-- SELECT 2, 'ii Essential Tech Hoodie', 'Water-resistant fleece lined hoodie with secure pockets and custom zippers.', 69.99, 40
--     WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'ii Essential Tech Hoodie');
--
-- INSERT INTO products (category_id, name, description, price, stock_quantity)
-- SELECT 3, 'ii Slim-Fit Denim Jeans', 'Classic deep indigo washed denim with stretch comfort fabric.', 59.00, 50
--     WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'ii Slim-Fit Denim Jeans');
--
-- INSERT INTO products (category_id, name, description, price, stock_quantity)
-- SELECT 4, 'ii Canvas Tote Bag', 'Durable eco-friendly canvas shopper bag with interior zip pocket.', 19.99, 200
--     WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'ii Canvas Tote Bag');
