package com.mycompany.mavenproject1;

import java.io.Serializable;
import java.time.LocalDate;

public abstract class RuangKerja implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String namaRuangan;
    protected String kodeRuang;
    protected double hargaSewaPerJam;

    protected String kategori = "Reguler";
    protected LocalDate tanggalTerdaftar;
    protected String fasilitasTambahan = "-";
    protected boolean tersedia = true;

    public static int totalRuanganDibuat = 0;

    public RuangKerja(String namaRuangan, String kodeRuang, double hargaSewaPerJam) throws Exception {
        if (hargaSewaPerJam <= 0) {
            throw new IllegalArgumentException("Harga sewa per jam harus lebih dari 0!");
        }
        this.namaRuangan = namaRuangan;
        this.kodeRuang = kodeRuang;
        this.hargaSewaPerJam = hargaSewaPerJam;
        totalRuanganDibuat++;
    }

    public String getNamaRuangan() { return this.namaRuangan; }
    public String getKodeRuang() { return this.kodeRuang; }
    public double getHargaSewaPerJam() { return this.hargaSewaPerJam; }

    public String getKategori() { return (kategori == null) ? "Reguler" : kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public LocalDate getTanggalTerdaftar() { return tanggalTerdaftar; }
    public void setTanggalTerdaftar(LocalDate tanggalTerdaftar) { this.tanggalTerdaftar = tanggalTerdaftar; }

    public String getFasilitasTambahan() {
        return (fasilitasTambahan == null || fasilitasTambahan.isBlank()) ? "-" : fasilitasTambahan;
    }
    public void setFasilitasTambahan(String fasilitasTambahan) { this.fasilitasTambahan = fasilitasTambahan; }

    public boolean isTersedia() { return tersedia; }
    public void setTersedia(boolean tersedia) { this.tersedia = tersedia; }

    public void tampilkanInfo() {
        System.out.printf("Ruang: %-20s | Kode: %-8s | Tarif: Rp%.0f/jam%n",
                          this.namaRuangan, this.kodeRuang, this.hargaSewaPerJam);
    }

    public String getInfoTeks() {
        return String.format("[%s] %s | Tarif: Rp%.0f/jam",
                             this.kodeRuang, this.namaRuangan, this.hargaSewaPerJam);
    }

    public String getDetailLengkap() {
        String tgl = (tanggalTerdaftar != null) ? tanggalTerdaftar.toString() : "-";
        String status = tersedia ? "Tersedia untuk disewa" : "Tidak tersedia / Maintenance";
        return getInfoTeks()
                + "\nKategori          : " + getKategori()
                + "\nTanggal Terdaftar : " + tgl
                + "\nStatus            : " + status
                + "\nFasilitas/Catatan : " + getFasilitasTambahan();
    }

    public abstract void aturanPenggunaan();
    public abstract void simulasiAturan();
    public abstract void hitungDendaKeterlambatan();
}