package com.restourant.model;

public class Courier {

    private int    id;
    private String name;
    private String workArea;
    private String transport;

    public Courier(String name, String workArea, String transport) {
        this.name      = name;
        this.workArea  = workArea;
        this.transport = transport;
    }

    public Courier(int id, String name, String workArea, String transport) {
        this.id        = id;
        this.name      = name;
        this.workArea  = workArea;
        this.transport = transport;
    }

    public int    getId()        { return id; }
    public String getName()      { return name; }
    public String getWorkArea()  { return workArea; }
    public String getTransport() { return transport; }

    public void setId(int id)                { this.id        = id; }
    public void setWorkArea(String workArea) { this.workArea  = workArea; }

    @Override
    public String toString() {
        return "Курьер{id=" + id +
               ", имя='" + name + '\'' +
               ", зона='" + workArea + '\'' +
               ", транспорт='" + transport + '\'' + '}';
    }
}
