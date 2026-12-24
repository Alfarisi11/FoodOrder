package com.example.foodorder;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController implements CommandLineRunner {
    private final JdbcTemplate db;

    public AuthController(JdbcTemplate db) {
        this.db = db;
    }

    // Membuat akun demo sekali saja saat aplikasi dijalankan
    @Override
    public void run(String... args) throws GeneralSecurityException {
        // Tambah kolom gambar menu kalau belum ada (butuh izin ALTER; di Railway otomatis berhasil)
        Integer ada = db.queryForObject("SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() "
            + "AND TABLE_NAME = 'menu_items' AND COLUMN_NAME = 'gambar'", Integer.class);
        if (ada != null && ada == 0) {
            try {
                db.execute("ALTER TABLE menu_items ADD gambar MEDIUMBLOB NULL, ADD gambar_tipe VARCHAR(50) NULL");
            } catch (Exception e) {
                System.out.println("Jalankan manual: ALTER TABLE menu_items ADD gambar MEDIUMBLOB NULL, ADD gambar_tipe VARCHAR(50) NULL");
            }
        }
        String sql = "INSERT IGNORE INTO users (nama, email, password_hash, peran) VALUES (?, ?, ?, ?)";
        String sandi = System.getenv().getOrDefault("DEMO_PASSWORD", "123");   // di server, isi DEMO_PASSWORD
        db.update(sql, "Pembeli", "pembeli@mail.com", buatHash(sandi), "PEMBELI");
        db.update(sql, "Penjual", "penjual@mail.com", buatHash(sandi), "PENJUAL");
    }

    @GetMapping("/login")
    public String halamanLogin() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                        HttpServletRequest request, Model model) throws GeneralSecurityException {
        var hasil = db.queryForList("SELECT id, nama, email, peran, password_hash FROM users WHERE email = ?", email);
        if (!hasil.isEmpty() && cocok(password, (String) hasil.get(0).get("password_hash"))) {
            HttpSession session = request.getSession();
            request.changeSessionId();
            session.setAttribute("userId", hasil.get(0).get("id"));
            Object nama = hasil.get(0).get("nama");
            if ("PENJUAL".equals(String.valueOf(hasil.get(0).get("peran")))) {
                var resto = db.queryForList("SELECT nama FROM restaurants ORDER BY id LIMIT 1");
                if (!resto.isEmpty()) nama = resto.get(0).get("nama");   // penjual dikenal lewat nama restoran
            }
            session.setAttribute("nama", nama);
            session.setAttribute("email", hasil.get(0).get("email"));
            session.setAttribute("peran", String.valueOf(hasil.get(0).get("peran")));
            return "redirect:/identitas";
        }
        model.addAttribute("pesan", "Email atau password salah");
        return "login";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    private static byte[] pbkdf2(String password, byte[] salt) throws GeneralSecurityException {
        var spec = new PBEKeySpec(password.toCharArray(), salt, 210_000, 256);
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
    }

    private static String buatHash(String password) throws GeneralSecurityException {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        var b64 = Base64.getEncoder();
        return b64.encodeToString(salt) + ":" + b64.encodeToString(pbkdf2(password, salt));
    }

    private static boolean cocok(String password, String simpanan) throws GeneralSecurityException {
        String[] bagian = simpanan.split(":");
        if (bagian.length != 2) return false;
        var b64 = Base64.getDecoder();
        return MessageDigest.isEqual(pbkdf2(password, b64.decode(bagian[0])), b64.decode(bagian[1]));
    }
}