-- ============================================================
-- Схема "restourant" — твой оригинальный SQL + исправления
-- ============================================================

CREATE SCHEMA IF NOT EXISTS restourant;

-- Удаляем старые таблицы (порядок важен из-за FK!)
DROP TABLE IF EXISTS
    restourant.dishes_in_order,
    restourant.delivery,
    restourant.orders,
    restourant.menu,
    restourant.categories,
    restourant.client,
    restourant.couriers,
    restourant.chef,
    restourant.dishes,
    restourant.restourants
CASCADE;

-- 1. Повара
CREATE TABLE restourant.chef (
    chef_id  INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    position VARCHAR(255) UNIQUE NOT NULL
);

-- 2. Блюда
CREATE TABLE restourant.dishes (
    dish_id   INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    dish_name VARCHAR(255) NOT NULL,
    weight    NUMERIC(5,3) NOT NULL CHECK (weight > 0),
    calories  SMALLINT     NOT NULL CHECK (calories >= 0),
    price     NUMERIC(10,2) NOT NULL CHECK (price >= 0)
);

-- 3. Меню (ИСПРАВЛЕНО: добавлен PK, иначе DAO не сможет работать корректно)
CREATE TABLE restourant.menu (
    menu_id INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    dish_id INT NOT NULL,
    FOREIGN KEY (dish_id) REFERENCES restourant.dishes(dish_id) ON DELETE CASCADE
);

-- 4. Категории
CREATE TABLE restourant.categories (
    category_id   INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    category_name VARCHAR(255) NOT NULL UNIQUE
);

-- 5. Рестораны
CREATE TABLE restourant.restourants (
    restourant_id      INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    restourant_name    VARCHAR(255) NOT NULL,
    restourant_address VARCHAR(255) NOT NULL,
    rating             NUMERIC(3,2) CHECK (rating >= 0 AND rating <= 5)
);

-- 6. Клиенты
CREATE TABLE restourant.client (
    client_id      INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    full_name      VARCHAR(255) NOT NULL,
    client_address VARCHAR(255) NOT NULL
);

-- 7. Курьеры
CREATE TABLE restourant.couriers (
    courier_id   INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    courier_name VARCHAR(255) NOT NULL,
    work_area    VARCHAR(255) NOT NULL,
    transport    VARCHAR(255) NOT NULL
);

-- 8. Заказы
CREATE TABLE restourant.orders (
    order_id      INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    client_id     INT NOT NULL,
    courier_id    INT,
    restourant_id INT NOT NULL,
    status        VARCHAR(50) NOT NULL,
    order_date    TIMESTAMP DEFAULT NOW(),
    FOREIGN KEY (client_id)     REFERENCES restourant.client(client_id),
    FOREIGN KEY (courier_id)    REFERENCES restourant.couriers(courier_id),
    FOREIGN KEY (restourant_id) REFERENCES restourant.restourants(restourant_id)
);

-- 9. Доставки
CREATE TABLE restourant.delivery (
    delivery_id     INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    order_id        INT NOT NULL,
    delivery_status VARCHAR(50) NOT NULL,
    delivery_time   TIMESTAMP DEFAULT NOW(),
    FOREIGN KEY (order_id) REFERENCES restourant.orders(order_id)
);

-- 10. Блюда в заказе
CREATE TABLE restourant.dishes_in_order (
    order_number INT GENERATED ALWAYS AS IDENTITY,
    dish_id      INT NOT NULL,
    order_id     INT NOT NULL,
    PRIMARY KEY (dish_id, order_id),
    FOREIGN KEY (dish_id)  REFERENCES restourant.dishes(dish_id),
    FOREIGN KEY (order_id) REFERENCES restourant.orders(order_id)
);

-- ============================================================
-- Тестовые данные (твои оригинальные INSERT-ы)
-- ============================================================

INSERT INTO restourant.couriers (courier_name, work_area, transport) VALUES
    ('Мухриджон', 'Метро Новослободская', 'Велосипед'),
    ('Рашид',     'Метро Менделеевская',  'Машина'),
    ('Джамал',    'Метро ВДНХ',           'Мопед');

INSERT INTO restourant.chef (position) VALUES
    ('Шеф'), ('Су-Шеф'), ('Огузок');

INSERT INTO restourant.dishes (dish_name, weight, calories, price) VALUES
    ('Пельмени',  0.300, 250, 250.00),
    ('Суп харчо', 0.400, 300, 350.00),
    ('Шашлык',    0.500, 400, 500.00);

INSERT INTO restourant.menu (dish_id) VALUES (1), (2), (3);

INSERT INTO restourant.categories (category_name) VALUES
    ('Закуски'), ('Супы'), ('Основные блюда');

INSERT INTO restourant.restourants (restourant_name, restourant_address, rating) VALUES
    ('Белуга',      'г.Москва, улица Пушкина, дом 2',      5.00),
    ('The Бык',     'г.Москва, улица Садовая, дом 52',      4.50),
    ('Шаурма 24/7', 'г.Москва, улица Комсомольская, дом 6', 3.00);

INSERT INTO restourant.client (full_name, client_address) VALUES
    ('Мотька Тайсон Викторович',    'г.Москва, улица Ленина, дом 1'),
    ('Тимур Гигабайтов Ахмерович',  'г.Москва, улица Тимирязевская, дом 10'),
    ('Заур Бешмакеков Максимович',  'г.Москва, улица Люблино, дом 15');

INSERT INTO restourant.orders (client_id, courier_id, restourant_id, status) VALUES
    (1, 1, 1, 'Ожидает доставки'),
    (2, 2, 2, 'Доставляется'),
    (3, 3, 3, 'Завершен');

INSERT INTO restourant.delivery (order_id, delivery_status) VALUES
    (1, 'В процессе'),
    (2, 'Доставлен'),
    (3, 'Отменен');

INSERT INTO restourant.dishes_in_order (dish_id, order_id) VALUES
    (2, 1);  -- Суп харчо в заказе 1
