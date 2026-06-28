-- DROP TABLE IF EXISTS cart_items CASCADE;
-- DROP TABLE IF EXISTS carts CASCADE;
-- DROP TABLE IF EXISTS order_items CASCADE;
-- DROP TABLE IF EXISTS payments CASCADE;
-- DROP TABLE IF EXISTS orders CASCADE;
-- DROP TABLE IF EXISTS addresses CASCADE;
-- DROP TABLE IF EXISTS products CASCADE;
-- DROP TABLE IF EXISTS product_categories CASCADE;
-- DROP TABLE IF EXISTS users CASCADE;

--1
CREATE TABLE IF NOT EXISTS users
(
    user_id  SERIAL PRIMARY KEY,
    username VARCHAR(50)  NOT NULL UNIQUE,
    email    VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role     VARCHAR(20)  NOT NULL DEFAULT 'CUSTOMER',
    active   BOOLEAN      NOT NULL DEFAULT TRUE,
    language VARCHAR(5)   NOT NULL DEFAULT 'en'
);
--2
CREATE TABLE IF NOT EXISTS product_categories
(
    category_id SERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE
);
--3
CREATE TABLE IF NOT EXISTS products
(
    product_id     SERIAL PRIMARY KEY,
    category_id    INT            NOT NULL,
    name           VARCHAR(150)   NOT NULL,
    description    TEXT,
    price          DECIMAL(10, 2) NOT NULL,
    stock_quantity INT            NOT NULL DEFAULT 0,
    FOREIGN KEY (category_id) REFERENCES product_categories (category_id) ON DELETE RESTRICT
);
--4
CREATE TABLE IF NOT EXISTS addresses
(
    contact_id SERIAL PRIMARY KEY,
    user_id    INT          NOT NULL,
    phone      VARCHAR(20)  NOT NULL,
    city       VARCHAR(50)  NOT NULL,
    street     VARCHAR(100) NOT NULL,
    building   VARCHAR(20)  NOT NULL,
    apartment  VARCHAR(20),
    FOREIGN KEY (user_id) REFERENCES users (user_id) ON DELETE CASCADE
);
--5
CREATE TABLE IF NOT EXISTS payments
(
    payment_id     SERIAL PRIMARY KEY,
    transaction_id VARCHAR(100)   NOT NULL UNIQUE,
    amount         DECIMAL(10, 2) NOT NULL,
    status         VARCHAR(20)    NOT NULL DEFAULT 'COMPLETED',
    payment_date   TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);
--6
CREATE TABLE IF NOT EXISTS orders
(
    order_id            SERIAL PRIMARY KEY,
    user_id             INT            NOT NULL,
    created_at          TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status              VARCHAR(30)    NOT NULL DEFAULT 'PENDING',
    delivery_address_id INT            NOT NULL,
    price_order         DECIMAL(10, 2) NOT NULL, -- Переименовано по вашей правке
    payment_id          INT,                     -- Привязка оплаты к заказу
    FOREIGN KEY (user_id) REFERENCES users (user_id) ON DELETE CASCADE,
    FOREIGN KEY (delivery_address_id) REFERENCES addresses (contact_id) ON DELETE RESTRICT,
    FOREIGN KEY (payment_id) REFERENCES payments (payment_id) ON DELETE SET NULL
);
--7
CREATE TABLE IF NOT EXISTS order_items
(
    order_item_id     SERIAL PRIMARY KEY,
    order_id          INT            NOT NULL,
    product_id        INT            NOT NULL,
    quantity          INT            NOT NULL DEFAULT 1,
    price_at_purchase DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders (order_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products (product_id) ON DELETE RESTRICT
);
--8
CREATE TABLE IF NOT EXISTS carts
(
    cart_id    SERIAL PRIMARY KEY,
    user_id    INT       NOT NULL UNIQUE,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users (user_id) ON DELETE CASCADE
);
--9
CREATE TABLE IF NOT EXISTS cart_items
(
    cart_item_id SERIAL PRIMARY KEY,
    cart_id      INT NOT NULL,
    product_id   INT NOT NULL,
    quantity     INT NOT NULL DEFAULT 1,
    FOREIGN KEY (cart_id) REFERENCES carts (cart_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products (product_id) ON DELETE CASCADE
);


