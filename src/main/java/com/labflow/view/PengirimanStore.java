package com.labflow.view;

import com.labflow.model.Praktikum;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Alur pengiriman ke asisten (dipakai untuk Laporan dan Tugas Pendahuluan, masing-masing
 * punya satu objek sendiri): mahasiswa mengirim -> asisten meminta revisi atau meng-ACC.
 * Checklist membaca status ini: kalau sudah di-ACC, tahap terkait otomatis selesai.
 */
public class PengirimanStore {

    public enum Status { BELUM, MENUNGGU, REVISI, ACC }

    public enum Jenis { KIRIM, REVISI, ACC }

    /** Satu kejadian di alur: dikirim mahasiswa, revisi dari asisten, atau ACC. */
    public static class Kejadian {
        final Jenis jenis;
        final String isi;                       // catatan revisi (REVISI)
        final List<Path> files;                 // file yang dikirim (KIRIM)
        final String nama, kelompok, modul;     // data pengirim (KIRIM)
        final LocalDateTime waktu = LocalDateTime.now();

        Kejadian(Jenis jenis, String isi, List<Path> files, String nama, String kelompok, String modul) {
            this.jenis = jenis;
            this.isi = isi;
            this.files = files;
            this.nama = nama;
            this.kelompok = kelompok;
            this.modul = modul;
        }
    }

    private final Map<Praktikum, List<Kejadian>> data = new IdentityHashMap<>();

    public List<Kejadian> riwayat(Praktikum p) {
        return data.computeIfAbsent(p, k -> new ArrayList<>());
    }

    /** Status ditentukan oleh kejadian terakhir. */
    public Status status(Praktikum p) {
        List<Kejadian> r = riwayat(p);
        if (r.isEmpty()) return Status.BELUM;
        return switch (r.get(r.size() - 1).jenis) {
            case KIRIM -> Status.MENUNGGU;
            case REVISI -> Status.REVISI;
            case ACC -> Status.ACC;
        };
    }

    public boolean disetujui(Praktikum p) {
        return status(p) == Status.ACC;
    }

    public void kirim(Praktikum p, List<Path> files, String nama, String kelompok, String modul) {
        riwayat(p).add(new Kejadian(Jenis.KIRIM, "", files, nama, kelompok, modul));
    }

    public void revisi(Praktikum p, String catatan) {
        riwayat(p).add(new Kejadian(Jenis.REVISI, catatan, List.of(), "", "", ""));
    }

    public void acc(Praktikum p) {
        riwayat(p).add(new Kejadian(Jenis.ACC, "Disetujui", List.of(), "", "", ""));
    }
}
