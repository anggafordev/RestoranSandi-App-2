// File: src/com/restoran/model/ItemPesanan.java
package com.restoran.model;

/**
 * Class ItemPesanan merepresentasikan item dalam pesanan pelanggan
 * Berisi informasi menu yang dipesan dan jumlahnya
 */
public class ItemPesanan {
    // Atribut private
    private MenuItem menuItem;  // Objek MenuItem yang dipesan
    private int jumlah;         // Jumlah item yang dipesan
    
    /**
     * Constructor untuk membuat objek ItemPesanan
     * @param menuItem - Menu yang dipesan
     * @param jumlah - Jumlah pesanan
     */
    public ItemPesanan(MenuItem menuItem, int jumlah) {
        this.menuItem = menuItem;
        this.jumlah = jumlah;
    }
    
    // Getter methods
    
    /**
     * Mengambil objek MenuItem
     * @return MenuItem yang dipesan
     */
    public MenuItem getMenuItem() {
        return menuItem;
    }
    
    /**
     * Mengambil jumlah pesanan
     * @return int jumlah pesanan
     */
    public int getJumlah() {
        return jumlah;
    }
    
    /**
     * Menghitung total harga untuk item pesanan ini
     * Total = harga × jumlah
     * @return double total harga
     */
    public double getTotalHarga() {
        return menuItem.getHarga() * jumlah;
    }
    
    /**
     * Override method toString untuk menampilkan info pesanan
     * @return String representasi objek ItemPesanan
     */
    @Override
    public String toString() {
        return String.format("%s x%d = Rp %,.0f", 
            menuItem.getNama(), 
            jumlah, 
            getTotalHarga());
    }
}