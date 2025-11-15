// File: src/com/restoran/model/MenuItem.java
package com.restoran.model;

/**
 * Class MenuItem merepresentasikan item menu di restoran
 * Berisi informasi nama, harga, dan kategori menu
 */
public class MenuItem {
    // Atribut private untuk enkapsulasi data
    private String nama;      // Nama menu (contoh: "Nasi Goreng")
    private double harga;     // Harga menu (contoh: 25000.0)
    private String kategori;  // Kategori: "makanan" atau "minuman"
    
    /**
     * Constructor untuk membuat objek MenuItem
     * @param nama - Nama menu
     * @param harga - Harga menu
     * @param kategori - Kategori menu (makanan/minuman)
     */
    public MenuItem(String nama, double harga, String kategori) {
        this.nama = nama;
        this.harga = harga;
        this.kategori = kategori;
    }
    
    // Getter methods - untuk mengakses atribut private
    
    /**
     * Mengambil nama menu
     * @return String nama menu
     */
    public String getNama() {
        return nama;
    }
    
    /**
     * Mengambil harga menu
     * @return double harga menu
     */
    public double getHarga() {
        return harga;
    }
    
    /**
     * Mengambil kategori menu
     * @return String kategori menu
     */
    public String getKategori() {
        return kategori;
    }
    
    // Setter method - untuk mengubah nilai atribut
    
    /**
     * Mengubah harga menu
     * @param harga - Harga baru
     */
    public void setHarga(double harga) {
        this.harga = harga;
    }
    
    /**
     * Override method toString untuk menampilkan info menu
     * @return String representasi objek MenuItem
     */
    @Override
    public String toString() {
        return String.format("%s - Rp %,.0f (%s)", nama, harga, kategori);
    }
}