package com.labflow.view;

import com.labflow.model.Praktikum;
import com.labflow.view.PengirimanStore.Kejadian;
import com.labflow.view.PengirimanStore.Status;

import javafx.application.HostServices;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Halaman pengiriman ke asisten, dipakai untuk "Laporan" dan "Tugas Pendahuluan".
 * Mahasiswa memilih file (boleh banyak) lalu mengisi nama anggota, kelompok, dan modul.
 * Asisten meminta revisi atau meng-ACC; yang di-ACC otomatis menyelesaikan tahap di Checklist.
 * "Mode simulasi" memungkinkan mencoba kedua sisi dalam satu aplikasi.
 */
public class PengirimanView extends VBox {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("d MMM, HH.mm");

    private final String judul;                 // mis. "Tugas Pendahuluan"
    private final String tahap;                 // nama tahap di Checklist
    private final Path folder;
    private final ObservableList<Praktikum> daftar;
    private final PengirimanStore store;
    private final HostServices host;
    private final VBox daftarPraktikum = new VBox(8);
    private final VBox detail = Ui.card();
    private final HBox pilihanMode = new HBox(6);
    private boolean modeAsisten = false;
    private Praktikum dipilih;

    public PengirimanView(String judul, String tahap, String namaFolder, ObservableList<Praktikum> daftar,
                          PengirimanStore store, HostServices host) {
        this.judul = judul;
        this.tahap = tahap;
        this.folder = Paths.get(System.getProperty("user.home"), ".labflow", namaFolder);
        this.daftar = daftar;
        this.store = store;
        this.host = host;
        Ui.init(this, judul, "Kirim " + judul.toLowerCase() + " ke asisten, lalu pantau revisi dan persetujuannya.");

        Label hint = new Label("Mode simulasi:");
        hint.setStyle("-fx-text-fill: #9A9CA5; -fx-font-size: 12px;");
        HBox mode = new HBox(8, hint, pilihanMode);
        mode.setAlignment(Pos.CENTER_LEFT);
        gambarMode();

        Label judulKiri = new Label("Praktikum");
        judulKiri.setStyle("-fx-text-fill: #111827; -fx-font-size: 16px; -fx-font-weight: bold;");
        ScrollPane sp = new ScrollPane(daftarPraktikum);
        sp.setFitToWidth(true);
        VBox.setVgrow(sp, Priority.ALWAYS);
        VBox kiri = Ui.card(judulKiri, sp);
        kiri.setPrefWidth(340);
        kiri.setMinWidth(320);
        kiri.setMaxWidth(340);

        HBox.setHgrow(detail, Priority.ALWAYS);
        HBox body = new HBox(14, kiri, detail);
        VBox.setVgrow(body, Priority.ALWAYS);
        getChildren().addAll(mode, body);

        parentProperty().addListener((o, old, p) -> { if (p != null) segarkan(); });
        segarkan();
    }

    private void segarkan() {
        if (dipilih != null && !daftar.contains(dipilih)) dipilih = null;   // praktikum yang sudah dihapus
        gambarDaftar();
        gambarDetail();
    }

    // ---------- mode simulasi ----------

    private void gambarMode() {
        pilihanMode.getChildren().setAll(chipMode("Mahasiswa", false), chipMode("Asisten", true));
    }

    private Button chipMode(String teks, boolean asisten) {
        boolean aktif = modeAsisten == asisten;
        Button b = new Button(teks);
        b.setStyle("-fx-background-color: " + (aktif ? "#2563EB" : "#F1F2F4") + "; -fx-text-fill: "
                + (aktif ? "white" : "#475569") + "; -fx-background-radius: 99; -fx-padding: 6 14;"
                + "-fx-font-size: 11px; -fx-font-weight: bold; -fx-cursor: hand;");
        b.setOnAction(e -> { modeAsisten = asisten; gambarMode(); gambarDetail(); });
        return b;
    }

    // ---------- daftar praktikum (kiri) ----------

    private void gambarDaftar() {
        daftarPraktikum.getChildren().clear();
        if (daftar.isEmpty()) {
            Label none = new Label("Belum ada praktikum. Tambahkan di menu Praktikum.");
            none.setStyle("-fx-text-fill: #9A9CA5;");
            none.setWrapText(true);
            daftarPraktikum.getChildren().add(none);
        }
        for (Praktikum p : daftar) {
            Label nama = new Label(p.getNamaPraktikum());
            nama.setStyle("-fx-text-fill: #111827; -fx-font-size: 13px; -fx-font-weight: bold;");
            Label mk = new Label(p.getMataKuliah());
            mk.setStyle("-fx-text-fill: #9A9CA5; -fx-font-size: 11px;");
            HBox row = new HBox(8, new VBox(1, nama, mk), spacer(), pill(store.status(p)));
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(10, 12, 10, 12));
            row.setStyle("-fx-background-color: " + (p == dipilih ? "#EEF3FF" : "#F6F7F9") + ";"
                    + "-fx-background-radius: 14; -fx-border-radius: 14; -fx-border-width: 2; -fx-cursor: hand;"
                    + "-fx-border-color: " + (p == dipilih ? "#2563EB" : "transparent") + ";");
            row.setOnMouseClicked(e -> { dipilih = p; segarkan(); });
            daftarPraktikum.getChildren().add(row);
        }
    }

    // ---------- detail (kanan) ----------

    private void gambarDetail() {
        detail.getChildren().clear();
        if (dipilih == null) {
            Label l = new Label("Pilih praktikum di kiri untuk mengirim atau melihat " + judul.toLowerCase() + ".");
            l.setStyle("-fx-text-fill: #9A9CA5;");
            detail.setAlignment(Pos.CENTER);
            detail.getChildren().add(l);
            return;
        }
        detail.setAlignment(Pos.TOP_LEFT);
        Praktikum p = dipilih;
        Status st = store.status(p);

        Label nama = new Label(p.getNamaPraktikum());
        nama.setStyle("-fx-text-fill: #111827; -fx-font-size: 16px; -fx-font-weight: bold;");
        Label mk = new Label(p.getMataKuliah());
        mk.setStyle("-fx-text-fill: #9A9CA5; -fx-font-size: 11px;");
        HBox header = new HBox(10, new VBox(1, nama, mk), spacer(), pill(st));
        header.setAlignment(Pos.CENTER_LEFT);

        VBox alur = new VBox(10);
        alur.setPadding(new Insets(4));
        List<Kejadian> riwayat = store.riwayat(p);
        if (riwayat.isEmpty()) {
            Label kosong = new Label("Belum ada " + judul.toLowerCase() + " yang dikirim.");
            kosong.setStyle("-fx-text-fill: #9A9CA5;");
            alur.getChildren().add(kosong);
        }
        for (Kejadian k : riwayat) alur.getChildren().add(kejadian(k));
        ScrollPane sp = new ScrollPane(alur);
        sp.setFitToWidth(true);
        VBox.setVgrow(sp, Priority.ALWAYS);

        detail.getChildren().addAll(header, sp, aksi(p, st));
    }

    private HBox kejadian(Kejadian k) {
        String bg, fg;
        Pos pos;
        VBox bubble = new VBox(5);
        Label judulBubble = new Label();
        Label isi = new Label(k.isi);
        isi.setWrapText(true);
        isi.setMaxWidth(340);
        switch (k.jenis) {
            case KIRIM -> {
                bg = "#2563EB"; fg = "white"; pos = Pos.CENTER_RIGHT;
                judulBubble.setText(judul + " dikirim");
                isi.setText(k.nama + "\nKelompok " + k.kelompok + " · Modul " + k.modul);
                FlowPane files = new FlowPane(6, 6);
                files.setMaxWidth(340);
                for (Path f : k.files) {
                    String n = f.getFileName().toString();
                    Button b = new Button(n.length() > 22 ? n.substring(0, 22) + "…" : n);
                    b.setStyle("-fx-background-color: white; -fx-text-fill: #2563EB; -fx-background-radius: 99;"
                            + "-fx-padding: 4 10; -fx-font-size: 10px; -fx-cursor: hand;");
                    b.setOnAction(e -> host.showDocument(f.toUri().toString()));
                    files.getChildren().add(b);
                }
                bubble.getChildren().addAll(judulBubble, isi, files);
            }
            case REVISI -> {
                bg = "#FDF0E0"; fg = "#9A3412"; pos = Pos.CENTER_LEFT;
                judulBubble.setText("Revisi dari asisten");
                bubble.getChildren().addAll(judulBubble, isi);
            }
            default -> {
                bg = "#E7F6EE"; fg = "#15803D"; pos = Pos.CENTER;
                judulBubble.setText("✓ " + judul + " disetujui (ACC) oleh asisten");
                bubble.getChildren().add(judulBubble);
            }
        }
        judulBubble.setStyle("-fx-text-fill: " + fg + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        isi.setStyle("-fx-text-fill: " + fg + "; -fx-font-size: 12px;");
        Label waktu = new Label(k.waktu.format(FMT));
        waktu.setStyle("-fx-text-fill: " + fg + "; -fx-font-size: 9px; -fx-opacity: 0.75;");
        bubble.getChildren().add(waktu);
        bubble.setPadding(new Insets(10, 14, 10, 14));
        bubble.setStyle("-fx-background-color: " + bg + "; -fx-background-radius: 16;");
        HBox row = new HBox(bubble);
        row.setAlignment(pos);
        return row;
    }

    /** Area tindakan di bawah: berbeda untuk mode Mahasiswa dan mode Asisten. */
    private VBox aksi(Praktikum p, Status st) {
        String kecil = judul.toLowerCase();
        VBox box = new VBox(10);
        box.setPadding(new Insets(14));
        box.setStyle("-fx-background-color: #F6F7F9; -fx-background-radius: 16;");

        if (!modeAsisten) {
            switch (st) {
                case BELUM, REVISI -> {
                    Button kirim = Ui.primary(st == Status.REVISI ? "Kirim Perbaikan" : "Kirim " + judul);
                    kirim.setOnAction(e -> kirimBerkas(p));
                    box.getChildren().addAll(info(st == Status.REVISI
                            ? "Perbaiki " + kecil + " sesuai catatan revisi, lalu kirim ulang."
                            : "Kirim " + kecil + " kamu ke asisten. Bisa banyak file atau gambar sekaligus."), kirim);
                }
                case MENUNGGU -> box.getChildren().add(info(judul + " sudah dikirim dan sedang direview asisten."));
                case ACC -> box.getChildren().add(info(judul + " disetujui. Tahap " + tahap
                        + " di Checklist sudah otomatis selesai."));
            }
            return box;
        }

        if (st != Status.MENUNGGU) {
            box.getChildren().add(info(st == Status.ACC ? judul + " ini sudah di-ACC."
                    : st == Status.REVISI ? "Menunggu mahasiswa mengirim perbaikan."
                    : "Belum ada " + kecil + " masuk dari mahasiswa."));
            return box;
        }
        TextArea catatan = new TextArea();
        catatan.setPromptText("Catatan revisi untuk mahasiswa…");
        catatan.setPrefRowCount(3);
        catatan.setWrapText(true);
        Button revisi = Ui.btn("Minta Revisi", "#FDF0E0", "#C2410C");
        Button acc = Ui.btn("ACC " + judul, "#16A34A", "white");
        revisi.setOnAction(e -> {
            String t = catatan.getText().trim();
            if (t.isEmpty()) {
                catatan.setPromptText("Tulis catatan revisi dulu…");
                catatan.requestFocus();
                return;
            }
            store.revisi(p, t);
            segarkan();
        });
        acc.setOnAction(e -> {
            boolean yakin = Konfirmasi.tanya(getScene().getWindow(), Konfirmasi.Nada.HIJAU,
                    "ACC " + kecil + " ini?",
                    "Setelah di-ACC, tahap " + tahap + " di Checklist mahasiswa otomatis selesai.",
                    List.of(), "Ya, ACC", "Batal");
            if (yakin) {
                store.acc(p);
                segarkan();
            }
        });
        box.getChildren().addAll(info(judul + " masuk. Beri catatan revisi, atau setujui (ACC)."),
                catatan, new HBox(8, revisi, acc));
        return box;
    }

    // ---------- kirim ----------

    /** Pilih file (boleh banyak) -> isi nama, kelompok, modul -> simpan dan kirim ke asisten. */
    private void kirimBerkas(Praktikum p) {
        try {
            List<File> dipilihFile = FormKirim.pilih(getScene().getWindow());
            if (dipilihFile == null || dipilihFile.isEmpty()) return;
            Optional<FormKirim.Hasil> hasil = FormKirim.tampil(getScene().getWindow(), "Kirim " + judul, dipilihFile);
            if (hasil.isEmpty()) return;
            FormKirim.Hasil d = hasil.get();

            Files.createDirectories(folder);
            List<Path> tersimpan = new ArrayList<>();
            for (File f : d.files()) {
                Path tujuan = unik(f.getName());
                Files.copy(f.toPath(), tujuan);
                tersimpan.add(tujuan);
            }
            store.kirim(p, tersimpan, String.join(", ", d.nama()), d.kelompok(), d.modul());
            dipilih = p;                       // tetap di praktikum yang baru dikirimi
            segarkan();
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();               // juga tercetak di console untuk dilacak
            Alert a = new Alert(Alert.AlertType.WARNING, "Gagal mengirim: " + e);
            a.setHeaderText(null);
            a.showAndWait();
        }
    }

    private Path unik(String nama) {
        int titik = nama.lastIndexOf('.');
        String dasar = titik > 0 ? nama.substring(0, titik) : nama;
        String ext = titik > 0 ? nama.substring(titik) : "";
        Path p = folder.resolve(nama);
        for (int i = 2; Files.exists(p); i++) p = folder.resolve(dasar + " (" + i + ")" + ext);
        return p;
    }

    // ---------- komponen kecil ----------

    private static Label pill(Status st) {
        String[] t = switch (st) {
            case BELUM -> new String[]{"BELUM DIKIRIM", "#F1F2F4", "#6B7280"};
            case MENUNGGU -> new String[]{"MENUNGGU REVIEW", "#E8EEFF", "#2563EB"};
            case REVISI -> new String[]{"PERLU REVISI", "#FDF0E0", "#EA580C"};
            case ACC -> new String[]{"DISETUJUI", "#E7F6EE", "#16A34A"};
        };
        Label l = new Label(t[0]);
        l.setStyle("-fx-background-color: " + t[1] + "; -fx-text-fill: " + t[2] + ";"
                + "-fx-font-size: 10px; -fx-font-weight: bold; -fx-background-radius: 99; -fx-padding: 5 12;");
        return l;
    }

    private static Label info(String teks) {
        Label l = new Label(teks);
        l.setWrapText(true);
        l.setStyle("-fx-text-fill: #475569; -fx-font-size: 12px;");
        return l;
    }

    private static Region spacer() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }
}
