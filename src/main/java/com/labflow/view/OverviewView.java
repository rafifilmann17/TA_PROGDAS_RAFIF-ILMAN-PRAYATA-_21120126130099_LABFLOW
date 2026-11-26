package com.labflow.view;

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

/** Halaman Overview (kartu statistik, jadwal, progress, deadline). Data masih statis. */
public class OverviewView extends VBox {

    private static final String INK = "#111827";
    private static final String MUTED = "#9A9CA5";
    private static final String BLUE = "#2563EB";
    private static final String CARD = Ui.CARD;

    public OverviewView() {
        super(18);
        setPadding(new Insets(26, 22, 26, 22));

        VBox head = new VBox(2,
                text("Overview", 26, true, INK),
                text("Pantau aktivitas dan progres praktikum kamu.", 13, false, MUTED));

        GridPane stats = grid(25, 25, 25, 25);
        stats.add(statCard("▤", "#E6EEFF", BLUE, "Total Praktikum", "08", "Seluruh kegiatan"), 0, 0);
        stats.add(statCard("✓", "#E7F6EE", "#16A34A", "Selesai", "05", "Sudah diselesaikan"), 1, 0);
        stats.add(statCard("◷", "#FDF0E0", "#D97706", "Berjalan", "02", "Sedang dikerjakan"), 2, 0);
        stats.add(statCard("!", "#F3E8FF", "#9333EA", "Deadline", "03", "Perlu diperhatikan"), 3, 0);

        GridPane panels = grid(36, 36, 28);
        panels.add(panel("Jadwal Praktikum", "Agenda kegiatan terdekat",
                scheduleRow("SEN", "24", "Pemrograman Java", "08.00 - 10.00", "Selesai"),
                scheduleRow("SEL", "25", "Elektronika Dasar", "10.00 - 12.00", "Berjalan"),
                scheduleRow("RAB", "26", "Jaringan Komputer", "13.00 - 15.00", "Terjadwal")), 0, 0);
        panels.add(panel("Progress Praktikum", "Perkembangan kegiatan kamu",
                progressItem("Pemrograman Java", 100),
                progressItem("Elektronika Dasar", 65),
                progressItem("Jaringan Komputer", 30)), 1, 0);
        panels.add(panel("Deadline", "Tugas yang perlu diselesaikan",
                deadlineRow("#DC2626", "Laporan Pemrograman", "Besok, 23.59"),
                deadlineRow("#D97706", "Laporan Elektronika", "28 November 2026"),
                deadlineRow(BLUE, "Persiapan Praktikum", "30 November 2026")), 2, 0);

        getChildren().addAll(head, stats, panels);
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

    private HBox scheduleRow(String day, String date, String name, String time, String status) {
        VBox d = new VBox(0, text(day, 10, true, MUTED), text(date, 20, true, INK));
        d.setAlignment(Pos.CENTER);
        d.setMinWidth(36);
        VBox t = new VBox(2, text(name, 13, true, INK), text(time, 11, false, MUTED));
        return rowBox(d, t, spacer(), badge(status));
    }

    private VBox progressItem(String name, int pct) {
        HBox top = new HBox(text(name, 13, true, INK), spacer(), text(pct + "%", 12, true, BLUE));
        ProgressBar bar = new ProgressBar(pct / 100.0);
        bar.setMaxWidth(Double.MAX_VALUE);
        bar.setPrefHeight(8);
        bar.setStyle("-fx-accent: " + BLUE + "; -fx-control-inner-background: #E3E8F2;");
        VBox item = new VBox(3, top, text("Modul Praktikum", 11, false, MUTED), bar);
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
        r.setStyle("-fx-background-color: #F6F8FC; -fx-background-radius: 10;");
        return r;
    }

    // ---------- helper ----------

    private static Label badge(String status) {
        String bg, fg;
        switch (status) {
            case "Selesai":  bg = "#E7F6EE"; fg = "#16A34A"; break;
            case "Berjalan": bg = "#E6EEFF"; fg = BLUE;      break;
            default:         bg = "#FDF0E0"; fg = "#D97706";
        }
        Label l = new Label(status);
        l.setStyle("-fx-background-color: " + bg + "; -fx-text-fill: " + fg
                + "; -fx-font-size: 10px; -fx-font-weight: bold;"
                + "-fx-background-radius: 7; -fx-padding: 5 10;");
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
