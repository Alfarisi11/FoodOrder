package com.example.foodorder;

import java.util.*;

public class Category {
    private String idKategori, namaKategori;
    static final List<Category> semua = new ArrayList<>();
    public Category(String id, String nama) { idKategori=id; namaKategori=nama; }
    public void tambahKategori() { semua.add(this); }
    public void tampilkanKategori() { System.out.println(namaKategori); }
    public String getNama() { return namaKategori; }
    public String getIdKategori() { return idKategori; }
}
