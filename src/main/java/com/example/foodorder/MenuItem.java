package com.example.foodorder;

public abstract class MenuItem {
    protected String idItem, nama; protected double harga; protected int stok;
    Category kategori;
    public MenuItem(String id, String nama, double harga, int stok) { idItem=id; this.nama=nama; this.harga=harga; this.stok=stok; }
    public abstract String detail();
    public void tampilkanInfo() { System.out.println(nama + " - " + detail()); }
    public void updateStok(int jumlah) { stok += jumlah; }
}
