package com.example.foodorder;

public class User {
    protected String idUser, nama, email, password;
    public User(String id, String nama, String email, String password) { idUser=id; this.nama=nama; this.email=email; this.password=password; }
    public boolean login(String e, String p) { return email.equalsIgnoreCase(e) && password.equals(p); }
    public void logout() { System.out.println(nama + " logout"); }
    public String getNama() { return nama; }
}
