import java.util.List;
import java.util.Scanner;

public class PenjualanReguler implements Transaksi {
    private final List<ItemTransaksi> items;
    private final Scanner input;

    public PenjualanReguler(List<ItemTransaksi> items, Scanner input) {
        this.items = items;
        this.input = input;
    }

    @Override
    public void prosesTransaksi() {
        System.out.println("=== PENJUALAN REGULER ===");
        // proses penjualan biasa (tanpa diskon)
        TransaksiHelper.validasiStok(items);
        double total = TransaksiHelper.hitungTotal(items);
        double diskon = 0;

        System.out.println("Total Belanja : " + TransaksiHelper.rupiah(total));
        System.out.println("Diskon : " + TransaksiHelper.rupiah(diskon));

        TransaksiHelper.selesaikan(items, input, total, diskon, "NON-MEMBER");
    }
}
