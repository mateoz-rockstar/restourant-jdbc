package com.restourant.model;

/**
 * POJO — Plain Old Java Object.
 * Просто контейнер для данных одной строки таблицы categories.
 * Никакой логики — только поля, конструкторы, геттеры/сеттеры.
 */
public class Category {

    private int    id;
    private String name;

    // Конструктор для СОЗДАНИЯ новой категории (id ещё нет — БД сгенерирует)
    public Category(String name) {
        this.name = name;
    }

    // Конструктор для ЧТЕНИЯ из БД (id уже есть)
    public Category(int id, String name) {
        this.id   = id;
        this.name = name;
    }

    public int    getId()   { return id; }
    public String getName() { return name; }

    public void setId(int id)        { this.id   = id; }
    public void setName(String name) { this.name = name; }

    @Override
    public String toString() {
        return "Категория{id=" + id + ", название='" + name + "'}";
    }
}
