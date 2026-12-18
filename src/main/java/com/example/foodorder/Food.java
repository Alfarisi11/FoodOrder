package com.example.foodorder;

public class Food extends MenuItem {
    private String jenisMakanan;
    public Food(String id, String n, double h, int s, String jenis) { super(id,n,h,s); jenisMakanan=jenis; }
    public String detail() { return jenisMakanan; }
}
