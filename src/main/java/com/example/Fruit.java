package com.example;

public class Fruit {
    public String name;
    public String color;

    public Fruit() {} // default ctor for JSON
    public Fruit(String name, String color) {
        this.name = name;
        this.color = color;
    }
}
