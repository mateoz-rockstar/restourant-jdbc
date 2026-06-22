package com.restourant.model;

import java.math.BigDecimal;

public class Dish {

    private int        id;
    private String     name;
    private BigDecimal weight;   // NUMERIC(5,3) → BigDecimal
    private int        calories; // SMALLINT → int
    private BigDecimal price;    // NUMERIC(10,2) → BigDecimal

    // Для создания нового блюда
    public Dish(String name, BigDecimal weight, int calories, BigDecimal price) {
        this.name     = name;
        this.weight   = weight;
        this.calories = calories;
        this.price    = price;
    }

    // Для чтения из БД
    public Dish(int id, String name, BigDecimal weight, int calories, BigDecimal price) {
        this.id       = id;
        this.name     = name;
        this.weight   = weight;
        this.calories = calories;
        this.price    = price;
    }

    public int        getId()       { return id; }
    public String     getName()     { return name; }
    public BigDecimal getWeight()   { return weight; }
    public int        getCalories() { return calories; }
    public BigDecimal getPrice()    { return price; }

    public void setId(int id)              { this.id       = id; }
    public void setName(String name)       { this.name     = name; }
    public void setPrice(BigDecimal price) { this.price    = price; }

    @Override
    public String toString() {
        return "Блюдо{id=" + id +
               ", название='" + name + '\'' +
               ", вес=" + weight + "кг" +
               ", ккал=" + calories +
               ", цена=" + price + "₽}";
    }
}
