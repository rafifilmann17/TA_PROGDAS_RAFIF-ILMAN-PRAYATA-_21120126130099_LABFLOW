package com.labflow.view;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;

/**
 * Halaman DM (direct message): daftar kontak dosen/asisten di kiri, percakapan di kanan.
 * Pesan masuk dari dosen/asisten juga tampil di percakapan kontaknya.
 */
public class DmView extends VBox {

    private static final DateTimeFormatter JAM = DateTimeFormatter.ofPattern("HH.mm");

    // kolom cari & tulis pesan: latar putih + tulisan gelap supaya jelas terbaca
    private static final String GAYA_INPUT = "-fx-background-color: white; -fx-border-color: #D1D5DB;"
            + "-fx-border-radius: 16; -fx-background-radius: 16; -fx-padding: 9 14;"
            + "-fx-text-fill: #111827; -fx-prompt-text-fill: #9A9CA5;";

    private final Inbox inbox;
    private final Runnable onChange;                  // dipanggil saat angka belum dibaca berubah
    private final VBox daftarKontak = new VBox(8);
    private final VBox bubbles = new VBox(8);
    private final ScrollPane scrollChat = new ScrollPane(bubbles);
    private final VBox kanan = Ui.card();
    private final TextField cari = new TextField();
    private final TextField input = new TextField();
    private final HBox barisInput;
    private Inbox.Kontak dipilih;

    public DmView(Inbox inbox, Runnable onChange) {
        this.inbox = inbox;
        this.onChange = onChange;
        Ui.init(this, "Direct Message", "Kirim pesan langsung ke dosen dan asisten praktikum.");

        // kiri: pencarian + daftar kontak
        cari.setPromptText("Cari kontak…");
        cari.setStyle(GAYA_INPUT);
        cari.textProperty().addListener((o, a, b) -> gambarKontak());
        ScrollPane spKontak = new ScrollPane(daftarKontak);
        spKontak.setFitToWidth(true);
        VBox.setVgrow(spKontak, Priority.ALWAYS);
        VBox kiri = Ui.card(cari, spKontak);
        kiri.setPrefWidth(300);
        kiri.setMinWidth(280);
        kiri.setMaxWidth(300);

        // kanan: percakapan
        bubbles.setPadding(new Insets(4));
        scrollChat.setFitToWidth(true);
        VBox.setVgrow(scrollChat, Priority.ALWAYS);
        input.setPromptText("Tulis pesan…");
        input.setStyle(GAYA_INPUT);
        HBox.setHgrow(input, Priority.ALWAYS);
        Button kirim = Ui.primary("Kirim");
        kirim.setOnAction(e -> kirimPesan());
        input.setOnAction(e -> kirimPesan());
        barisInput = new HBox(8, input, kirim);
        HBox.setHgrow(kanan, Priority.ALWAYS);

        HBox body = new HBox(14, kiri, kanan);
        VBox.setVgrow(body, Priority.ALWAYS);
        getChildren().add(body);

        // pesan baru bisa masuk saat halaman lain dibuka -> muat ulang setiap halaman ini ditampilkan
        parentProperty().addListener((o, old, p) -> {
            if (p != null) { gambarKontak(); gambarChat(); }
        });
        gambarKontak();
        gambarChat();
    }

    // ---------- daftar kontak ----------

    private void gambarKontak() {
        String q = cari.getText() == null ? "" : cari.getText().trim().toLowerCase();
        daftarKontak.getChildren().clear();
        for (Inbox.Kontak k : inbox.kontak()) {
            if (q.isEmpty() || k.nama().toLowerCase().contains(q)) daftarKontak.getChildren().add(barisKontak(k));
        }
        if (daftarKontak.getChildren().isEmpty()) {
            Label none = new Label("Kontak tidak ditemukan.");
            none.setStyle("-fx-text-fill: #9A9CA5;");
            daftarKontak.getChildren().add(none);
        }
    }

    private HBox barisKontak(Inbox.Kontak k) {
        String warna = warna(k.peran());
        List<Inbox.Chat> r = inbox.riwayat(k.nama());
        Inbox.Chat terakhir = r.isEmpty() ? null : r.get(r.size() - 1);
        Label pv = new Label(terakhir == null ? "Mulai percakapan"
                : (terakhir.saya ? "Kamu: " : "") + singkat(terakhir.isi));
        pv.setStyle("-fx-text-fill: #9A9CA5; -fx-font-size: 11px;");

        Label nama = new Label(k.nama());
        nama.setStyle("-fx-text-fill: #111827; -fx-font-size: 12px; -fx-font-weight: bold;");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox row = new HBox(10, avatar(k.nama(), warna), new VBox(1, new HBox(6, nama, peran(k.peran(), warna)), pv), sp);

        int n = inbox.belumDibaca(k.nama());
        if (n > 0) {
            Label b = new Label(String.valueOf(n));
            b.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-size: 10px;"
                    + "-fx-font-weight: bold; -fx-background-radius: 99; -fx-padding: 2 7;");
            row.getChildren().add(b);
        }
        boolean aktif = dipilih != null && dipilih.nama().equals(k.nama());
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10, 12, 10, 12));
        row.setStyle("-fx-background-color: " + (aktif ? "#EEF3FF" : "#F6F7F9") + "; -fx-background-radius: 14;"
                + "-fx-border-radius: 14; -fx-border-width: 2; -fx-cursor: hand; -fx-border-color: "
                + (aktif ? "#2563EB" : "transparent") + ";");
        row.setOnMouseClicked(e -> pilih(k));
        return row;
    }

    private void pilih(Inbox.Kontak k) {
        dipilih = k;
        inbox.tandaiDibaca(k.nama());       // membuka chat = pesan dari kontak ini sudah dibaca
        onChange.run();
        input.clear();
        gambarKontak();
        gambarChat();
        Platform.runLater(input::requestFocus);
    }

    // ---------- percakapan ----------

    private void gambarChat() {
        kanan.getChildren().clear();
        if (dipilih == null) {
            Label l = new Label("Pilih kontak di kiri untuk mulai mengirim pesan.");
            l.setStyle("-fx-text-fill: #9A9CA5;");
            kanan.setAlignment(Pos.CENTER);
            kanan.getChildren().add(l);
            return;
        }
        kanan.setAlignment(Pos.TOP_LEFT);
        String warna = warna(dipilih.peran());
        Label nama = new Label(dipilih.nama());
        nama.setStyle("-fx-text-fill: #111827; -fx-font-size: 15px; -fx-font-weight: bold;");
        HBox header = new HBox(10, avatar(dipilih.nama(), warna),
                new VBox(1, nama, peran(dipilih.peran(), warna)));
        header.setAlignment(Pos.CENTER_LEFT);
        isiBubbles();
        kanan.getChildren().addAll(header, scrollChat, barisInput);
    }

    private void isiBubbles() {
        bubbles.getChildren().clear();
        List<Inbox.Chat> r = inbox.riwayat(dipilih.nama());
        if (r.isEmpty()) {
            Label kosong = new Label("Belum ada percakapan. Mulai dengan menyapa.");
            kosong.setStyle("-fx-text-fill: #9A9CA5;");
            bubbles.getChildren().add(kosong);
        }
        for (Inbox.Chat c : r) bubbles.getChildren().add(gelembung(c));
        Platform.runLater(() -> scrollChat.setVvalue(1.0));
    }

    private void kirimPesan() {
        if (dipilih == null) return;
        String t = input.getText().trim();
        if (t.isEmpty()) return;
        inbox.kirim(dipilih.nama(), t);
        input.clear();
        isiBubbles();
        gambarKontak();                      // preview di daftar kontak ikut berubah
    }

    private static HBox gelembung(Inbox.Chat c) {
        Label teks = new Label(c.isi);
        teks.setWrapText(true);
        teks.setMaxWidth(360);
        teks.setStyle("-fx-background-color: " + (c.saya ? "#2563EB" : "#F1F2F4") + "; -fx-text-fill: "
                + (c.saya ? "white" : "#111827") + "; -fx-background-radius: 14; -fx-padding: 8 12;");
        Label jam = new Label(c.waktu.format(JAM));
        jam.setStyle("-fx-text-fill: #9A9CA5; -fx-font-size: 9px;");
        Pos pos = c.saya ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT;
        VBox v = new VBox(2, teks, jam);
        v.setAlignment(pos);
        HBox row = new HBox(v);
        row.setAlignment(pos);
        return row;
    }

    // ---------- dipakai ikon pesan di top bar ----------

    /** Membuka percakapan dengan kontak tertentu (dipanggil setelah halaman DM tampil). */
    public void buka(String nama) {
        for (Inbox.Kontak k : inbox.kontak()) {
            if (k.nama().equals(nama)) { pilih(k); return; }
        }
    }

    /** Popup "DM Terbaru": percakapan terbaru di atas. Klik salah satu -> onPilih. */
    public VBox panelTerbaru(Consumer<Inbox.Kontak> onPilih, Runnable onLihatSemua) {
        Label title = new Label("DM Terbaru");
        title.setStyle("-fx-text-fill: #111827; -fx-font-size: 16px; -fx-font-weight: bold;");
        VBox box = new VBox(10, title);

        List<Inbox.Kontak> terbaru = inbox.terbaru(5);
        if (terbaru.isEmpty()) {
            Label none = new Label("Belum ada pesan.");
            none.setStyle("-fx-text-fill: #9A9CA5;");
            box.getChildren().add(none);
        }
        for (Inbox.Kontak k : terbaru) {
            List<Inbox.Chat> r = inbox.riwayat(k.nama());
            Inbox.Chat c = r.get(r.size() - 1);
            String warna = warna(k.peran());
            int n = inbox.belumDibaca(k.nama());

            Label nama = new Label(k.nama());
            nama.setStyle("-fx-text-fill: #111827; -fx-font-size: 12px; -fx-font-weight: bold;");
            Label pv = new Label((c.saya ? "Kamu: " : "") + singkat(c.isi));
            pv.setStyle("-fx-text-fill: " + (n > 0 ? "#111827" : "#9A9CA5") + "; -fx-font-size: 11px;"
                    + (n > 0 ? " -fx-font-weight: bold;" : ""));
            Label waktu = new Label(kapan(c.waktu));
            waktu.setStyle("-fx-text-fill: #9A9CA5; -fx-font-size: 10px;");
            VBox kananBox = new VBox(4, waktu);
            kananBox.setAlignment(Pos.TOP_RIGHT);
            if (n > 0) {
                Label b = new Label(String.valueOf(n));
                b.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-size: 10px;"
                        + "-fx-font-weight: bold; -fx-background-radius: 99; -fx-padding: 2 7;");
                kananBox.getChildren().add(b);
            }

            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            HBox row = new HBox(10, avatar(k.nama(), warna),
                    new VBox(1, new HBox(6, nama, peran(k.peran(), warna)), pv), sp, kananBox);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(10, 12, 10, 12));
            row.setStyle("-fx-background-color: " + (n > 0 ? "#EEF3FF" : "#F6F7F9")
                    + "; -fx-background-radius: 14; -fx-cursor: hand;");
            row.setOnMouseClicked(e -> onPilih.accept(k));
            box.getChildren().add(row);
        }

        Button semua = Ui.soft("Lihat Semua DM");
        semua.setMaxWidth(Double.MAX_VALUE);
        semua.setOnAction(e -> onLihatSemua.run());
        box.getChildren().add(semua);

        box.setPadding(new Insets(16));
        box.setPrefWidth(340);
        box.setMinWidth(340);
        box.setMaxWidth(340);
        box.setStyle("-fx-background-color: white; -fx-background-radius: 20;"
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 20, 0.1, 0, 6);");
        return box;
    }

    private static String kapan(LocalDateTime w) {
        long m = Duration.between(w, LocalDateTime.now()).toMinutes();
        if (m < 1) return "Baru saja";
        if (m < 60) return m + " mnt lalu";
        if (m < 1440) return (m / 60) + " jam lalu";
        return (m / 1440) + " hari lalu";
    }

    // ---------- komponen kecil ----------

    private static Label avatar(String nama, String warna) {
        Label av = new Label(nama.substring(0, 1).toUpperCase());
        av.setAlignment(Pos.CENTER);
        av.setStyle("-fx-background-color: " + warna + "; -fx-background-radius: 99; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-min-width: 36; -fx-min-height: 36;");
        return av;
    }

    private static Label peran(String peran, String warna) {
        Label l = new Label(peran.toUpperCase());
        l.setStyle("-fx-text-fill: " + warna + "; -fx-font-size: 9px; -fx-font-weight: bold;");
        return l;
    }

    private static String warna(String peran) {
        return "Dosen".equals(peran) ? "#2563EB" : "#F97316";
    }

    private static String singkat(String s) {
        String baris = s.split("\n", 2)[0];
        return baris.length() > 28 ? baris.substring(0, 28) + "…" : baris;
    }
}
