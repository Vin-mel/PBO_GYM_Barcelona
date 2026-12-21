package com.gymbarcelona;

import com.gymbarcelona.data.Database;
import com.gymbarcelona.model.Rows;
import com.gymbarcelona.model.SessionUser;
import com.gymbarcelona.service.GymService;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;
import java.util.function.Function;

/** JavaFX desktop starter untuk alur utama Gym Barcelona. */
public class MainApp extends Application {
    private final GymService service = new GymService();
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
    private Stage stage;
    private SessionUser currentUser;
    private BorderPane shell;
    private VBox pageHost;
    private Label pageTitle;

    @Override
    public void start(Stage primaryStage) throws Exception {
        Database.initialize();
        this.stage = primaryStage;
        stage.setTitle("Gym Barcelona");
        stage.setMinWidth(1100);
        stage.setMinHeight(720);
        showLogin();
        stage.show();
    }

    private void showLogin() {
        Label brand = new Label("GB");
        brand.getStyleClass().add("brand-mark");
        Label title = new Label("GYM BARCELONA");
        title.getStyleClass().add("brand-title");
        Label subtitle = new Label("Sistem Pengelolaan Keanggotaan");
        subtitle.getStyleClass().add("muted");

        TextField username = new TextField("owner");
        username.setPromptText("Username");
        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        Button login = new Button("Masuk");
        login.getStyleClass().add("primary-button");
        login.setMaxWidth(Double.MAX_VALUE);
        Label info = new Label("Demo: owner / owner123 atau kasir01 / kasir123");
        info.getStyleClass().add("muted-small");
        Label error = new Label();
        error.getStyleClass().add("error-text");

        login.setOnAction(event -> {
            try {
                currentUser = service.login(username.getText(), password.getText());
                showApplication();
            } catch (Exception ex) {
                error.setText(ex.getMessage());
            }
        });
        password.setOnAction(event -> login.fire());

        VBox card = new VBox(12, brand, title, subtitle, new Separator(), label("Username"), username,
                label("Password"), password, login, error, info);
        card.setPadding(new Insets(34));
        card.setMaxWidth(390);
        card.getStyleClass().add("login-card");
        StackPane root = new StackPane(card);
        root.getStyleClass().add("login-root");
        stage.setScene(createScene(root));
    }

    private void showApplication() {
        shell = new BorderPane();
        shell.getStyleClass().add("app-root");
        shell.setLeft(buildSidebar());

        VBox center = new VBox();
        HBox topbar = new HBox();
        topbar.getStyleClass().add("topbar");
        Label brand = new Label("Gym Barcelona");
        brand.getStyleClass().add("topbar-brand");
        Label section = new Label("Ringkasan");
        section.getStyleClass().add("muted");
        VBox heading = new VBox(2, brand, section);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label user = new Label(currentUser.username() + "  ·  " + currentUser.role());
        user.getStyleClass().add("user-pill");
        topbar.getChildren().addAll(heading, spacer, user);

        pageHost = new VBox();
        pageHost.setPadding(new Insets(26, 30, 30, 30));
        pageHost.setSpacing(16);
        ScrollPane scroll = new ScrollPane(pageHost);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("content-scroll");
        center.getChildren().addAll(topbar, scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        shell.setCenter(center);
        stage.setScene(createScene(shell));
        showDashboard();
    }

    private Node buildSidebar() {
        VBox side = new VBox(10);
        side.getStyleClass().add("sidebar");
        side.setPrefWidth(220);
        Label mark = new Label("GB");
        mark.getStyleClass().add("brand-mark");
        Label brand = new Label("GYM\nBARCELONA");
        brand.getStyleClass().add("sidebar-brand");
        HBox logo = new HBox(12, mark, brand);
        logo.setAlignment(Pos.CENTER_LEFT);
        logo.setPadding(new Insets(10, 4, 28, 4));
        Label menuLabel = new Label("MENU UTAMA");
        menuLabel.getStyleClass().add("sidebar-caption");
        side.getChildren().addAll(logo, menuLabel,
                navButton("▦   Ringkasan", this::showDashboard),
                navButton("♙   Keanggotaan", this::showMembers),
                navButton("▤   Pembayaran", this::showPayments),
                navButton("◷   Kunjungan", this::showVisits));
        if (currentUser.isOwner()) {
            side.getChildren().addAll(navButton("◇   Tarif Keanggotaan", this::showTariffs),
                    navButton("♧   Kelola Akun", this::showAccounts));
        }
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        Button logout = new Button("⇥   Keluar");
        logout.getStyleClass().add("logout-button");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setOnAction(event -> {
            currentUser = null;
            showLogin();
        });
        side.getChildren().addAll(spacer, new Separator(), logout);
        side.setPadding(new Insets(18, 12, 18, 12));
        return side;
    }

    private Button navButton(String text, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add("nav-button");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setOnAction(event -> action.run());
        return button;
    }

    private void setPage(String title, Node content) {
        pageHost.getChildren().clear();
        pageTitle = new Label(title);
        pageTitle.getStyleClass().add("page-title");
        pageHost.getChildren().addAll(pageTitle, content);
    }

    private void showDashboard() {
        try {
            Rows.DashboardStats stats = service.dashboardStats(LocalDate.now());
            HBox cards = new HBox(14,
                    statCard("Anggota aktif", String.valueOf(stats.totalAnggotaAktif()), "Data keanggotaan"),
                    statCard("Keanggotaan berakhir", String.valueOf(stats.keanggotaanBerakhir()), "Perlu diperpanjang"),
                    statCard("Kunjungan hari ini", String.valueOf(stats.kunjunganHariIni()), "Check-in anggota dan harian"),
                    statCard("Pendapatan hari ini", rupiah.format(stats.pendapatanHariIni()), "Semua transaksi"));
            cards.getChildren().forEach(node -> HBox.setHgrow(node, Priority.ALWAYS));
            VBox panel = panel("Informasi sistem", new Label("Gunakan menu di sebelah kiri untuk mengelola anggota, pembayaran, tarif, akun, dan kunjungan."));
            setPage("Ringkasan", new VBox(18, cards, panel));
        } catch (Exception ex) { showError(ex); }
    }

    private Node statCard(String title, String value, String note) {
        Label t = new Label(title); t.getStyleClass().add("muted");
        Label v = new Label(value); v.getStyleClass().add("stat-value");
        Label n = new Label(note); n.getStyleClass().add("muted-small");
        VBox card = new VBox(10, t, v, n); card.getStyleClass().add("surface-card");
        card.setPadding(new Insets(18)); card.setMinWidth(170);
        return card;
    }

    private void showMembers() {
        try {
            TextField name = new TextField(); name.setPromptText("Nama anggota");
            ComboBox<String> category = new ComboBox<>(FXCollections.observableArrayList("LAKI_LAKI", "PEREMPUAN", "SEMUA"));
            category.setPromptText("Kategori anggota"); category.setValue("SEMUA");
            DatePicker joinDate = new DatePicker(LocalDate.now());
            Button register = primaryButton("Simpan anggota");
            Button extend = new Button("Perpanjang anggota terpilih");
            Label status = new Label("Registrasi otomatis memilih tarif bulanan aktif dan mencatat pembayaran pertama.");
            status.getStyleClass().add("muted-small");

            GridPane form = new GridPane(); form.setHgap(10); form.setVgap(8);
            form.add(label("Nama anggota"), 0, 0); form.add(name, 0, 1);
            form.add(label("Kategori"), 1, 0); form.add(category, 1, 1);
            form.add(label("Tanggal masuk"), 2, 0); form.add(joinDate, 2, 1);
            form.add(register, 3, 1);
            ColumnConstraints c1 = new ColumnConstraints(); c1.setHgrow(Priority.ALWAYS);
            ColumnConstraints c2 = new ColumnConstraints(); c2.setHgrow(Priority.ALWAYS);
            ColumnConstraints c3 = new ColumnConstraints(); c3.setHgrow(Priority.ALWAYS);
            form.getColumnConstraints().addAll(c1, c2, c3, new ColumnConstraints());

            TableView<Rows.Member> table = new TableView<>();
            table.getColumns().addAll(
                    column("ID Anggota", r -> r.code()), column("Nama", r -> r.name()),
                    column("Kategori", r -> r.category()), column("Tanggal masuk", r -> r.joined().toString()),
                    column("Tanggal berakhir", r -> r.expires().toString()), column("Status", r -> r.status()));
            table.setItems(FXCollections.observableArrayList(service.listMembers()));
            register.setOnAction(event -> {
                try {
                    int id = service.registerMember(name.getText(), category.getValue(), joinDate.getValue(), currentUser);
                    showInfo("Anggota berhasil didaftarkan. ID: " + GymService.formatCode("AG", id));
                    showMembers();
                } catch (Exception ex) { showError(ex); }
            });
            extend.setOnAction(event -> {
                Rows.Member selected = table.getSelectionModel().getSelectedItem();
                if (selected == null) { showInfo("Pilih anggota yang akan diperpanjang."); return; }
                try {
                    service.extendMembership(selected.id(), LocalDate.now(), currentUser);
                    showInfo("Keanggotaan " + selected.code() + " berhasil diperpanjang satu bulan.");
                    showMembers();
                } catch (Exception ex) { showError(ex); }
            });
            VBox top = panel("Registrasi anggota baru", new VBox(10, form, status));
            VBox list = panel("Daftar anggota", new VBox(10, extend, table));
            VBox.setVgrow(table, Priority.ALWAYS);
            setPage("Keanggotaan", new VBox(14, top, list));
            VBox.setVgrow(list, Priority.ALWAYS);
        } catch (Exception ex) { showError(ex); }
    }

    private void showPayments() {
        try {
            TextField visitorName = new TextField(); visitorName.setPromptText("Nama pengunjung harian");
            Button record = primaryButton("Simpan pembayaran harian");
            Label hint = new Label("Transaksi harian membuat pembayaran tanpa ID keanggotaan, lalu mencatat kunjungan secara otomatis.");
            hint.getStyleClass().add("muted-small");
            TableView<Rows.Payment> table = new TableView<>();
            table.getColumns().addAll(
                    column("ID Bayar", r -> r.code()), column("Pembayar", r -> r.payer()),
                    column("Jenis", r -> r.type()), column("ID Anggota", r -> r.memberCode()),
                    column("ID Tarif", r -> r.tariffCode()), column("Nominal", r -> rupiah.format(r.amount())),
                    column("Tanggal", r -> r.paidAt().toString()), column("Pencatat", r -> r.cashier()));
            table.setItems(FXCollections.observableArrayList(service.listPayments()));
            record.setOnAction(event -> {
                try {
                    int id = service.recordDailyVisitor(visitorName.getText(), LocalDate.now(), currentUser);
                    showInfo("Pembayaran harian berhasil disimpan. ID: " + GymService.formatCode("PY", id));
                    showPayments();
                } catch (Exception ex) { showError(ex); }
            });
            HBox form = new HBox(10, visitorName, record); form.setAlignment(Pos.CENTER_LEFT);
            HBox.setHgrow(visitorName, Priority.ALWAYS);
            VBox entry = panel("Catat kunjungan harian", new VBox(10, form, hint));
            VBox history = panel("Riwayat pembayaran", table);
            VBox.setVgrow(table, Priority.ALWAYS);
            VBox.setVgrow(history, Priority.ALWAYS);
            setPage("Pembayaran", new VBox(14, entry, history));
        } catch (Exception ex) { showError(ex); }
    }

    private void showVisits() {
        try {
            TextField memberId = new TextField(); memberId.setPromptText("Masukkan ID anggota (angka)");
            Button checkIn = primaryButton("Catat check-in anggota");
            Label hint = new Label("Masukkan kode anggota seperti AG-00001 atau ID angka. Check-in tidak membuat pembayaran baru.");
            hint.getStyleClass().add("muted-small");
            TableView<Rows.Visit> table = new TableView<>();
            table.getColumns().addAll(column("ID Kunjungan", r -> r.code()),
                    column("Nama pengunjung", r -> r.visitor()), column("Jenis", r -> r.type()),
                    column("Tanggal", r -> r.visitedAt().toString()), column("Dicatat oleh", r -> r.recordedBy()));
            table.setItems(FXCollections.observableArrayList(service.listVisits()));
            checkIn.setOnAction(event -> {
                try {
                    int id = parseEntityId(memberId.getText(), "AG");
                    service.checkInMember(id, LocalDate.now(), currentUser);
                    showInfo("Check-in anggota berhasil dicatat.");
                    showVisits();
                } catch (Exception ex) { showError(ex); }
            });
            HBox form = new HBox(10, memberId, checkIn); form.setAlignment(Pos.CENTER_LEFT);
            VBox entry = panel("Check-in anggota bulanan", new VBox(10, form, hint));
            VBox list = panel("Riwayat kunjungan", table);
            VBox.setVgrow(table, Priority.ALWAYS); VBox.setVgrow(list, Priority.ALWAYS);
            setPage("Kunjungan", new VBox(14, entry, list));
        } catch (Exception ex) { showError(ex); }
    }

    private void showTariffs() {
        if (!currentUser.isOwner()) { showInfo("Hanya Owner yang dapat mengelola tarif."); return; }
        try {
            ComboBox<String> type = new ComboBox<>(FXCollections.observableArrayList("Harian", "Bulanan"));
            type.setValue("Bulanan");
            ComboBox<String> category = new ComboBox<>(FXCollections.observableArrayList("LAKI_LAKI", "PEREMPUAN", "SEMUA"));
            category.setValue("SEMUA");
            TextField amount = new TextField(); amount.setPromptText("Contoh: 175000");
            Button save = primaryButton("Simpan tarif");
            TableView<Rows.Tariff> table = new TableView<>();
            table.getColumns().addAll(column("ID Tarif", r -> r.code()), column("Jenis", r -> r.type()),
                    column("Kategori", r -> r.category()), column("Nominal", r -> rupiah.format(r.amount())),
                    column("Status", r -> r.active() ? "Aktif" : "Nonaktif"));
            table.setItems(FXCollections.observableArrayList(service.listTariffs()));
            save.setOnAction(event -> {
                try {
                    BigDecimal value = new BigDecimal(amount.getText().trim().replace(",", "."));
                    boolean daily = "Harian".equals(type.getValue());
                    int id = service.createTariff(currentUser, daily, !daily, category.getValue(), value);
                    showInfo("Tarif berhasil disimpan: " + GymService.formatCode("TR", id)
                            + ". Tarif aktif sebelumnya pada kombinasi yang sama dinonaktifkan.");
                    showTariffs();
                } catch (Exception ex) { showError(ex); }
            });
            GridPane form = new GridPane(); form.setHgap(10); form.setVgap(8);
            form.add(label("Jenis tarif"), 0, 0); form.add(type, 0, 1);
            form.add(label("Kategori anggota"), 1, 0); form.add(category, 1, 1);
            form.add(label("Nominal (Rp)"), 2, 0); form.add(amount, 2, 1); form.add(save, 3, 1);
            VBox entry = panel("Tambah / ubah tarif", form);
            VBox list = panel("Daftar tarif", table); VBox.setVgrow(table, Priority.ALWAYS); VBox.setVgrow(list, Priority.ALWAYS);
            setPage("Tarif Keanggotaan", new VBox(14, entry, list));
        } catch (Exception ex) { showError(ex); }
    }

    private void showAccounts() {
        if (!currentUser.isOwner()) { showInfo("Hanya Owner yang dapat mengelola akun."); return; }
        try {
            TextField username = new TextField(); username.setPromptText("Username");
            PasswordField password = new PasswordField(); password.setPromptText("Password min. 6 karakter");
            ComboBox<String> role = new ComboBox<>(FXCollections.observableArrayList("KASIR", "OWNER")); role.setValue("KASIR");
            Button add = primaryButton("Tambah akun");
            TableView<Rows.Account> table = new TableView<>();
            table.getColumns().addAll(column("ID Pengguna", r -> r.code()), column("Username", r -> r.username()),
                    column("Peran", r -> r.role()), column("Status", r -> r.active() ? "Aktif" : "Nonaktif"));
            table.setItems(FXCollections.observableArrayList(service.listAccounts()));
            add.setOnAction(event -> {
                try {
                    service.createAccount(currentUser, username.getText(), password.getText(), role.getValue());
                    showInfo("Akun berhasil dibuat."); showAccounts();
                } catch (Exception ex) { showError(ex); }
            });
            Button toggle = new Button("Aktifkan / nonaktifkan akun terpilih");
            toggle.setOnAction(event -> {
                Rows.Account selected = table.getSelectionModel().getSelectedItem();
                if (selected == null) { showInfo("Pilih akun terlebih dahulu."); return; }
                try { service.setAccountActive(currentUser, selected.id(), !selected.active()); showAccounts(); }
                catch (Exception ex) { showError(ex); }
            });
            GridPane form = new GridPane(); form.setHgap(10); form.setVgap(8);
            form.add(label("Username"), 0, 0); form.add(username, 0, 1);
            form.add(label("Password"), 1, 0); form.add(password, 1, 1);
            form.add(label("Peran"), 2, 0); form.add(role, 2, 1); form.add(add, 3, 1);
            VBox entry = panel("Buat akun pengguna", form);
            VBox list = panel("Daftar akun", new VBox(10, toggle, table)); VBox.setVgrow(table, Priority.ALWAYS); VBox.setVgrow(list, Priority.ALWAYS);
            setPage("Kelola Akun", new VBox(14, entry, list));
        } catch (Exception ex) { showError(ex); }
    }

    private VBox panel(String title, Node content) {
        Label heading = new Label(title); heading.getStyleClass().add("panel-title");
        VBox box = new VBox(12, heading, content); box.getStyleClass().add("surface-card");
        box.setPadding(new Insets(18)); return box;
    }

    private Label label(String text) {
        Label label = new Label(text); label.getStyleClass().add("field-label"); return label;
    }

    private Button primaryButton(String text) {
        Button button = new Button(text); button.getStyleClass().add("primary-button"); return button;
    }

    private <T> TableColumn<T, String> column(String title, Function<T, String> value) {
        TableColumn<T, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(value.apply(cell.getValue())));
        column.setPrefWidth(140);
        return column;
    }

    private Scene createScene(Node root) {
        Scene scene = new Scene((javafx.scene.Parent) root, 1440, 900);
        var css = getClass().getResource("/com/gymbarcelona/app.css");
        if (css != null) scene.getStylesheets().add(css.toExternalForm());
        return scene;
    }


    private int parseEntityId(String value, String prefix) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("ID wajib diisi.");
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        String expectedPrefix = prefix.toUpperCase(Locale.ROOT) + "-";
        if (normalized.startsWith(expectedPrefix)) normalized = normalized.substring(expectedPrefix.length());
        return Integer.parseInt(normalized);
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.setHeaderText(null); alert.showAndWait();
    }

    private void showError(Exception ex) {
        Alert alert = new Alert(Alert.AlertType.ERROR, ex.getMessage() == null ? "Terjadi kesalahan." : ex.getMessage(), ButtonType.OK);
        alert.setHeaderText("Operasi gagal"); alert.showAndWait();
    }

    public static void main(String[] args) { launch(args); }
}
