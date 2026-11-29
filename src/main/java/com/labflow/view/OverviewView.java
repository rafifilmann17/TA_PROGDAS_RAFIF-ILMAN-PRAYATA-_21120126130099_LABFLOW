package com.labflow.view;

import com.labflow.model.Praktikum;

import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;

/**
 * Halaman Overview. Semua angka diambil dari daftar praktikum dan checklist,
 * dan dimuat ulang setiap halaman ini ditampilkan.
 */
public class OverviewView extends VBox {

    private static final String INK = "#FFFFFF";
    private static final String MUTED = "#C5C9D0";
    private static final String BLUE = "#2563EB";
    private static final String BIRU_TERANG = "#60A5FA";   // biru untuk tulisan/bar di atas abu-abu
    private static final String CARD = "-fx-background-color: " + Tema.PANEL + "; -fx-background-radius: 22;";
    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("d MMM yyyy", ID);

    private final ObservableList<Praktikum> daftar;
    private final ToIntFunction<Praktikum> tahap;     // jumlah tahap checklist yang selesai (0-4)

    public OverviewView(ObservableList<Praktikum> daftar, ToIntFunction<Praktikum> tahap) {
        super(18);
        this.daftar = daftar;
        this.tahap = tahap;
        setPadding(new Insets(26, 22, 26, 22));
        parentProperty().addListener((o, old, p) -> { if (p != null) refresh(); });
        refresh();
    }

    private void refresh() {
        VBox head = new VBox(2,
                text("Overview", 26, true, INK),
                text("Pantau aktivitas dan progres praktikum kamu.", 13, false, INK));

        List<Praktikum> belum = daftar.stream()
                .filter(p -> p.getTanggal() != null && !"Selesai".equals(p.getStatus()))
                .sorted(Comparator.comparing(Praktikum::getTanggal))
                .collect(Collectors.toList());

        GridPane stats = grid(25, 25, 25, 25);
        stats.add(statCard("▤", "#E6EEFF", BLUE, "Total Praktikum", two(daftar.size()), "Seluruh kegiatan"), 0, 0);
        stats.add(statCard("✓", "#E7F6EE", "#16A34A", "Selesai", two(count("Selesai")), "Sudah diselesaikan"), 1, 0);
        stats.add(statCard("◷", "#FDF0E0", "#D97706", "Berjalan", two(count("Berjalan")), "Sedang dikerjakan"), 2, 0);
        stats.add(statCard("!", "#F3E8FF", "#9333EA", "Deadline", two(belum.size()), "Perlu diperhatikan"), 3, 0);

        GridPane panels = grid(36, 36, 28);
        panels.add(jadwalPanel(), 0, 0);
        panels.add(progressPanel(), 1, 0);
        panels.add(deadlinePanel(belum), 2, 0);

        getChildren().setAll(head, stats, panels);
    }

    // ---------- panel ----------

    private VBox jadwalPanel() {
        LocalDate today = LocalDate.now();
        List<Node> rows = new ArrayList<>();
        daftar.stream()
                .filter(p -> p.getTanggal() != null && !p.getTanggal().isBefore(today))
                .sorted(Comparator.comparing(Praktikum::getTanggal))
                .limit(3)
                .forEach(p -> rows.add(scheduleRow(p)));
        if (rows.isEmpty()) rows.add(kosong("Belum ada jadwal mendatang."));
        return panel("Jadwal Praktikum", "Agenda kegiatan terdekat", rows.toArray(new Node[0]));
    }

    private VBox progressPanel() {
        List<Node> rows = new ArrayList<>();
        daftar.stream().limit(4).forEach(p -> rows.add(progressItem(p)));
        if (rows.isEmpty()) rows.add(kosong("Belum ada praktikum."));
        return panel("Progress Praktikum", "Perkembangan checklist kamu", rows.toArray(new Node[0]));
    }

    private VBox deadlinePanel(List<Praktikum> belum) {
        List<Node> rows = new ArrayList<>();
        for (Praktikum p : belum.stream().limit(3).collect(Collectors.toList())) {
            long d = ChronoUnit.DAYS.between(LocalDate.now(), p.getTanggal());
            String warna = d <= 1 ? "#DC2626" : d <= 3 ? "#D97706" : BLUE;
            String kapan = d < 0 ? "Terlambat " + (-d) + " hari"
                    : d == 0 ? "Hari ini"
                    : d == 1 ? "Besok"
                    : d + " hari lagi";
            rows.add(deadlineRow(warna, p.getNamaPraktikum(), kapan + " · " + p.getTanggal().format(FMT)));
        }
        if (rows.isEmpty()) rows.add(kosong("Tidak ada deadline."));
        return panel("Deadline", "Tugas yang perlu diselesaikan", rows.toArray(new Node[0]));
    }

    // ---------- komponen ----------

    private VBox statCard(String icon, String bg, String fg, String label, String number, String hint) {
        Label ico = new Label(icon);
        ico.setAlignment(Pos.CENTER);
        ico.setStyle("-fx-background-color: " + bg + "; -fx-background-radius: 9; -fx-text-fill: " + fg
                + "; -fx-font-size: 15px; -fx-min-width: 32; -fx-min-height: 32;");
        VBox box = new VBox(6, ico,
                text(label, 13, false, INK),
                text(number, 26, true, INK),
                text(hint, 11, false, MUTED));
        box.setPadding(new Insets(18));
        box.setStyle(CARD);
        return box;
    }

    private VBox panel(String title, String hint, Node... rows) {
        VBox head = new VBox(2, text(title, 16, true, INK), text(hint, 11, false, MUTED));
        head.setPadding(new Insets(0, 0, 8, 0));
        VBox p = new VBox(10, head);
        p.getChildren().addAll(rows);
        p.setPadding(new Insets(16));
        p.setStyle(CARD);
        return p;
    }

    private HBox scheduleRow(Praktikum p) {
        String hari = p.getTanggal().getDayOfWeek().getDisplayName(TextStyle.SHORT, ID).toUpperCase(ID);
        VBox d = new VBox(0, text(hari, 10, true, MUTED),
                text(String.valueOf(p.getTanggal().getDayOfMonth()), 20, true, INK));
        d.setAlignment(Pos.CENTER);
        d.setMinWidth(36);
        VBox t = new VBox(2, text(p.getNamaPraktikum(), 13, true, INK), text(p.getMataKuliah(), 11, false, MUTED));
        return rowBox(d, t, spacer(), badge(p.getStatus()));
    }

    /** Judul = mata kuliah, subjudul = nama praktikum, persen = tahap checklist x 25%. */
    private VBox progressItem(Praktikum p) {
        int pct = tahap.applyAsInt(p) * 25;
        String warna = pct == 100 ? "#4ADE80" : BIRU_TERANG;
        HBox top = new HBox(text(p.getMataKuliah(), 13, true, INK), spacer(), text(pct + "%", 12, true, warna));
        ProgressBar bar = new ProgressBar(pct / 100.0);
        bar.setMaxWidth(Double.MAX_VALUE);
        bar.setPrefHeight(10);
        bar.setStyle("-fx-accent: " + warna + ";");
        VBox item = new VBox(3, top, text(p.getNamaPraktikum(), 11, false, MUTED), bar);
        item.setPadding(new Insets(0, 0, 8, 0));
        return item;
    }

    private HBox deadlineRow(String color, String name, String when) {
        Region dot = new Region();
        dot.setMinSize(8, 8);
        dot.setMaxSize(8, 8);
        dot.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 2;");
        return rowBox(dot, new VBox(2, text(name, 13, true, INK), text(when, 11, false, MUTED)));
    }

    private HBox rowBox(Node... nodes) {
        HBox r = new HBox(14, nodes);
        r.setAlignment(Pos.CENTER_LEFT);
        r.setPadding(new Insets(12, 14, 12, 14));
        r.setStyle("-fx-background-color: " + Tema.PANEL_DALAM + "; -fx-background-radius: 14;");
        return r;
    }

    // ---------- helper ----------

    private long count(String status) {
        return daftar.stream().filter(p -> status.equals(p.getStatus())).count();
    }

    private static String two(long n) {
        return String.format("%02d", n);
    }

    private static Label kosong(String s) {
        Label l = text(s, 12, false, MUTED);
        l.setPadding(new Insets(8, 0, 8, 0));
        return l;
    }

    private static Label badge(String status) {
        String bg, fg;
        if ("Selesai".equals(status))       { bg = "#E7F6EE"; fg = "#16A34A"; }
        else if ("Berjalan".equals(status)) { bg = "#E6EEFF"; fg = BLUE; }
        else                                { bg = "#FDF0E0"; fg = "#D97706"; }
        Label l = new Label(status == null ? "" : status);
        l.setStyle("-fx-background-color: " + bg + "; -fx-text-fill: " + fg
                + "; -fx-font-size: 10px; -fx-font-weight: bold;"
                + "-fx-background-radius: 99; -fx-padding: 5 10;");
        return l;
    }

    private static Label text(String s, int size, boolean bold, String color) {
        Label l = new Label(s);
        l.setStyle("-fx-text-fill: " + color + "; -fx-font-size: " + size + "px;"
                + (bold ? " -fx-font-weight: bold;" : ""));
        return l;
    }

    private static Region spacer() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    private static GridPane grid(double... percents) {
        GridPane g = new GridPane();
        g.setHgap(12);
        for (double p : percents) {
            ColumnConstraints c = new ColumnConstraints();
            c.setPercentWidth(p);
            g.getColumnConstraints().add(c);
        }
        return g;
    }
}
