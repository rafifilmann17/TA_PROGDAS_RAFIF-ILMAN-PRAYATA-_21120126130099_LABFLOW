package com.labflow.model;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Properties;

/**
 * Penyimpanan akun mahasiswa di folder pengguna:
 * C:\Users\NAMA\.labflow\akun.properties
 * Password tidak disimpan apa adanya, hanya hash (PBKDF2) dengan salt acak.
 */
public class AkunStore {

    /** Data akun yang sedang masuk. Akun lama (sebelum ada data akademik) punya nilai kosong. */
    public record Akun(String nama, String fakultas, String prodi, String universitas) { }

    private final Path file = Paths.get(System.getProperty("user.home"), ".labflow", "akun.properties");
    private final Properties data = new Properties();

    public AkunStore() {
        if (Files.exists(file)) {
            try (InputStream in = Files.newInputStream(file)) {
                data.load(in);
            } catch (IOException ignored) {
                // file rusak/tidak terbaca -> mulai dari daftar kosong
            }
        }
    }

    public boolean ada(String nama) {
        return data.containsKey(kunci(nama));
    }

    /** Mendaftarkan akun baru. Mengembalikan null kalau berhasil, atau pesan kesalahan. */
    public String daftar(String nama, String fakultas, String prodi, String universitas, String password) {
        if (ada(nama)) return "Nama mahasiswa sudah terdaftar.";
        String k = kunci(nama);
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        data.setProperty(k, b64(salt) + ":" + hash(salt, password) + ":" + nama.trim());
        data.setProperty(profil("fakultas", k), fakultas.trim());
        data.setProperty(profil("prodi", k), prodi.trim());
        data.setProperty(profil("univ", k), universitas.trim());
        try {
            Files.createDirectories(file.getParent());
            try (OutputStream out = Files.newOutputStream(file)) {
                data.store(out, "Akun LabFlow");
            }
        } catch (IOException e) {
            data.remove(k);
            data.remove(profil("fakultas", k));
            data.remove(profil("prodi", k));
            data.remove(profil("univ", k));
            return "Akun tidak bisa disimpan: " + e.getMessage();
        }
        return null;
    }

    /** Mengembalikan data akun kalau nama dan password cocok, atau null kalau salah. */
    public Akun masuk(String nama, String password) {
        String k = kunci(nama);
        String v = data.getProperty(k);
        if (v == null) return null;
        String[] p = v.split(":", 3);
        if (p.length < 3) return null;
        try {
            byte[] salt = Base64.getDecoder().decode(p[0]);
            if (!hash(salt, password).equals(p[1])) return null;
        } catch (IllegalArgumentException e) {
            return null;
        }
        return new Akun(p[2],
                data.getProperty(profil("fakultas", k), ""),
                data.getProperty(profil("prodi", k), ""),
                data.getProperty(profil("univ", k), ""));
    }

    private static String kunci(String nama) {
        return nama.trim().toLowerCase();
    }

    private static String profil(String bagian, String kunci) {
        return "profil." + bagian + "." + kunci;
    }

    private static String hash(byte[] salt, String password) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 65536, 256);
            return b64(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String b64(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }
}
