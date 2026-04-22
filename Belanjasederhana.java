import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

class Produk {
    private String nama;
    private double harga;
    private int stok;

    public Produk(String nama, double harga, int stok) {
        this.nama = nama;
        this.harga = harga;
        this.stok = stok;
    }

    public String getNama() { return nama; }
    public double getHarga() { return harga; }
    public int getStok() { return stok; }
    public void kurangiStok(int jml) { this.stok -= jml; }
}

public class Belanjasederhana {
    private static Map<String, Produk> gudang = new HashMap<>();
    private static ArrayList<Produk> keranjang = new ArrayList<>();
    private static double totalPendapatanHariIni = 0;
    private static int totalTransaksi = 0;
    private static Scanner input = new Scanner(System.in);

    // Database Sederhana
    static {
        gudang.put("Laptop", new Produk("Laptop", 7000000, 5));
        gudang.put("Mouse", new Produk("Mouse", 150000, 20));
        gudang.put("Keyboard", new Produk("Keyboard", 300000, 15));
    }

    public static void main(String[] args) {
        if (!loginSystem()) return;

        boolean running = true;
        while (running) {
            System.out.println("\n========= MEGA KASIR ENTERPRISE =========");
            System.out.println("1. Transaksi Baru (Belanja)");
            System.out.println("2. Manajemen Stok");
            System.out.println("3. Laporan Penjualan Hari Ini");
            System.out.println("4. Logout & Keluar");
            System.out.print("Pilih menu > ");

            String menu = input.nextLine();
            switch (menu) {
                case "1" -> prosesTransaksi();
                case "2" -> lihatStok();
                case "3" -> tampilkanLaporan();
                case "4" -> running = false;
                default -> System.out.println("⚠️ Pilihan tidak valid!");
            }
        }
    }

    private static boolean loginSystem() {
        System.out.println("--- LOGIN SYSTEM ---");
        System.out.print("Username: ");
        String user = input.nextLine();
        System.out.print("Password: ");
        String pass = input.nextLine();

        if (user.equals("admin") && pass.equals("1234")) {
            System.out.println("✅ Login Berhasil! Selamat bekerja.");
            return true;
        } else {
            System.out.println("❌ Login Gagal! Username/Password salah.");
            return false;
        }
    }

    private static void prosesTransaksi() {
        keranjang.clear();
        while (true) {
            lihatStok();
            System.out.print("Nama barang (ketik 'selesai' untuk bayar): ");
            String nama = input.nextLine();
            
            if (nama.equalsIgnoreCase("selesai")) break;

            if (gudang.containsKey(nama)) {
                Produk p = gudang.get(nama);
                if (p.getStok() > 0) {
                    keranjang.add(p);
                    p.kurangiStok(1);
                    System.out.println("✅ Ditambahkan.");
                } else {
                    System.out.println("❌ Stok Habis!");
                }
            } else {
                System.out.println("❌ Barang tidak ada.");
            }
        }

        if (!keranjang.isEmpty()) bayar();
    }

    private static void bayar() {
        double subtotal = keranjang.stream().mapToDouble(Produk::getHarga).sum();
        System.out.print("Member? (y/n): ");
        boolean isMember = input.nextLine().equalsIgnoreCase("y");
        double diskon = isMember ? subtotal * 0.1 : 0;
        double total = subtotal - diskon;

        System.out.printf("Total Tagihan: Rp%,.0f\n", total);
        System.out.print("Uang Tunai: ");
        double cash = Double.parseDouble(input.nextLine());

        if (cash >= total) {
            double kembalian = cash - total;
            System.out.printf("Kembalian: Rp%,.0f\n", kembalian);
            
            // Update Laporan
            totalPendapatanHariIni += total;
            totalTransaksi++;
            
            simpanStruk(total, cash, kembalian);
        } else {
            System.out.println("❌ Uang kurang! Transaksi dibatalkan.");
        }
    }

    private static void tampilkanLaporan() {
        System.out.println("\n======= LAPORAN PENJUALAN =======");
        System.out.println("Jumlah Transaksi : " + totalTransaksi);
        System.out.printf("Total Pendapatan : Rp%,.0f\n", totalPendapatanHariIni);
        System.out.println("=================================");
    }

    private static void lihatStok() {
        System.out.println("\nSTOK GUDANG:");
        gudang.forEach((k, v) -> System.out.printf("- %-10s: %d pcs\n", k, v.getStok()));
    }

    private static void simpanStruk(double t, double c, double k) {
        try (PrintWriter out = new PrintWriter(new FileWriter("last_receipt.txt"))) {
            out.println("=== STRUK PEMBAYARAN ===");
            out.println("Waktu: " + LocalDateTime.now());
            out.printf("TOTAL    : Rp%,.0f\n", t);
            out.printf("BAYAR    : Rp%,.0f\n", c);
            out.printf("KEMBALI  : Rp%,.0f\n", k);
            System.out.println("💾 Struk disimpan.");
        } catch (IOException e) {
            System.out.println("⚠️ Gagal simpan struk.");
        }
    }
}
