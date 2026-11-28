package com.labflow.view;

import com.labflow.model.Praktikum;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Alur laporan praktikum: mahasiswa mengirim laporan -> asisten meminta revisi atau meng-ACC.
 * Dipakai bersama oleh halaman Laporan dan Checklist (tahap "Laporan Praktikum" otomatis
 * selesai kalau laporan sudah di-ACC).
 */
public class LaporanStore {

    public enum Status { BELUM, MENUNGGU, REVISI, ACC }

    public enum Jenis { KIRIM, REVISI, ACC }

    /** Satu kejadian di alur laporan: laporan dikirim, revisi dari asisten, atau ACC. */
    public static class Kejadian {
        final Jenis jenis;
        final String isi;                       // nama file (KIRIM) atau catatan revisi (REVISI)
        final Path file;                        // file laporan (KIRIM), selain itu null
        final LocalDateTime waktu = LocalDateTime.now();

        Kejadian(Jenis jenis, String isi, Path file) {
            this.jenis = jenis;
            this.isi = isi;
            this.file = file;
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

    public void kirim(Praktikum p, String namaFile, Path file) {
        riwayat(p).add(new Kejadian(Jenis.KIRIM, namaFile, file));
    }

    public void revisi(Praktikum p, String catatan) {
        riwayat(p).add(new Kejadian(Jenis.REVISI, catatan, null));
    }

    public void acc(Praktikum p) {
        riwayat(p).add(new Kejadian(Jenis.ACC, "Disetujui", null));
    }
}
