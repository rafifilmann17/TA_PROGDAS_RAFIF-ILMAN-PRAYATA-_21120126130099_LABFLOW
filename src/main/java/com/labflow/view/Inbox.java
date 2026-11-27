package com.labflow.view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Kotak masuk pesan dari asisten praktikum dan dosen.
 * Saat ini berisi contoh pesan. Untuk pesan sungguhan, panggil terima(...)
 * dari sumber datanya (server / database).
 */
public class Inbox {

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

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("EEEE, d MMM yyyy HH.mm", Locale.forLanguageTag("id-ID"));

    private final ObservableList<Pesan> daftar = FXCollections.observableArrayList();

    public Inbox() {
        LocalDateTime now = LocalDateTime.now();
        daftar.addAll(
                new Pesan("Dr. Budi Santoso", "Dosen", "Pengumpulan laporan diperpanjang",
                        "Pengumpulan laporan praktikum Elektronika Dasar diperpanjang sampai Jumat pukul 23.59.",
                        now.minusMinutes(30), false),
                new Pesan("Rina", "Asisten", "Bawa jas lab",
                        "Praktikum besok wajib memakai jas lab dan membawa kartu praktikum.",
                        now.minusHours(3), false),
                new Pesan("Dimas", "Asisten", "Revisi tugas pendahuluan",
                        "Tugas pendahuluan Jaringan Komputer perlu direvisi pada bagian topologi.",
                        now.minusDays(1), true),
                new Pesan("Ir. Sari Wulandari", "Dosen", "Jadwal responsi",
                        "Responsi Pemrograman Java dilaksanakan minggu depan di Lab 1.",
                        now.minusDays(2), true));
    }

    /** Titik masuk pesan baru. */
    public void terima(Pesan p) {
        daftar.add(0, p);
    }

    public int belumDibaca() {
        return (int) daftar.stream().filter(p -> !p.dibaca).count();
    }

    /** Isi popup. onChange dipanggil saat ada pesan yang ditandai sudah dibaca. */
    public VBox panel(Runnable onChange) {
        Label title = new Label("Pesan");
        title.setStyle("-fx-text-fill: #111827; -fx-font-size: 16px; -fx-font-weight: bold;");
        VBox box = new VBox(10, title);
        isi(box, onChange);
        box.setPadding(new Insets(16));
        box.setPrefWidth(340);
        box.setMinWidth(340);
        box.setMaxWidth(340);
        box.setStyle("-fx-background-color: white; -fx-background-radius: 20;"
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 20, 0.1, 0, 6);");
        return box;
    }

    private void isi(VBox box, Runnable onChange) {
        box.getChildren().remove(1, box.getChildren().size());      // sisakan judul
        if (daftar.isEmpty()) {
            Label none = new Label("Belum ada pesan.");
            none.setStyle("-fx-text-fill: #9A9CA5;");
            box.getChildren().add(none);
        }
        for (Pesan p : daftar) box.getChildren().add(baris(p, box, onChange));
    }

    private HBox baris(Pesan p, VBox box, Runnable onChange) {
        boolean dosen = "Dosen".equals(p.peran);
        String warna = dosen ? "#2563EB" : "#F97316";

        Label av = new Label(p.pengirim.substring(0, 1).toUpperCase());
        av.setAlignment(Pos.CENTER);
        av.setStyle("-fx-background-color: " + warna + "; -fx-background-radius: 99; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-min-width: 34; -fx-min-height: 34;");

        Label nama = new Label(p.pengirim);
        nama.setStyle("-fx-text-fill: #111827; -fx-font-size: 12px; -fx-font-weight: bold;");
        Label peran = new Label(p.peran.toUpperCase());
        peran.setStyle("-fx-text-fill: " + warna + "; -fx-font-size: 9px; -fx-font-weight: bold;");
        Label judul = new Label(p.judul);
        judul.setStyle("-fx-text-fill: #111827; -fx-font-size: 12px;" + (p.dibaca ? "" : " -fx-font-weight: bold;"));
        Label waktu = new Label(kapan(p.waktu));
        waktu.setStyle("-fx-text-fill: #9A9CA5; -fx-font-size: 10px;");

        VBox teks = new VBox(1, new HBox(6, nama, peran), judul);
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        VBox kanan = new VBox(4, waktu);
        kanan.setAlignment(Pos.TOP_RIGHT);
        if (!p.dibaca) {
            Region titik = new Region();
            titik.setMinSize(8, 8);
            titik.setMaxSize(8, 8);
            titik.setStyle("-fx-background-color: #2563EB; -fx-background-radius: 99;");
            kanan.getChildren().add(titik);
        }

        HBox row = new HBox(10, av, teks, sp, kanan);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10, 12, 10, 12));
        row.setStyle("-fx-background-color: " + (p.dibaca ? "#F6F7F9" : "#EEF3FF")
                + "; -fx-background-radius: 14; -fx-cursor: hand;");
        row.setOnMouseClicked(e -> {
            p.dibaca = true;
            onChange.run();
            isi(box, onChange);
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setTitle("Pesan");
            a.setHeaderText(p.judul);
            a.setContentText("Dari: " + p.pengirim + " (" + p.peran + ")\n" + p.waktu.format(FMT) + "\n\n" + p.isi);
            a.showAndWait();
        });
        return row;
    }

    private static String kapan(LocalDateTime w) {
        long m = Duration.between(w, LocalDateTime.now()).toMinutes();
        if (m < 1) return "Baru saja";
        if (m < 60) return m + " mnt lalu";
        if (m < 1440) return (m / 60) + " jam lalu";
        return (m / 1440) + " hari lalu";
    }
}
