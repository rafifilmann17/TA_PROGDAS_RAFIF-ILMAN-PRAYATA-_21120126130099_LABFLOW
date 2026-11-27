package com.labflow.view;

import com.labflow.model.AkunStore;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Consumer;

/** Halaman Masuk dan Daftar (sign up) dalam satu kartu; tombol di bawah untuk berpindah. */
public class LoginView extends StackPane {

    private static final AkunStore AKUN = new AkunStore();

    private boolean modeDaftar = false;

    public LoginView(Consumer<AkunStore.Akun> onSuccess) {
        setStyle("-fx-background-color: linear-gradient(to bottom right, #CFE2EC, #A9C0CE);");

        Label brand = new Label("◈  LABFLOW");
        brand.setStyle("-fx-text-fill: #111827; -fx-font-size: 16px; -fx-font-weight: bold;");
        Label title = new Label();
        title.setStyle("-fx-text-fill: #111827; -fx-font-size: 26px; -fx-font-weight: bold;");
        Label sub = new Label();
        sub.setStyle("-fx-text-fill: #9A9CA5; -fx-font-size: 12px;");
        sub.setWrapText(true);

        TextField nama = new TextField();
        TextField fakultas = new TextField();
        TextField prodi = new TextField();
        TextField univ = new TextField();
        PasswordField pass = new PasswordField();
        PasswordField ulang = new PasswordField();

        VBox fNama = field("Nama Mahasiswa", nama);
        VBox fFak = field("Fakultas", fakultas);
        VBox fPro = field("Program Studi", prodi);
        fFak.setPrefWidth(100);
        fPro.setPrefWidth(100);
        HBox.setHgrow(fFak, Priority.ALWAYS);
        HBox.setHgrow(fPro, Priority.ALWAYS);
        HBox akademik = new HBox(8, fFak, fPro);
        VBox fUniv = field("Universitas", univ);
        VBox fPass = field("Password", pass);
        VBox fUlang = field("Ulangi Password", ulang);
        Node[] hanyaDaftar = { akademik, fUniv, fUlang };   // hanya tampil di mode Daftar

        Label pesan = new Label();
        pesan.setWrapText(true);
        tampilPesan(pesan, null, false);

        Button aksi = Ui.primary("Masuk");
        aksi.setMaxWidth(Double.MAX_VALUE);
        Button alih = new Button();
        alih.setMaxWidth(Double.MAX_VALUE);
        alih.setStyle("-fx-background-color: transparent; -fx-text-fill: #2563EB;"
                + "-fx-font-size: 12px; -fx-cursor: hand;");

        // Atur teks dan kolom sesuai mode (Masuk / Daftar).
        Runnable terapkanMode = () -> {
            title.setText(modeDaftar ? "Daftar" : "Masuk");
            sub.setText(modeDaftar ? "Buat akun baru dengan data kuliah dan password kamu."
                    : "Masuk dengan nama mahasiswa dan password kamu.");
            aksi.setText(modeDaftar ? "DAFTAR" : "MASUK");
            alih.setText(modeDaftar ? "Sudah punya akun? Masuk" : "Belum punya akun? Daftar");
            for (Node x : hanyaDaftar) {
                x.setVisible(modeDaftar);
                x.setManaged(modeDaftar);
            }
        };
        terapkanMode.run();

        Runnable kirim = () -> {
            String n = nama.getText().trim();
            String p = pass.getText();

            if (!modeDaftar) {                                   // ---- masuk ----
                AkunStore.Akun akun = AKUN.masuk(n, p);
                if (akun != null) {
                    onSuccess.accept(akun);
                } else {
                    tampilPesan(pesan, "Nama mahasiswa atau password salah.", true);
                    pass.clear();
                }
                return;
            }

            String fak = fakultas.getText().trim();              // ---- daftar ----
            String pro = prodi.getText().trim();
            String uni = univ.getText().trim();
            if (n.length() < 3) {
                tampilPesan(pesan, "Nama mahasiswa minimal 3 karakter.", true);
                return;
            }
            if (fak.isEmpty() || pro.isEmpty() || uni.isEmpty()) {
                tampilPesan(pesan, "Fakultas, program studi, dan universitas wajib diisi.", true);
                return;
            }
            if (p.length() < 6) {
                tampilPesan(pesan, "Password minimal 6 karakter.", true);
                return;
            }
            if (!p.equals(ulang.getText())) {
                tampilPesan(pesan, "Konfirmasi password tidak sama.", true);
                return;
            }
            String gagal = AKUN.daftar(n, fak, pro, uni, p);
            if (gagal != null) {
                tampilPesan(pesan, gagal, true);
                return;
            }
            modeDaftar = false;                                  // berhasil -> kembali ke Masuk
            terapkanMode.run();
            fakultas.clear();
            prodi.clear();
            univ.clear();
            pass.clear();
            ulang.clear();
            tampilPesan(pesan, "Akun berhasil dibuat. Silakan masuk.", false);
            pass.requestFocus();
        };

        aksi.setOnAction(e -> kirim.run());
        alih.setOnAction(e -> {
            modeDaftar = !modeDaftar;
            terapkanMode.run();
            pass.clear();
            ulang.clear();
            tampilPesan(pesan, null, false);
        });
        nama.setOnAction(e -> { if (modeDaftar) fakultas.requestFocus(); else pass.requestFocus(); });
        fakultas.setOnAction(e -> prodi.requestFocus());
        prodi.setOnAction(e -> univ.requestFocus());
        univ.setOnAction(e -> pass.requestFocus());
        pass.setOnAction(e -> { if (modeDaftar) ulang.requestFocus(); else kirim.run(); });
        ulang.setOnAction(e -> kirim.run());

        VBox card = new VBox(14, brand, new VBox(2, title, sub),
                fNama, akademik, fUniv, fPass, fUlang, pesan, aksi, alih);
        card.setPadding(new Insets(32));
        card.setMaxWidth(420);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        card.setStyle(Ui.CARD + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 24, 0.1, 0, 6);");
        getChildren().add(card);

        Platform.runLater(nama::requestFocus);
    }

    /** Menampilkan pesan (merah = error, hijau = berhasil); teks null menyembunyikannya. */
    private static void tampilPesan(Label l, String teks, boolean error) {
        l.setText(teks == null ? "" : teks);
        l.setStyle("-fx-text-fill: " + (error ? "#DC2626" : "#16A34A") + "; -fx-font-size: 12px;");
        l.setVisible(teks != null);
        l.setManaged(teks != null);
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
