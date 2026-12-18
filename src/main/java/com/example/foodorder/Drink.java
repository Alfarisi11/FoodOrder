package com.example.foodorder;

public class Drink extends MenuItem {
    private String ukuranMinuman;
    public Drink(String id, String n, double h, int s, String ukuran) { super(id,n,h,s); ukuranMinuman=ukuran; }
    public String detail() { return ukuranMinuman; }
}
