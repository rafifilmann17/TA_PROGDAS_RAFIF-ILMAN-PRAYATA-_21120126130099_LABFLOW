package com.labflow.view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Jadwal dalam bentuk kalender bulanan. Setiap jadwal berulang tiap minggu pada harinya
 * (mis. Senin 08.00 - 10.00) dan muncul di semua tanggal Senin pada bulan itu.
 */
public class JadwalView extends VBox {

    private record Slot(String praktikum, DayOfWeek hari, String mulai, String selesai, String ruang) { }

    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final String[] NAMA_HARI = {"Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"};
    private static final String[] KOLOM = {"MIN", "SEN", "SEL", "RAB", "KAM", "JUM", "SAB"};   // Minggu di kolom pertama
    private static final Pattern JAM = Pattern.compile("^(\\d{1,2})[.:](\\d{2})$");

    private final ObservableList<Slot> slots = FXCollections.observableArrayList(
            new Slot("Pemrograman Java", DayOfWeek.MONDAY, "08.00", "10.00", "Lab 1"),
            new Slot("Elektronika Dasar", DayOfWeek.TUESDAY, "10.00", "12.00", "Lab 2"),
            new Slot("Jaringan Komputer", DayOfWeek.WEDNESDAY, "13.00", "15.00", "Lab 3"));
    private final Map<YearMonth, String> catatan = new HashMap<>();
    private final GridPane grid = new GridPane();
    private final Label namaBulan = new Label();
    private final Label sisiBulan = new Label();
    private final TextArea area = new TextArea();
    private YearMonth bulan = YearMonth.now();

    public JadwalView() {
        Ui.init(this, "Jadwal", "Klik tanggal untuk menambah jadwal, klik jadwal untuk mengubah atau menghapus.");

        Button prev = Ui.soft("◀");
        Button next = Ui.soft("▶");
        Button hariIni = Ui.soft("Hari Ini");
        Button tambah = Ui.primary("+ Jadwal");
        prev.setOnAction(e -> { bulan = bulan.minusMonths(1); gambar(); });
        next.setOnAction(e -> { bulan = bulan.plusMonths(1); gambar(); });
        hariIni.setOnAction(e -> { bulan = YearMonth.now(); gambar(); });
        tambah.setOnAction(e -> bukaDialog(null, LocalDate.now().getDayOfWeek()));

        namaBulan.setStyle("-fx-text-fill: #111827; -fx-font-size: 16px; -fx-font-weight: bold;");
        namaBulan.setMinWidth(160);
        namaBulan.setAlignment(Pos.CENTER);
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox bar = new HBox(8, prev, namaBulan, next, hariIni, sp, tambah);
        bar.setAlignment(Pos.CENTER_LEFT);

        // sisi kiri biru berisi nama bulan (vertikal), seperti di template
        sisiBulan.setStyle("-fx-text-fill: white; -fx-font-size: 11px; -fx-font-weight: bold;");
        sisiBulan.setRotate(-90);
        StackPane sisi = new StackPane(new Group(sisiBulan));
        sisi.setMinWidth(28);
        sisi.setPrefWidth(28);
        sisi.setMaxWidth(28);
        sisi.setStyle("-fx-background-color: #2563EB;");

        grid.setHgap(1);
        grid.setVgap(1);
        grid.setPadding(new Insets(1));
        grid.setStyle("-fx-background-color: #D9DCE1;");     // garis pemisah antar kotak
        for (int i = 0; i < 7; i++) {
            ColumnConstraints c = new ColumnConstraints();
            c.setPercentWidth(100.0 / 7);
            grid.getColumnConstraints().add(c);
        }
        HBox.setHgrow(grid, Priority.ALWAYS);
        HBox kalender = new HBox(sisi, grid);

        area.setPromptText("Catatan bulan ini…");
        area.setPrefRowCount(3);
        area.textProperty().addListener((o, a, b) -> catatan.put(bulan, b));
        Label judulCatatan = new Label("CATATAN");
        judulCatatan.setStyle("-fx-text-fill: #9A9CA5; -fx-font-size: 11px; -fx-font-weight: bold;");

        ScrollPane scroll = new ScrollPane(new VBox(14, kalender, Ui.card(judulCatatan, area)));
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        getChildren().addAll(bar, scroll);
        gambar();
    }

    // ---------- kalender ----------

    private void gambar() {
        String nama = bulan.getMonth().getDisplayName(TextStyle.FULL, ID);
        namaBulan.setText(nama + " " + bulan.getYear());
        sisiBulan.setText(nama.toUpperCase(ID));
        area.setText(catatan.getOrDefault(bulan, ""));

        grid.getChildren().clear();
        grid.getRowConstraints().clear();
        int offset = bulan.atDay(1).getDayOfWeek().getValue() % 7;     // Minggu = 0
        int jumlahHari = bulan.lengthOfMonth();
        int minggu = (offset + jumlahHari + 6) / 7;

        RowConstraints rh = new RowConstraints();
        rh.setMinHeight(26);
        rh.setPrefHeight(26);
        rh.setMaxHeight(26);
        grid.getRowConstraints().add(rh);
        for (int c = 0; c < 7; c++) {
            Label h = new Label(KOLOM[c]);
            h.setMaxWidth(Double.MAX_VALUE);
            h.setMaxHeight(Double.MAX_VALUE);
            h.setAlignment(Pos.CENTER);
            h.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white;"
                    + "-fx-font-size: 10px; -fx-font-weight: bold;");
            grid.add(h, c, 0);
        }
        for (int w = 0; w < minggu; w++) {
            RowConstraints r = new RowConstraints();
            r.setMinHeight(96);
            r.setVgrow(Priority.ALWAYS);
            grid.getRowConstraints().add(r);
            for (int c = 0; c < 7; c++) {
                int tgl = w * 7 + c - offset + 1;
                grid.add(kotak(tgl >= 1 && tgl <= jumlahHari ? bulan.atDay(tgl) : null, c), c, w + 1);
            }
        }
    }

    private VBox kotak(LocalDate d, int kolom) {
        VBox v = new VBox(4);
        v.setPadding(new Insets(6));
        boolean akhirPekan = kolom == 0 || kolom == 6;
        v.setStyle("-fx-background-color: " + (akhirPekan ? "#F1F2F4" : "white") + ";");
        if (d == null) return v;

        Label no = new Label(String.valueOf(d.getDayOfMonth()));
        no.setStyle(d.equals(LocalDate.now())
                ? "-fx-background-color: #2563EB; -fx-text-fill: white; -fx-background-radius: 99;"
                + "-fx-padding: 2 7; -fx-font-size: 11px; -fx-font-weight: bold;"
                : "-fx-text-fill: #6B7280; -fx-padding: 2 0; -fx-font-size: 11px; -fx-font-weight: bold;");
        v.getChildren().add(no);

        DayOfWeek hari = d.getDayOfWeek();
        slots.stream()
                .filter(s -> s.hari() == hari)
                .sorted(Comparator.comparing(Slot::mulai))
                .forEach(s -> v.getChildren().add(chip(s)));
        v.setOnMouseClicked(e -> bukaDialog(null, hari));       // klik kotak kosong -> tambah jadwal
        return v;
    }

    private VBox chip(Slot s) {
        Label jam = new Label(s.mulai() + " - " + s.selesai());
        jam.setStyle("-fx-text-fill: #2563EB; -fx-font-size: 10px; -fx-font-weight: bold;");
        Label nama = new Label(s.praktikum() + (s.ruang().isEmpty() ? "" : " · " + s.ruang()));
        nama.setStyle("-fx-text-fill: #111827; -fx-font-size: 10px;");
        nama.setWrapText(true);
        VBox c = new VBox(1, jam, nama);
        c.setPadding(new Insets(4, 6, 4, 6));
        c.setStyle("-fx-background-color: #E8EEFF; -fx-background-radius: 8; -fx-cursor: hand;");
        c.setOnMouseClicked(e -> { e.consume(); bukaDialog(s, s.hari()); });
        return c;
    }

    // ---------- dialog tambah / ubah / hapus ----------

    private void bukaDialog(Slot lama, DayOfWeek hariAwal) {
        TextField nama = new TextField(lama == null ? "" : lama.praktikum());
        ComboBox<String> hari = new ComboBox<>(FXCollections.observableArrayList(NAMA_HARI));
        hari.getSelectionModel().select(hariAwal.getValue() - 1);
        TextField mulai = new TextField(lama == null ? "" : lama.mulai());
        mulai.setPromptText("08.00");
        TextField selesai = new TextField(lama == null ? "" : lama.selesai());
        selesai.setPromptText("10.00");
        TextField ruang = new TextField(lama == null ? "" : lama.ruang());
        Label error = new Label();
        error.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 12px;");

        GridPane g = new GridPane();
        g.setHgap(12);
        g.setVgap(10);
        g.setPadding(new Insets(16));
        String[] label = {"Praktikum", "Hari", "Jam mulai", "Jam selesai", "Ruang"};
        javafx.scene.Node[] input = {nama, hari, mulai, selesai, ruang};
        for (int i = 0; i < label.length; i++) {
            g.add(new Label(label[i]), 0, i);
            g.add(input[i], 1, i);
        }
        g.add(error, 0, label.length, 2, 1);

        ButtonType simpan = new ButtonType("Simpan", ButtonBar.ButtonData.OK_DONE);
        ButtonType hapus = new ButtonType("Hapus", ButtonBar.ButtonData.LEFT);
        ButtonType batal = new ButtonType("Batal", ButtonBar.ButtonData.CANCEL_CLOSE);
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle(lama == null ? "Tambah Jadwal" : "Ubah Jadwal");
        dlg.getDialogPane().setContent(g);
        dlg.getDialogPane().getButtonTypes().addAll(simpan, batal);
        if (lama != null) dlg.getDialogPane().getButtonTypes().add(hapus);
        dlg.getDialogPane().getStylesheets().add(getClass().getResource("/labflow.css").toExternalForm());

        // validasi sebelum dialog ditutup lewat tombol Simpan
        Button ok = (Button) dlg.getDialogPane().lookupButton(simpan);
        ok.addEventFilter(ActionEvent.ACTION, ev -> {
            String m = jam(mulai.getText());
            String s = jam(selesai.getText());
            String pesan = null;
            if (nama.getText().isBlank()) pesan = "Nama praktikum wajib diisi.";
            else if (m == null || s == null) pesan = "Format jam harus seperti 08.00";
            else if (m.compareTo(s) >= 0) pesan = "Jam selesai harus setelah jam mulai.";
            if (pesan != null) {
                error.setText(pesan);
                ev.consume();
            }
        });

        Optional<ButtonType> hasil = dlg.showAndWait();
        if (hasil.isEmpty()) return;
        if (hasil.get() == hapus) {
            slots.remove(lama);
        } else if (hasil.get() == simpan) {
            Slot baru = new Slot(nama.getText().trim(),
                    DayOfWeek.of(hari.getSelectionModel().getSelectedIndex() + 1),
                    jam(mulai.getText()), jam(selesai.getText()), ruang.getText().trim());
            if (lama != null) slots.set(slots.indexOf(lama), baru); else slots.add(baru);
        } else {
            return;
        }
        gambar();
    }

    /** Merapikan jam ke format 08.00; null kalau formatnya salah. */
    private static String jam(String teks) {
        Matcher m = JAM.matcher(teks.trim());
        if (!m.matches()) return null;
        int h = Integer.parseInt(m.group(1));
        int mnt = Integer.parseInt(m.group(2));
        if (h > 23 || mnt > 59) return null;
        return String.format("%02d.%02d", h, mnt);
    }
}
