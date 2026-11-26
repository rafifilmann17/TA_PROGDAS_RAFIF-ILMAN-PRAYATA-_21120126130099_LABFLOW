package com.labflow.view;

import com.labflow.model.Praktikum;

import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Checklist per praktikum. Setiap praktikum yang ditambahkan di menu Praktikum
 * punya 4 tahap: Tugas Pendahuluan, Praktikum, Laporan Praktikum, dan Responsi.
 * Responsi bisa "Free" (otomatis selesai) atau "Tidak Free" (harus dicentang).
 */
public class ChecklistView extends VBox {

    /** Status checklist satu praktikum. */
    private static class State {
        boolean pendahuluan, praktikum, laporan, responsi;
        boolean responsiFree;                     // true -> responsi otomatis selesai

        boolean responsiSelesai() { return responsiFree || responsi; }

        int selesai() {
            return (pendahuluan ? 1 : 0) + (praktikum ? 1 : 0)
                    + (laporan ? 1 : 0) + (responsiSelesai() ? 1 : 0);
        }
    }

    private final ObservableList<Praktikum> source;
    private final Map<Praktikum, State> states = new IdentityHashMap<>();
    private final FlowPane cards = new FlowPane(14, 14);

    public ChecklistView(ObservableList<Praktikum> source) {
        this.source = source;
        Ui.init(this, "Checklist", "Centang tahapan setiap praktikum yang sudah kamu tambahkan.");

        ScrollPane sp = new ScrollPane(cards);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(sp, Priority.ALWAYS);
        getChildren().add(sp);

        // data praktikum diubah di menu lain -> muat ulang setiap halaman ini ditampilkan
        parentProperty().addListener((o, old, p) -> { if (p != null) refresh(); });
        refresh();
    }

    private void refresh() {
        cards.getChildren().clear();
        for (Praktikum p : source) {
            states.computeIfAbsent(p, k -> new State());
            VBox card = Ui.card();
            card.setPrefWidth(360);
            fill(card, p);
            cards.getChildren().add(card);
        }
        if (source.isEmpty()) {
            Label empty = new Label("Belum ada praktikum. Tambahkan dulu di menu Praktikum.");
            empty.setStyle("-fx-text-fill: #9A9CA5; -fx-padding: 20;");
            cards.getChildren().add(empty);
        }
    }

    /** Isi (ulang) satu kartu praktikum; dipanggil lagi setiap ada centang berubah. */
    private void fill(VBox card, Praktikum p) {
        State s = states.get(p);
        card.getChildren().clear();

        Label name = new Label(p.getNamaPraktikum());
        name.setStyle("-fx-text-fill: #111827; -fx-font-size: 18px; -fx-font-weight: bold;");
        Label mk = new Label(p.getMataKuliah());
        mk.setStyle("-fx-text-fill: #9A9CA5; -fx-font-size: 11px;");

        int done = s.selesai();
        String warna = done == 4 ? "#16A34A" : "#2563EB";
        Label count = new Label(done + "/4");
        count.setStyle("-fx-text-fill: " + warna + "; -fx-font-weight: bold;");
        HBox top = new HBox(8, new VBox(0, name, mk), spacer(), count);
        top.setAlignment(Pos.CENTER_LEFT);

        ProgressBar bar = new ProgressBar(done / 4.0);
        bar.setMaxWidth(Double.MAX_VALUE);
        bar.setStyle("-fx-accent: " + warna + ";");

        card.getChildren().addAll(top, bar,
                check("Tugas Pendahuluan", s.pendahuluan, v -> s.pendahuluan = v, card, p),
                check("Praktikum", s.praktikum, v -> s.praktikum = v, card, p),
                check("Laporan Praktikum", s.laporan, v -> s.laporan = v, card, p),
                responsiRow(s, card, p));
    }

    private HBox check(String text, boolean on, Consumer<Boolean> set, VBox card, Praktikum p) {
        CheckBox cb = new CheckBox(text);
        cb.setSelected(on);
        cb.setOpacity(on ? 0.55 : 1);
        cb.setOnAction(e -> { set.accept(cb.isSelected()); fill(card, p); });
        HBox r = new HBox(10, (Node) cb);
        r.setAlignment(Pos.CENTER_LEFT);
        r.setPadding(new Insets(10, 14, 10, 14));
        r.setStyle(ROW);
        return r;
    }

    /** Responsi: pilih Free / Tidak Free. Free = otomatis selesai, Tidak Free = ada kotak centang. */
    private VBox responsiRow(State s, VBox card, Praktikum p) {
        Label title = new Label("Responsi");
        title.setStyle("-fx-text-fill: #111827;");

        ToggleGroup g = new ToggleGroup();
        ToggleButton tidak = pilihan("Tidak Free", g, !s.responsiFree);
        ToggleButton free = pilihan("Free", g, s.responsiFree);
        g.selectedToggleProperty().addListener((o, old, now) -> {
            if (now == null) { old.setSelected(true); return; }   // salah satu harus selalu terpilih
            s.responsiFree = now == free;
            fill(card, p);
        });

        HBox header = new HBox(8, title, spacer(), tidak, free);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox box = new VBox(8, header);
        if (s.responsiFree) {
            Label info = new Label("Free — responsi otomatis dihitung selesai ✓");
            info.setStyle("-fx-text-fill: #16A34A; -fx-font-size: 11px; -fx-font-weight: bold;");
            box.getChildren().add(info);
        } else {
            CheckBox cb = new CheckBox("Responsi sudah dikerjakan");
            cb.setSelected(s.responsi);
            cb.setOpacity(s.responsi ? 0.55 : 1);
            cb.setOnAction(e -> { s.responsi = cb.isSelected(); fill(card, p); });
            box.getChildren().add(cb);
        }
        box.setPadding(new Insets(10, 14, 10, 14));
        box.setStyle(ROW);
        return box;
    }

    private static ToggleButton pilihan(String text, ToggleGroup g, boolean on) {
        ToggleButton b = new ToggleButton(text);
        b.setToggleGroup(g);
        b.setSelected(on);
        b.setStyle("-fx-background-color: " + (on ? "#2563EB" : "white") + ";"
                + "-fx-text-fill: " + (on ? "white" : "#475569") + ";"
                + "-fx-background-radius: 99; -fx-padding: 5 14; -fx-font-size: 11px;"
                + "-fx-font-weight: bold; -fx-cursor: hand;");
        return b;
    }

    private static final String ROW = "-fx-background-color: #F6F7F9; -fx-background-radius: 14;";

    private static Region spacer() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }
}
