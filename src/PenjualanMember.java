import java.util.List;
import java.util.Scanner;

public class PenjualanMember implements Transaksi {
    private static final double DISKON_MEMBER = 0.10; // diskon 10%

    private final List<ItemTransaksi> items;
    private final Scanner input;
    private final String kodeMember;

    public PenjualanMember(List<ItemTransaksi> items, Scanner input, String kodeMember) {
        this.items = items;
        this.input = input;
        this.kodeMember = kodeMember;
    }

    @Override
    public void prosesTransaksi() {
        System.out.println("=== PENJUALAN MEMBER ===");
        // proses penjualan dengan diskon
        TransaksiHelper.validasiStok(items);
        double total = TransaksiHelper.hitungTotal(items);
        double diskon = total * DISKON_MEMBER;

        System.out.println("Total Belanja : " + TransaksiHelper.rupiah(total));
        System.out.println("Diskon Member : " + TransaksiHelper.rupiah(diskon));

        String status = "MEMBER-" + kodeMember;
        if (status.length() > 20) status = status.substring(0, 20);
        TransaksiHelper.selesaikan(items, input, total, diskon, status);
    }
}
