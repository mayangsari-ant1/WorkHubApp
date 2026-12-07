package com.mycompany.mavenproject1;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

public class DashboardController {

    // Header
    @FXML private Label lblJudulWorkHub;
    @FXML private Label lblPetugasAktif;
    @FXML private Button btnUbahNamaWorkHub;
    @FXML private Button btnSimpanData;
    @FXML private Button btnLogout;

    // Tab 1: Manajemen Ruangan
    @FXML private ToggleGroup tgJenisRuang;
    @FXML private RadioButton rbPrivateOffice;
    @FXML private RadioButton rbMeetingRoom;
    @FXML private RadioButton rbEventSpace;

    @FXML private TextField tfNamaRuang;
    @FXML private Label lblErrorNamaRuang;
    @FXML private TextField tfKodeRuang;
    @FXML private Label lblErrorKodeRuang;
    @FXML private ComboBox<String> cbKategori;
    @FXML private Label lblErrorKategori;
    @FXML private TextField tfHarga;
    @FXML private Label lblErrorHarga;
    @FXML private DatePicker dpTanggalTerdaftar;
    @FXML private Label lblErrorTanggal;
    @FXML private Label lblKhusus;
    @FXML private TextField tfKhusus;
    @FXML private Label lblErrorKhusus;
    @FXML private TextArea taFasilitas;
    @FXML private CheckBox chkTersedia;
    @FXML private Button btnTambahRuang;
    @FXML private Button btnResetRuang;

    @FXML private TextField tfCariRuang;
    @FXML private Button btnCariExact;
    @FXML private ListView<RuangKerja> lvRuangan;
    @FXML private Button btnBeriRating;
    @FXML private Button btnHapusRuang;

    // Tab 2: Manajemen Penyewa
    @FXML private TextField tfIdPenyewa;
    @FXML private Label lblErrorIdPenyewa;
    @FXML private TextField tfNamaPenyewa;
    @FXML private Label lblErrorNamaPenyewa;
    @FXML private TextField tfEmailPenyewa;
    @FXML private Label lblErrorEmailPenyewa;
    @FXML private CheckBox chkSetujuAturan;
    @FXML private Label lblErrorSetuju;
    @FXML private Button btnDaftarPenyewa;
    @FXML private Button btnResetPenyewa;
    @FXML private ListView<String> lvPenyewa;

    // Tab 3: Transaksi & Log
    @FXML private TextField tfIdSewa;
    @FXML private ComboBox<RuangKerja> cbPilihRuangan;
    @FXML private TextField tfDurasiJam;
    @FXML private DatePicker dpTanggalSewa;
    @FXML private Button btnProsesSewa;
    @FXML private Button btnMuatLog;
    @FXML private TextArea taLogTransaksi;

    // Status Bar
    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    private WorkHub hub;
    private Runnable aksiLogout;
    private final ObservableList<RuangKerja> dataRuangan = FXCollections.observableArrayList();
    private final ObservableList<String> dataPenyewa = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        cbKategori.setItems(FXCollections.observableArrayList("Reguler", "Eksekutif", "VIP", "Kreatif"));
        cbKategori.getSelectionModel().selectFirst();
        dpTanggalTerdaftar.setValue(LocalDate.now());
        dpTanggalSewa.setValue(LocalDate.now());

        lvRuangan.setItems(dataRuangan);
        cbPilihRuangan.setItems(dataRuangan);
        lvPenyewa.setItems(dataPenyewa);

        lvRuangan.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(RuangKerja item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : item.getInfoTeks() + " [" + item.getKategori() + "]");
            }
        });

        cbPilihRuangan.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(RuangKerja item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : item.getInfoTeks());
            }
        });
        cbPilihRuangan.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(RuangKerja item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : item.getInfoTeks());
            }
        });
    }

    // Dipanggil oleh WorkHubApp: controller.initData(workHubUnila, namaAdmin, this::kembaliKeLogin);
    public void initData(WorkHub hub, String namaAdmin, Runnable aksiLogout) {
        this.hub = hub;
        this.aksiLogout = aksiLogout;

        if (lblJudulWorkHub != null && hub != null) {
            lblJudulWorkHub.setText(hub.getNamaWorkHub().toUpperCase());
        }
        if (lblPetugasAktif != null) {
            lblPetugasAktif.setText("Admin: " + namaAdmin);
        }
        refreshSemuaData();
        handleMuatLog(null);
    }

    private void refreshSemuaData() {
        if (hub == null) return;
        dataRuangan.setAll(hub.getDaftarRuangan());
        dataPenyewa.clear();
        for (Penyewa p : hub.getDaftarPenyewa()) {
            dataPenyewa.add(p.getIdPenyewa() + " - " + p.getNamaPenyewa() + " (" + p.getEmail() + ")");
        }
        updateStatistik();
    }

    private void updateStatistik() {
        if (lblStatistik != null && hub != null) {
            lblStatistik.setText("Ruangan: " + hub.getJumlahRuangan()
                    + " | Penyewa: " + hub.getJumlahPenyewa());
        }
    }

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        if (rbPrivateOffice.isSelected()) {
            lblKhusus.setText("Jumlah Meja:");
            tfKhusus.setPromptText("Contoh: 6");
        } else if (rbMeetingRoom.isSelected()) {
            lblKhusus.setText("Kapasitas Orang:");
            tfKhusus.setPromptText("Contoh: 12");
        } else if (rbEventSpace.isSelected()) {
            lblKhusus.setText("Panggung Utama (true/false):");
            tfKhusus.setPromptText("Contoh: true");
        }
    }

    @FXML
    private void handleKeyFormRuang(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            tambahRuanganBaru();
        }
    }

    @FXML
    private void handleAksiRuang(ActionEvent event) {
        if (event.getSource() == btnTambahRuang) {
            tambahRuanganBaru();
        } else if (event.getSource() == btnResetRuang) {
            resetFormRuang();
            lblStatusBar.setText("Form ruangan direset.");
        }
    }

    private void tambahRuanganBaru() {
        bersihkanErrorRuang();
        boolean valid = true;

        String nama = tfNamaRuang.getText().trim();
        String kode = tfKodeRuang.getText().trim().toUpperCase();
        String kategori = cbKategori.getValue();
        String hargaStr = tfHarga.getText().trim();
        LocalDate tgl = dpTanggalTerdaftar.getValue();
        String khususStr = tfKhusus.getText().trim();

        if (nama.length() < 3) {
            lblErrorNamaRuang.setText("Nama minimal 3 karakter!");
            valid = false;
        }
        if (!kode.matches("^[A-Z]{2,3}-\\d{2,3}$")) {
            lblErrorKodeRuang.setText("Format harus seperti PO-01 atau MR-02!");
            valid = false;
        } else if (hub.isKodeRuangTerdaftar(kode)) {
            lblErrorKodeRuang.setText("Kode ruang sudah terdaftar!");
            valid = false;
        }
        if (kategori == null || kategori.isEmpty()) {
            lblErrorKategori.setText("Pilih kategori ruangan!");
            valid = false;
        }
        if (tgl == null) {
            lblErrorTanggal.setText("Tanggal wajib dipilih!");
            valid = false;
        }

        double harga = 0;
        try {
            harga = Double.parseDouble(hargaStr);
            if (harga <= 0) {
                lblErrorHarga.setText("Harga harus lebih dari 0!");
                valid = false;
            }
        } catch (NumberFormatException e) {
            lblErrorHarga.setText("Masukkan angka yang valid!");
            valid = false;
        }

        if (khususStr.isEmpty()) {
            lblErrorKhusus.setText("Wajib diisi!");
            valid = false;
        }

        if (!valid) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Validasi Gagal", "Input Form Tidak Valid",
                    "Periksa kembali kolom yang bertanda merah sebelum menyimpan ruangan.");
            return;
        }

        try {
            RuangKerja ruangBaru;
            if (rbPrivateOffice.isSelected()) {
                int meja = Integer.parseInt(khususStr);
                ruangBaru = new PrivateOffice(nama, kode, harga, meja);
            } else if (rbMeetingRoom.isSelected()) {
                int kapasitas = Integer.parseInt(khususStr);
                ruangBaru = new MeetingRoom(nama, kode, harga, kapasitas);
            } else {
                boolean adaPanggung = Boolean.parseBoolean(khususStr);
                ruangBaru = new EventSpace(nama, kode, harga, adaPanggung);
            }

            ruangBaru.setKategori(kategori);
            ruangBaru.setTanggalTerdaftar(tgl);
            ruangBaru.setFasilitasTambahan(taFasilitas.getText());
            ruangBaru.setTersedia(chkTersedia.isSelected());

            hub.tambahRuangan(ruangBaru);
            refreshSemuaData();
            resetFormRuang();
            lblStatusBar.setText("Berhasil menambahkan ruangan: " + nama);
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Sukses", "Ruangan Ditambahkan",
                    "Ruangan '" + nama + "' (" + kode + ") berhasil disimpan.");
        } catch (NumberFormatException e) {
            lblErrorKhusus.setText("Harus berupa angka!");
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Format Angka", "Input Spesifikasi Salah",
                    "Pastikan nilai spesifikasi ruangan berupa angka valid.");
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Error Sistem", "Gagal Menambah Ruangan", e.getMessage());
        }
    }

    private void bersihkanErrorRuang() {
        lblErrorNamaRuang.setText("");
        lblErrorKodeRuang.setText("");
        lblErrorKategori.setText("");
        lblErrorHarga.setText("");
        lblErrorTanggal.setText("");
        lblErrorKhusus.setText("");
    }

    private void resetFormRuang() {
        tfNamaRuang.clear();
        tfKodeRuang.clear();
        tfHarga.clear();
        tfKhusus.clear();
        taFasilitas.clear();
        chkTersedia.setSelected(true);
        dpTanggalTerdaftar.setValue(LocalDate.now());
        bersihkanErrorRuang();
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {
        if (hub == null) return;
        String keyword = tfCariRuang.getText().trim().toLowerCase();
        if (keyword.isEmpty()) {
            dataRuangan.setAll(hub.getDaftarRuangan());
        } else {
            ObservableList<RuangKerja> hasil = FXCollections.observableArrayList();
            for (RuangKerja r : hub.getDaftarRuangan()) {
                if (r.getNamaRuangan().toLowerCase().contains(keyword)
                        || r.getKodeRuang().toLowerCase().contains(keyword)) {
                    hasil.add(r);
                }
            }
            dataRuangan.setAll(hasil);
        }
    }

    @FXML
    private void handleCariExact(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Pencarian Ruangan",
                "Cari Ruangan Berdasarkan Nama Persis",
                "Nama Ruangan:",
                "");

        hasil.ifPresent(nama -> {
            try {
                RuangKerja ditemukan = hub.cariRuanganObjek(nama.trim());
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Ruangan Ditemukan",
                        ditemukan.getNamaRuangan(), ditemukan.getDetailLengkap());
            } catch (RuanganTidakDitemukanException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Tidak Ditemukan", "Pencarian Gagal", e.getMessage());
            }
        });
    }

    @FXML
    private void handleKlikDaftarRuangan(MouseEvent event) {
        RuangKerja terpilih = lvRuangan.getSelectionModel().getSelectedItem();
        if (terpilih == null) return;

        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Ruang Kerja",
                    terpilih.getNamaRuangan(), terpilih.getDetailLengkap());
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText("Info Cepat: " + terpilih.getInfoTeks() + " | Status: "
                    + (terpilih.isTersedia() ? "Tersedia" : "Tidak Tersedia"));
        }
    }

    @FXML
    private void handleBeriRating(ActionEvent event) {
        RuangKerja terpilih = lvRuangan.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Peringatan", "Belum Ada Ruangan Dipilih",
                    "Pilih salah satu ruangan dari daftar terlebih dahulu.");
            return;
        }

        Optional<Integer> skor = DialogHelper.tampilkanPilihan(
                "Beri Rating Ruangan",
                "Rating untuk: " + terpilih.getNamaRuangan(),
                "Pilih Skor (1 - 5):",
                5,
                List.of(1, 2, 3, 4, 5));

        skor.ifPresent(nilai -> {
            if (terpilih instanceof DapatDinilai dinilai) {
                dinilai.beriRating(nilai);
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Rating Tersimpan", "Terima Kasih!",
                        "Skor " + nilai + "/5 berhasil diberikan untuk " + terpilih.getNamaRuangan());
            } else {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Info", "Tidak Mendukung Rating",
                        "Tipe ruangan ini tidak mendukung fitur penilaian.");
            }
        });
    }

    @FXML
    private void handleHapusRuang(ActionEvent event) {
        RuangKerja terpilih = lvRuangan.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Peringatan", "Belum Ada Ruangan Dipilih",
                    "Pilih ruangan yang ingin dihapus dari daftar.");
            return;
        }

        boolean setujuHapus = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Hapus",
                "Hapus Ruangan '" + terpilih.getNamaRuangan() + "'?",
                "Data ruangan yang dihapus tidak dapat dikembalikan.");

        if (setujuHapus) {
            int idx = hub.getDaftarRuangan().indexOf(terpilih);
            if (idx >= 0) {
                hub.hapusRuangan(idx);
                refreshSemuaData();
                lblStatusBar.setText("Ruangan dihapus: " + terpilih.getNamaRuangan());
            }
        }
    }

    @FXML
    private void handleAksiPenyewa(ActionEvent event) {
        if (event.getSource() == btnResetPenyewa) {
            tfIdPenyewa.clear();
            tfNamaPenyewa.clear();
            tfEmailPenyewa.clear();
            chkSetujuAturan.setSelected(false);
            bersihkanErrorPenyewa();
            return;
        }

        bersihkanErrorPenyewa();
        boolean valid = true;

        String id = tfIdPenyewa.getText().trim().toUpperCase();
        String nama = tfNamaPenyewa.getText().trim();
        String email = tfEmailPenyewa.getText().trim();

        if (!id.matches("^ID-\\d{3}$")) {
            lblErrorIdPenyewa.setText("Format ID wajib ID-001!");
            valid = false;
        } else if (hub.isIdPenyewaTerdaftar(id)) {
            lblErrorIdPenyewa.setText("ID sudah terdaftar!");
            valid = false;
        }

        if (nama.length() < 3) {
            lblErrorNamaPenyewa.setText("Nama minimal 3 karakter!");
            valid = false;
        }

        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            lblErrorEmailPenyewa.setText("Format email tidak valid!");
            valid = false;
        }

        if (!chkSetujuAturan.isSelected()) {
            lblErrorSetuju.setText("Wajib menyetujui tata tertib!");
            valid = false;
        }

        if (!valid) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Registrasi Gagal", "Data Penyewa Tidak Valid",
                    "Periksa kembali input pada form registrasi penyewa.");
            return;
        }

        Penyewa pBaru = new Penyewa(id, nama, email);
        hub.tambahPenyewa(pBaru);
        refreshSemuaData();
        tfIdPenyewa.clear();
        tfNamaPenyewa.clear();
        tfEmailPenyewa.clear();
        chkSetujuAturan.setSelected(false);
        lblStatusBar.setText("Penyewa baru terdaftar: " + nama);
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Sukses", "Registrasi Berhasil",
                "Penyewa " + nama + " (" + id + ") berhasil didaftarkan.");
    }

    private void bersihkanErrorPenyewa() {
        lblErrorIdPenyewa.setText("");
        lblErrorNamaPenyewa.setText("");
        lblErrorEmailPenyewa.setText("");
        lblErrorSetuju.setText("");
    }

    @FXML
    private void handleProsesSewa(ActionEvent event) {
        String idPenyewa = tfIdSewa.getText().trim().toUpperCase();
        RuangKerja ruang = cbPilihRuangan.getValue();
        String durasiStr = tfDurasiJam.getText().trim();
        LocalDate tglSewa = dpTanggalSewa.getValue();

        if (idPenyewa.isEmpty() || ruang == null || durasiStr.isEmpty() || tglSewa == null) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Input Kurang", "Form Transaksi Belum Lengkap",
                    "Isi ID Penyewa, Ruangan, Durasi, dan Tanggal Sewa.");
            return;
        }

        Penyewa penyewa = hub.getPenyewa(idPenyewa);
        if (penyewa == null) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Penyewa Tidak Ditemukan", "ID Tidak Terdaftar",
                    "ID Penyewa '" + idPenyewa + "' tidak ditemukan di sistem.");
            return;
        }

        try {
            int durasi = Integer.parseInt(durasiStr);
            if (durasi <= 0) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Durasi Salah", "Durasi Tidak Valid",
                        "Durasi sewa minimal 1 jam.");
                return;
            }

            String struk = TransaksiPenyewaan.prosesSewaGUI(penyewa, ruang, durasi, tglSewa);
            handleMuatLog(null);
            tfDurasiJam.clear();
            lblStatusBar.setText("Transaksi berhasil dicatat untuk " + penyewa.getNamaPenyewa());
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Transaksi Berhasil", "Struk Penyewaan WorkHub", struk);
        } catch (NumberFormatException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Format Salah", "Durasi Harus Angka",
                    "Masukkan jumlah jam dalam bentuk angka bulat.");
        }
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        if (hub != null) {
            taLogTransaksi.setText(hub.bacaLogTransaksiTeks());
        }
    }

    @FXML
    private void handleUbahNamaWorkHub(ActionEvent event) {
        String namaSekarang = (hub != null) ? hub.getNamaWorkHub() : "WorkHub Smart Manager";
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama WorkHub",
                "Pengaturan Identitas WorkHub",
                "Nama Baru:",
                namaSekarang);

        hasil.ifPresent(namaBaru -> {
            if (!namaBaru.trim().isEmpty() && hub != null) {
                hub.setNamaWorkHub(namaBaru.trim());
                lblJudulWorkHub.setText(namaBaru.trim().toUpperCase());
                lblStatusBar.setText("Nama WorkHub diperbarui.");
            }
        });
    }

    // Dipanggil oleh shortcut Ctrl + S di WorkHubApp
    public void handleSimpanData() {
        if (hub != null) {
            hub.simpanDataKeFile();
            lblStatusBar.setText("Data berhasil disimpan ke data_workhub.dat");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Simpan Berhasil", "Penyimpanan Data (.dat)",
                    "Seluruh data ruangan dan penyewa telah disimpan ke data_workhub.dat.");
        }
    }

    @FXML
    private void handleSimpanDataEvent(ActionEvent event) {
        handleSimpanData();
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean keluar = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout",
                "Keluar dari Dashboard?",
                "Pastikan Anda sudah menyimpan perubahan data sebelum logout.");
        if (keluar && aksiLogout != null) {
            aksiLogout.run();
        }
    }
}