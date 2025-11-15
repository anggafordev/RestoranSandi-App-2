// File: src/com/restoran/service/PembayaranService.java
package com.restoran.service;

import com.restoran.model.ItemPesanan;
import java.util.ArrayList;

/**
 * PembayaranService mengelola semua operasi terkait pembayaran
 * Termasuk: hitung pajak, diskon, total, dan cetak struk
 */
public class PembayaranService {
    // Konstanta untuk perhitungan
    private static final double PAJAK_PERSEN = 0.10;      // Pajak 10%
    private static final double BIAYA_PELAYANAN = 20000;   // Biaya pelayanan Rp 20.000
    private static final double DISKON_PERSEN = 0.10;      // Diskon 10%
    private static final double THRESHOLD_DISKON = 100000; // Minimum untuk diskon
    private static final double THRESHOLD_PROMO = 50000;   // Minimum untuk promo
    
    private PesananService pesananService;
    
    /**
     * Constructor
     * @param pesananService - Service untuk mengakses data pesanan
     */
    public PembayaranService(PesananService pesananService) {
        this.pesananService = pesananService;
    }
    
    /**
     * Menghitung pajak 10% dari subtotal
     * @param subtotal - Subtotal pesanan
     * @return double - Nilai pajak
     */
    public double hitungPajak(double subtotal) {
        return subtotal * PAJAK_PERSEN;
    }
    
    /**
     * Menghitung diskon berdasarkan subtotal
     * Diskon 10% jika subtotal > Rp 100.000
     * @param subtotal - Subtotal pesanan
     * @return double - Nilai diskon
     */
    public double hitungDiskon(double subtotal) {
        if (subtotal > THRESHOLD_DISKON) {
            return subtotal * DISKON_PERSEN;
        }
        return 0;
    }
    
    /**
     * Mengecek apakah mendapat promo beli 1 gratis 1 untuk minuman
     * Syarat: subtotal > Rp 50.000 dan ada minuman dalam pesanan
     * @param subtotal - Subtotal pesanan
     * @return boolean - true jika dapat promo
     */
    public boolean dapatPromoMinuman(double subtotal) {
        if (subtotal > THRESHOLD_PROMO) {
            return pesananService.adaKategoriDalamPesanan("minuman");
        }
        return false;
    }
    
    /**
     * Mendapatkan keterangan diskon/promo
     * @param subtotal - Subtotal pesanan
     * @return String - Keterangan diskon atau promo
     */
    public String getKeteranganDiskon(double subtotal) {
        if (subtotal > THRESHOLD_DISKON) {
            return "Diskon 10% (Total > Rp 100.000)";
        } else if (dapatPromoMinuman(subtotal)) {
            return "Beli 1 Gratis 1 untuk Minuman (Total > Rp 50.000)";
        }
        return "";
    }
    
    /**
     * Menghitung total pembayaran
     * Total = Subtotal + Pajak + Biaya Pelayanan - Diskon
     * @param subtotal - Subtotal pesanan
     * @return double - Total yang harus dibayar
     */
    public double hitungTotal(double subtotal) {
        double pajak = hitungPajak(subtotal);
        double diskon = hitungDiskon(subtotal);
        return subtotal + pajak + BIAYA_PELAYANAN - diskon;
    }
    
    /**
     * Mendapatkan biaya pelayanan
     * @return double - Biaya pelayanan
     */
    public double getBiayaPelayanan() {
        return BIAYA_PELAYANAN;
    }
    
    /**
     * Membuat string struk pembayaran lengkap
     * @return String - Struk pembayaran yang diformat
     */
    public String buatStruk() {
        if (!pesananService.adaPesanan()) {
            return "Belum ada pesanan!";
        }
        
        StringBuilder struk = new StringBuilder();
        ArrayList<ItemPesanan> daftarPesanan = pesananService.getDaftarPesanan();
        
        struk.append("\n========================================\n");
        struk.append("           STRUK PEMBAYARAN\n");
        struk.append("========================================\n");
        struk.append("No  Menu                Qty  Harga      Total\n");
        struk.append("========================================\n");
        
        int no = 1;
        for (ItemPesanan item : daftarPesanan) {
            struk.append(String.format("%-3d %-20s %-4d Rp%-8.0f Rp%,.0f\n", 
                no++,
                item.getMenuItem().getNama(),
                item.getJumlah(),
                item.getMenuItem().getHarga(),
                item.getTotalHarga()));
        }
        
        double subtotal = pesananService.hitungSubtotal();
        double pajak = hitungPajak(subtotal);
        double diskon = hitungDiskon(subtotal);
        double total = hitungTotal(subtotal);
        
        struk.append("========================================\n");
        struk.append(String.format("Subtotal               : Rp %,.0f\n", subtotal));
        struk.append(String.format("Pajak (10%%)            : Rp %,.0f\n", pajak));
        struk.append(String.format("Biaya Pelayanan        : Rp %,.0f\n", BIAYA_PELAYANAN));
        
        if (diskon > 0) {
            struk.append(String.format("Diskon (10%%)           : Rp %,.0f\n", diskon));
        } else {
            String keterangan = getKeteranganDiskon(subtotal);
            if (!keterangan.isEmpty()) {
                struk.append("Penawaran: " + keterangan + "\n");
            }
        }
        
        struk.append("========================================\n");
        struk.append(String.format("TOTAL PEMBAYARAN       : Rp %,.0f\n", total));
        struk.append("========================================\n");
        struk.append("      Terima Kasih Atas Kunjungan Anda\n");
        struk.append("========================================\n");
        
        return struk.toString();
    }
}