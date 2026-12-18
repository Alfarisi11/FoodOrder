package com.example.foodorder;

import jakarta.servlet.http.HttpSession;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class MenuController {
    private final JdbcTemplate db;

    private final PesananController pesanan;

    public MenuController(JdbcTemplate db, PesananController pesanan) {
        this.db = db;
        this.pesanan = pesanan;
    }

    @GetMapping("/")
    public String menu(HttpSession session, Model model) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        if ("PEMBELI".equals(session.getAttribute("peran")) && session.getAttribute("tamu") == null) {
            session.setAttribute("pesan", "Isi nama dulu sebelum memesan");
            return "redirect:/identitas";
        }
        model.addAttribute("daftar", db.queryForList(
            "SELECT m.id, m.nama, m.harga, m.stok, m.detail, c.nama AS kategori "
          + "FROM menu_items m JOIN categories c ON c.id = m.category_id ORDER BY c.id, m.id"));
        pesanan.isiData(session.getAttribute("userId"), model);
        if ("PEMBELI".equals(session.getAttribute("peran")))
            model.addAttribute("saldo", db.queryForObject("SELECT saldo FROM users WHERE id = ?", Double.class, session.getAttribute("userId")));
        else
            isiPenjual(model);
        model.addAttribute("pesan", session.getAttribute("pesan"));
        session.removeAttribute("pesan");
        return "menu";
    }

    // Potongan HTML panel penjual (kas + pesanan masuk); dimuat ulang otomatis oleh halaman penjual
    @GetMapping("/penjual/panel")
    public String panelPenjual(HttpSession session, Model model) {
        if (bukanPenjual(session)) return "redirect:/login";
        isiPenjual(model);
        return "penjual-panel :: isi";
    }

    private void isiPenjual(Model model) {
        model.addAllAttributes(db.queryForMap(
            "SELECT saldo_awal AS saldoAwal, keuntungan, saldo_awal + keuntungan AS totalKas "
          + "FROM restaurants ORDER BY id LIMIT 1"));
        model.addAttribute("pesananMasuk", db.queryForList(
            "SELECT o.id, u.nama AS pembeli, o.total, o.status, p.metode, p.kembalian, "
          + "GROUP_CONCAT(CONCAT(i.jumlah, 'x ', i.nama_saat_pesan) SEPARATOR ', ') AS rincian "
          + "FROM orders o JOIN users u ON u.id = o.user_id JOIN order_items i ON i.order_id = o.id "
          + "LEFT JOIN payments p ON p.order_id = o.id "
          + "GROUP BY o.id, u.nama, o.total, o.status, p.metode, p.kembalian ORDER BY o.id DESC LIMIT 20"));
    }

    @PostMapping("/menu/tambah")
    public String tambah(HttpSession session, @RequestParam String jenis, @RequestParam String nama,
                         @RequestParam String detail, @RequestParam double harga, @RequestParam int stok) {
        if (bukanPenjual(session) || tidakValid(nama, harga, stok)) return "redirect:/";
        boolean minum = jenis.equals("DRINK");
        MenuItem item = minum ? new Drink("baru", nama.trim(), harga, stok, detail)
                              : new Food("baru", nama.trim(), harga, stok, detail);
        penjual().tambahMenu(item);
        db.update("INSERT INTO menu_items (category_id, nama, harga, stok, jenis, detail) "
                + "VALUES ((SELECT id FROM categories WHERE nama = ? LIMIT 1), ?, ?, ?, ?, ?)",
                  minum ? "Minuman" : "Makanan", item.nama, item.harga, item.stok,
                  minum ? "DRINK" : "FOOD", item.detail());
        return "redirect:/";
    }

    @PostMapping("/menu/ubah")
    public String ubah(HttpSession session, @RequestParam int id, @RequestParam String nama,
                       @RequestParam double harga, @RequestParam int stok) {
        if (bukanPenjual(session) || tidakValid(nama, harga, stok)) return "redirect:/";
        db.update("UPDATE menu_items SET nama = ?, harga = ?, stok = ? WHERE id = ?", nama.trim(), harga, stok, id);
        return "redirect:/";
    }

    @PostMapping("/menu/hapus")
    public String hapus(HttpSession session, @RequestParam int id) {
        if (!bukanPenjual(session)) db.update("DELETE FROM menu_items WHERE id = ?", id);
        return "redirect:/";
    }

    private Penjual penjual() {
        return new Penjual("P1", "Penjual", "penjual@mail.com", "", new Restaurant("R1", "Warung FoodOrder", "Gresik"));
    }

    private boolean bukanPenjual(HttpSession session) {
        return !"PENJUAL".equals(session.getAttribute("peran"));
    }

    private boolean tidakValid(String nama, double harga, int stok) {
        return nama.isBlank() || harga <= 0 || stok < 0;
    }
}