/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject1;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class WorkHubApp extends Application {

    private WorkHub workHubUnila;
    private Stage primaryStage;
    private Scene sceneLogin;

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
            workHubUnila.tambahPenyewa(new Penyewa("ID-001", "Budi Santoso", "budi@email.com"));
            workHubUnila.tambahPenyewa(new Penyewa("ID-002", "Siti Aminah", "siti@email.com"));
            workHubUnila.tambahPenyewa(new Penyewa("ID-003", "Rizky Pratama", "rizky@email.com"));
        }

        sceneLogin = buatSceneLogin();

        primaryStage.setTitle("WorkHub Manager - Login Admin");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(430);
        primaryStage.setMinHeight(330);
        primaryStage.centerOnScreen();

        // Pemanfaatan WindowEvent & event.consume() saat tombol silang (X) diklik
        primaryStage.setOnCloseRequest(event -> {
            boolean tutup = DialogHelper.tampilkanKonfirmasi(
                    "Konfirmasi Keluar", "Simpan & Tutup Aplikasi",
                    "Apakah Anda ingin menyimpan data ke file dan menutup WorkHub Manager?");
            if (tutup) {
                workHubUnila.simpanDataKeFile();
            } else {
                event.consume(); // Membatalkan penutupan jendela
            }
        });

        primaryStage.show();
    }

    // Scene 1: Halaman Login (Java Programmatic)
    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(14);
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

            if (user.isEmpty() || pass.isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Kosong",
                        "Username dan Password wajib diisi!");
                return;
            }

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                bukaDashboardFXML(user);
                tfUsername.clear();
                pfPassword.clear();
            } else {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Login Gagal",
                        "Username atau Password salah! Gunakan 'admin' dan '1234'.");
            }
        };

        btnLogin.setOnAction(e -> aksiLogin.run());
        pfPassword.setOnAction(e -> aksiLogin.run());
        btnReset.setOnAction(e -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form dibersihkan.");
        });

        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC]: Form direset.");
            }
        });

        return scene;
    }

    // Memuat Scene 2 dari file DashboardView.fxml beserta Error Handling
    private void bukaDashboardFXML(String namaAdmin) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/mycompany/mavenproject1/DashboardView.fxml"));
            Parent rootDashboard = loader.load();

            DashboardController controller = loader.getController();
            controller.initData(workHubUnila, namaAdmin, this::kembaliKeLogin);

            Scene sceneDashboard = new Scene(rootDashboard, 960, 660);

            // Shortcut Ctrl + S untuk simpan data cepat dari mana saja
            sceneDashboard.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                    controller::handleSimpanData);

            primaryStage.setTitle("WorkHub Manager - Dashboard Utama (FXML)");
            primaryStage.setScene(sceneDashboard);
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(900);
            primaryStage.setMinHeight(620);
            primaryStage.centerOnScreen();

        } catch (IOException | NullPointerException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Memuat FXML",
                    "File DashboardView.fxml tidak ditemukan atau rusak.", e.getMessage());
            e.printStackTrace();
        }
    }

    private void kembaliKeLogin() {
        primaryStage.setTitle("WorkHub Manager - Login Admin");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(430);
        primaryStage.setMinHeight(330);
        primaryStage.setWidth(430);
        primaryStage.setHeight(330);
        primaryStage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}