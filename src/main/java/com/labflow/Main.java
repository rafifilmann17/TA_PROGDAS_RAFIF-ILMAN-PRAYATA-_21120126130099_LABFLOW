package com.labflow;

import com.labflow.view.CatatanView;
import com.labflow.view.ChecklistView;
import com.labflow.view.CrudView;
import com.labflow.view.OverviewView;
import com.labflow.view.PraktikumView;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Main extends Application {

    private static final String BASE =
            "-fx-font-size: 13px; -fx-padding: 11 14; -fx-background-radius: 14; -fx-cursor: hand;";
    private static final String NORMAL = "-fx-background-color: transparent; -fx-text-fill: #E4E5E7;" + BASE;
    private static final String HOVER  = "-fx-background-color: rgba(255,255,255,0.08); -fx-text-fill: white;" + BASE;
    private static final String ACTIVE = "-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold;" + BASE;

    private static final String BELL = "M12 22a2 2 0 0 0 2-2h-4a2 2 0 0 0 2 2zm6-6V11c0-3.07-1.63-5.64-4.5-6.32V4a1.5 1.5 0 0 0-3 0v.68C7.64 5.36 6 7.92 6 11v5l-2 2v1h16v-1l-2-2z";
    private static final String CHAT = "M20 2H4c-1.1 0-2 .9-2 2v18l4-4h14c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zm0 14H5.17L4 17.17V4h16v12z";

    private final VBox sidebar = new VBox(6);
    private final StackPane pages = new StackPane();   // area konten, menggantikan TabPane
    private Button activeButton;

    @Override
    public void start(Stage stage) {
        sidebar.setPadding(new Insets(24, 16, 16, 16));
        sidebar.setPrefWidth(230);
        sidebar.setMinWidth(230);
        sidebar.setStyle("-fx-background-color: #0B0B0C; -fx-background-radius: 26;");

        Label brand = new Label("◈  LABFLOW");
        brand.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        brand.setPadding(new Insets(0, 0, 16, 6));
        sidebar.getChildren().addAll(brand, groupLabel("MENU"));

        // Setiap halaman dibuat SEKALI, supaya isi form tidak ter-reset saat pindah menu.
        Node overview = new OverviewView();
        PraktikumView praktikum = new PraktikumView();

        Button overviewBtn = navButton("▦", "Overview", overview);
        navButton("▤", "Praktikum", praktikum);
        navButton("☑", "Checklist", new ChecklistView(praktikum.getDaftarPraktikum()));
        navButton("≣", "Laporan", CrudView.laporan());
        navButton("✦", "Eksperimen", CrudView.eksperimen());
        sidebar.getChildren().add(groupLabel("WORKSPACE"));
        Button jadwalBtn = navButton("◷", "Jadwal", CrudView.jadwal());
        navButton("✎", "Catatan", new CatatanView());

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        sidebar.getChildren().addAll(spacer, promo(jadwalBtn));

        pages.setStyle("-fx-background-color: rgba(255,255,255,0.55); -fx-background-radius: 26;");

        HBox topBar = topBar();
        BorderPane right = new BorderPane();
        right.setTop(topBar);
        BorderPane.setMargin(topBar, new Insets(0, 0, 14, 0));
        right.setCenter(pages);

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(14));
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #CFE2EC, #A9C0CE);");
        root.setLeft(sidebar);
        BorderPane.setMargin(sidebar, new Insets(0, 14, 0, 0));
        root.setCenter(right);

        open(overviewBtn, overview);   // halaman awal

        Scene scene = new Scene(root, 1280, 800);
        scene.getStylesheets().add(getClass().getResource("/labflow.css").toExternalForm());
        stage.setTitle("LabFlow");
        stage.setScene(scene);
        stage.show();
    }

    /** Tombol sidebar: klik -> tampilkan halaman dan tandai tombol aktif. */
    private Button navButton(String icon, String text, Node page) {
        Button b = new Button(icon + "   " + text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setAlignment(Pos.CENTER_LEFT);
        b.setStyle(NORMAL);
        b.setOnMouseEntered(e -> { if (b != activeButton) b.setStyle(HOVER); });
        b.setOnMouseExited(e -> { if (b != activeButton) b.setStyle(NORMAL); });
        b.setOnAction(e -> open(b, page));
        sidebar.getChildren().add(b);
        return b;
    }

    private void open(Button b, Node page) {
        if (activeButton != null) activeButton.setStyle(NORMAL);
        activeButton = b;
        b.setStyle(ACTIVE);
        pages.getChildren().setAll(page);
    }

    private VBox groupLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: #8A8D96; -fx-font-size: 11px; -fx-font-weight: bold;");
        Region line = new Region();
        line.setMinHeight(1);
        line.setPrefHeight(1);
        line.setStyle("-fx-background-color: #26272A;");
        VBox v = new VBox(8, l, line);
        v.setPadding(new Insets(14, 6, 8, 6));
        return v;
    }

    private VBox promo(Button target) {
        Label t = new Label("Semester Aktif");
        t.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");
        Label d = new Label("5 dari 8 praktikum selesai. Lihat jadwal terdekatmu.");
        d.setWrapText(true);
        d.setStyle("-fx-text-fill: #A1A4AD; -fx-font-size: 11px; -fx-text-alignment: center;");
        Button go = new Button("Lihat Jadwal");
        go.setStyle("-fx-background-color: linear-gradient(to right, #F59E0B, #F97316); -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-background-radius: 99; -fx-padding: 9 22; -fx-cursor: hand;");
        go.setOnAction(e -> target.fire());
        VBox v = new VBox(8, t, d, go);
        v.setAlignment(Pos.CENTER);
        v.setPadding(new Insets(18, 14, 16, 14));
        v.setStyle("-fx-background-color: linear-gradient(to bottom, #2B2B2E, #151517); -fx-background-radius: 20;");
        return v;
    }

    private HBox topBar() {
        Label av = new Label("S");
        av.setAlignment(Pos.CENTER);
        av.setStyle("-fx-background-color: #2563EB; -fx-background-radius: 99; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-min-width: 38; -fx-min-height: 38;");
        Label name = new Label("Mahasiswa");
        name.setStyle("-fx-text-fill: #111827; -fx-font-weight: bold; -fx-font-size: 13px;");
        Label role = new Label("Engineering Student");
        role.setStyle("-fx-text-fill: #9A9CA5; -fx-font-size: 11px;");
        HBox user = new HBox(10, av, new VBox(0, name, role));
        user.setAlignment(Pos.CENTER_LEFT);

        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMM", Locale.forLanguageTag("id-ID")));
        Label date = new Label(today + "  ⌄");
        date.setStyle("-fx-background-color: white; -fx-background-radius: 99; -fx-padding: 8 14;"
                + "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #111827;");

        TextField search = new TextField();
        search.setPromptText("Cari…");
        search.setPrefWidth(220);
        search.setStyle("-fx-background-color: white; -fx-background-radius: 99; -fx-padding: 8 16;");

        Region grow = new Region();
        HBox.setHgrow(grow, Priority.ALWAYS);

        HBox bar = new HBox(14, user, date, grow, search, iconButton(CHAT, null), iconButton(BELL, "3"));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(10, 16, 10, 16));
        bar.setStyle("-fx-background-color: #E3E6E8; -fx-background-radius: 22;");
        return bar;
    }

    private StackPane iconButton(String svg, String badge) {
        SVGPath p = new SVGPath();
        p.setContent(svg);
        p.setFill(Color.web("#111827"));
        p.setScaleX(0.7);
        p.setScaleY(0.7);
        StackPane s = new StackPane(p);
        s.setPrefSize(36, 36);
        s.setMinSize(36, 36);
        s.setMaxSize(36, 36);
        s.setStyle("-fx-background-color: white; -fx-background-radius: 99; -fx-cursor: hand;");
        if (badge != null) {
            Label b = new Label(badge);
            b.setStyle("-fx-background-color: #F97316; -fx-text-fill: white; -fx-font-size: 9px;"
                    + "-fx-font-weight: bold; -fx-background-radius: 99; -fx-padding: 1 5;");
            StackPane.setAlignment(b, Pos.TOP_RIGHT);
            s.getChildren().add(b);
        }
        return s;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
