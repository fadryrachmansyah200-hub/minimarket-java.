import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/** Logika bersama: hitung total, struk, dan penyimpanan ke MySQL. */
public class TransaksiHelper {
    private static Boolean dbTersedia = null;
    private static int counterOffline = 1;

    public static String rupiah(double nilai) {
        NumberFormat nf = NumberFormat.getInstance(Locale.forLanguageTag("id-ID"));
        nf.setMaximumFractionDigits(0);
        return "Rp " + nf.format(nilai);
    }

    /** Membuka koneksi; null jika database tidak tersedia (program tetap jalan). */
    public static Connection bukaKoneksi() {
        if (Boolean.FALSE.equals(dbTersedia)) return null;
        Connection conn = KoneksiDB.getConnection();
        if (dbTersedia == null) {
            dbTersedia = (conn != null);
            if (conn == null) {
                System.out.println("[INFO] Database tidak tersedia, data tidak disimpan ke MySQL.");
            }
        }
        return conn;
    }

    public static double hitungTotal(List<ItemTransaksi> items) {
        double total = 0;
        for (ItemTransaksi it : items) total += it.getSubtotal();
        return total;
    }

    public static void validasiStok(List<ItemTransaksi> items) {
        for (ItemTransaksi it : items) {
            if (it.getBarang().getStok() < it.getJumlah()) {
                throw new IllegalArgumentException(
                        "Stok " + it.getBarang().getNamaBarang() + " tidak mencukupi!");
            }
        }
    }

    /** Bagian akhir transaksi: bayar, kurangi stok, simpan, cetak struk. */
    public static void selesaikan(List<ItemTransaksi> items, Scanner input,
                                  double total, double diskon, String statusMember) {
        double bayar = total - diskon;
        System.out.println("Total Bayar : " + rupiah(bayar));
        System.out.print("Metode Bayar : ");
        String metode = input.nextLine().trim();
        if (metode.isEmpty()) metode = "Tunai";

        for (ItemTransaksi it : items) {
            it.getBarang().kurangiStok(it.getJumlah());
        }

        String kode = buatKodeTransaksi();
        simpanTransaksi(kode, items, total, diskon, bayar, metode, statusMember);
        cetakStruk(kode, items, total, diskon, bayar);
    }

    public static void cetakStruk(String kode, List<ItemTransaksi> items,
                                  double total, double diskon, double bayar) {
        String tanggal = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));

        System.out.println();
        System.out.println("=== STRUK TRANSAKSI ===");
        System.out.println("No. Transaksi : " + kode);
        System.out.println("Tanggal : " + tanggal);
        for (int i = 0; i < items.size(); i++) {
            ItemTransaksi it = items.get(i);
            String label = (i == 0) ? "Item : " : "       ";
            System.out.println(label + it.getBarang().getNamaBarang() + " x " + it.getJumlah());
        }
        System.out.println("Total : " + rupiah(total));
        System.out.println("Diskon : " + rupiah(diskon));
        System.out.println("Bayar : " + rupiah(bayar));
        System.out.println("Terima Kasih...");
    }

    public static String buatKodeTransaksi() {
        int next = counterOffline++;
        try (Connection conn = bukaKoneksi()) {
            if (conn != null) {
                try (Statement st = conn.createStatement();
                     ResultSet rs = st.executeQuery(
                             "SELECT IFNULL(MAX(id_transaksi), 0) + 1 FROM transaksi")) {
                    if (rs.next()) next = rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal membuat kode transaksi dari DB: " + e.getMessage());
        }
        return String.format("TRS%03d", next);
    }

    public static void simpanBarang(Barang b) {
        String sql = "INSERT INTO barang (id_barang, nama_barang, harga, stok) VALUES (?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE nama_barang = VALUES(nama_barang), "
                + "harga = VALUES(harga), stok = VALUES(stok)";
        try (Connection conn = bukaKoneksi()) {
            if (conn == null) return;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, b.getIdBarang());
                ps.setString(2, b.getNamaBarang());
                ps.setDouble(3, b.getHarga());
                ps.setInt(4, b.getStok());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            System.out.println("Gagal menyimpan barang: " + e.getMessage());
        }
    }

    public static void simpanTransaksi(String kode, List<ItemTransaksi> items,
                                       double total, double diskon, double bayar,
                                       String metode, String statusMember) {
        try (Connection conn = bukaKoneksi()) {
            if (conn == null) return;
            conn.setAutoCommit(false);
            try {
                int idTransaksi;
                String sqlTrx = "INSERT INTO transaksi (kode_transaksi, total, diskon, total_bayar, "
                        + "metode_pembayaran, status_member) VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlTrx, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, kode);
                    ps.setDouble(2, total);
                    ps.setDouble(3, diskon);
                    ps.setDouble(4, bayar);
                    ps.setString(5, metode);
                    ps.setString(6, statusMember);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        idTransaksi = keys.getInt(1);
                    }
                }

                String sqlDetail = "INSERT INTO detail_transaksi (id_transaksi, id_barang, jumlah, harga, subtotal) "
                        + "VALUES (?, ?, ?, ?, ?)";
                String sqlStok = "UPDATE barang SET stok = ? WHERE id_barang = ?";
                for (ItemTransaksi it : items) {
                    try (PreparedStatement ps = conn.prepareStatement(sqlDetail)) {
                        ps.setInt(1, idTransaksi);
                        ps.setString(2, it.getBarang().getIdBarang());
                        ps.setInt(3, it.getJumlah());
                        ps.setDouble(4, it.getBarang().getHarga());
                        ps.setDouble(5, it.getSubtotal());
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = conn.prepareStatement(sqlStok)) {
                        ps.setInt(1, it.getBarang().getStok());
                        ps.setString(2, it.getBarang().getIdBarang());
                        ps.executeUpdate();
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("Gagal menyimpan transaksi: " + e.getMessage());
        }
    }
}
