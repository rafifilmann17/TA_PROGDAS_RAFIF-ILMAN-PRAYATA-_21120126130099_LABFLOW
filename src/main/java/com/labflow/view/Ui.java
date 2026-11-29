package com.labflow.view;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Helper kecil yang dipakai semua halaman baru. */
final class Ui {
    static final String CARD = "-fx-background-color: white; -fx-background-radius: 22;";

    /** Pasang padding + judul halaman ke sebuah VBox. */
    static void init(VBox page, String title, String subtitle) {
        Label t = new Label(title);
        t.setStyle("-fx-text-fill: " + Tema.TEKS + "; -fx-font-size: 22px; -fx-font-weight: bold;");
        Label s = new Label(subtitle);
        s.setStyle("-fx-text-fill: " + Tema.TEKS_REDUP + ";");
        page.getStyleClass().add("tema-gelap");   // kolom input & centang di halaman ini bertulisan putih
        page.setSpacing(16);
        page.setPadding(new Insets(24, 22, 24, 22));
        page.getChildren().add(new VBox(2, t, s));
    }

    static Button btn(String text, String bg, String fg) {
        Button b = new Button(text.toUpperCase());
        b.setStyle("-fx-background-color: " + bg + "; -fx-text-fill: " + fg
                + "; -fx-background-radius: 18; -fx-padding: 11 22; -fx-font-size: 11px;"
                + "-fx-font-weight: bold; -fx-cursor: hand;");
        return b;
    }

    static Button primary(String t) { return btn(t, "#2563EB", "white"); }
    static Button soft(String t)    { return btn(t, Tema.PANEL_DALAM, Tema.TEKS); }
    static Button danger(String t)  { return btn(t, "#FFE9E9", "#D32F2F"); }

    static VBox card(Node... nodes) {
        VBox b = new VBox(12, nodes);
        b.setPadding(new Insets(20));
        b.setStyle("-fx-background-color: " + Tema.PANEL + "; -fx-background-radius: 22;");
        return b;
    }

    private Ui() { }
}
