package com.restourant;

import com.restourant.dao.CategoryDao;
import com.restourant.dao.ClientDao;
import com.restourant.dao.CourierDao;
import com.restourant.dao.DishDao;
import com.restourant.db.ConnectionManager;
import com.restourant.db.SchemaInitializer;
import com.restourant.model.Category;
import com.restourant.model.Client;
import com.restourant.model.Courier;
import com.restourant.model.Dish;
import com.restourant.service.BusinessQueryService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    private static final CategoryDao categoryDao = new CategoryDao();
    private static final ClientDao   clientDao   = new ClientDao();
    private static final CourierDao  courierDao  = new CourierDao();
    private static final DishDao     dishDao     = new DishDao();
    private static final BusinessQueryService businessService = new BusinessQueryService();

    public static void main(String[] args) {

        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> categoryMenu();
                    case "2" -> clientMenu();
                    case "3" -> courierMenu();
                    case "4" -> dishMenu();
                    case "5" -> ordersMenu();
                    case "6" -> businessService.printAverageCheckByRestaurant();
                    case "0" -> running = false;
                    default  -> System.out.println("Неизвестный пункт меню, попробуйте снова.");
                }
            } catch (SQLException e) {
                System.out.println("Ошибка БД: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Ошибка ввода: " + e.getMessage());
            }
        }

        ConnectionManager.close();
        System.out.println("Программа завершена.");
    }


    private static void printMainMenu() {
        System.out.println("\nГЛАВНОЕ МЕНЮ");
        System.out.println("1. Категории");
        System.out.println("2. Клиенты");
        System.out.println("3. Курьеры");
        System.out.println("4. Блюда");
        System.out.println("5. Заказы - оформить новый заказ");
        System.out.println("6. Отчёт: средний чек по ресторанам");
        System.out.println("0. Выход");
        System.out.print("Выберите пункт: ");
    }


    private static void categoryMenu() throws SQLException {
        boolean back = false;
        while (!back) {
            System.out.println("\nКатегории");
            System.out.println("1. Создать");
            System.out.println("2. Показать все");
            System.out.println("3. Найти по id");
            System.out.println("4. Обновить");
            System.out.println("5. Удалить");
            System.out.println("0. Назад");
            System.out.print("Выберите пункт: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> {
                    String name = askString("Введите название категории: ");
                    Category c = new Category(name);
                    int id = categoryDao.insert(c);
                    System.out.println("Создана категория с id=" + id + ": " + c);
                }
                case "2" -> {
                    List<Category> all = categoryDao.findAll();
                    if (all.isEmpty()) {
                        System.out.println("Таблица пуста.");
                    } else {
                        all.forEach(c -> System.out.println("  " + c));
                    }
                }
                case "3" -> {
                    int id = askInt("Введите id категории: ");
                    Optional<Category> found = categoryDao.findById(id);
                    System.out.println(found.isPresent()
                            ? "Найдено: " + found.get()
                            : "Категория с id=" + id + " не найдена");
                }
                case "4" -> {
                    int id = askInt("Введите id категории для обновления: ");
                    Optional<Category> found = categoryDao.findById(id);
                    if (found.isEmpty()) {
                        System.out.println("Категория с id=" + id + " не найдена");
                        break;
                    }
                    Category c = found.get();
                    String newName = askString("Новое название (текущее: " + c.getName() + "): ");
                    c.setName(newName);
                    boolean ok = categoryDao.update(c);
                    System.out.println(ok ? "Обновлено: " + c : "Не удалось обновить");
                }
                case "5" -> {
                    int id = askInt("Введите id категории для удаления: ");
                    boolean ok = categoryDao.delete(id);
                    System.out.println(ok ? "Удалено" : "Запись с таким id не найдена");
                }
                case "0" -> back = true;
                default  -> System.out.println("Неизвестный пункт.");
            }
        }
    }


    private static void clientMenu() throws SQLException {
        boolean back = false;
        while (!back) {
            System.out.println("\nКлиенты");
            System.out.println("1. Создать");
            System.out.println("2. Показать всех");
            System.out.println("3. Найти по id");
            System.out.println("4. Найти по адресу");
            System.out.println("5. Обновить");
            System.out.println("6. Удалить");
            System.out.println("0. Назад");
            System.out.print("Выберите пункт: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> {
                    String name = askString("ФИО клиента: ");
                    String address = askString("Адрес: ");
                    Client client = new Client(name, address);
                    int id = clientDao.insert(client);
                    System.out.println("Создан клиент с id=" + id + ": " + client);
                }
                case "2" -> {
                    List<Client> all = clientDao.findAll();
                    if (all.isEmpty()) System.out.println("Таблица пуста.");
                    else all.forEach(c -> System.out.println("  " + c));
                }
                case "3" -> {
                    int id = askInt("Введите id клиента: ");
                    Optional<Client> found = clientDao.findById(id);
                    System.out.println(found.isPresent()
                            ? "Найден: " + found.get()
                            : "Клиент с id=" + id + " не найден");
                }
                case "4" -> {
                    String address = askString("Введите адрес для поиска: ");
                    Optional<Client> found = clientDao.findByAddress(address);
                    System.out.println(found.isPresent()
                            ? "Найден: " + found.get()
                            : "Клиент с таким адресом не найден");
                }
                case "5" -> {
                    int id = askInt("Введите id клиента для обновления: ");
                    Optional<Client> found = clientDao.findById(id);
                    if (found.isEmpty()) {
                        System.out.println("Клиент с id=" + id + " не найден");
                        break;
                    }
                    Client client = found.get();
                    String newName = askString("Новое ФИО (текущее: " + client.getFullName() + "): ");
                    String newAddress = askString("Новый адрес (текущий: " + client.getAddress() + "): ");
                    client.setFullName(newName);
                    client.setAddress(newAddress);
                    boolean ok = clientDao.update(client);
                    System.out.println(ok ? "Обновлено: " + client : "Не удалось обновить");
                }
                case "6" -> {
                    int id = askInt("Введите id клиента для удаления: ");
                    boolean ok = clientDao.delete(id);
                    System.out.println(ok ? "Удалено" : "Запись с таким id не найдена");
                }
                case "0" -> back = true;
                default  -> System.out.println("Неизвестный пункт.");
            }
        }
    }


    private static void courierMenu() throws SQLException {
        boolean back = false;
        while (!back) {
            System.out.println("Курьеры");
            System.out.println("1. Создать одного");
            System.out.println("2. Показать всех");
            System.out.println("3. Найти по id");
            System.out.println("4. Обновить");
            System.out.println("5. Удалить");
            System.out.println("6. Batch-вставка нескольких курьеров");
            System.out.println("0. Назад");
            System.out.print("Выберите пункт: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> {
                    String name = askString("Имя курьера: ");
                    String area = askString("Зона работы: ");
                    String transport = askString("Транспорт: ");
                    Courier c = new Courier(name, area, transport);
                    int id = courierDao.insert(c);
                    System.out.println("Создан курьер с id=" + id + ": " + c);
                }
                case "2" -> {
                    List<Courier> all = courierDao.findAll();
                    if (all.isEmpty()) System.out.println("Таблица пуста.");
                    else all.forEach(c -> System.out.println("  " + c));
                }
                case "3" -> {
                    int id = askInt("Введите id курьера: ");
                    Optional<Courier> found = courierDao.findById(id);
                    System.out.println(found.isPresent()
                            ? "Найден: " + found.get()
                            : "Курьер с id=" + id + " не найден");
                }
                case "4" -> {
                    int id = askInt("Введите id курьера для обновления: ");
                    Optional<Courier> found = courierDao.findById(id);
                    if (found.isEmpty()) {
                        System.out.println("Курьер с id=" + id + " не найден");
                        break;
                    }
                    Courier c = found.get();
                    String name = askString("Новое имя (текущее: " + c.getName() + "): ");
                    String area = askString("Новая зона (текущая: " + c.getWorkArea() + "): ");
                    String transport = askString("Новый транспорт (текущий: " + c.getTransport() + "): ");
                    Courier updated = new Courier(c.getId(), name, area, transport);
                    boolean ok = courierDao.update(updated);
                    System.out.println(ok ? "Обновлено: " + updated : "Не удалось обновить");
                }
                case "5" -> {
                    int id = askInt("Введите id курьера для удаления: ");
                    boolean ok = courierDao.delete(id);
                    System.out.println(ok ? "Удалено" : "Запись с таким id не найдена");
                }
                case "6" -> {
                    int count = askInt("Сколько курьеров добавить: ");
                    List<Courier> batch = new java.util.ArrayList<>();
                    for (int i = 1; i <= count; i++) {
                        System.out.println("Курьер #" + i + ":");
                        String name = askString("  Имя: ");
                        String area = askString("  Зона работы: ");
                        String transport = askString("  Транспорт: ");
                        batch.add(new Courier(name, area, transport));
                    }
                    long start = System.currentTimeMillis();
                    int inserted = courierDao.batchInsert(batch);
                    long elapsed = System.currentTimeMillis() - start;
                    System.out.println("Вставлено: " + inserted + " за " + elapsed + " мс");
                }
                case "0" -> back = true;
                default  -> System.out.println("Неизвестный пункт.");
            }
        }
    }


    private static void dishMenu() throws SQLException {
        boolean back = false;
        while (!back) {
            System.out.println("\nБлюда");
            System.out.println("1. Создать");
            System.out.println("2. Показать все");
            System.out.println("3. Найти по id");
            System.out.println("4. Обновить");
            System.out.println("5. Удалить");
            System.out.println("0. Назад");
            System.out.print("Выберите пункт: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> {
                    String name = askString("Название блюда: ");
                    BigDecimal weight = askBigDecimal("Вес (кг, например 0.300): ");
                    int calories = askInt("Калорийность: ");
                    BigDecimal price = askBigDecimal("Цена: ");
                    Dish dish = new Dish(name, weight, calories, price);
                    int id = dishDao.insert(dish);
                    System.out.println("Создано блюдо с id=" + id + ": " + dish);
                }
                case "2" -> {
                    List<Dish> all = dishDao.findAll();
                    if (all.isEmpty()) System.out.println("Таблица пуста.");
                    else all.forEach(d -> System.out.println("  " + d));
                }
                case "3" -> {
                    int id = askInt("Введите id блюда: ");
                    Optional<Dish> found = dishDao.findById(id);
                    System.out.println(found.isPresent()
                            ? "Найдено: " + found.get()
                            : "Блюдо с id=" + id + " не найдено");
                }
                case "4" -> {
                    int id = askInt("Введите id блюда для обновления: ");
                    Optional<Dish> found = dishDao.findById(id);
                    if (found.isEmpty()) {
                        System.out.println("Блюдо с id=" + id + " не найдено");
                        break;
                    }
                    Dish d = found.get();
                    String name = askString("Новое название (текущее: " + d.getName() + "): ");
                    BigDecimal weight = askBigDecimal("Новый вес (текущий: " + d.getWeight() + "): ");
                    int calories = askInt("Новая калорийность (текущая: " + d.getCalories() + "): ");
                    BigDecimal price = askBigDecimal("Новая цена (текущая: " + d.getPrice() + "): ");
                    Dish updated = new Dish(d.getId(), name, weight, calories, price);
                    boolean ok = dishDao.update(updated);
                    System.out.println(ok ? "Обновлено: " + updated : "Не удалось обновить");
                }
                case "5" -> {
                    int id = askInt("Введите id блюда для удаления: ");
                    boolean ok = dishDao.delete(id);
                    System.out.println(ok ? "Удалено" : "Запись с таким id не найдена");
                }
                case "0" -> back = true;
                default  -> System.out.println("Неизвестный пункт.");
            }
        }
    }


    private static void ordersMenu() throws SQLException {
        System.out.println("\nНовый заказ");

        int clientId = askInt("id клиента: ");
        System.out.print("id курьера (оставьте пустым, если ещё не назначен): ");
        String courierInput = scanner.nextLine().trim();
        Integer courierId = courierInput.isEmpty() ? null : Integer.parseInt(courierInput);

        int restaurantId = askInt("id ресторана: ");

        int dishCount = askInt("Сколько блюд в заказе: ");
        List<Integer> dishIds = new java.util.ArrayList<>();
        for (int i = 1; i <= dishCount; i++) {
            dishIds.add(askInt("  id блюда #" + i + ": "));
        }

        try {
            int orderId = businessService.placeOrderWithDishes(
                    clientId, courierId, restaurantId, dishIds);
            System.out.println("Заказ успешно создан! id заказа = " + orderId);
        } catch (SQLException e) {
            System.out.println("Заказ отменён: " + e.getMessage());
        }
    }


    private static String askString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int askInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Введите целое число!");
            }
        }
    }

    private static BigDecimal askBigDecimal(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().replace(",", ".");
            try {
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                System.out.println("Введите корректное число, например 250.50!");
            }
        }
    }
}
