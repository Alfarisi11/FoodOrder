package com.example.foodorder;

import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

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
                         @RequestParam String detail, @RequestParam double harga, @RequestParam int stok,
                         @RequestParam(required = false) MultipartFile gambar) throws IOException {
        if (bukanPenjual(session) || tidakValid(nama, harga, stok)) return "redirect:/";
        boolean minum = jenis.equals("DRINK");
        MenuItem item = minum ? new Drink("baru", nama.trim(), harga, stok, detail)
                              : new Food("baru", nama.trim(), harga, stok, detail);
        byte[] foto = bacaGambar(gambar);
        penjual().tambahMenu(item);
        db.update("INSERT INTO menu_items (category_id, nama, harga, stok, jenis, detail, gambar, gambar_tipe) "
                + "VALUES ((SELECT id FROM categories WHERE nama = ? LIMIT 1), ?, ?, ?, ?, ?, ?, ?)",
                  minum ? "Minuman" : "Makanan", item.nama, item.harga, item.stok,
                  minum ? "DRINK" : "FOOD", item.detail(), foto, foto == null ? null : gambar.getContentType());
        return "redirect:/";
    }

    @PostMapping("/menu/ubah")
    public String ubah(HttpSession session, @RequestParam int id, @RequestParam String nama,
                       @RequestParam double harga, @RequestParam int stok,
                       @RequestParam(required = false) MultipartFile gambar) throws IOException {
        if (bukanPenjual(session) || tidakValid(nama, harga, stok)) return "redirect:/";
        byte[] foto = bacaGambar(gambar);
        db.update("UPDATE menu_items SET nama = ?, harga = ?, stok = ? WHERE id = ?", nama.trim(), harga, stok, id);
        if (foto != null)
            db.update("UPDATE menu_items SET gambar = ?, gambar_tipe = ? WHERE id = ?", foto, gambar.getContentType(), id);
        return "redirect:/";
    }

    @GetMapping("/gambar/{id}")
    public ResponseEntity<byte[]> gambar(@PathVariable int id) {
        var hasil = db.queryForList("SELECT gambar, gambar_tipe FROM menu_items WHERE id = ?", id);
        if (hasil.isEmpty() || hasil.get(0).get("gambar") == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType((String) hasil.get(0).get("gambar_tipe")))
            .cacheControl(CacheControl.maxAge(60, TimeUnit.SECONDS))
            .body((byte[]) hasil.get(0).get("gambar"));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String gagal(IllegalArgumentException e, HttpSession session) {
        session.setAttribute("pesan", e.getMessage());
        return "redirect:/";
    }

    private byte[] bacaGambar(MultipartFile f) throws IOException {
        if (f == null || f.isEmpty()) return null;
        String tipe = String.valueOf(f.getContentType());
        if (!(tipe.equals("image/jpeg") || tipe.equals("image/png") || tipe.equals("image/webp")) || f.getSize() > 2_000_000)
            throw new IllegalArgumentException("Gambar harus JPG, PNG, atau WebP dengan ukuran maksimal 2 MB");
        return f.getBytes();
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