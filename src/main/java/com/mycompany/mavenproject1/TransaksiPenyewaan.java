package com.mycompany.mavenproject1;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class TransaksiPenyewaan {

    public static void prosesSewa(Penyewa penyewa, RuangKerja ruang, int durasiJam) {
        prosesSewaGUI(penyewa, ruang, durasiJam, LocalDate.now());
    }

    public static String prosesSewaGUI(Penyewa penyewa, RuangKerja ruang, int durasiJam, LocalDate tanggalSewa) {
        double totalBiaya = ruang.getHargaSewaPerJam() * durasiJam;
        StringBuilder struk = new StringBuilder();
        struk.append("Penyewa      : ").append(penyewa.getNamaPenyewa()).append(" (").append(penyewa.getIdPenyewa()).append(")\n");
        struk.append("Ruangan      : ").append(ruang.getNamaRuangan()).append(" [").append(ruang.getKodeRuang()).append("]\n");
        struk.append("Tanggal Sewa : ").append(tanggalSewa).append(" (").append(durasiJam).append(" Jam)\n");
        struk.append(String.format("Total Biaya  : Rp%.0f\n", totalBiaya));
        struk.append("Status       : Berhasil dicatat di sistem.\n");

        if (ruang instanceof DapatDisewa) {
            struk.append("Catatan      : Kunci akses ruangan diserahkan oleh resepsionis.");
        } else {
            struk.append("Catatan      : Akses area terbuka (non-reservasi khusus).");
        }

        try (FileWriter pipaTulis = new FileWriter("log_transaksi.txt", true)) {
            String log = String.format("[%s] Penyewa: %s (%s) | Ruang: %s (%s) | Durasi: %d jam | Total: Rp%.0f\n",
                    tanggalSewa, penyewa.getNamaPenyewa(), penyewa.getIdPenyewa(),
                    ruang.getNamaRuangan(), ruang.getKodeRuang(), durasiJam, totalBiaya);
            pipaTulis.write(log);
        } catch (IOException e) {
            struk.append("\n[Peringatan Log] Gagal menulis log_transaksi.txt: ").append(e.getMessage());
        }

        return struk.toString();
    }
}