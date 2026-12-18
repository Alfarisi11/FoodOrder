package com.example.foodorder;

public class QrisPayment extends Payment {
    private double nominalDibayar;
    private String kodeTransaksi;

    public QrisPayment(String id, double jumlah, double nominalDibayar) {
        super(id, jumlah);
        this.nominalDibayar = nominalDibayar;
    }

    // QRIS tidak ada kembalian: nominal harus sama persis dengan total
    public boolean processPayment() {
        if (Math.round(nominalDibayar) != Math.round(jumlahBayar)) return false;
        kodeTransaksi = "QRIS" + System.currentTimeMillis();
        statusBayar = "Lunas";
        return true;
    }

    public String getKodeTransaksi() { return kodeTransaksi; }
}
