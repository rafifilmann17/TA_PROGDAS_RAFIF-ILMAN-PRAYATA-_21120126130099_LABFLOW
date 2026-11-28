package com.labflow.view;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data pesan antara mahasiswa dengan dosen dan asisten praktikum (dipakai halaman DM).
 * Saat ini berisi contoh pesan dan semuanya tersimpan di dalam aplikasi saja;
 * untuk pesan sungguhan, panggil terima(...) dari server / database.
 */
public class Inbox {

    /** Pesan yang diterima dari dosen/asisten. */
    public static class Pesan {
        final String pengirim, peran, judul, isi;
        final LocalDateTime waktu;
        boolean dibaca;

        public Pesan(String pengirim, String peran, String judul, String isi, LocalDateTime waktu, boolean dibaca) {
            this.pengirim = pengirim;
            this.peran = peran;                  // "Dosen" atau "Asisten"
            this.judul = judul;
            this.isi = isi;
            this.waktu = waktu;
            this.dibaca = dibaca;
        }
    }

    /** Satu gelembung percakapan (dari kontak atau dari kamu). */
    static class Chat {
        final String isi;
        final boolean saya;
        final LocalDateTime waktu;
        Chat(String isi, boolean saya, LocalDateTime waktu) { this.isi = isi; this.saya = saya; this.waktu = waktu; }
    }

    public record Kontak(String nama, String peran) { }

    private static final Kontak[] KONTAK_AWAL = {
            new Kontak("Dr. Budi Santoso", "Dosen"), new Kontak("Ir. Sari Wulandari", "Dosen"),
            new Kontak("Rina", "Asisten"), new Kontak("Dimas", "Asisten")};

    private final List<Pesan> daftar = new ArrayList<>();
    private final Map<String, List<Chat>> terkirim = new HashMap<>();   // pesan yang kamu kirim, per kontak

    public Inbox() {
        LocalDateTime now = LocalDateTime.now();
        daftar.add(new Pesan("Dr. Budi Santoso", "Dosen", "Pengumpulan laporan diperpanjang",
                "Pengumpulan laporan praktikum Elektronika Dasar diperpanjang sampai Jumat pukul 23.59.",
                now.minusMinutes(30), false));
        daftar.add(new Pesan("Rina", "Asisten", "Bawa jas lab",
                "Praktikum besok wajib memakai jas lab dan membawa kartu praktikum.",
                now.minusHours(3), false));
        daftar.add(new Pesan("Dimas", "Asisten", "Revisi tugas pendahuluan",
                "Tugas pendahuluan Jaringan Komputer perlu direvisi pada bagian topologi.",
                now.minusDays(1), true));
        daftar.add(new Pesan("Ir. Sari Wulandari", "Dosen", "Jadwal responsi",
                "Responsi Pemrograman Java dilaksanakan minggu depan di Lab 1.",
                now.minusDays(2), true));
    }

    /** Titik masuk pesan baru dari dosen/asisten. */
    public void terima(Pesan p) {
        daftar.add(p);
    }

    /** Jumlah semua pesan yang belum dibaca (untuk angka di ikon pesan). */
    public int belumDibaca() {
        return (int) daftar.stream().filter(p -> !p.dibaca).count();
    }

    int belumDibaca(String kontak) {
        return (int) daftar.stream().filter(p -> p.pengirim.equals(kontak) && !p.dibaca).count();
    }

    void tandaiDibaca(String kontak) {
        daftar.stream().filter(p -> p.pengirim.equals(kontak)).forEach(p -> p.dibaca = true);
    }

    /** Kontak tetap + siapa pun yang pernah mengirim pesan. */
    List<Kontak> kontak() {
        Map<String, Kontak> m = new LinkedHashMap<>();
        for (Kontak k : KONTAK_AWAL) m.put(k.nama(), k);
        for (Pesan p : daftar) m.putIfAbsent(p.pengirim, new Kontak(p.pengirim, p.peran));
        return new ArrayList<>(m.values());
    }

    /** Riwayat percakapan: pesan masuk dari kontak + pesan yang kamu kirim, urut menurut waktu. */
    List<Chat> riwayat(String kontak) {
        List<Chat> out = new ArrayList<>();
        for (Pesan p : daftar) {
            if (p.pengirim.equals(kontak)) out.add(new Chat(p.judul + "\n" + p.isi, false, p.waktu));
        }
        out.addAll(terkirim.getOrDefault(kontak, List.of()));
        out.sort(Comparator.comparing((Chat c) -> c.waktu));
        return out;
    }

    /** Kontak yang sudah punya percakapan, diurutkan dari pesan paling baru. */
    List<Kontak> terbaru(int maks) {
        List<Kontak> out = new ArrayList<>();
        for (Kontak k : kontak()) {
            if (!riwayat(k.nama()).isEmpty()) out.add(k);
        }
        out.sort(Comparator.comparing((Kontak k) -> terakhir(k.nama())).reversed());
        return out.size() > maks ? new ArrayList<>(out.subList(0, maks)) : out;
    }

    private LocalDateTime terakhir(String kontak) {
        List<Chat> r = riwayat(kontak);
        return r.get(r.size() - 1).waktu;
    }

    void kirim(String kontak, String isi) {
        terkirim.computeIfAbsent(kontak, x -> new ArrayList<>()).add(new Chat(isi, true, LocalDateTime.now()));
    }
}
