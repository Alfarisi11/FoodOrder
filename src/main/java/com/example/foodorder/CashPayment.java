package com.example.foodorder;

public class CashPayment extends Payment {
    private double uangDiterima, uangKembali;
    public CashPayment(String id, double jumlah, double uang) { super(id, jumlah); uangDiterima=uang; }
    public boolean processPayment() {
        if (!(uangDiterima >= jumlahBayar)) return false;
        uangKembali = uangDiterima - jumlahBayar; statusBayar = "Lunas"; return true;
    }
    public double getKembalian() { return uangKembali; }
}
