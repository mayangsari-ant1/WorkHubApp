/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject1;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class WorkHubApp extends Application {

    private WorkHub workHubUnila;
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private Label lblPetugasAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarRuangan;
    private TextField tfCari;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        // Muat data dari file .dat (Deserialization)
        workHubUnila = new WorkHub("WorkHub Smart Manager");
        workHubUnila.bukaWorkHub();
        if (!workHubUnila.muatDataDariFile()) {
            try {
                workHubUnila.tambahRuangan(new PrivateOffice("Suite Executive A", "PO-01", 120000, 4));
                workHubUnila.tambahRuangan(new PrivateOffice("Startup Pod B", "PO-02", 200000, 8));
                workHubUnila.tambahRuangan(new MeetingRoom("Boardroom Alpha", "MR-01", 150000, 12));
                workHubUnila.tambahRuangan(new MeetingRoom("Auditorium Mini", "MR-02", 350000, 30));
                workHubUnila.tambahRuangan(new EventSpace("Grand Hall WorkHub", "ES-01", 750000, true));
            } catch (Exception e) {
                System.out.println("Error inisialisasi: " + e.getMessage());
            }
            workHubUnila.tambahPenyewa(new Penyewa("ID-001", "Budi Santoso"));
            workHubUnila.tambahPenyewa(new Penyewa("ID-002", "Siti Aminah"));
            workHubUnila.tambahPenyewa(new Penyewa("ID-003", "Rizky Pratama"));
        }

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        // Pengaturan Stage utama
        primaryStage.setTitle("WorkHub Manager - Login Admin");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(430);
        primaryStage.setMinHeight(330);
        primaryStage.centerOnScreen();

        // Auto-save saat aplikasi ditutup
        primaryStage.setOnCloseRequest(event -> workHubUnila.simpanDataKeFile());
        primaryStage.show();
    }

    // Scene 1: Halaman Login (VBox, GridPane, HBox)
    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        Label lblJudul = new Label("WORKHUB SMART MANAGER");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");
        Label lblSubjudul = new Label("Login admin (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Username...");
        tfUsername.setPrefWidth(210);

        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(new Label("Username:"), 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(new Label("Password:"), 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tekan Enter untuk masuk, atau ESC untuk reset.");
        lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 430, 310);

        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                lblPetugasAktif.setText("Admin: " + user);
                perbaruiTampilanRuangan();
                lblStatusBar.setText("Berhasil login sebagai " + user + ".");

                // Perpindahan ke Scene Dashboard
                primaryStage.setTitle("WorkHub Manager - Dashboard Utama");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(860);
                primaryStage.setMinHeight(560);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan 'admin' dan '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
            }
        };

        // ActionEvent (klik tombol & Enter)
        btnLogin.setOnAction(e -> aksiLogin.run());
        pfPassword.setOnAction(e -> aksiLogin.run());
        btnReset.setOnAction(e -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form dibersihkan.");
        });

        // MouseEvent (efek hover)
        btnLogin.setOnMouseEntered(e -> btnLogin.setStyle("-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(e -> btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;"));

        // KeyEvent (shortcut ESC)
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC]: Form direset.");
            }
        });

        return scene;
    }

    // Scene 2: Dashboard Utama (BorderPane, HBox, VBox, GridPane)
    private Scene buatSceneDashboard() {
        BorderPane rootDashboard = new BorderPane();

        // Top: Navbar (HBox)
        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #1f3a5f;");

        Label lblAppTitle = new Label("WORKHUB CO-WORKING SPACE - DASHBOARD");
        lblAppTitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblPetugasAktif = new Label("Admin: -");
        lblPetugasAktif.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblPetugasAktif, btnLogout);
        rootDashboard.setTop(navbar);

        // Left: Sidebar (VBox)
        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #e9eef5; -fx-border-color: #cbd5e1; -fx-border-width: 0 1 0 0;");

        Label lblMenu = new Label("PANEL KONTROL");
        lblMenu.setStyle("-fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        lblStatistik = new Label();
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");

        Button btnSimpanFile = new Button("Simpan Data (.dat)");
        btnSimpanFile.setMaxWidth(Double.MAX_VALUE);

        Button btnRefresh = new Button("Muat Ulang Daftar");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);

        Label lblHintMouse = new Label("Tip: Double-click daftar ruangan untuk refresh.");
        lblHintMouse.setWrapText(true);
        lblHintMouse.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        sidebar.getChildren().addAll(lblMenu, lblStatistik, btnSimpanFile, btnRefresh, lblHintMouse);
        rootDashboard.setLeft(sidebar);

        // Center: Form & Daftar Ruangan (VBox + GridPane)
        VBox kontenUtama = new VBox(15);
        kontenUtama.setPadding(new Insets(20));
        kontenUtama.setStyle("-fx-background-color: #ffffff;");

        Label lblFormHeader = new Label("Tambah Ruang Kerja Baru");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        GridPane gridRuang = new GridPane();
        gridRuang.setHgap(10);
        gridRuang.setVgap(8);

        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Private Office", "Meeting Room", "Event Space");
        cbJenis.setValue("Private Office");
        cbJenis.setPrefWidth(230);

        TextField tfNama = new TextField();
        tfNama.setPromptText("Contoh: Suite Executive C");
        tfNama.setPrefWidth(230);

        TextField tfKode = new TextField();
        tfKode.setPromptText("Contoh: PO-03");

        TextField tfHarga = new TextField();
        tfHarga.setPromptText("Contoh: 180000");

        Label lblKhusus = new Label("Jumlah Meja:");
        TextField tfKhusus = new TextField();
        tfKhusus.setPromptText("Contoh: 6");

        Button btnTambah = new Button("Tambah Ruangan");
        btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");

        gridRuang.add(new Label("Tipe Ruangan:"), 0, 0);
        gridRuang.add(cbJenis, 1, 0);
        gridRuang.add(new Label("Nama Ruangan:"), 0, 1);
        gridRuang.add(tfNama, 1, 1);
        gridRuang.add(new Label("Kode Ruang:"), 0, 2);
        gridRuang.add(tfKode, 1, 2);
        gridRuang.add(new Label("Harga Sewa/Jam:"), 0, 3);
        gridRuang.add(tfHarga, 1, 3);
        gridRuang.add(lblKhusus, 0, 4);
        gridRuang.add(tfKhusus, 1, 4);
        gridRuang.add(btnTambah, 1, 5);

        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Ketik nama ruangan (Live Search)...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari Ruangan:"), tfCari);

        taDaftarRuangan = new TextArea();
        taDaftarRuangan.setEditable(false);
        taDaftarRuangan.setPrefRowCount(8);
        taDaftarRuangan.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taDaftarRuangan, Priority.ALWAYS);

        kontenUtama.getChildren().addAll(lblFormHeader, gridRuang, barCari, taDaftarRuangan);
        rootDashboard.setCenter(kontenUtama);

        // Bottom: Status Bar (HBox)
        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; -fx-border-width: 1 0 0 0;");
        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        // Event: Ubah input khusus sesuai pilihan ComboBox
        cbJenis.setOnAction(e -> {
            String jenis = cbJenis.getValue();
            if ("Private Office".equals(jenis)) {
                lblKhusus.setText("Jumlah Meja:");
                tfKhusus.setPromptText("Contoh: 6");
            } else if ("Meeting Room".equals(jenis)) {
                lblKhusus.setText("Kapasitas Orang:");
                tfKhusus.setPromptText("Contoh: 15");
            } else {
                lblKhusus.setText("Ada Sound System:");
                tfKhusus.setPromptText("true / false");
            }
        });

        // Event: Tambah ruangan baru
        btnTambah.setOnAction(e -> {
            try {
                String jenis = cbJenis.getValue();
                String nama = tfNama.getText().trim();
                String kode = tfKode.getText().trim();
                double harga = Double.parseDouble(tfHarga.getText().trim());

                if (nama.isEmpty() || kode.isEmpty() || tfKhusus.getText().trim().isEmpty()) {
                    lblStatusBar.setText("Gagal: Semua kolom wajib diisi!");
                    return;
                }

                if ("Private Office".equals(jenis)) {
                    workHubUnila.tambahRuangan(new PrivateOffice(nama, kode, harga, Integer.parseInt(tfKhusus.getText().trim())));
                } else if ("Meeting Room".equals(jenis)) {
                    workHubUnila.tambahRuangan(new MeetingRoom(nama, kode, harga, Integer.parseInt(tfKhusus.getText().trim())));
                } else {
                    workHubUnila.tambahRuangan(new EventSpace(nama, kode, harga, Boolean.parseBoolean(tfKhusus.getText().trim())));
                }

                tfNama.clear();
                tfKode.clear();
                tfHarga.clear();
                tfKhusus.clear();
                perbaruiTampilanRuangan();
                lblStatusBar.setText("Sukses: Ruangan \"" + nama + "\" ditambahkan.");
            } catch (NumberFormatException ex) {
                lblStatusBar.setText("Error: Format angka tidak valid!");
            } catch (Exception ex) {
                lblStatusBar.setText("Error: " + ex.getMessage());
            }
        });

        // Event: Simpan data & Refresh
        btnSimpanFile.setOnAction(e -> {
            workHubUnila.simpanDataKeFile();
            lblStatusBar.setText("Data disimpan ke data_workhub.dat.");
        });

        btnRefresh.setOnAction(e -> {
            tfCari.clear();
            perbaruiTampilanRuangan();
            lblStatusBar.setText("Daftar ruangan dimuat ulang.");
        });

        // Event: Logout ke Scene Login
        btnLogout.setOnAction(e -> {
            workHubUnila.simpanDataKeFile();
            primaryStage.setTitle("WorkHub Manager - Login Admin");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(430);
            primaryStage.setMinHeight(330);
            primaryStage.setWidth(430);
            primaryStage.setHeight(330);
            primaryStage.centerOnScreen();
        });

        // KeyEvent: Live Search
        tfCari.setOnKeyReleased(e -> {
            String kataKunci = tfCari.getText();
            taDaftarRuangan.setText(workHubUnila.cariRuanganLiveTeks(kataKunci));
            lblStatusBar.setText("Filter aktif: \"" + kataKunci + "\"");
        });

        // MouseEvent: Hover & Double-Click
        btnTambah.setOnMouseEntered(e -> btnTambah.setStyle("-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnTambah.setOnMouseExited(e -> btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;"));

        taDaftarRuangan.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanRuangan();
                lblStatusBar.setText("Double-click: Daftar disegarkan.");
            }
        });

        return new Scene(rootDashboard, 880, 580);
    }

    private void perbaruiTampilanRuangan() {
        taDaftarRuangan.setText(workHubUnila.getSemuaRuanganTeks());
        lblStatistik.setText(
            "Sistem : " + workHubUnila.getNamaWorkHub() + "\n"
            + "Total Ruangan : " + workHubUnila.getJumlahRuangan() + "\n"
            + "Total Penyewa : " + workHubUnila.getJumlahPenyewa()
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}