package com.labflow;

import com.labflow.model.AkunStore;
import com.labflow.model.Praktikum;
import com.labflow.view.CatatanView;
import com.labflow.view.ChecklistView;
import com.labflow.view.CrudView;
import com.labflow.view.DmView;
import com.labflow.view.Inbox;
import com.labflow.view.JadwalView;
import com.labflow.view.Tema;
import com.labflow.view.PengirimanStore;
import com.labflow.view.PengirimanView;
import com.labflow.view.LoginView;
import com.labflow.view.OverviewView;
import com.labflow.view.PraktikumView;
import javafx.application.Application;
import javafx.collections.ObservableList;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.stage.Popup;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class Main extends Application {

    private static final String BASE =
            "-fx-font-size: 13px; -fx-padding: 11 14; -fx-background-radius: 14; -fx-cursor: hand;";
    private static final String NORMAL = "-fx-background-color: transparent; -fx-text-fill: #E4E5E7;" + BASE;
    private static final String HOVER  = "-fx-background-color: rgba(255,255,255,0.08); -fx-text-fill: white;" + BASE;
    private static final String ACTIVE = "-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold;" + BASE;

    private static final String BELL = "M12 22a2 2 0 0 0 2-2h-4a2 2 0 0 0 2 2zm6-6V11c0-3.07-1.63-5.64-4.5-6.32V4a1.5 1.5 0 0 0-3 0v.68C7.64 5.36 6 7.92 6 11v5l-2 2v1h16v-1l-2-2z";
    private static final String CHAT = "M20 2H4c-1.1 0-2 .9-2 2v18l4-4h14c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zm0 14H5.17L4 17.17V4h16v12z";
    private static final String LOGOUT = "M17 7l-1.41 1.41L18.17 11H8v2h10.17l-2.58 2.58L17 17l5-5zM4 5h8V3H4c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h8v-2H4V5z";
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("id-ID"));

    private final VBox sidebar = new VBox(6);
    private final StackPane pages = new StackPane();   // area konten, menggantikan TabPane
    private final Label bellBadge = new Label();       // angka di lonceng
    private final Popup deadlinePopup = new Popup();   // popup deadline terdekat
    private ObservableList<Praktikum> daftar;          // daftar praktikum (dipakai bersama)
    private final Label nameLabel = new Label();       // nama pengguna di top bar
    private final Label avatarLabel = new Label();
    private final Label promoInfo = new Label();       // teks di kartu "Semester Aktif"
    private final Label roleLabel = new Label();       // prodi dan universitas di top bar
    private final Label chatBadge = new Label();       // angka pesan belum dibaca
    private final Inbox inbox = new Inbox();
    private Button dmButton;                          // tombol DM di sidebar
    private final Popup inboxPopup = new Popup();      // popup DM terbaru
    private long lastInboxHide;
    private DmView dmView;
    private Stage stage;
    private StackPane appRoot;                        // dibuat sekali, dipakai ulang setiap login
    private Button activeButton;
    private long lastPopupHide;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        // Mulai dari halaman login; setelah berhasil baru masuk ke aplikasi.
        Scene scene = new Scene(new LoginView(nama -> showApp(stage, nama)), 1280, 800);
        scene.getStylesheets().add(getClass().getResource("/labflow.css").toExternalForm());
        stage.setTitle("LabFlow");
        stage.setScene(scene);
        stage.show();
    }

    private void showApp(Stage stage, AkunStore.Akun akun) {
        if (appRoot == null) appRoot = buildApp();   // dibuat sekali, jadi data tidak hilang saat keluar lalu masuk lagi
        nameLabel.setText(akun.nama());
        avatarLabel.setText(akun.nama().substring(0, 1).toUpperCase());
        boolean adaProfil = !akun.prodi().isBlank() || !akun.universitas().isBlank();
        roleLabel.setText(adaProfil ? akun.prodi() + " · " + akun.universitas() : "Mahasiswa");
        roleLabel.setTooltip(adaProfil ? new Tooltip("Fakultas: " + akun.fakultas()
                + "\nProgram Studi: " + akun.prodi()
                + "\nUniversitas: " + akun.universitas()) : null);
        stage.getScene().setRoot(appRoot);
    }

    /** Keluar: kembali ke halaman login. Data tetap ada selama aplikasi belum ditutup. */
    private void logout() {
        deadlinePopup.hide();
        inboxPopup.hide();
        stage.getScene().setRoot(new LoginView(nama -> showApp(stage, nama)));
    }

    private StackPane buildApp() {
        sidebar.setPadding(new Insets(24, 16, 16, 16));
        sidebar.setPrefWidth(230);
        sidebar.setMinWidth(230);
        sidebar.setStyle("-fx-background-color: #0B0B0C; -fx-background-radius: 26;");

        Label brand = new Label("◈  LABFLOW");
        brand.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        brand.setPadding(new Insets(0, 0, 16, 6));
        sidebar.getChildren().addAll(brand, groupLabel("MENU"));

        deadlinePopup.setAutoHide(true);
        deadlinePopup.setOnHidden(e -> lastPopupHide = System.currentTimeMillis());
        inboxPopup.setAutoHide(true);
        inboxPopup.setOnHidden(e -> lastInboxHide = System.currentTimeMillis());

        // Setiap halaman dibuat SEKALI, supaya isi form tidak ter-reset saat pindah menu.
        PraktikumView praktikum = new PraktikumView();
        daftar = praktikum.getDaftarPraktikum();
        PengirimanStore laporanStore = new PengirimanStore();      // alur laporan mahasiswa <-> asisten
        PengirimanStore tugasStore = new PengirimanStore();   // alur tugas pendahuluan mahasiswa <-> asisten
        ChecklistView checklist = new ChecklistView(daftar, tugasStore, laporanStore);
        Node overview = new OverviewView(daftar, checklist::tahapSelesai);

        Button overviewBtn = navButton("▦", "Overview", overview);
        navButton("▤", "Praktikum", praktikum);
        navButton("☑", "Checklist", checklist);
        navButton("≣", "Laporan",
                new PengirimanView("Laporan", "Laporan Praktikum", "laporan", daftar, laporanStore, getHostServices()));
        navButton("✦", "Tugas Pendahuluan",
                new PengirimanView("Tugas Pendahuluan", "Tugas Pendahuluan", "tugas-pendahuluan", daftar, tugasStore, getHostServices()));
        sidebar.getChildren().add(groupLabel("WORKSPACE"));
        Button jadwalBtn = navButton("◷", "Jadwal", new JadwalView());
        navButton("✎", "Catatan", new CatatanView(getHostServices()));
        dmView = new DmView(inbox, this::updateChatBadge);
        dmButton = navButton("✉", "DM", dmView);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        sidebar.getChildren().addAll(spacer, promo(jadwalBtn));


        HBox topBar = topBar();
        BorderPane right = new BorderPane();
        right.setTop(topBar);
        BorderPane.setMargin(topBar, new Insets(0, 0, 14, 0));
        right.setCenter(pages);

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(14));
        root.setLeft(sidebar);
        BorderPane.setMargin(sidebar, new Insets(0, 14, 0, 0));
        root.setCenter(right);

        open(overviewBtn, overview);   // halaman awal
        StackPane latar = new StackPane(root);
        latar.setStyle("-fx-background-color: " + Tema.LATAR + ";");   // latar abu-abu agak gelap
        return latar;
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
        updateBadge();   // status praktikum bisa berubah dari halaman lain
        updateChatBadge();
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
        Label d = promoInfo;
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

    // ---------- Top bar & lonceng deadline ----------

    private HBox topBar() {
        Label av = avatarLabel;
        av.setAlignment(Pos.CENTER);
        av.setStyle("-fx-background-color: #2563EB; -fx-background-radius: 99; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-min-width: 38; -fx-min-height: 38;");
        Label name = nameLabel;
        name.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 13px;");
        Label role = roleLabel;
        role.setStyle("-fx-text-fill: #C5C9D0; -fx-font-size: 11px;");
        StackPane keluar = iconButton(LOGOUT, null);
        Tooltip.install(keluar, new Tooltip("Keluar"));
        keluar.setOnMouseClicked(e -> logout());
        HBox user = new HBox(10, av, new VBox(0, name, role), keluar);
        user.setAlignment(Pos.CENTER_LEFT);

        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMM", Locale.forLanguageTag("id-ID")));
        Label date = new Label(today + "  ⌄");
        date.setStyle("-fx-background-color: " + Tema.PANEL_DALAM + "; -fx-background-radius: 99; -fx-padding: 8 14;"
                + "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");

        TextField search = new TextField();
        search.setPromptText("Cari…");
        search.setPrefWidth(220);
        search.setStyle("-fx-background-color: " + Tema.PANEL_DALAM + "; -fx-background-radius: 99;"
                + "-fx-padding: 8 16; -fx-text-fill: #FFFFFF; -fx-prompt-text-fill: #C5C9D0;");

        Region grow = new Region();
        HBox.setHgrow(grow, Priority.ALWAYS);

        StackPane chat = iconButton(CHAT, chatBadge);
        chat.setOnMouseClicked(e -> toggleInboxPopup(chat));   // ikon pesan -> popup DM terbaru
        StackPane bell = iconButton(BELL, bellBadge);
        bell.setOnMouseClicked(e -> toggleDeadlinePopup(bell));

        HBox bar = new HBox(14, user, date, grow, search, chat, bell);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(10, 16, 10, 16));
        bar.setStyle("-fx-background-color: " + Tema.PANEL + "; -fx-background-radius: 22;");
        return bar;
    }

    private StackPane iconButton(String svg, Label badge) {
        SVGPath p = new SVGPath();
        p.setContent(svg);
        p.setFill(Color.web("#FFFFFF"));
        p.setScaleX(0.7);
        p.setScaleY(0.7);
        StackPane s = new StackPane(p);
        s.setPrefSize(36, 36);
        s.setMinSize(36, 36);
        s.setMaxSize(36, 36);
        s.setStyle("-fx-background-color: " + Tema.PANEL_DALAM + "; -fx-background-radius: 99; -fx-cursor: hand;");
        if (badge != null) {
            badge.setStyle("-fx-background-color: #F97316; -fx-text-fill: white; -fx-font-size: 9px;"
                    + "-fx-font-weight: bold; -fx-background-radius: 99; -fx-padding: 1 5;");
            StackPane.setAlignment(badge, Pos.TOP_RIGHT);
            s.getChildren().add(badge);
        }
        return s;
    }

    /** Praktikum yang belum selesai, diurutkan dari tanggal terdekat. */
    private List<Praktikum> belumSelesai() {
        return daftar.stream()
                .filter(p -> p.getTanggal() != null && !"Selesai".equals(p.getStatus()))
                .sorted(Comparator.comparing(Praktikum::getTanggal))
                .collect(Collectors.toList());
    }

    private void updateBadge() {
        int n = belumSelesai().size();
        long selesai = daftar.stream().filter(p -> "Selesai".equals(p.getStatus())).count();
        promoInfo.setText(selesai + " dari " + daftar.size() + " praktikum selesai. Lihat jadwal terdekatmu.");
        bellBadge.setText(String.valueOf(n));
        bellBadge.setVisible(n > 0);
        bellBadge.setManaged(n > 0);
    }

    private void toggleDeadlinePopup(Node bell) {
        if (deadlinePopup.isShowing()) { deadlinePopup.hide(); return; }
        if (System.currentTimeMillis() - lastPopupHide < 250) return;   // klik yang sama yang baru menutup popup
        StackPane wrap = new StackPane(deadlineBox());
        wrap.setPadding(new Insets(14));                                // ruang untuk bayangan
        deadlinePopup.getContent().setAll(wrap);
        Bounds b = bell.localToScreen(bell.getBoundsInLocal());
        deadlinePopup.show(bell, b.getMaxX() - 334, b.getMaxY() - 4);
    }

    private VBox deadlineBox() {
        Label title = new Label("Deadline Terdekat");
        title.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 16px; -fx-font-weight: bold;");
        VBox box = new VBox(10, title);

        List<Praktikum> items = belumSelesai().stream().limit(5).collect(Collectors.toList());
        if (items.isEmpty()) {
            Label none = new Label("Tidak ada deadline terdekat.");
            none.setStyle("-fx-text-fill: #C5C9D0;");
            box.getChildren().add(none);
        }
        for (Praktikum p : items) {
            long d = ChronoUnit.DAYS.between(LocalDate.now(), p.getTanggal());
            String teks = d < 0 ? "Terlambat " + (-d) + " hari"
                    : d == 0 ? "Hari ini"
                    : d == 1 ? "Besok"
                    : d + " hari lagi";
            boolean mendesak = d <= 1;

            Label n = new Label(p.getNamaPraktikum());
            n.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 13px; -fx-font-weight: bold;");
            Label m = new Label(p.getMataKuliah() + " · " + p.getTanggal().format(FMT));
            m.setStyle("-fx-text-fill: #C5C9D0; -fx-font-size: 11px;");
            Label t = new Label(teks.toUpperCase());
            t.setStyle("-fx-background-color: " + (mendesak ? "#FFE9E9" : "#E8EEFF") + ";"
                    + "-fx-text-fill: " + (mendesak ? "#D32F2F" : "#2563EB") + ";"
                    + "-fx-font-size: 10px; -fx-font-weight: bold; -fx-background-radius: 99; -fx-padding: 5 12;");

            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            HBox row = new HBox(10, new VBox(1, n, m), sp, t);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(10, 12, 10, 12));
            row.setStyle("-fx-background-color: #5F646C; -fx-background-radius: 14;");
            box.getChildren().add(row);
        }

        box.setPadding(new Insets(16));
        box.setPrefWidth(320);
        box.setMinWidth(320);
        box.setMaxWidth(320);
        box.setStyle("-fx-background-color: #51565D; -fx-background-radius: 20;"
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 20, 0.1, 0, 6);");
        return box;
    }

    private void updateChatBadge() {
        int n = inbox.belumDibaca();
        chatBadge.setText(String.valueOf(n));
        chatBadge.setVisible(n > 0);
        chatBadge.setManaged(n > 0);
    }

    /** Ikon pesan: tampilkan DM terbaru; klik salah satu -> pindah ke menu DM dan buka percakapannya. */
    private void toggleInboxPopup(Node chat) {
        if (inboxPopup.isShowing()) { inboxPopup.hide(); return; }
        if (System.currentTimeMillis() - lastInboxHide < 250) return;
        StackPane wrap = new StackPane(dmView.panelTerbaru(
                k -> {
                    inboxPopup.hide();
                    dmButton.fire();            // pindah ke menu DM di sidebar
                    dmView.buka(k.nama());      // lalu buka percakapan kontak yang diklik
                },
                () -> { inboxPopup.hide(); dmButton.fire(); }));
        wrap.setPadding(new Insets(14));
        inboxPopup.getContent().setAll(wrap);
        Bounds b = chat.localToScreen(chat.getBoundsInLocal());
        inboxPopup.show(chat, b.getMaxX() - 354, b.getMaxY() - 4);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
