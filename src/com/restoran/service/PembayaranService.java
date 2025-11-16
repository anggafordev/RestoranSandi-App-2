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
    private static final double PAJAK_PERSEN = 0.10; // Pajak 10%
    private static final double BIAYA_PELAYANAN = 20000; // Biaya pelayanan Rp 20.000
    private static final double DISKON_PERSEN = 0.10; // Diskon 10%
    private static final double THRESHOLD_DISKON = 100000; // Minimum untuk diskon
    private static final double THRESHOLD_PROMO = 50000; // Minimum untuk promo

    private PesananService pesananService;

    /**
     * Constructor
     * 
     * @param pesananService - Service untuk mengakses data pesanan
     */
    public PembayaranService(PesananService pesananService) {
        this.pesananService = pesananService;
    }

    /**
     * Menghitung pajak 10% dari subtotal
     * 
     * @param subtotal - Subtotal pesanan
     * @return double - Nilai pajak
     */
    public double hitungPajak(double subtotal) {
        return subtotal * PAJAK_PERSEN;
    }

    /**
     * Menghitung diskon berdasarkan subtotal
     * Diskon 10% jika subtotal > Rp 100.000
     * 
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
     * Menghitung nilai promo beli 1 gratis 1 untuk salah satu minuman
     * Syarat: subtotal > Rp 50.000 dan ada minuman dalam pesanan
     * Gratis 1 qty dari salah satu minuman yang dipesan
     * 
     * @param subtotal - Subtotal pesanan
     * @return double - Nilai potongan (harga 1 minuman dari salah satu kategori
     *         minuman yang dipesan)
     */
    public double hitungPromoMinuman(double subtotal) {
        if (subtotal > THRESHOLD_PROMO) { // ✅ HANYA > 50.000, TANPA BATAS ATAS!
            // Cari minuman pertama dalam pesanan untuk diberikan gratis 1 qty
            ArrayList<ItemPesanan> daftarPesanan = pesananService.getDaftarPesanan();

            for (ItemPesanan item : daftarPesanan) {
                if (item.getMenuItem().getKategori().equals("minuman")) {
                    // Gratis 1 qty dari minuman ini (bukan total, hanya 1 item)
                    return item.getMenuItem().getHarga();
                }
            }
        }
        return 0;
    }

    /**
     * Mendapatkan nama minuman yang dapat gratis
     * 
     * @param subtotal - Subtotal pesanan
     * @return String - Nama minuman yang gratis, atau empty string
     */
    public String getMinumanGratis(double subtotal) {
        if (subtotal > THRESHOLD_PROMO) { // ✅ HANYA > 50.000, TANPA BATAS ATAS!
            ArrayList<ItemPesanan> daftarPesanan = pesananService.getDaftarPesanan();

            for (ItemPesanan item : daftarPesanan) {
                if (item.getMenuItem().getKategori().equals("minuman")) {
                    return item.getMenuItem().getNama();
                }
            }
        }
        return "";
    }

    /**
     * Mengecek apakah mendapat promo beli 1 gratis 1 untuk minuman
     * 
     * @param subtotal - Subtotal pesanan
     * @return boolean - true jika dapat promo
     */
    public boolean dapatPromoMinuman(double subtotal) {
        return hitungPromoMinuman(subtotal) > 0;
    }

    /**
     * Mendapatkan keterangan diskon/promo
     * 
     * @param subtotal - Subtotal pesanan
     * @return String - Keterangan diskon atau promo
     */
    public String getKeteranganDiskon(double subtotal) {
        if (subtotal > THRESHOLD_DISKON) {
            return "Diskon 10% (Total > Rp 100.000)";
        } else if (dapatPromoMinuman(subtotal)) {
            String minumanGratis = getMinumanGratis(subtotal);
            return "Penawaran Beli 1 Gratis 1 untuk " + minumanGratis + " (Total > Rp 50.000)";
        }
        return "";
    }

    /**
     * Menghitung total pembayaran
     * Total = Subtotal + Pajak + Biaya Pelayanan - Diskon - Promo Minuman
     * 
     * @param subtotal - Subtotal pesanan
     * @return double - Total yang harus dibayar
     */
    public double hitungTotal(double subtotal) {
        double pajak = hitungPajak(subtotal);
        double diskon = hitungDiskon(subtotal);
        double promoMinuman = hitungPromoMinuman(subtotal);
        return subtotal + pajak + BIAYA_PELAYANAN - diskon - promoMinuman;
    }

    /**
     * Mendapatkan biaya pelayanan
     * 
     * @return double - Biaya pelayanan
     */
    public double getBiayaPelayanan() {
        return BIAYA_PELAYANAN;
    }

    /**
     * Membuat string struk pembayaran lengkap
     * 
     * @return String - Struk pembayaran yang diformat
     */
    public String buatStruk() {
        if (!pesananService.adaPesanan()) {
            return "Belum ada pesanan!";
        }

        StringBuilder struk = new StringBuilder();
        ArrayList<ItemPesanan> daftarPesanan = pesananService.getDaftarPesanan();

        struk.append("\n====================================================\n");
        struk.append("           STRUK PEMBAYARAN RESTORAN SANDI 2\n");
        struk.append("====================================================\n");
        struk.append("No  Menu                Qty  Harga      Total\n");
        struk.append("====================================================\n");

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
        double promoMinuman = hitungPromoMinuman(subtotal);
        double total = hitungTotal(subtotal);

        struk.append("====================================================\n");
        struk.append(String.format("Subtotal               : Rp %,.0f\n", subtotal));
        struk.append(String.format("Pajak (10%%)            : Rp %,.0f\n", pajak));
        struk.append(String.format("Biaya Pelayanan        : Rp %,.0f\n", BIAYA_PELAYANAN));

        if (diskon > 0) {
            struk.append(String.format("Diskon (10%%)           : -Rp %,.0f\n", diskon));
        }

        if (promoMinuman > 0) {
            String minumanGratis = getMinumanGratis(subtotal);
            struk.append(String.format("Penawaran Gratis 1 %s: -Rp %,.0f\n", minumanGratis, promoMinuman));
        }

        struk.append("====================================================\n");
        struk.append(String.format("TOTAL PEMBAYARAN       : Rp %,.0f\n", total));
        struk.append("====================================================\n");
        struk.append("        Terima Kasih Atas Kunjungan Anda\n");
        struk.append("              Selamat Menikmati\n");
        struk.append("====================================================\n");

        return struk.toString();
    }
}