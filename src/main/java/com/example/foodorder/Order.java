package com.example.foodorder;

public class Order {
    final String idOrder; private Customer customer;
    double total; String status; String rincian = ""; Payment payment;
    public Order(String id, Customer c) { idOrder=id; customer=c; }
    public void buatOrder() {
        if (customer.cart.daftarItem.isEmpty()) throw new IllegalArgumentException("Keranjang masih kosong");
        for (CartItem c : customer.cart.daftarItem)
            if (c.jumlah > c.menuItem.stok) throw new IllegalArgumentException("Stok " + c.menuItem.nama + " tidak cukup");
        total = hitungTotal();
        for (CartItem c : customer.cart.daftarItem) {
            c.menuItem.updateStok(-c.jumlah);
            rincian += (rincian.isEmpty() ? "" : ", ") + c.jumlah + "x " + c.menuItem.nama;
        }
        customer.cart.daftarItem.clear();
        ubahStatus("Menunggu pembayaran");
    }
    public void ubahStatus(String status) { this.status=status; }
    public double hitungTotal() { return status == null ? customer.cart.hitungTotal() : total; }
}
