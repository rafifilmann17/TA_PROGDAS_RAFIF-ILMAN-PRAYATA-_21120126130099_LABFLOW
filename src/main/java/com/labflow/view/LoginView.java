package com.labflow.view;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.Map;
import java.util.function.Consumer;

/**
 * Halaman login. Akun yang boleh masuk ada di AKUN (nama mahasiswa -> password).
 * Tambah atau ganti akun di sana.
 */
public class LoginView extends StackPane {

    private static final Map<String, String> AKUN = Map.of(
            "mahasiswa", "labflow123"
    );

    public LoginView(Consumer<String> onSuccess) {
        setStyle("-fx-background-color: linear-gradient(to bottom right, #CFE2EC, #A9C0CE);");

        Label brand = new Label("◈  LABFLOW");
        brand.setStyle("-fx-text-fill: #111827; -fx-font-size: 16px; -fx-font-weight: bold;");
        Label title = new Label("Masuk");
        title.setStyle("-fx-text-fill: #111827; -fx-font-size: 26px; -fx-font-weight: bold;");
        Label sub = new Label("Masuk dengan nama mahasiswa dan password kamu.");
        sub.setStyle("-fx-text-fill: #9A9CA5; -fx-font-size: 12px;");

        TextField nama = new TextField();
        PasswordField pass = new PasswordField();

        Label error = new Label();
        error.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 12px;");
        error.setVisible(false);
        error.setManaged(false);

        Button masuk = Ui.primary("Masuk");
        masuk.setMaxWidth(Double.MAX_VALUE);

        Runnable login = () -> {
            String n = nama.getText().trim();
            String benar = AKUN.get(n.toLowerCase());
            if (benar != null && benar.equals(pass.getText())) {
                onSuccess.accept(Character.toUpperCase(n.charAt(0)) + n.substring(1));
            } else {
                error.setText("Nama mahasiswa atau password salah.");
                error.setVisible(true);
                error.setManaged(true);
                pass.clear();
            }
        };
        masuk.setOnAction(e -> login.run());
        nama.setOnAction(e -> pass.requestFocus());
        pass.setOnAction(e -> login.run());

        VBox card = new VBox(14, brand, new VBox(2, title, sub),
                field("Nama Mahasiswa", nama), field("Password", pass), error, masuk);
        card.setPadding(new Insets(32));
        card.setMaxWidth(380);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        card.setStyle(Ui.CARD + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 24, 0.1, 0, 6);");
        getChildren().add(card);

        Platform.runLater(nama::requestFocus);
    }

    private static VBox field(String label, Control in) {
        in.setMaxWidth(Double.MAX_VALUE);
        in.setStyle("-fx-background-color: transparent; -fx-padding: 0;");
        Label l = new Label(label);
        l.setStyle("-fx-text-fill: #9A9CA5; -fx-font-size: 10px;");
        VBox b = new VBox(2, l, in);
        b.setPadding(new Insets(8, 14, 8, 14));
        b.setStyle("-fx-background-color: #F3F4F6; -fx-background-radius: 16;");
        return b;
    }
}
