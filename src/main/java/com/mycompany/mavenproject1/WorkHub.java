/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject1;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class WorkHub implements Serializable {
    private static final long serialVersionUID = 1L;

    private String namaWorkHub;
    private ArrayList<RuangKerja> daftarRuangan;
    private HashMap<String, Penyewa> dataPenyewa;
    private LoungeUtama lounge;

    private static final String NAMA_FILE_DATA = "data_workhub.dat";

    public WorkHub(String namaWorkHub) {
        this.namaWorkHub = namaWorkHub;
        this.daftarRuangan = new ArrayList<>();
        this.dataPenyewa = new HashMap<>();
        this.lounge = new LoungeUtama("Lounge Utama WorkHub", 50);
    }

    public void bukaWorkHub() {
        System.out.println("\n*** Menginisialisasi sistem " + this.namaWorkHub + " ***");
        this.lounge.bukaLounge();
    }

    public void tambahRuangan(RuangKerja ruang) {
        this.daftarRuangan.add(ruang);
        System.out.println("Sukses! Ruangan berhasil ditambahkan. (Total Ruangan: " + this.daftarRuangan.size() + ")");
    }

    public void tambahPenyewa(Penyewa penyewa) {
        this.dataPenyewa.put(penyewa.getIdPenyewa(), penyewa);
        System.out.println("Berhasil menambahkan penyewa: " + penyewa.getNamaPenyewa());
    }

    public int getJumlahRuangan() { return this.daftarRuangan.size(); }
    public int getJumlahPenyewa() { return this.dataPenyewa.size(); }
    public String getNamaWorkHub() { return this.namaWorkHub; }
    public void setNamaWorkHub(String namaWorkHub) { this.namaWorkHub = namaWorkHub; }

    public boolean isIdPenyewaTerdaftar(String idPenyewa) {
        return dataPenyewa.containsKey(idPenyewa);
    }

    public boolean isKodeRuangTerdaftar(String kodeRuang) {
        for (RuangKerja r : daftarRuangan) {
            if (r.getKodeRuang().equalsIgnoreCase(kodeRuang.trim())) return true;
        }
        return false;
    }

    public ArrayList<RuangKerja> getDaftarRuangan() { return this.daftarRuangan; }

    public ArrayList<Penyewa> getDaftarPenyewa() {
        return new ArrayList<>(this.dataPenyewa.values());
    }

    public RuangKerja getRuanganInt(int index) { return daftarRuangan.get(index); }

    public Penyewa getPenyewa(String idPenyewa) { return dataPenyewa.get(idPenyewa); }

    public void hapusRuangan(int index) {
        if (index < 0 || index >= daftarRuangan.size()) {
            throw new IndexOutOfBoundsException("Indeks ruangan tidak valid.");
        }
        daftarRuangan.remove(index);
        RuangKerja.totalRuanganDibuat = daftarRuangan.size();
    }

    public RuangKerja cariRuanganObjek(String namaRuang) throws RuanganTidakDitemukanException {
        for (RuangKerja r : daftarRuangan) {
            if (r.getNamaRuangan().equalsIgnoreCase(namaRuang.trim())) {
                return r;
            }
        }
        throw new RuanganTidakDitemukanException(
                "Ruangan dengan nama '" + namaRuang + "' tidak terdaftar di sistem.");
    }

    public String getSemuaRuanganTeks() {
        if (daftarRuangan.isEmpty()) return "Belum ada ruangan kerja yang tersimpan di sistem.";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < daftarRuangan.size(); i++) {
            sb.append(i + 1).append(". ").append(daftarRuangan.get(i).getInfoTeks()).append("\n");
        }
        return sb.toString();
    }

    public String cariRuanganLiveTeks(String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) return getSemuaRuanganTeks();
        StringBuilder sb = new StringBuilder();
        int nomor = 1;
        for (RuangKerja r : daftarRuangan) {
            if (r.getNamaRuangan().toLowerCase().contains(kataKunci.trim().toLowerCase())) {
                sb.append(nomor++).append(". ").append(r.getInfoTeks()).append("\n");
            }
        }
        return sb.length() == 0 ? "Tidak ada ruangan yang cocok dengan: \"" + kataKunci + "\"" : sb.toString();
    }

    public String bacaLogTransaksiTeks() {
        File fileLog = new File("log_transaksi.txt");
        if (!fileLog.exists()) {
            return "Belum ada catatan transaksi pada log_transaksi.txt.";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner mesinBaca = new Scanner(fileLog)) {
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membaca file log: " + e.getMessage();
        }
        return sb.toString();
    }

    // Serialization (Simpan ke .dat)
    public void simpanDataKeFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(NAMA_FILE_DATA))) {
            oos.writeObject(this.daftarRuangan);
            oos.writeObject(this.dataPenyewa);
            System.out.println("-> Data berhasil disimpan ke " + NAMA_FILE_DATA);
        } catch (IOException e) {
            System.out.println("-> [SYSTEM ERROR] Gagal menyimpan data: " + e.getMessage());
        }
    }

    // Deserialization (Muat dari .dat)
    @SuppressWarnings("unchecked")
    public boolean muatDataDariFile() {
        File file = new File(NAMA_FILE_DATA);
        if (!file.exists()) return false;

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            this.daftarRuangan = (ArrayList<RuangKerja>) ois.readObject();
            this.dataPenyewa = (HashMap<String, Penyewa>) ois.readObject();
            RuangKerja.totalRuanganDibuat = this.daftarRuangan.size();
            System.out.println("-> Data berhasil dimuat dari " + NAMA_FILE_DATA);
            return true;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("-> [SYSTEM ERROR] Gagal memuat data: " + e.getMessage());
            return false;
        }
    }
}