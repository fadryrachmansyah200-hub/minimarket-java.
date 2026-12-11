import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    // Katalog barang yang ada di memori (disinkronkan ke MySQL jika tersedia)
    private static final Map<String, Barang> katalog = new LinkedHashMap<>();

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        // Stok awal Roti untuk Paket Bundling (diisi otomatis)
        Barang roti = new Barang("BRG002", "Roti", 5000, 30);
        katalog.put(roti.getIdBarang(), roti);
        TransaksiHelper.simpanBarang(roti);

        inputDataBarang(input);
        transaksiPenjualan(input);

        input.close();
    }

    // ===== 1. Input Data Barang (Stok Awal) =====
    private static void inputDataBarang(Scanner input) {
        System.out.println("=== INPUT DATA BARANG ===");
        System.out.print("ID Barang : ");
        String id = input.nextLine().trim().toUpperCase();
        System.out.print("Nama Barang : ");
        String nama = input.nextLine().trim();
        double harga = bacaDouble(input, "Harga : ");
        int stok = bacaInt(input, "Stok : ");

        Barang barang = new Barang(id, nama, harga, stok);
        katalog.put(id, barang);
        TransaksiHelper.simpanBarang(barang);

        System.out.println("Data barang berhasil disimpan!");
    }

    // ===== 2. Transaksi Penjualan (Member + Paket Bundling) =====
    private static void transaksiPenjualan(Scanner input) {
        System.out.println();
        System.out.println("=== TRANSAKSI PENJUALAN ===");
        System.out.print("Kode Member (kosongkan jika non-member): ");
        String kodeMember = input.nextLine().trim();

        System.out.print("Pilih Paket Bundling? (Y/T): ");
        String pilihPaket = input.nextLine().trim();

        List<ItemTransaksi> items;
        if (pilihPaket.equalsIgnoreCase("Y")) {
            items = pilihPaket(input);
        } else {
            items = pilihManual(input);
        }

        if (items.isEmpty()) {
            System.out.println("Tidak ada barang yang dibeli. Transaksi dibatalkan.");
            return;
        }

        // Polymorphism: satu variabel interface, dua implementasi
        Transaksi transaksi;
        if (kodeMember.isEmpty()) {
            transaksi = new PenjualanReguler(items, input);
        } else {
            transaksi = new PenjualanMember(items, input, kodeMember);
        }

        try {
            transaksi.prosesTransaksi();
        } catch (IllegalArgumentException e) {
            System.out.println("Transaksi gagal: " + e.getMessage());
        }
    }

    // Paket 1: Hemat Sehat (Aqua + Roti)
    private static List<ItemTransaksi> pilihPaket(Scanner input) {
        List<ItemTransaksi> items = new ArrayList<>();
        Barang aqua = katalog.get("BRG001");
        Barang roti = katalog.get("BRG002");

        if (aqua == null || roti == null) {
            System.out.println("Paket tidak tersedia (butuh barang BRG001 dan BRG002).");
            return items;
        }

        double hargaPaket = aqua.getHarga() + roti.getHarga();
        System.out.println("Paket tersedia:");
        System.out.println("1. Hemat Sehat (Aqua + Roti) - " + TransaksiHelper.rupiah(hargaPaket));
        int pilihan = bacaInt(input, "Pilih Paket: ");

        if (pilihan == 1) {
            items.add(new ItemTransaksi(aqua, 1));
            items.add(new ItemTransaksi(roti, 1));
        } else {
            System.out.println("Paket tidak valid!");
        }
        return items;
    }

    // Tanpa paket: pilih barang satu per satu
    private static List<ItemTransaksi> pilihManual(Scanner input) {
        List<ItemTransaksi> items = new ArrayList<>();

        System.out.println("Daftar Barang:");
        for (Barang b : katalog.values()) {
            System.out.println(b.getIdBarang() + " - " + b.getNamaBarang() + " - "
                    + TransaksiHelper.rupiah(b.getHarga()) + " (stok " + b.getStok() + ")");
        }

        while (true) {
            System.out.print("ID Barang (kosongkan jika selesai): ");
            String id = input.nextLine().trim().toUpperCase();
            if (id.isEmpty()) break;

            Barang b = katalog.get(id);
            if (b == null) {
                System.out.println("Barang tidak ditemukan!");
                continue;
            }
            int jumlah = bacaInt(input, "Jumlah : ");
            if (jumlah <= 0) {
                System.out.println("Jumlah harus lebih dari 0!");
                continue;
            }

            // Gabungkan jika barang yang sama dipilih lagi
            boolean sudahAda = false;
            for (ItemTransaksi it : items) {
                if (it.getBarang() == b) {
                    it.tambahJumlah(jumlah);
                    sudahAda = true;
                    break;
                }
            }
            if (!sudahAda) items.add(new ItemTransaksi(b, jumlah));
        }
        return items;
    }

    // ===== Helper input angka =====
    private static int bacaInt(Scanner in, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(in.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Input harus berupa angka!");
            }
        }
    }

    private static double bacaDouble(Scanner in, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(in.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Input harus berupa angka!");
            }
        }
    }
}
