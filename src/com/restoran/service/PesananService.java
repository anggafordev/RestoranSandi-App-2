// File: src/com/restoran/service/PesananService.java
package com.restoran.service;

import com.restoran.model.MenuItem;
import com.restoran.model.ItemPesanan;
import java.util.ArrayList;

/**
 * PesananService mengelola semua operasi terkait pesanan pelanggan
 * Termasuk: tambah pesanan, hitung subtotal, dan kelola daftar pesanan
 */
public class PesananService {
    // ArrayList untuk menyimpan daftar pesanan
    private ArrayList<ItemPesanan> daftarPesanan;
    
    /**
     * Constructor - inisialisasi ArrayList kosong
     */
    public PesananService() {
        daftarPesanan = new ArrayList<>();
    }
    
    /**
     * Menambah item pesanan baru
     * @param menuItem - Menu yang dipesan
     * @param jumlah - Jumlah pesanan
     * @return boolean - true jika berhasil
     */
    public boolean tambahPesanan(MenuItem menuItem, int jumlah) {
        if (menuItem != null && jumlah > 0) {
            ItemPesanan item = new ItemPesanan(menuItem, jumlah);
            daftarPesanan.add(item);
            return true;
        }
        return false;
    }
    
    /**
     * Mengambil seluruh daftar pesanan
     * @return ArrayList<ItemPesanan> - Daftar semua pesanan
     */
    public ArrayList<ItemPesanan> getDaftarPesanan() {
        return daftarPesanan;
    }
    
    /**
     * Menghitung subtotal dari semua pesanan
     * Subtotal = jumlah semua (harga × jumlah)
     * @return double - Subtotal pesanan
     */
    public double hitungSubtotal() {
        double subtotal = 0;
        for (ItemPesanan item : daftarPesanan) {
            subtotal += item.getTotalHarga();
        }
        return subtotal;
    }
    
    /**
     * Mengecek apakah ada pesanan
     * @return boolean - true jika ada pesanan
     */
    public boolean adaPesanan() {
        return !daftarPesanan.isEmpty();
    }
    
    /**
     * Menghapus semua pesanan (clear)
     */
    public void clearPesanan() {
        daftarPesanan.clear();
    }
    
    /**
     * Mengambil jumlah item pesanan
     * @return int - Jumlah item dalam pesanan
     */
    public int getJumlahItemPesanan() {
        return daftarPesanan.size();
    }
    
    /**
     * Mengecek apakah ada kategori tertentu dalam pesanan
     * @param kategori - Kategori yang dicari (makanan/minuman)
     * @return boolean - true jika ada
     */
    public boolean adaKategoriDalamPesanan(String kategori) {
        for (ItemPesanan item : daftarPesanan) {
            if (item.getMenuItem().getKategori().equalsIgnoreCase(kategori)) {
                return true;
            }
        }
        return false;
    }
}