package com.labflow.view;

import com.labflow.model.Praktikum;

import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Checklist per praktikum: Tugas Pendahuluan, Praktikum, Laporan Praktikum, Responsi.
 * Responsi bisa "Free" (otomatis selesai) atau "Tidak Free" (harus dicentang).
 * Saat keempat tahap 100%, pengguna diminta konfirmasi; kalau "Ya", status praktikum
 * menjadi "Selesai". Kalau ada tahap yang dicabut lagi, status kembali "Berjalan".
 */
public class ChecklistView extends VBox {

    private static class State {
        boolean pendahuluan, praktikum, laporan, responsi;
        boolean responsiFree;                     // true -> responsi otomatis selesai
        boolean konfirmasi;                       // sudah dikonfirmasi "yakin selesai"

        boolean ditunda;                          // konfirmasi selesai sudah ditanyakan

        boolean responsiSelesai() { return responsiFree || responsi; }

        int selesai() {
            return (pendahuluan ? 1 : 0) + (praktikum ? 1 : 0)
                    + (laporan ? 1 : 0) + (responsiSelesai() ? 1 : 0);
        }
    }

    // kartu praktikum yang sudah selesai dan dikonfirmasi: latar hijau lembut
    private static final String SELESAI = Ui.CARD + "-fx-background-color: #2F5D45;"
            + "-fx-border-color: #4ADE80; -fx-border-radius: 22; -fx-border-width: 1.5;";

    // kartu praktikum biasa: abu-abu (lebih terang dari latar, lebih gelap dari baris tahapan)
    private static final String KARTU = "-fx-background-color: " + Tema.PANEL + "; -fx-background-radius: 22;";

    private static final String ROW = "-fx-background-color: #5F646C; -fx-background-radius: 14;";

    private final ObservableList<Praktikum> source;
    private final PengirimanStore tugas;                  // alur Tugas Pendahuluan
    private final PengirimanStore laporan;                // alur Laporan Praktikum
    private final Map<Praktikum, State> states = new IdentityHashMap<>();
    private final FlowPane cards = new FlowPane(14, 14);

    public ChecklistView(ObservableList<Praktikum> source, PengirimanStore tugas, PengirimanStore laporan) {
        this.source = source;
        this.tugas = tugas;
        this.laporan = laporan;
        Ui.init(this, "Checklist", "Centang tahapan setiap praktikum yang sudah kamu tambahkan.");

        ScrollPane sp = new ScrollPane(cards);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: transparent;");
        VBox.setVgrow(sp, Priority.ALWAYS);
        getChildren().add(sp);

        // data praktikum diubah di menu lain -> muat ulang setiap halaman ini ditampilkan
        parentProperty().addListener((o, old, p) -> { if (p != null) refresh(); });
        refresh();
    }

    private State stateFor(Praktikum p) {
        return states.computeIfAbsent(p, k -> {
            State s = new State();
            if ("Selesai".equals(k.getStatus())) {          // praktikum yang sudah selesai -> semua tahap terisi
                s.pendahuluan = s.praktikum = s.laporan = s.responsi = true;
                s.konfirmasi = true;
            }
            return s;
        });
    }

    /** Jumlah tahap yang sudah selesai (0-4); dipakai halaman Overview untuk progres. */
    public int tahapSelesai(Praktikum p) {
        State s = stateFor(p);
        sinkron(s, p);
        return s.selesai();
    }

    /** Dua tahap ini selesai otomatis kalau asisten sudah meng-ACC (menu Tugas Pendahuluan / Laporan). */
    private void sinkron(State s, Praktikum p) {
        s.pendahuluan = tugas.disetujui(p);
        s.laporan = laporan.disetujui(p);
    }

    private void refresh() {
        cards.getChildren().clear();
        for (Praktikum p : source) {
            VBox card = Ui.card();
            card.setPrefWidth(360);
            fill(card, p);
            cards.getChildren().add(card);
        }
        // laporan baru di-ACC asisten dan semua tahap sudah 100% -> tanyakan konfirmasi selesai
        for (Praktikum p : source) {
            State s = stateFor(p);
            sinkron(s, p);
            if (s.selesai() == 4 && !s.konfirmasi && !s.ditunda) {
                s.ditunda = true;                       // supaya tidak ditanyakan dua kali
                Platform.runLater(() -> {
                    if (getScene() == null) return;
                    if (tanyaSelesai(s, p)) {
                        s.konfirmasi = true;
                        p.setStatus("Selesai");
                    }
                    refresh();
                });
            }
        }
        if (source.isEmpty()) {
            Label empty = new Label("Belum ada praktikum. Tambahkan dulu di menu Praktikum.");
            empty.setStyle("-fx-text-fill: #C5C9D0; -fx-padding: 20;");
            cards.getChildren().add(empty);
        }
    }

    /** Isi (ulang) satu kartu praktikum; dipanggil lagi setiap ada centang berubah. */
    private void fill(VBox card, Praktikum p) {
        State s = stateFor(p);
        sinkron(s, p);       // tahap laporan ikut hasil ACC asisten
        card.getChildren().clear();

        Label name = new Label(p.getNamaPraktikum());
        name.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 18px; -fx-font-weight: bold;");
        Label mk = new Label(p.getMataKuliah());
        mk.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 12px; -fx-font-weight: bold;");

        int done = s.selesai();
        String warna = done == 4 ? "#4ADE80" : "#60A5FA";
        Label count = new Label(done + "/4");
        count.setStyle("-fx-text-fill: " + warna + "; -fx-font-weight: bold;");
        HBox top = new HBox(8, new VBox(0, name, mk), spacer(), count);
        top.setAlignment(Pos.CENTER_LEFT);

        boolean tuntas = s.konfirmasi && done == 4;
        card.setStyle(tuntas ? SELESAI : KARTU);
        if (tuntas) {                                  // sudah selesai & dikonfirmasi -> tampilan "telah selesai"
            card.getChildren().addAll(top, tampilanSelesai(s, card, p));
            return;
        }

        ProgressBar bar = new ProgressBar(done / 4.0);
        bar.setMaxWidth(Double.MAX_VALUE);
        bar.setStyle("-fx-accent: " + warna + ";");

        card.getChildren().addAll(top, bar,
                tahapRow("Tugas Pendahuluan", tugas, p),
                check("Praktikum", s.praktikum, v -> s.praktikum = v, s, card, p),
                tahapRow("Laporan Praktikum", laporan, p),
                responsiRow(s, card, p));
    }

    /** Isi kartu saat praktikum sudah selesai: centang hijau + "Praktikum telah selesai". */
    private VBox tampilanSelesai(State s, VBox card, Praktikum p) {
        Label ikon = new Label("✓");
        ikon.setAlignment(Pos.CENTER);
        ikon.setStyle("-fx-background-color: #16A34A; -fx-background-radius: 99; -fx-text-fill: white;"
                + "-fx-font-size: 30px; -fx-font-weight: bold; -fx-min-width: 68; -fx-min-height: 68;");
        Label teks = new Label("Praktikum telah selesai");
        teks.setStyle("-fx-text-fill: #86EFAC; -fx-font-size: 17px; -fx-font-weight: bold;");
        Label sub = new Label("Semua tahapan sudah terpenuhi.");
        sub.setStyle("-fx-text-fill: #C5C9D0; -fx-font-size: 12px;");
        Button buka = Ui.btn("Buka Kembali", "#6B7179", "#FFFFFF");
        buka.setOnAction(e -> {
            s.konfirmasi = false;
            s.ditunda = true;                          // jangan langsung ditanya lagi
            if ("Selesai".equals(p.getStatus())) p.setStatus("Berjalan");
            fill(card, p);
        });
        VBox v = new VBox(8, ikon, teks, sub, buka);
        v.setAlignment(Pos.CENTER);
        v.setPadding(new Insets(14, 0, 6, 0));
        return v;
    }

    /** Tahap yang dikirim ke asisten: otomatis selesai (hijau) kalau sudah di-ACC. */
    private HBox tahapRow(String judul, PengirimanStore store, Praktikum p) {
        PengirimanStore.Status st = store.status(p);
        boolean acc = st == PengirimanStore.Status.ACC;
        String[] t = switch (st) {
            case ACC -> new String[]{"DISETUJUI ASISTEN ✓", "#16A34A", "#DCFCE7"};
            case MENUNGGU -> new String[]{"MENUNGGU REVIEW", "#2563EB", "#E8EEFF"};
            case REVISI -> new String[]{"PERLU REVISI", "#EA580C", "#FDF0E0"};
            case BELUM -> new String[]{"BELUM DIKIRIM", "#E5E7EB", "#6B7179"};
        };
        Label nama = new Label(judul);
        nama.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 13px; -fx-font-weight: bold;");
        VBox teks = new VBox(1, nama);
        if (!acc) {
            Label ket = new Label("Kirim lewat menu " + (store == tugas ? "Tugas Pendahuluan" : "Laporan"));
            ket.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 11px; -fx-font-weight: bold;");
            teks.getChildren().add(ket);
        }
        Label pill = new Label(t[0]);
        pill.setStyle("-fx-background-color: " + t[2] + "; -fx-text-fill: " + t[1] + ";"
                + "-fx-font-size: 10px; -fx-font-weight: bold; -fx-background-radius: 99; -fx-padding: 4 10;");
        HBox r = new HBox(10, teks, spacer(), pill);
        r.setAlignment(Pos.CENTER_LEFT);
        r.setPadding(new Insets(10, 14, 10, 14));
        r.setStyle(acc ? "-fx-background-color: #3F6B52; -fx-background-radius: 14;" : ROW);
        return r;
    }

    private HBox check(String text, boolean on, Consumer<Boolean> set, State s, VBox card, Praktikum p) {
        CheckBox cb = new CheckBox(text);
        cb.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 13px; -fx-font-weight: bold;");
        cb.setSelected(on);
        cb.setOpacity(on ? 0.8 : 1);
        cb.setOnAction(e -> {
            boolean v = cb.isSelected();
            set.accept(v);
            afterChange(s, p, () -> set.accept(!v));    // dibatalkan kalau konfirmasi "Belum"
            fill(card, p);
        });
        HBox r = new HBox(10, (Node) cb);
        r.setAlignment(Pos.CENTER_LEFT);
        r.setPadding(new Insets(10, 14, 10, 14));
        r.setStyle(ROW);
        return r;
    }

    private VBox responsiRow(State s, VBox card, Praktikum p) {
        Label title = new Label("Responsi");
        title.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 13px; -fx-font-weight: bold;");

        ToggleGroup g = new ToggleGroup();
        ToggleButton tidak = pilihan("Tidak Free", g, !s.responsiFree);
        ToggleButton free = pilihan("Free", g, s.responsiFree);
        g.selectedToggleProperty().addListener((o, old, now) -> {
            if (now == null) { old.setSelected(true); return; }   // salah satu harus selalu terpilih
            boolean nf = now == free;
            s.responsiFree = nf;
            afterChange(s, p, () -> s.responsiFree = !nf);
            fill(card, p);
        });

        HBox header = new HBox(8, title, spacer(), tidak, free);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox box = new VBox(8, header);
        if (s.responsiFree) {
            Label info = new Label("Free — responsi otomatis dihitung selesai ✓");
            info.setStyle("-fx-text-fill: #4ADE80; -fx-font-size: 11px; -fx-font-weight: bold;");
            box.getChildren().add(info);
        } else {
            CheckBox cb = new CheckBox("Responsi sudah dikerjakan");
            cb.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 13px; -fx-font-weight: bold;");
            cb.setSelected(s.responsi);
            cb.setOpacity(s.responsi ? 0.8 : 1);
            cb.setOnAction(e -> {
                boolean v = cb.isSelected();
                s.responsi = v;
                afterChange(s, p, () -> s.responsi = !v);
                fill(card, p);
            });
            box.getChildren().add(cb);
        }
        box.setPadding(new Insets(10, 14, 10, 14));
        box.setStyle(ROW);
        return box;
    }

    /**
     * Dipanggil setiap checklist berubah. Kalau semua tahap 100% -> tanya konfirmasi;
     * "Ya" -> status jadi Selesai, "Belum" -> perubahan terakhir dibatalkan (undo).
     * Kalau belum 100% -> status ikut menyesuaikan (Berjalan).
     */
    private void afterChange(State s, Praktikum p, Runnable undo) {
        if (s.selesai() == 4 && !s.konfirmasi) {
            if (tanyaSelesai(s, p)) {
                s.konfirmasi = true;
                p.setStatus("Selesai");
            } else {
                undo.run();
            }
        } else if (s.selesai() < 4) {
            s.konfirmasi = false;
            s.ditunda = false;
            if ("Selesai".equals(p.getStatus())) {
                p.setStatus("Berjalan");
            } else if ("Belum Dimulai".equals(p.getStatus()) && s.selesai() > 0) {
                p.setStatus("Berjalan");
            }
        }
    }

    /** Dialog konfirmasi bergaya kartu. true = pengguna yakin praktikum ini selesai. */
    private boolean tanyaSelesai(State s, Praktikum p) {
        List<String> poin = List.of("Tugas Pendahuluan (disetujui asisten)", "Praktikum", "Laporan Praktikum (disetujui asisten)",
                s.responsiFree ? "Responsi (Free)" : "Responsi");
        return Konfirmasi.tanya(getScene() == null ? null : getScene().getWindow(), Konfirmasi.Nada.HIJAU,
                "Selesaikan praktikum ini?",
                "Semua tahap " + p.getNamaPraktikum() + " sudah 100%. Yakin praktikum ini terhitung selesai?",
                poin, "Ya, Selesai", "Belum");
    }

    private static ToggleButton pilihan(String text, ToggleGroup g, boolean on) {
        ToggleButton b = new ToggleButton(text);
        b.setToggleGroup(g);
        b.setSelected(on);
        b.setStyle("-fx-background-color: " + (on ? "#2563EB" : "#5F646C") + ";"
                + "-fx-text-fill: " + (on ? "white" : "#E5E7EB") + ";"
                + "-fx-background-radius: 99; -fx-padding: 5 14; -fx-font-size: 11px;"
                + "-fx-font-weight: bold; -fx-cursor: hand;");
        return b;
    }

    private static Region spacer() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }
}
