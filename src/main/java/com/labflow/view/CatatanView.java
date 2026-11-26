package com.labflow.view;

import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Catatan praktikum: daftar catatan di kiri, editor di kanan. */
public class CatatanView extends VBox {

    private static class Note {
        String title, body;
        Note(String title, String body) { this.title = title; this.body = body; }
        @Override public String toString() { return title.isEmpty() ? "(tanpa judul)" : title; }
    }

    private final ListView<Note> list = new ListView<>();
    private final TextField title = new TextField();
    private final TextArea body = new TextArea();

    public CatatanView() {
        Ui.init(this, "Catatan", "Tulis catatan selama praktikum.");

        list.getItems().addAll(
                new Note("Hukum Ohm", "V = I × R\nPastikan multimeter dikalibrasi sebelum mengukur."),
                new Note("Konfigurasi router", "Cek IP gateway dan subnet mask sebelum menghubungkan."));
        list.setPrefWidth(240);
        list.setMinWidth(240);
        VBox.setVgrow(list, Priority.ALWAYS);

        title.setPromptText("Judul catatan");
        body.setPromptText("Isi catatan…");
        body.setWrapText(true);
        VBox.setVgrow(body, Priority.ALWAYS);

        Button baru = Ui.primary("+ Catatan baru");
        baru.setMaxWidth(Double.MAX_VALUE);
        baru.setOnAction(e -> {
            Note n = new Note("Catatan baru", "");
            list.getItems().add(n);
            list.getSelectionModel().select(n);
            title.requestFocus();
        });

        Button save = Ui.primary("Simpan");
        save.setOnAction(e -> {
            Note n = list.getSelectionModel().getSelectedItem();
            if (n == null) return;
            n.title = title.getText().trim();
            n.body = body.getText();
            list.refresh();
        });
        Button del = Ui.danger("Hapus");
        del.setOnAction(e -> {
            Note n = list.getSelectionModel().getSelectedItem();
            if (n != null) list.getItems().remove(n);
        });

        // pilih catatan -> tampilkan di editor
        list.getSelectionModel().selectedItemProperty().addListener((o, old, n) -> {
            title.setText(n == null ? "" : n.title);
            body.setText(n == null ? "" : n.body);
        });

        VBox left = new VBox(10, baru, list);
        VBox editor = Ui.card(title, body, new HBox(8, save, del));
        HBox.setHgrow(editor, Priority.ALWAYS);
        HBox row = new HBox(12, left, editor);
        VBox.setVgrow(row, Priority.ALWAYS);
        getChildren().add(row);
        list.getSelectionModel().selectFirst();
    }
}
