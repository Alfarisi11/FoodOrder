package com.example.foodorder;

import java.util.*;

public class OrderHistory {
    final List<Order> daftarOrder = new ArrayList<>();
    public void tambahRiwayat(Order o) { daftarOrder.add(o); }
    public void tampilkanRiwayat() { daftarOrder.forEach(o -> System.out.println(o.idOrder + " " + o.status)); }
}
