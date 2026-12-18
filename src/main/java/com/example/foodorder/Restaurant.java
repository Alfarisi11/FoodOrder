package com.example.foodorder;

import java.util.*;

public class Restaurant {
    private String idRestaurant, alamat; final String nama;
    final List<MenuItem> menu = new ArrayList<>();
    public Restaurant(String id, String nama, String alamat) { idRestaurant=id; this.nama=nama; this.alamat=alamat; }
    public void tambahMenuItem(MenuItem item) { menu.add(item); }
    public void tampilkanMenu() { menu.forEach(MenuItem::tampilkanInfo); }
    public MenuItem cari(String id) { return menu.stream().filter(m -> m.idItem.equals(id)).findFirst().orElse(null); }
    public String getIdRestaurant() { return idRestaurant; }
    public String getAlamat() { return alamat; }
}
