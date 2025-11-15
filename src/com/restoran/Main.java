// File: src/com/restoran/Main.java
package com.restoran;

import com.restoran.service.MenuService;
import com.restoran.service.PesananService;
import com.restoran.service.PembayaranService;
import com.restoran.view.RestoranUI;

/**
 * Main class - Entry point aplikasi restoran
 * Menginisialisasi semua service dan menjalankan UI
 * 
 * @author Your Name
 * @version 1.0
 */
public class Main {
    
    /**
     * Method main - titik mulai eksekusi program
     * @param args - Command line arguments
     */
    public static void main(String[] args) {
        // Banner aplikasi
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║    SELAMAT DATANG DI APLIKASI          ║");
        System.out.println("║       RESTORAN SANDI 2                 ║");
        System.out.println("╚════════════════════════════════════════╝");
        
        // Inisialisasi semua service layer
        MenuService menuService = new MenuService();
        PesananService pesananService = new PesananService();
        PembayaranService pembayaranService = new PembayaranService(pesananService);
        
        // Inisialisasi UI layer dengan semua service
        RestoranUI ui = new RestoranUI(menuService, pesananService, pembayaranService);
        
        // Variable untuk kontrol loop aplikasi
        boolean running = true;
        
        // Main application loop
        while (running) {
            // Tampilkan menu utama
            ui.tampilkanMenuUtama();
            
            // Baca input pilihan user
            System.out.print("Pilih menu: ");
            String input = System.console() != null ? 
                          System.console().readLine() : 
                          new java.util.Scanner(System.in).nextLine();
            
            try {
                int pilihan = Integer.parseInt(input);
                
                // Proses pilihan menu dengan switch-case
                switch (pilihan) {
                    case 1:
                        // Fitur 1: Input Menu Restoran
                        ui.inputMenuRestoran();
                        break;
                        
                    case 2:
                        // Fitur 2: Pemesanan
                        ui.pemesanan();
                        break;
                        
                    case 3:
                        // Fitur 3: Hitung Total Biaya
                        ui.tampilkanTotalBiaya();
                        break;
                        
                    case 4:
                        // Fitur 4: Cetak Struk Pesanan
                        ui.cetakStrukPesanan();
                        break;
                        
                    case 5:
                        // Fitur 5: Manajemen Menu Aplikasi
                        ui.manajemenMenu();
                        break;
                        
                    case 6:
                        // Keluar dari aplikasi
                        System.out.println("\n╔════════════════════════════════════════╗");
                        System.out.println("║    Terima kasih telah menggunakan      ║");
                        System.out.println("║      Aplikasi Restoran Sandi 2         ║");
                        System.out.println("╚════════════════════════════════════════╝");
                        running = false; // Set false untuk keluar dari loop
                        break;
                        
                    default:
                        // Pilihan tidak valid
                        System.out.println("\n✗ Pilihan tidak valid! Silakan pilih 1-6.");
                }
                
            } catch (NumberFormatException e) {
                // Handle error jika input bukan angka
                System.out.println("\n✗ Input harus berupa angka! Silakan coba lagi.");
            } catch (Exception e) {
                // Handle error lainnya
                System.out.println("\n✗ Terjadi kesalahan: " + e.getMessage());
            }
            
            // Pause sebentar agar user bisa membaca output
            if (running) {
                System.out.println("\nTekan Enter untuk melanjutkan...");
                try {
                    System.in.read();
                } catch (Exception e) {
                    // Ignore
                }
            }
        }
        
        // Cleanup - tutup resource yang digunakan
        ui.tutup();
        
        // Exit program
        System.exit(0);
    }
}