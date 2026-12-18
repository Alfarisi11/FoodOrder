package com.example.foodorder;

public class CartItem {
    final MenuItem menuItem; int jumlah;
    public CartItem(MenuItem m, int jumlah) { menuItem=m; this.jumlah=jumlah; }
    public double hitungSubtotal() { return menuItem.harga * jumlah; }
    public void ubahJumlah(int jumlah) { this.jumlah=jumlah; }
}
