// File: src/com/restoran/view/RestoranUI.java
package com.restoran.view;

import com.restoran.model.MenuItem;
import com.restoran.model.ItemPesanan;
import com.restoran.service.MenuService;
import com.restoran.service.PesananService;
import com.restoran.service.PembayaranService;
import java.util.Scanner;
import java.util.ArrayList;

/**
 * RestoranUI mengelola semua tampilan dan interaksi dengan user
 * Layer View dalam arsitektur MVC
 */
public class RestoranUI {
    // Services yang digunakan
    private MenuService menuService;
    private PesananService pesananService;
    private PembayaranService pembayaranService;
    private Scanner scanner;
    
    /**
     * Constructor - inisialisasi semua service dan scanner
     */
    public RestoranUI(MenuService menuService, PesananService pesananService, 
                      PembayaranService pembayaranService) {
        this.menuService = menuService;
        this.pesananService = pesananService;
        this.pembayaranService = pembayaranService;
        this.scanner = new Scanner(System.in);
    }
    
    /**
     * Menampilkan menu utama aplikasi
     */
    public void tampilkanMenuUtama() {
        System.out.println("\n========================================");
        System.out.println("       APLIKASI RESTORAN SANDI 2");
        System.out.println("========================================");
        System.out.println("1. Input Menu Restoran");
        System.out.println("2. Pemesanan");
        System.out.println("3. Hitung Total Biaya");
        System.out.println("4. Cetak Struk Pesanan");
        System.out.println("5. Manajemen Menu Aplikasi");
        System.out.println("6. Keluar");
        System.out.println("========================================");
    }
    
    /**
     * Menampilkan daftar menu berdasarkan kategori
     */
    public void tampilkanDaftarMenu() {
        System.out.println("\n=== DAFTAR MENU ===");
        
        ArrayList<MenuItem> daftarMenu = menuService.getDaftarMenu();
        
        System.out.println("\n--- MAKANAN ---");
        int no = 1;
        for (int i = 0; i < daftarMenu.size(); i++) {
            MenuItem menu = daftarMenu.get(i);
            if (menu.getKategori().equals("makanan")) {
                System.out.printf("%d. %-20s Rp %,.0f\n", 
                    (i + 1), menu.getNama(), menu.getHarga());
            }
        }
        
        System.out.println("\n--- MINUMAN ---");
        for (int i = 0; i < daftarMenu.size(); i++) {
            MenuItem menu = daftarMenu.get(i);
            if (menu.getKategori().equals("minuman")) {
                System.out.printf("%d. %-20s Rp %,.0f\n", 
                    (i + 1), menu.getNama(), menu.getHarga());
            }
        }
    }
    
    /**
     * Proses input menu restoran baru
     */
    public void inputMenuRestoran() {
        System.out.println("\n=== INPUT MENU RESTORAN ===");
        System.out.print("Nama menu: ");
        String nama = scanner.nextLine();
        
        double harga = inputAngkaDouble("Harga menu: Rp ");
        
        System.out.print("Kategori (makanan/minuman): ");
        String kategori = scanner.nextLine().toLowerCase();
        
        if (menuService.isKategoriValid(kategori)) {
            MenuItem menuBaru = new MenuItem(nama, harga, kategori);
            menuService.tambahMenu(menuBaru);
            System.out.println("✓ Menu berhasil ditambahkan!");
        } else {
            System.out.println("✗ Kategori tidak valid! Harus 'makanan' atau 'minuman'.");
        }
    }
    
    /**
     * Proses pemesanan
     */
    public void pemesanan() {
        System.out.println("\n=== PEMESANAN ===");
        tampilkanDaftarMenu();
        
        int nomorMenu = inputAngka("\nMasukkan nomor menu (0 untuk selesai): ");
        
        if (nomorMenu == 0) {
            System.out.println("Pemesanan selesai.");
            return;
        }
        
        MenuItem menu = menuService.getMenuByIndex(nomorMenu - 1);
        
        if (menu == null) {
            System.out.println("✗ Nomor menu tidak valid!");
            return;
        }
        
        int jumlah = inputAngka("Jumlah pesanan: ");
        
        if (pesananService.tambahPesanan(menu, jumlah)) {
            System.out.println("✓ Pesanan berhasil ditambahkan!");
        } else {
            System.out.println("✗ Gagal menambahkan pesanan!");
        }
    }
    
    /**
     * Menampilkan perhitungan total biaya
     */
    public void tampilkanTotalBiaya() {
        if (!pesananService.adaPesanan()) {
            System.out.println("\n✗ Belum ada pesanan!");
            return;
        }
        
        double subtotal = pesananService.hitungSubtotal();
        double pajak = pembayaranService.hitungPajak(subtotal);
        double biayaPelayanan = pembayaranService.getBiayaPelayanan();
        double diskon = pembayaranService.hitungDiskon(subtotal);
        double totalAkhir = pembayaranService.hitungTotal(subtotal);
        String keteranganDiskon = pembayaranService.getKeteranganDiskon(subtotal);
        
        System.out.println("\n=== RINCIAN BIAYA ===");
        System.out.printf("Subtotal        : Rp %,.2f\n", subtotal);
        System.out.printf("Pajak (10%%)     : Rp %,.2f\n", pajak);
        System.out.printf("Biaya Pelayanan : Rp %,.2f\n", biayaPelayanan);
        
        if (diskon > 0) {
            System.out.printf("Diskon          : Rp %,.2f (%s)\n", diskon, keteranganDiskon);
        } else if (!keteranganDiskon.isEmpty()) {
            System.out.println("Penawaran       : " + keteranganDiskon);
        }
        
        System.out.println("------------------------");
        System.out.printf("TOTAL BAYAR     : Rp %,.2f\n", totalAkhir);
    }
    
    /**
     * Mencetak struk pesanan
     */
    public void cetakStrukPesanan() {
        String struk = pembayaranService.buatStruk();
        System.out.println(struk);
    }
    
    /**
     * Menu manajemen menu aplikasi
     */
    public void manajemenMenu() {
        System.out.println("\n=== MANAJEMEN MENU APLIKASI ===");
        System.out.println("1. Tambah Menu Baru");
        System.out.println("2. Ubah Harga Menu");
        System.out.println("3. Hapus Menu");
        System.out.println("4. Lihat Semua Menu");
        System.out.println("5. Kembali ke Menu Utama");
        
        int pilihan = inputAngka("Pilih menu: ");
        
        switch (pilihan) {
            case 1:
                tambahMenuBaru();
                break;
            case 2:
                ubahHargaMenu();
                break;
            case 3:
                hapusMenu();
                break;
            case 4:
                tampilkanDaftarMenu();
                break;
            case 5:
                return;
            default:
                System.out.println("✗ Pilihan tidak valid!");
        }
    }
    
    /**
     * Proses tambah menu baru dengan konfirmasi
     */
    private void tambahMenuBaru() {
        System.out.println("\n=== TAMBAH MENU BARU ===");
        System.out.print("Nama menu: ");
        String nama = scanner.nextLine();
        
        double harga = inputAngkaDouble("Harga: Rp ");
        
        System.out.print("Kategori (makanan/minuman): ");
        String kategori = scanner.nextLine().toLowerCase();
        
        System.out.print("Yakin ingin menambah menu ini? (Ya/Tidak): ");
        String konfirmasi = scanner.nextLine();
        
        if (konfirmasi.equalsIgnoreCase("Ya")) {
            if (menuService.isKategoriValid(kategori)) {
                MenuItem menuBaru = new MenuItem(nama, harga, kategori);
                menuService.tambahMenu(menuBaru);
                System.out.println("✓ Menu berhasil ditambahkan!");
            } else {
                System.out.println("✗ Kategori tidak valid!");
            }
        } else {
            System.out.println("✗ Penambahan menu dibatalkan.");
        }
    }
    
    /**
     * Proses ubah harga menu dengan konfirmasi
     */
    private void ubahHargaMenu() {
        System.out.println("\n=== UBAH HARGA MENU ===");
        tampilkanDaftarMenu();
        
        int nomor = inputAngka("\nMasukkan nomor menu yang ingin diubah: ");
        
        MenuItem menu = menuService.getMenuByIndex(nomor - 1);
        if (menu == null) {
            System.out.println("✗ Nomor menu tidak valid!");
            return;
        }
        
        System.out.printf("Harga saat ini: Rp %,.0f\n", menu.getHarga());
        double hargaBaru = inputAngkaDouble("Harga baru: Rp ");
        
        System.out.print("Yakin ingin mengubah harga? (Ya/Tidak): ");
        String konfirmasi = scanner.nextLine();
        
        if (konfirmasi.equalsIgnoreCase("Ya")) {
            menuService.ubahHarga(nomor - 1, hargaBaru);
            System.out.println("✓ Harga berhasil diubah!");
        } else {
            System.out.println("✗ Perubahan harga dibatalkan.");
        }
    }
    
    /**
     * Proses hapus menu dengan konfirmasi
     */
    private void hapusMenu() {
        System.out.println("\n=== HAPUS MENU ===");
        tampilkanDaftarMenu();
        
        int nomor = inputAngka("\nMasukkan nomor menu yang ingin dihapus: ");
        
        MenuItem menu = menuService.getMenuByIndex(nomor - 1);
        if (menu == null) {
            System.out.println("✗ Nomor menu tidak valid!");
            return;
        }
        
        System.out.printf("Menu yang akan dihapus: %s\n", menu.getNama());
        System.out.print("Yakin ingin menghapus menu ini? (Ya/Tidak): ");
        String konfirmasi = scanner.nextLine();
        
        if (konfirmasi.equalsIgnoreCase("Ya")) {
            MenuItem menuHapus = menuService.hapusMenu(nomor - 1);
            System.out.println("✓ Menu '" + menuHapus.getNama() + "' berhasil dihapus!");
        } else {
            System.out.println("✗ Penghapusan menu dibatalkan.");
        }
    }
    
    /**
     * Helper method untuk input angka dengan validasi
     */
    private int inputAngka(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("✗ Input harus berupa angka!");
            }
        }
    }
    
    /**
     * Helper method untuk input angka double dengan validasi
     */
    private double inputAngkaDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine();
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("✗ Input harus berupa angka!");
            }
        }
    }
    
    /**
     * Menutup scanner (dipanggil saat aplikasi selesai)
     */
    public void tutup() {
        scanner.close();
    }
}