// File: src/com/restoran/service/MenuService.java
package com.restoran.service;

import com.restoran.model.MenuItem;
import java.util.ArrayList;

/**
 * MenuService mengelola semua operasi terkait menu restoran
 * Termasuk: tambah, ubah, hapus, dan tampilkan menu
 */
public class MenuService {
    // ArrayList untuk menyimpan daftar menu
    private ArrayList<MenuItem> daftarMenu;
    
    /**
     * Constructor - inisialisasi ArrayList dan menu default
     */
    public MenuService() {
        daftarMenu = new ArrayList<>();
        initializeDefaultMenu();
    }
    
    /**
     * Inisialisasi menu default (minimal 4 menu dari kategori berbeda)
     */
    private void initializeDefaultMenu() {
        daftarMenu.add(new MenuItem("Nasi Goreng", 25000, "makanan"));
        daftarMenu.add(new MenuItem("Mie Ayam", 20000, "makanan"));
         daftarMenu.add(new MenuItem("Nasi Padang", 30000, "makanan"));
        daftarMenu.add(new MenuItem("Soto Ayam", 22000, "makanan"));

        daftarMenu.add(new MenuItem("Es Teh", 5000, "minuman"));
        daftarMenu.add(new MenuItem("Jus Jeruk", 10000, "minuman"));
        daftarMenu.add(new MenuItem("Jus Alpukat", 12000, "minuman"));
        daftarMenu.add(new MenuItem("Kopi", 8000, "minuman"));
    }
    
    /**
     * Menambah menu baru ke daftar
     * @param menuItem - MenuItem yang akan ditambahkan
     * @return boolean - true jika berhasil
     */
    public boolean tambahMenu(MenuItem menuItem) {
        if (menuItem != null) {
            daftarMenu.add(menuItem);
            return true;
        }
        return false;
    }
    
    /**
     * Mengubah harga menu berdasarkan index
     * @param index - Index menu dalam ArrayList
     * @param hargaBaru - Harga baru
     * @return boolean - true jika berhasil
     */
    public boolean ubahHarga(int index, double hargaBaru) {
        if (index >= 0 && index < daftarMenu.size()) {
            daftarMenu.get(index).setHarga(hargaBaru);
            return true;
        }
        return false;
    }
    
    /**
     * Menghapus menu berdasarkan index
     * @param index - Index menu yang akan dihapus
     * @return MenuItem - Menu yang dihapus, atau null jika gagal
     */
    public MenuItem hapusMenu(int index) {
        if (index >= 0 && index < daftarMenu.size()) {
            return daftarMenu.remove(index);
        }
        return null;
    }
    
    /**
     * Mengambil seluruh daftar menu
     * @return ArrayList<MenuItem> - Daftar semua menu
     */
    public ArrayList<MenuItem> getDaftarMenu() {
        return daftarMenu;
    }
    
    /**
     * Mengambil menu berdasarkan index
     * @param index - Index menu
     * @return MenuItem - Menu pada index tersebut, atau null jika tidak valid
     */
    public MenuItem getMenuByIndex(int index) {
        if (index >= 0 && index < daftarMenu.size()) {
            return daftarMenu.get(index);
        }
        return null;
    }
    
    /**
     * Mengambil jumlah menu yang tersedia
     * @return int - Jumlah menu
     */
    public int getJumlahMenu() {
        return daftarMenu.size();
    }
    
    /**
     * Mengambil daftar menu berdasarkan kategori
     * @param kategori - "makanan" atau "minuman"
     * @return ArrayList<MenuItem> - Daftar menu sesuai kategori
     */
    public ArrayList<MenuItem> getMenuByKategori(String kategori) {
        ArrayList<MenuItem> hasil = new ArrayList<>();
        for (MenuItem item : daftarMenu) {
            if (item.getKategori().equalsIgnoreCase(kategori)) {
                hasil.add(item);
            }
        }
        return hasil;
    }
    
    /**
     * Validasi apakah kategori valid (makanan atau minuman)
     * @param kategori - Kategori yang akan divalidasi
     * @return boolean - true jika valid
     */
    public boolean isKategoriValid(String kategori) {
        return kategori.equalsIgnoreCase("makanan") || 
               kategori.equalsIgnoreCase("minuman");
    }
}