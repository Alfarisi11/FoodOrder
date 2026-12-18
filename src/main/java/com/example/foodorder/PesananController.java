package com.example.foodorder;

import jakarta.servlet.http.HttpSession;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PesananController {
    private static final String MENUNGGU = "Menunggu pembayaran";
    private final JdbcTemplate db;

    public PesananController(JdbcTemplate db) {
        this.db = db;
    }

    // Data keranjang, tagihan, dan riwayat untuk halaman utama
    void isiData(Object userId, Model model) {
        model.addAttribute("keranjang", db.queryForList(
            "SELECT c.id, c.jumlah, m.nama, c.jumlah * m.harga AS subtotal "
          + "FROM cart_items c JOIN menu_items m ON m.id = c.menu_item_id WHERE c.user_id = ?", userId));
        model.addAttribute("total", muatPembeli(userId).cart.hitungTotal());
        String pesanan = "SELECT o.id, o.total, "
          + "GROUP_CONCAT(CONCAT(i.jumlah, 'x ', i.nama_saat_pesan) SEPARATOR ', ') AS rincian "
          + "FROM orders o JOIN order_items i ON i.order_id = o.id "
          + "WHERE o.user_id = ? AND o.status = ? GROUP BY o.id, o.total ORDER BY o.id";
        model.addAttribute("tagihan", db.queryForList(pesanan, userId, MENUNGGU));
        model.addAttribute("riwayat", db.queryForList(pesanan, userId, "Lunas"));
    }

    private Customer muatPembeli(Object userId) {
        Customer pembeli = new Customer(String.valueOf(userId), "Pembeli", "", "", "", "");
        db.query("SELECT m.id, m.nama, m.harga, m.stok, c.jumlah FROM cart_items c "
               + "JOIN menu_items m ON m.id = c.menu_item_id WHERE c.user_id = ?",
            rs -> {
                MenuItem item = new Food(rs.getString("id"), rs.getString("nama"),
                                         rs.getDouble("harga"), rs.getInt("stok"), "");
                pembeli.cart.daftarItem.add(new CartItem(item, rs.getInt("jumlah")));
            }, userId);
        return pembeli;
    }

    @PostMapping("/keranjang/tambah")
    @Transactional
    public String tambah(HttpSession session, @RequestParam int id, @RequestParam int jumlah) {
        Object userId = pembeli(session);
        Customer pembeli = muatPembeli(userId);
        var m = db.queryForMap("SELECT nama, harga, stok FROM menu_items WHERE id = ?", id);
        MenuItem item = new Food(String.valueOf(id), (String) m.get("nama"),
            ((Number) m.get("harga")).doubleValue(), ((Number) m.get("stok")).intValue(), "");
        pembeli.cart.addItem(item, jumlah);
        int baru = pembeli.cart.daftarItem.stream()
            .filter(c -> c.menuItem.idItem.equals(item.idItem)).findFirst().get().jumlah;
        if (db.update("UPDATE cart_items SET jumlah = ? WHERE user_id = ? AND menu_item_id = ?", baru, userId, id) == 0)
            db.update("INSERT INTO cart_items (user_id, menu_item_id, jumlah) VALUES (?, ?, ?)", userId, id, baru);
        return "redirect:/";
    }

    @PostMapping("/keranjang/buang")
    public String buang(HttpSession session, @RequestParam int id) {
        db.update("DELETE FROM cart_items WHERE id = ? AND user_id = ?", id, pembeli(session));
        return "redirect:/";
    }

    @PostMapping("/pesan")
    @Transactional
    public String pesan(HttpSession session) {
        Object userId = pembeli(session);
        if (db.queryForObject("SELECT COUNT(*) FROM orders WHERE user_id = ? AND status = ?",
                              Integer.class, userId, MENUNGGU) > 0)
            throw new IllegalArgumentException("Lunasi dulu pesanan sebelumnya");
        Customer pembeli = muatPembeli(userId);
        var isi = java.util.List.copyOf(pembeli.cart.daftarItem);
        Order order = pembeli.buatPesanan();
        db.update("INSERT INTO orders (user_id, total, status) VALUES (?, ?, ?)", userId, order.total, order.status);
        Integer orderId = db.queryForObject("SELECT LAST_INSERT_ID()", Integer.class);
        for (CartItem c : isi) {
            if (db.update("UPDATE menu_items SET stok = stok - ? WHERE id = ? AND stok >= ?",
                          c.jumlah, c.menuItem.idItem, c.jumlah) == 0)
                throw new IllegalArgumentException("Stok " + c.menuItem.nama + " tidak cukup");
            db.update("INSERT INTO order_items (order_id, menu_item_id, jumlah, harga_saat_pesan, nama_saat_pesan) "
                    + "VALUES (?, ?, ?, ?, ?)", orderId, c.menuItem.idItem, c.jumlah, c.menuItem.harga, c.menuItem.nama);
        }
        db.update("DELETE FROM cart_items WHERE user_id = ?", userId);
        return "redirect:/";
    }

    @PostMapping("/bayar")
    @Transactional
    public String bayar(HttpSession session, @RequestParam int id, @RequestParam String metode,
                        @RequestParam(defaultValue = "0") double uang) {
        double total = db.queryForObject("SELECT total FROM orders WHERE id = ? AND user_id = ? AND status = ?",
                                         Double.class, id, pembeli(session), MENUNGGU);
        boolean tunai = metode.equals("Tunai");
        Payment p = tunai ? new CashPayment("PAY-" + id, total, uang) : new QrisPayment("PAY-" + id, total, uang);
        if (!p.processPayment())
            throw new IllegalArgumentException(tunai
                ? "Uang tidak cukup dan dikembalikan. Bayar penuh Rp" + (long) total + " lagi."
                : "Nominal QRIS harus pas Rp" + (long) total + ". Coba lagi.");
        double kembalian = tunai ? ((CashPayment) p).getKembalian() : 0;
        Object userId = pembeli(session);
        double saldo = db.queryForObject("SELECT saldo FROM users WHERE id = ? FOR UPDATE", Double.class, userId);
        if ((tunai ? uang : total) > saldo)
            throw new IllegalArgumentException("Saldo tidak cukup. Saldo Anda Rp" + (long) saldo);
        db.update("UPDATE users SET saldo = saldo - ? WHERE id = ?", total, userId);
        // Kembalian tunai diambil dari saldo awal restoran; keuntungan bertambah sebesar total pesanan
        double saldoAwal = db.queryForObject("SELECT saldo_awal FROM restaurants ORDER BY id LIMIT 1 FOR UPDATE", Double.class);
        if (kembalian > saldoAwal)
            throw new IllegalArgumentException("Kembalian Rp" + (long) kembalian
                + " tidak tersedia (saldo awal restoran Rp" + (long) saldoAwal + "). Bayar dengan uang pas atau QRIS.");
        db.update("UPDATE restaurants SET saldo_awal = saldo_awal - ?, keuntungan = keuntungan + ? ORDER BY id LIMIT 1",
                  kembalian, total);
        db.update("INSERT INTO payments (order_id, metode, jumlah_bayar, kembalian, status) VALUES (?, ?, ?, ?, 'Lunas')",
                  id, metode, tunai ? uang : total, kembalian);
        db.update("UPDATE orders SET status = 'Lunas' WHERE id = ?", id);
        session.setAttribute("pesan", tunai ? "Lunas. Kembalian Rp" + (long) kembalian : "Lunas lewat QRIS");
        return "redirect:/";
    }

    private Object pembeli(HttpSession session) {
        if (!"PEMBELI".equals(session.getAttribute("peran")))
            throw new IllegalArgumentException("Masuk sebagai pembeli dulu");
        if (session.getAttribute("tamu") == null)
            throw new IllegalArgumentException("Isi nama dulu di halaman identitas");
        return session.getAttribute("userId");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String gagal(IllegalArgumentException e, HttpSession session) {
        session.setAttribute("pesan", e.getMessage());
        return "redirect:/";
    }
}