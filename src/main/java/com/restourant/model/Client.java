package com.restourant.model;

public class Client {

    private int    id;
    private String fullName;
    private String address;

    // Для создания нового клиента (без id)
    public Client(String fullName, String address) {
        this.fullName = fullName;
        this.address  = address;
    }

    // Для чтения из БД (с id)
    public Client(int id, String fullName, String address) {
        this.id       = id;
        this.fullName = fullName;
        this.address  = address;
    }

    public int    getId()       { return id; }
    public String getFullName() { return fullName; }
    public String getAddress()  { return address; }

    public void setId(int id)              { this.id       = id; }
    public void setFullName(String name)   { this.fullName = name; }
    public void setAddress(String address) { this.address  = address; }

    @Override
    public String toString() {
        return "Клиент{id=" + id +
               ", имя='" + fullName + '\'' +
               ", адрес='" + address + '\'' + '}';
    }
}
