package com.labflow.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Formulir pengiriman: setelah memilih file, pengirim mengisi nama (boleh lebih dari satu
 * anggota), kelompok, dan modul. File bisa banyak sekaligus (gambar atau dokumen).
 */
final class FormKirim {

    record Hasil(List<File> files, List<String> nama, String kelompok, String modul) { }

    private static final long MAKS = 25L * 1024 * 1024;     // 25 MB per file
    private static final String ABU = "-fx-background-color: #F3F4F6; -fx-background-radius: 16;";

    private final List<File> files;
    private final VBox daftarFile = new VBox(6);
    private final Label judulFile = bagian("");
    private final VBox daftarNama = new VBox(8);
    private final List<TextField> namaFields = new ArrayList<>();
    private final TextField kelompok = new TextField();
    private final TextField modul = new TextField();
    private final Label error = new Label();
    private Stage st;
    private Hasil hasil;

    private FormKirim(List<File> awal) {
        this.files = new ArrayList<>(awal);
    }

    /** Memilih satu atau banyak file (gambar atau dokumen). Null kalau dibatalkan. */
    static List<File> pilih(Window owner) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Pilih file");
        fc.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Gambar dan dokumen", "*.png", "*.jpg", "*.jpeg", "*.gif",
                        "*.pdf", "*.docx", "*.doc"),
                new FileChooser.ExtensionFilter("Semua file", "*.*"));
        return fc.showOpenMultipleDialog(owner);
    }

    /** Menampilkan formulir dan menunggu; kosong kalau dibatalkan. */
    static Optional<Hasil> tampil(Window owner, String judul, List<File> awal) {
        FormKirim f = new FormKirim(awal);
        f.buka(owner, judul);
        if (owner != null) owner.requestFocus();      // kembalikan fokus ke jendela utama
        return Optional.ofNullable(f.hasil);
    }

    private void buka(Window owner, String judul) {
        st = new Stage(StageStyle.TRANSPARENT);
        st.initModality(Modality.APPLICATION_MODAL);
        if (owner != null) st.initOwner(owner);

        Label title = new Label(judul);
        title.setStyle("-fx-text-fill: #111827; -fx-font-size: 20px; -fx-font-weight: bold;");
        Label sub = new Label("Isi data pengirim sebelum mengirim.");
        sub.setStyle("-fx-text-fill: #9A9CA5; -fx-font-size: 12px;");

        Button tambahFile = Ui.soft("+ Tambah File");
        tambahFile.setOnAction(e -> {
            List<File> baru = pilih(st);
            if (baru != null) {
                for (File f : baru) if (!files.contains(f)) files.add(f);
                gambarFile();
            }
        });
        ScrollPane spFile = new ScrollPane(daftarFile);
        spFile.setFitToWidth(true);
        spFile.setPrefHeight(120);
        spFile.setMaxHeight(120);
        gambarFile();

        tambahNama();                                           // minimal satu nama
        Button tambahAnggota = Ui.soft("+ Tambah Anggota");
        tambahAnggota.setOnAction(e -> tambahNama());

        VBox kotakKel = kotak("Kelompok", kelompok);
        VBox kotakMod = kotak("Modul", modul);
        HBox.setHgrow(kotakKel, Priority.ALWAYS);
        HBox.setHgrow(kotakMod, Priority.ALWAYS);

        error.setWrapText(true);
        error.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 12px;");
        error.setVisible(false);
        error.setManaged(false);

        Button batal = Ui.btn("Batal", "#F1F2F4", "#475569");
        Button btnKirim = Ui.primary("Kirim");
        batal.setMaxWidth(Double.MAX_VALUE);
        btnKirim.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(batal, Priority.ALWAYS);
        HBox.setHgrow(btnKirim, Priority.ALWAYS);
        batal.setOnAction(e -> st.close());
        btnKirim.setOnAction(e -> kirim());

        VBox card = new VBox(14,
                new VBox(2, title, sub),
                new HBox(8, judulFile, spacer(), tambahFile), spFile,
                new HBox(8, bagian("Nama anggota"), spacer(), tambahAnggota), daftarNama,
                new HBox(10, kotakKel, kotakMod),
                error,
                new HBox(10, batal, btnKirim));
        card.setPadding(new Insets(28));
        card.setPrefWidth(480);
        card.setMaxWidth(480);
        card.setStyle(Ui.CARD + "-fx-background-radius: 24;"
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.30), 28, 0.1, 0, 8);");

        StackPane root = new StackPane(card);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: transparent;");
        Scene sc = new Scene(root);
        sc.setFill(Color.TRANSPARENT);
        sc.getStylesheets().add(FormKirim.class.getResource("/labflow.css").toExternalForm());
        sc.setOnKeyPressed(e -> { if (e.getCode() == KeyCode.ESCAPE) st.close(); });
        st.setScene(sc);
        st.showAndWait();
    }

    private void gambarFile() {
        judulFile.setText("File (" + files.size() + ")");
        daftarFile.getChildren().clear();
        if (files.isEmpty()) {
            Label kosong = new Label("Belum ada file. Klik + Tambah File.");
            kosong.setStyle("-fx-text-fill: #9A9CA5; -fx-font-size: 12px;");
            daftarFile.getChildren().add(kosong);
        }
        for (File f : files) {
            Label n = new Label(f.getName());
            n.setStyle("-fx-text-fill: #111827; -fx-font-size: 12px;");
            Button hapus = new Button("✕");
            hapus.setStyle("-fx-background-color: transparent; -fx-text-fill: #DC2626; -fx-cursor: hand;");
            hapus.setOnAction(e -> { files.remove(f); gambarFile(); });
            HBox r = new HBox(8, n, spacer(), hapus);
            r.setAlignment(Pos.CENTER_LEFT);
            r.setPadding(new Insets(4, 8, 4, 14));
            r.setStyle(ABU);
            daftarFile.getChildren().add(r);
        }
    }

    private void tambahNama() {
        TextField tf = new TextField();
        tf.setPromptText("Nama anggota " + (namaFields.size() + 1));
        tf.setMaxWidth(Double.MAX_VALUE);
        tf.setStyle("-fx-background-color: transparent; -fx-padding: 0;");
        HBox.setHgrow(tf, Priority.ALWAYS);
        HBox row = new HBox(8, tf);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10, 14, 10, 14));
        row.setStyle(ABU);
        if (!namaFields.isEmpty()) {                            // anggota pertama tidak bisa dihapus
            Button x = new Button("✕");
            x.setStyle("-fx-background-color: transparent; -fx-text-fill: #DC2626; -fx-cursor: hand;");
            x.setOnAction(e -> { daftarNama.getChildren().remove(row); namaFields.remove(tf); });
            row.getChildren().add(x);
        }
        namaFields.add(tf);
        daftarNama.getChildren().add(row);
    }

    private void kirim() {
        List<String> nama = new ArrayList<>();
        for (TextField t : namaFields) {
            if (!t.getText().isBlank()) nama.add(t.getText().trim());
        }
        String kel = kelompok.getText().trim();
        String mod = modul.getText().trim();

        String pesan = null;
        if (files.isEmpty()) pesan = "Pilih minimal satu file.";
        else if (nama.isEmpty()) pesan = "Isi minimal satu nama anggota.";
        else if (kel.isEmpty()) pesan = "Isi kelompok (mis. 3).";
        else if (mod.isEmpty()) pesan = "Isi modul (mis. 2).";
        else {
            for (File f : files) {
                if (f.length() > MAKS) { pesan = f.getName() + " lebih dari 25 MB."; break; }
            }
        }
        if (pesan != null) {
            error.setText(pesan);
            error.setVisible(true);
            error.setManaged(true);
            return;
        }
        hasil = new Hasil(new ArrayList<>(files), nama, kel, mod);
        st.close();
    }

    private static VBox kotak(String label, TextField in) {
        in.setMaxWidth(Double.MAX_VALUE);
        in.setStyle("-fx-background-color: transparent; -fx-padding: 0;");
        Label l = new Label(label);
        l.setStyle("-fx-text-fill: #9A9CA5; -fx-font-size: 10px;");
        VBox b = new VBox(2, l, in);
        b.setPadding(new Insets(8, 14, 8, 14));
        b.setStyle(ABU);
        return b;
    }

    private static Label bagian(String teks) {
        Label l = new Label(teks);
        l.setStyle("-fx-text-fill: #111827; -fx-font-size: 13px; -fx-font-weight: bold;");
        return l;
    }

    private static Region spacer() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }
}
