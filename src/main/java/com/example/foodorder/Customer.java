package com.example.foodorder;

public class Customer extends User {
    private String alamat, nomorTelepon;
    final Cart cart;
    final OrderHistory riwayat = new OrderHistory();
    public Customer(String id, String n, String e, String p, String alamat, String telp) { super(id,n,e,p); this.alamat=alamat; nomorTelepon=telp; cart=new Cart("C-"+id, this); }
    public void lihatMenu(Restaurant r) { r.tampilkanMenu(); }
    public Order buatPesanan() {
        Order o = new Order("ORD-" + (riwayat.daftarOrder.size()+1), this);
        o.buatOrder();
        riwayat.tambahRiwayat(o);
        return o;
    }
    public String getAlamat() { return alamat; }
    public String getNomorTelepon() { return nomorTelepon; }
}
