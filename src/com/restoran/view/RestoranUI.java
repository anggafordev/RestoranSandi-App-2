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
        System.out.println("\n==========================================");
        System.out.println("       APLIKASI RESTORAN SANDI 2");
        System.out.println("==========================================");
        System.out.println("1. Input Menu Restoran");
        System.out.println("2. Pemesanan");
        System.out.println("3. Hitung Total Biaya");
        System.out.println("4. Cetak Struk Pesanan");
        System.out.println("5. Manajemen Menu Aplikasi");
        System.out.println("6. Keluar");
        System.out.println("==========================================");
    }

    /**
     * Menampilkan daftar menu berdasarkan kategori
     */
    public void tampilkanDaftarMenu() {
        System.out.println("\n================= DAFTAR MENU ==================");

        ArrayList<MenuItem> daftarMenu = menuService.getDaftarMenu();

        System.out.println("\n------------------- MAKANAN --------------------");
        int no = 1;
        for (int i = 0; i < daftarMenu.size(); i++) {
            MenuItem menu = daftarMenu.get(i);
            if (menu.getKategori().equals("makanan")) {
                System.out.printf("%d. %-20s Rp %,.0f\n",
                        (i + 1), menu.getNama(), menu.getHarga());
            }
        }

        System.out.println("\n------------------- MINUMAN --------------------");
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
     * Proses pemesanan - dengan loop untuk input multiple items
     */
    public void pemesanan() {
        System.out.println("\n================== PEMESANAN ===================");
        tampilkanDaftarMenu();

        boolean lanjutPesan = true;

        while (lanjutPesan) {
            int nomorMenu = inputAngka("\nMasukkan nomor menu (0 untuk selesai): ");

            if (nomorMenu == 0) {
                System.out.println("Pemesanan selesai.");
                lanjutPesan = false;
                break;
            }

            MenuItem menu = menuService.getMenuByIndex(nomorMenu - 1);

            if (menu == null) {
                System.out.println("✗ Nomor menu tidak valid!");
                continue;
            }

            int jumlah = inputAngka("Jumlah pesanan: ");

            if (jumlah <= 0) {
                System.out.println("✗ Jumlah harus lebih dari 0!");
                continue;
            }

            if (pesananService.tambahPesanan(menu, jumlah)) {
                System.out.println("✓ Pesanan berhasil ditambahkan!");

                // Tampilkan preview pesanan saat ini
                tampilkanPreviewPesanan();
            } else {
                System.out.println("✗ Gagal menambahkan pesanan!");
            }
        }

        // Tampilkan ringkasan akhir jika ada pesanan
        if (pesananService.adaPesanan()) {
            System.out.println("\n============== RINGKASAN PESANAN ===============");
            tampilkanPreviewPesanan();
        }
    }

    /**
     * Menampilkan preview pesanan yang sudah diinput
     */
    private void tampilkanPreviewPesanan() {
        if (!pesananService.adaPesanan()) {
            return;
        }
                                                
        System.out.println("\n-------------- PESANAN SAAT INI ---------------");
        ArrayList<ItemPesanan> daftarPesanan = pesananService.getDaftarPesanan();

        // Kelompokkan berdasarkan kategori
        System.out.println("\nMAKANAN:");
        int noMakanan = 1;
        for (ItemPesanan item : daftarPesanan) {
            if (item.getMenuItem().getKategori().equals("makanan")) {
                System.out.printf("%d. %s - Rp %,.0f x %d = Rp %,.0f\n",
                        noMakanan++,
                        item.getMenuItem().getNama(),
                        item.getMenuItem().getHarga(),
                        item.getJumlah(),
                        item.getTotalHarga());
            }
        }

        System.out.println("\nMINUMAN:");
        int noMinuman = 1;
        for (ItemPesanan item : daftarPesanan) {
            if (item.getMenuItem().getKategori().equals("minuman")) {
                System.out.printf("%d. %s - Rp %,.0f x %d = Rp %,.0f\n",
                        noMinuman++,
                        item.getMenuItem().getNama(),
                        item.getMenuItem().getHarga(),
                        item.getJumlah(),
                        item.getTotalHarga());
            }
        }

        System.out.println("----------------------------------------------");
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
        double promoMinuman = pembayaranService.hitungPromoMinuman(subtotal);
        double totalSebelumDiskon = subtotal + pajak + biayaPelayanan;
        double totalAkhir = pembayaranService.hitungTotal(subtotal);

        System.out.println("\n========================= MENGHITUNG TOTAL BIAYA =========================");

        // Tampilkan rincian pesanan
        System.out.println("\nRincian Pesanan:");
        ArrayList<ItemPesanan> daftarPesanan = pesananService.getDaftarPesanan();
        for (ItemPesanan item : daftarPesanan) {
            System.out.printf("%s x%d = Rp %,.0f\n",
                    item.getMenuItem().getNama(),
                    item.getJumlah(),
                    item.getTotalHarga());
        }

        System.out.println("\n-------------------------------------------------------------------------");
        System.out.printf("Subtotal: Rp %,.0f\n", subtotal);
        System.out.printf("Pajak (10%%): Rp %,.0f\n", pajak);
        System.out.printf("Biaya Pelayanan: Rp %,.0f\n", biayaPelayanan);
        System.out.printf("Total Sebelum Diskon: Rp %,.0f\n", totalSebelumDiskon);

        System.out.println();

        if (diskon > 0) {
            System.out.printf("Diskon 10%% (Total > Rp 100.000): -Rp %,.0f\n", diskon);
        }

        if (promoMinuman > 0) {
            String minumanGratis = pembayaranService.getMinumanGratis(subtotal);
            System.out.printf("Penawaran Beli 1 Gratis 1 untuk %s (Total > Rp 50.000): -Rp %,.0f\n",
                    minumanGratis, promoMinuman);
        }

        System.out.println("=========================================================================");
        System.out.printf("TOTAL BIAYA: Rp %,.0f\n", totalAkhir);
        System.out.println("=========================================================================");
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
        System.out.println("\n============== TAMBAH MENU BARU ================");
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
        System.out.println("\n=============== UBAH HARGA MENU ================");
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
        System.out.println("\n================= HAPUS MENU ===================");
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