package com.example.foodorder;

import java.util.*;

public class Cart {
    private String idCart; private Customer customer;
    final List<CartItem> daftarItem = new ArrayList<>();
    public Cart(String id, Customer c) { idCart=id; customer=c; }
    public void addItem(MenuItem item) { addItem(item, 1); }
    public void addItem(MenuItem item, int jumlah) {
        CartItem ada = daftarItem.stream().filter(c -> c.menuItem.idItem.equals(item.idItem)).findFirst().orElse(null);
        int total = jumlah + (ada == null ? 0 : ada.jumlah);
        if (jumlah < 1 || total > item.stok) throw new IllegalArgumentException("Jumlah tidak valid atau stok " + item.nama + " tidak cukup");
        if (ada == null) daftarItem.add(new CartItem(item, jumlah)); else ada.ubahJumlah(total);
    }
    public void removeItem(CartItem item) { daftarItem.remove(item); }
    public double hitungTotal() { return daftarItem.stream().mapToDouble(CartItem::hitungSubtotal).sum(); }
    public String getIdCart() { return idCart; }
    public Customer getCustomer() { return customer; }
}
