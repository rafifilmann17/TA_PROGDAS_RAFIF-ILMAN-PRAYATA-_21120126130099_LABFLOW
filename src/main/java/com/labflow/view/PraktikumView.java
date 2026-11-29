package com.labflow.view;

import com.labflow.model.Praktikum;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class PraktikumView extends VBox {

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("id-ID"));

    private final ObservableList<Praktikum> daftarPraktikum = FXCollections.observableArrayList();
    private final VBox list = new VBox(10);              // daftar kartu praktikum
    private final TextField search = new TextField();
    private Praktikum selected;                           // kartu yang sedang dipilih

    private final TextField inputNama = new TextField();
    private final TextField inputMataKuliah = new TextField();
    private final DatePicker inputTanggal = new DatePicker();
    private final ComboBox<String> inputStatus = new ComboBox<>();

    public PraktikumView() {
        Ui.init(this, "Manajemen Praktikum", "Kelola seluruh kegiatan praktikum kamu.");

        // DATA CONTOH
        daftarPraktikum.addAll(
                new Praktikum("Praktikum Java", "Pemrograman Berorientasi Objek", LocalDate.now(), "Selesai"),
                new Praktikum("Praktikum Elektronika", "Elektronika Dasar", LocalDate.now().plusDays(2), "Berjalan"),
                new Praktikum("Praktikum Jaringan", "Jaringan Komputer", LocalDate.now().plusDays(5), "Belum Dimulai"));

        HBox body = new HBox(16, buildList(), buildForm());
        VBox.setVgrow(body, Priority.ALWAYS);
        getChildren().add(body);
        refreshList();

        // status bisa berubah dari menu Checklist -> muat ulang kartu setiap halaman ini ditampilkan
        parentProperty().addListener((o, old, p) -> { if (p != null) refreshList(); });
    }

    /** Dipakai halaman Checklist agar menampilkan praktikum yang sama. */
    public ObservableList<Praktikum> getDaftarPraktikum() {
        return daftarPraktikum;
    }

    // ---------- DAFTAR KARTU (kiri) ----------

    private VBox buildList() {
        search.setPromptText("Cari praktikum…");
        search.setStyle("-fx-background-color: #5F646C; -fx-background-radius: 99; -fx-padding: 10 16;");
        search.textProperty().addListener((o, a, b) -> refreshList());
        HBox.setHgrow(search, Priority.ALWAYS);

        Button plus = new Button("+");
        plus.setStyle("-fx-background-color: #0B0B0C; -fx-text-fill: white; -fx-font-size: 18px;"
                + "-fx-background-radius: 99; -fx-min-width: 42; -fx-min-height: 42; -fx-cursor: hand;");
        plus.setOnAction(e -> { resetForm(); inputNama.requestFocus(); });

        ScrollPane sp = new ScrollPane(list);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: transparent;");
        VBox.setVgrow(sp, Priority.ALWAYS);

        VBox box = new VBox(12, new HBox(8, search, plus), sp);
        box.setPrefWidth(380);
        box.setMinWidth(340);
        return box;
    }

    private void refreshList() {
        String q = search.getText() == null ? "" : search.getText().trim().toLowerCase();
        list.getChildren().clear();
        for (Praktikum p : daftarPraktikum) {
            boolean cocok = q.isEmpty()
                    || p.getNamaPraktikum().toLowerCase().contains(q)
                    || p.getMataKuliah().toLowerCase().contains(q);
            if (cocok) list.getChildren().add(card(p));
        }
        if (list.getChildren().isEmpty()) {
            Label empty = new Label("Belum ada data praktikum.");
            empty.setStyle("-fx-text-fill: #C5C9D0; -fx-padding: 20;");
            list.getChildren().add(empty);
        }
    }

    private VBox card(Praktikum p) {
        Label name = new Label(p.getNamaPraktikum());
        name.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 18px; -fx-font-weight: bold;");
        HBox top = new HBox(8, new VBox(0, small("Praktikum"), name), spacer(), badge(p.getStatus()));
        top.setAlignment(Pos.CENTER_LEFT);

        VBox tgl = new VBox(2, small("Tanggal"), value(p.getTanggal() == null ? "-" : p.getTanggal().format(FMT)));
        tgl.setAlignment(Pos.CENTER_RIGHT);
        HBox detail = new HBox(new VBox(2, small("Mata Kuliah"), value(p.getMataKuliah())), spacer(), tgl);
        detail.setPadding(new Insets(10, 12, 10, 12));
        detail.setStyle("-fx-background-color: #5F646C; -fx-background-radius: 14;");

        VBox c = new VBox(10, top, detail);
        c.setPadding(new Insets(14));
        c.setStyle("-fx-background-color: #51565D; -fx-background-radius: 20; -fx-border-radius: 20;"
                + "-fx-border-width: 2; -fx-cursor: hand; -fx-border-color: "
                + (p == selected ? "#2563EB" : "transparent") + ";");
        c.setOnMouseClicked(e -> select(p));       // klik kartu -> isi form untuk edit
        return c;
    }

    private void select(Praktikum p) {
        selected = p;
        inputNama.setText(p.getNamaPraktikum());
        inputMataKuliah.setText(p.getMataKuliah());
        inputTanggal.setValue(p.getTanggal());
        inputStatus.setValue(p.getStatus());
        refreshList();
    }

    // ---------- FORM (kanan) ----------

    private VBox buildForm() {
        inputStatus.getItems().addAll("Belum Dimulai", "Berjalan", "Selesai");
        inputStatus.setValue("Belum Dimulai");

        GridPane g = new GridPane();
        g.setHgap(12);
        g.setVgap(12);
        g.add(field("Nama Praktikum", inputNama), 0, 0);
        g.add(field("Mata Kuliah", inputMataKuliah), 1, 0);
        g.add(field("Tanggal", inputTanggal), 0, 1);
        g.add(field("Status", inputStatus), 1, 1);
        for (int i = 0; i < 2; i++) {
            ColumnConstraints c = new ColumnConstraints();
            c.setPercentWidth(50);
            g.getColumnConstraints().add(c);
        }

        Button tambah = Ui.primary("+ Tambah");
        tambah.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(tambah, Priority.ALWAYS);
        Button edit = Ui.soft("Edit");
        Button hapus = Ui.danger("Hapus");
        Button reset = Ui.btn("Reset", "#6B7179", "#FFFFFF");
        tambah.setOnAction(e -> tambahPraktikum());
        edit.setOnAction(e -> editPraktikum());
        hapus.setOnAction(e -> hapusPraktikum());
        reset.setOnAction(e -> resetForm());

        Label title = new Label("Form Praktikum");
        title.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 18px; -fx-font-weight: bold;");
        VBox head = new VBox(2, title, small("Pilih kartu di kiri untuk mengedit atau menghapus."));

        VBox form = Ui.card(head, g, new HBox(8, tambah, edit, hapus, reset));
        form.setMaxHeight(Region.USE_PREF_SIZE);
        HBox.setHgrow(form, Priority.ALWAYS);
        return form;
    }

    /** Kotak abu-abu membulat dengan label kecil di atas input. */
    private VBox field(String label, Control in) {
        in.setMaxWidth(Double.MAX_VALUE);
        in.setStyle("-fx-background-color: transparent; -fx-padding: 0;");
        VBox b = new VBox(2, small(label), in);
        b.setPadding(new Insets(8, 14, 8, 14));
        b.setStyle("-fx-background-color: #5F646C; -fx-background-radius: 16;");
        return b;
    }

    // ---------- AKSI ----------

    private void tambahPraktikum() {
        if (!validasiForm()) return;
        daftarPraktikum.add(new Praktikum(
                inputNama.getText().trim(),
                inputMataKuliah.getText().trim(),
                inputTanggal.getValue(),
                inputStatus.getValue()));
        resetForm();
        tampilkanPesan("Berhasil", "Praktikum berhasil ditambahkan.");
    }

    private void editPraktikum() {
        if (selected == null) {
            tampilkanPesan("Peringatan", "Pilih data yang ingin diedit.");
            return;
        }
        if (!validasiForm()) return;
        selected.setNamaPraktikum(inputNama.getText().trim());
        selected.setMataKuliah(inputMataKuliah.getText().trim());
        selected.setTanggal(inputTanggal.getValue());
        selected.setStatus(inputStatus.getValue());
        resetForm();
        tampilkanPesan("Berhasil", "Data praktikum berhasil diperbarui.");
    }

    private void hapusPraktikum() {
        if (selected == null) {
            tampilkanPesan("Peringatan", "Pilih data yang ingin dihapus.");
            return;
        }
        Praktikum target = selected;
        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
        konfirmasi.setTitle("Konfirmasi Hapus");
        konfirmasi.setHeaderText("Hapus praktikum?");
        konfirmasi.setContentText("Data " + target.getNamaPraktikum() + " akan dihapus.");
        konfirmasi.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                daftarPraktikum.remove(target);
                resetForm();
            }
        });
    }

    private boolean validasiForm() {
        if (inputNama.getText().trim().isEmpty()
                || inputMataKuliah.getText().trim().isEmpty()
                || inputTanggal.getValue() == null
                || inputStatus.getValue() == null) {
            tampilkanPesan("Peringatan", "Semua kolom harus diisi.");
            return false;
        }
        return true;
    }

    private void resetForm() {
        inputNama.clear();
        inputMataKuliah.clear();
        inputTanggal.setValue(null);
        inputStatus.setValue("Belum Dimulai");
        selected = null;
        refreshList();
    }

    private void tampilkanPesan(String judul, String pesan) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    // ---------- helper tampilan ----------

    private static Label small(String s) {
        Label l = new Label(s);
        l.setStyle("-fx-text-fill: #C5C9D0; -fx-font-size: 10px;");
        return l;
    }

    private static Label value(String s) {
        Label l = new Label(s);
        l.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 12px; -fx-font-weight: bold;");
        return l;
    }

    private static Region spacer() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    private static Label badge(String status) {
        String bg, fg;
        if ("Selesai".equals(status))       { bg = "#E7F6EE"; fg = "#16A34A"; }
        else if ("Berjalan".equals(status)) { bg = "#E8EEFF"; fg = "#2563EB"; }
        else                                { bg = "#6B7179"; fg = "#E5E7EB"; }
        Label l = new Label(status == null ? "" : status.toUpperCase());
        l.setStyle("-fx-background-color: " + bg + "; -fx-text-fill: " + fg + ";"
                + "-fx-font-size: 10px; -fx-font-weight: bold; -fx-background-radius: 99; -fx-padding: 5 12;");
        return l;
    }
}
