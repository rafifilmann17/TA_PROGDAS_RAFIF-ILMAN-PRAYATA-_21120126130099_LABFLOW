package com.labflow.view;

import javafx.application.HostServices;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * Catatan = tempat mengunggah file (mis. catatan Word). File disalin ke
 * C:\Users\NAMA\.labflow\catatan sehingga tetap ada setelah aplikasi ditutup.
 */
public class CatatanView extends VBox {

    private static final Path FOLDER = Paths.get(System.getProperty("user.home"), ".labflow", "catatan");
    private static final long MAKS = 25L * 1024 * 1024;     // 25 MB per file
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("d MMM yyyy, HH.mm", Locale.forLanguageTag("id-ID"));
    private static final String ZONA_OFF = "-fx-background-color: #5F646C; -fx-background-radius: 18;"
            + "-fx-border-color: #9AA1AB; -fx-border-style: dashed; -fx-border-width: 2; -fx-border-radius: 18;";
    private static final String ZONA_ON = "-fx-background-color: #6B7179; -fx-background-radius: 18;"
            + "-fx-border-color: #2563EB; -fx-border-style: dashed; -fx-border-width: 2; -fx-border-radius: 18;";

    private final HostServices host;
    private final VBox daftarFile = new VBox(10);
    private final Label judulDaftar = new Label();

    public CatatanView(HostServices host) {
        this.host = host;
        Ui.init(this, "Catatan", "Unggah catatan kamu (Word, PDF, dan lainnya) supaya tersimpan di sini.");

        Label ikon = new Label("↑");
        ikon.setStyle("-fx-text-fill: #2563EB; -fx-font-size: 28px; -fx-font-weight: bold;");
        Label teks = new Label("Tarik file ke sini, atau");
        teks.setStyle("-fx-text-fill: #FFFFFF;");
        Button pilih = Ui.primary("Pilih File");
        Label info = new Label("Word, PDF, PowerPoint, Excel, teks, atau gambar · maks. 25 MB per file");
        info.setStyle("-fx-text-fill: #C5C9D0; -fx-font-size: 11px;");
        VBox zona = new VBox(8, ikon, teks, pilih, info);
        zona.setAlignment(Pos.CENTER);
        zona.setPadding(new Insets(26));
        zona.setStyle(ZONA_OFF);

        pilih.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Pilih file catatan");
            fc.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Dokumen", "*.docx", "*.doc", "*.pdf", "*.pptx", "*.xlsx", "*.txt"),
                    new FileChooser.ExtensionFilter("Semua file", "*.*"));
            List<File> dipilih = fc.showOpenMultipleDialog(getScene().getWindow());
            if (dipilih != null) unggah(dipilih);
        });
        zona.setOnDragOver(e -> {
            if (e.getDragboard().hasFiles()) {
                e.acceptTransferModes(TransferMode.COPY);
                zona.setStyle(ZONA_ON);
            }
            e.consume();
        });
        zona.setOnDragExited(e -> zona.setStyle(ZONA_OFF));
        zona.setOnDragDropped(e -> {
            Dragboard db = e.getDragboard();
            if (db.hasFiles()) unggah(db.getFiles());
            e.setDropCompleted(db.hasFiles());
            e.consume();
        });

        judulDaftar.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 16px; -fx-font-weight: bold;");
        VBox kartuDaftar = Ui.card(judulDaftar, daftarFile);
        ScrollPane scroll = new ScrollPane(kartuDaftar);
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        getChildren().addAll(Ui.card(zona), scroll);
        muat();
    }

    // ---------- unggah & daftar ----------

    private void unggah(List<File> files) {
        try {
            Files.createDirectories(FOLDER);
        } catch (IOException e) {
            pesan("Folder tujuan tidak bisa dibuat: " + e.getMessage());
            return;
        }
        for (File f : files) {
            if (!f.isFile()) continue;
            if (f.length() > MAKS) {
                pesan(f.getName() + " lebih dari 25 MB, jadi tidak diunggah.");
                continue;
            }
            try {
                Path tujuan = unik(f.getName());
                Files.copy(f.toPath(), tujuan);
                Files.setLastModifiedTime(tujuan, FileTime.from(Instant.now()));   // waktu unggah
            } catch (IOException e) {
                pesan("Gagal mengunggah " + f.getName() + ": " + e.getMessage());
            }
        }
        muat();
    }

    /** Kalau nama sudah ada, jadi "nama (2).docx", dan seterusnya. */
    private static Path unik(String nama) {
        int titik = nama.lastIndexOf('.');
        String dasar = titik > 0 ? nama.substring(0, titik) : nama;
        String ext = titik > 0 ? nama.substring(titik) : "";
        Path p = FOLDER.resolve(nama);
        for (int i = 2; Files.exists(p); i++) p = FOLDER.resolve(dasar + " (" + i + ")" + ext);
        return p;
    }

    private void muat() {
        daftarFile.getChildren().clear();
        List<Path> files = new ArrayList<>();
        if (Files.isDirectory(FOLDER)) {
            try (Stream<Path> s = Files.list(FOLDER)) {
                s.filter(Files::isRegularFile).forEach(files::add);
            } catch (IOException ignored) {
                // folder tidak terbaca -> tampilkan kosong
            }
        }
        files.sort(Comparator.comparing((Path p) -> waktu(p)).reversed());
        judulDaftar.setText("File Tersimpan (" + files.size() + ")");
        if (files.isEmpty()) {
            Label kosong = new Label("Belum ada file. Unggah catatan Word kamu di atas.");
            kosong.setStyle("-fx-text-fill: #C5C9D0;");
            daftarFile.getChildren().add(kosong);
        }
        for (Path p : files) daftarFile.getChildren().add(baris(p));
    }

    private HBox baris(Path p) {
        String nama = p.getFileName().toString();
        String ext = nama.contains(".") ? nama.substring(nama.lastIndexOf('.') + 1).toLowerCase() : "";
        String[] warna = switch (ext) {
            case "doc", "docx" -> new String[]{"#2563EB", "#E8EEFF"};
            case "pdf" -> new String[]{"#DC2626", "#FFE9E9"};
            case "xls", "xlsx" -> new String[]{"#16A34A", "#E7F6EE"};
            case "ppt", "pptx" -> new String[]{"#EA580C", "#FDF0E0"};
            default -> new String[]{"#E5E7EB", "#6B7179"};
        };
        Label badge = new Label(ext.isEmpty() ? "FILE" : ext.toUpperCase());
        badge.setAlignment(Pos.CENTER);
        badge.setStyle("-fx-background-color: " + warna[1] + "; -fx-text-fill: " + warna[0] + ";"
                + "-fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 10;"
                + "-fx-min-width: 54; -fx-min-height: 38;");

        Label judul = new Label(nama);
        judul.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 13px; -fx-font-weight: bold;");
        Label detail = new Label(ukuran(p) + " · diunggah "
                + LocalDateTime.ofInstant(waktu(p).toInstant(), ZoneId.systemDefault()).format(FMT));
        detail.setStyle("-fx-text-fill: #C5C9D0; -fx-font-size: 11px;");

        Button buka = Ui.soft("Buka");
        buka.setOnAction(e -> host.showDocument(p.toUri().toString()));
        Button hapus = Ui.danger("Hapus");
        hapus.setOnAction(e -> {
            Alert a = new Alert(Alert.AlertType.CONFIRMATION, "File " + nama + " akan dihapus dari aplikasi.",
                    ButtonType.OK, ButtonType.CANCEL);
            a.setTitle("Hapus File");
            a.setHeaderText("Hapus file ini?");
            if (a.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException ex) {
                    pesan("Gagal menghapus: " + ex.getMessage());
                }
                muat();
            }
        });

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox row = new HBox(12, badge, new VBox(2, judul, detail), sp, buka, hapus);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10, 14, 10, 14));
        row.setStyle("-fx-background-color: #5F646C; -fx-background-radius: 14;");
        return row;
    }

    // ---------- helper ----------

    private static FileTime waktu(Path p) {
        try {
            return Files.getLastModifiedTime(p);
        } catch (IOException e) {
            return FileTime.fromMillis(0);
        }
    }

    private static String ukuran(Path p) {
        try {
            long b = Files.size(p);
            if (b < 1024) return b + " B";
            if (b < 1024 * 1024) return Math.round(b / 1024.0) + " KB";
            return String.format("%.1f MB", b / (1024.0 * 1024.0));
        } catch (IOException e) {
            return "-";
        }
    }

    private static void pesan(String teks) {
        Alert a = new Alert(Alert.AlertType.WARNING, teks, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }
}
