package com.example.foodorder;

public class Penjual extends User {
    private String idPenjual, hakAkses = "KELOLA_MENU";
    private final Restaurant restoran;
    public Penjual(String id, String n, String e, String p, Restaurant r) { super(id,n,e,p); idPenjual=id; restoran=r; }
    public void tambahMenu(MenuItem item) { restoran.tambahMenuItem(item); }
    public void ubahMenu(MenuItem item) { restoran.menu.replaceAll(m -> m.idItem.equals(item.idItem) ? item : m); }
    public void hapusMenu(String idItem) { restoran.menu.removeIf(m -> m.idItem.equals(idItem)); }
    public String getIdPenjual() { return idPenjual; }
    public String getHakAkses() { return hakAkses; }
}
