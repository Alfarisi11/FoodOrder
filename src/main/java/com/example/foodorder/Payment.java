package com.example.foodorder;

public abstract class Payment implements PaymentMethod {
    protected String idPayment, statusBayar = "Belum dibayar"; protected double jumlahBayar;
    public Payment(String id, double jumlah) { idPayment=id; jumlahBayar=jumlah; }
    public abstract boolean processPayment();
}
