package com.example.foodorder;

import jakarta.servlet.http.HttpSession;
import java.sql.Statement;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class IdentitasController {
    private final JdbcTemplate db;

    public IdentitasController(JdbcTemplate db) {
        this.db = db;
    }

    @GetMapping("/identitas")
    public String halaman(HttpSession session, Model model) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        model.addAttribute("u", db.queryForMap(
            "SELECT nama, pembeli_id, masuk_lewat, saldo FROM users WHERE id = ?", session.getAttribute("userId")));
        var resto = db.queryForList("SELECT nama, alamat, saldo_awal, keuntungan, saldo_awal + keuntungan AS total_kas FROM restaurants ORDER BY id LIMIT 1");
        model.addAttribute("resto", resto.isEmpty() ? null : resto.get(0));
        model.addAttribute("pesan", session.getAttribute("pesan"));
        session.removeAttribute("pesan");
        return "identitas";
    }

    @PostMapping("/identitas/simpan")
    public String simpan(HttpSession session,
                         @RequestParam(defaultValue = "") String nama) {
        Object userId = session.getAttribute("userId");
        if (userId == null) return "redirect:/login";
        String pesan;
        if ("PENJUAL".equals(session.getAttribute("peran"))) {
            return "redirect:/identitas";   // identitas restoran tidak bisa diedit
        } else if (nama.isBlank() || nama.length() > 100) {
            pesan = "Nama wajib diisi (maksimal 100 huruf)";
        } else {
            if (session.getAttribute("tamu") == null) {
                // Pembeli baru: buat baris sendiri supaya tidak menimpa pembeli lain
                KeyHolder kunci = new GeneratedKeyHolder();
                db.update(con -> {
                    var ps = con.prepareStatement(
                        "INSERT INTO users (nama, email, password_hash, peran, pembeli_id, masuk_lewat, saldo) "
                      + "VALUES (?, NULL, NULL, 'PEMBELI', ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS);
                    ps.setString(1, nama.trim());
                    ps.setString(2, "PMB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
                    ps.setString(3, (String) session.getAttribute("email"));
                    ps.setInt(4, ThreadLocalRandom.current().nextInt(100, 201) * 1000);   // saldo acak 100 ribu - 200 ribu
                    return ps;
                }, kunci);
                session.setAttribute("userId", kunci.getKey().intValue());
                session.setAttribute("tamu", true);
            } else {
                db.update("UPDATE users SET nama = ? WHERE id = ?", nama.trim(), userId);
            }
            session.setAttribute("nama", nama.trim());
            pesan = "Nama tersimpan";
        }
        session.setAttribute("pesan", pesan);
        return "redirect:/identitas";
    }
}