package com.labflow.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

import java.util.List;

/** Dialog konfirmasi bergaya kartu (pengganti Alert bawaan JavaFX). */
final class Konfirmasi {

    /** Warna dan ikon dialog. */
    enum Nada {
        HIJAU("#16A34A", "#E7F6EE", "✓"),
        BIRU("#2563EB", "#E8EEFF", "?"),
        ORANYE("#EA580C", "#FDF0E0", "!");

        final String warna, lembut, ikon;

        Nada(String warna, String lembut, String ikon) {
            this.warna = warna;
            this.lembut = lembut;
            this.ikon = ikon;
        }
    }

    /**
     * Menampilkan dialog dan menunggu pilihan. Mengembalikan true kalau tombol utama ditekan;
     * false kalau "tidak", tombol Esc, atau jendela ditutup.
     */
    static boolean tanya(Window owner, Nada nada, String judul, String teks,
                         List<String> poin, String ya, String tidak) {
        boolean[] hasil = {false};
        Stage st = new Stage(StageStyle.TRANSPARENT);
        st.initModality(Modality.APPLICATION_MODAL);
        if (owner != null) st.initOwner(owner);

        Label ikon = new Label(nada.ikon);
        ikon.setAlignment(Pos.CENTER);
        ikon.setStyle("-fx-background-color: " + nada.lembut + "; -fx-background-radius: 99;"
                + "-fx-text-fill: " + nada.warna + "; -fx-font-size: 30px; -fx-font-weight: bold;"
                + "-fx-min-width: 72; -fx-min-height: 72;");
        Label title = new Label(judul);
        title.setWrapText(true);
        title.setStyle("-fx-text-fill: #111827; -fx-font-size: 20px; -fx-font-weight: bold;"
                + "-fx-text-alignment: center;");
        Label sub = new Label(teks);
        sub.setWrapText(true);
        sub.setStyle("-fx-text-fill: #6B7280; -fx-font-size: 13px; -fx-text-alignment: center;");

        VBox card = new VBox(14, ikon, title, sub);
        card.setAlignment(Pos.CENTER);

        if (!poin.isEmpty()) {
            VBox daftar = new VBox(9);
            for (String s : poin) {
                Label cek = new Label("✓");
                cek.setAlignment(Pos.CENTER);
                cek.setStyle("-fx-background-color: " + nada.warna + "; -fx-background-radius: 99; -fx-text-fill: white;"
                        + "-fx-font-size: 10px; -fx-font-weight: bold; -fx-min-width: 18; -fx-min-height: 18;");
                Label teksPoin = new Label(s);
                teksPoin.setStyle("-fx-text-fill: #111827; -fx-font-size: 12px;");
                HBox r = new HBox(10, cek, teksPoin);
                r.setAlignment(Pos.CENTER_LEFT);
                daftar.getChildren().add(r);
            }
            daftar.setPadding(new Insets(14, 16, 14, 16));
            daftar.setStyle("-fx-background-color: #F6F7F9; -fx-background-radius: 16;");
            card.getChildren().add(daftar);
        }

        Button btnTidak = Ui.btn(tidak, "#F1F2F4", "#475569");
        Button btnYa = Ui.btn(ya, nada.warna, "white");
        btnTidak.setMaxWidth(Double.MAX_VALUE);
        btnYa.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btnTidak, Priority.ALWAYS);
        HBox.setHgrow(btnYa, Priority.ALWAYS);
        btnTidak.setOnAction(e -> st.close());
        btnYa.setOnAction(e -> { hasil[0] = true; st.close(); });
        HBox tombol = new HBox(10, btnTidak, btnYa);
        tombol.setPadding(new Insets(6, 0, 0, 0));
        card.getChildren().add(tombol);

        card.setPadding(new Insets(30, 28, 26, 28));
        card.setPrefWidth(390);
        card.setMaxWidth(390);
        card.setStyle(Ui.CARD + "-fx-background-radius: 24;"
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.30), 28, 0.1, 0, 8);");

        StackPane root = new StackPane(card);
        root.setPadding(new Insets(30));              // ruang untuk bayangan
        root.setStyle("-fx-background-color: transparent;");
        Scene sc = new Scene(root);
        sc.setFill(Color.TRANSPARENT);
        sc.setOnKeyPressed(e -> { if (e.getCode() == KeyCode.ESCAPE) st.close(); });
        st.setScene(sc);
        st.showAndWait();
        if (owner != null) owner.requestFocus();      // kembalikan fokus ke jendela utama
        return hasil[0];
    }

    private Konfirmasi() { }
}
