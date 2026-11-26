package com.labflow.view;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Halaman form + tabel yang bisa dipakai ulang: Tambah, Ubah, Hapus, Reset.
 * Kolom terakhir bisa berupa pilihan (ComboBox) kalau "choices" diisi.
 */
public class CrudView extends VBox {

    private final String[] cols;
    private final TextField[] texts;
    private final ComboBox<String> choice;          // null kalau tidak ada pilihan
    private final ObservableList<String[]> rows = FXCollections.observableArrayList();
    private final TableView<String[]> table = new TableView<>(rows);

    public CrudView(String title, String subtitle, String[] cols, String[] choices, String[][] seed) {
        this.cols = cols;
        this.texts = new TextField[cols.length];
        this.choice = choices == null ? null : new ComboBox<>(FXCollections.observableArrayList(choices));
        Ui.init(this, title, subtitle);
        rows.addAll(seed);

        HBox form = new HBox(8);
        for (int i = 0; i < cols.length; i++) {
            final int idx = i;
            TableColumn<String[], String> tc = new TableColumn<>(cols[i]);
            tc.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue()[idx]));
            table.getColumns().add(tc);

            javafx.scene.control.Control in;
            if (choice != null && i == cols.length - 1) {
                in = choice;
            } else {
                texts[i] = new TextField();
                in = texts[i];
            }
            in.setMaxWidth(Double.MAX_VALUE);
            in.setStyle("-fx-background-color: transparent; -fx-padding: 0;");
            Label lbl = new Label(cols[i]);
            lbl.setStyle("-fx-text-fill: #9A9CA5; -fx-font-size: 10px;");
            VBox box = new VBox(2, lbl, in);
            box.setPadding(new Insets(8, 14, 8, 14));
            box.setStyle("-fx-background-color: #F3F4F6; -fx-background-radius: 16;");
            HBox.setHgrow(box, Priority.ALWAYS);
            form.getChildren().add(box);
        }
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        Button add = Ui.primary("+ Tambah");
        Button edit = Ui.soft("Ubah");
        Button del = Ui.danger("Hapus");
        Button reset = Ui.btn("Reset", "#F1F5F9", "#475569");
        add.setOnAction(e -> {
            String[] r = fromForm();
            if (r[0].isEmpty()) return;             // kolom pertama wajib diisi
            rows.add(r);
            clear();
        });
        edit.setOnAction(e -> {
            int s = table.getSelectionModel().getSelectedIndex();
            if (s >= 0 && !fromForm()[0].isEmpty()) rows.set(s, fromForm());
        });
        del.setOnAction(e -> {
            String[] r = table.getSelectionModel().getSelectedItem();
            if (r != null) { rows.remove(r); clear(); }
        });
        reset.setOnAction(e -> { table.getSelectionModel().clearSelection(); clear(); });

        // pilih baris -> isi form, siap untuk Ubah / Hapus
        table.getSelectionModel().selectedItemProperty().addListener((o, old, r) -> {
            if (r != null) for (int i = 0; i < cols.length; i++) write(i, r[i]);
        });

        VBox tableCard = Ui.card(table);
        VBox.setVgrow(tableCard, Priority.ALWAYS);
        getChildren().addAll(Ui.card(form, new HBox(8, add, edit, del, reset)), tableCard);
    }

    private String[] fromForm() {
        String[] r = new String[cols.length];
        for (int i = 0; i < r.length; i++) {
            String v = texts[i] != null ? texts[i].getText() : choice.getValue();
            r[i] = v == null ? "" : v.trim();
        }
        return r;
    }

    private void write(int i, String v) {
        if (texts[i] != null) texts[i].setText(v); else choice.setValue(v);
    }

    private void clear() {
        for (int i = 0; i < cols.length; i++) write(i, "");
    }

    // ---------- halaman jadi ----------

    public static CrudView laporan() {
        return new CrudView("Laporan", "Pantau laporan praktikum dan statusnya.",
                new String[]{"Judul", "Praktikum", "Deadline", "Status"},
                new String[]{"Belum", "Dikerjakan", "Selesai"},
                new String[][]{
                        {"Laporan Pemrograman", "Pemrograman Java", "27 Nov 2026", "Dikerjakan"},
                        {"Laporan Elektronika", "Elektronika Dasar", "28 Nov 2026", "Belum"},
                        {"Laporan Basis Data", "Basis Data", "10 Nov 2026", "Selesai"}});
    }

    public static CrudView eksperimen() {
        return new CrudView("Eksperimen", "Catat percobaan dan hasilnya.",
                new String[]{"Percobaan", "Praktikum", "Tanggal", "Hasil"},
                new String[]{"Berhasil", "Gagal", "Perlu diulang"},
                new String[][]{
                        {"Hukum Ohm", "Elektronika Dasar", "25 Nov 2026", "Berhasil"},
                        {"Konfigurasi Router", "Jaringan Komputer", "26 Nov 2026", "Perlu diulang"}});
    }

    public static CrudView jadwal() {
        return new CrudView("Jadwal", "Atur jadwal praktikum mingguan.",
                new String[]{"Praktikum", "Jam", "Ruang", "Hari"},
                new String[]{"Senin", "Selasa", "Rabu", "Kamis", "Jumat"},
                new String[][]{
                        {"Pemrograman Java", "08.00 - 10.00", "Lab 1", "Senin"},
                        {"Elektronika Dasar", "10.00 - 12.00", "Lab 2", "Selasa"},
                        {"Jaringan Komputer", "13.00 - 15.00", "Lab 3", "Rabu"}});
    }
}
