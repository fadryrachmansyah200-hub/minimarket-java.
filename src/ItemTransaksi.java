/** Satu baris item dalam keranjang belanja. */
public class ItemTransaksi {
    private final Barang barang;
    private int jumlah;

    public ItemTransaksi(Barang barang, int jumlah) {
        this.barang = barang;
        this.jumlah = jumlah;
    }

    public Barang getBarang() { return barang; }
    public int getJumlah() { return jumlah; }
    public void tambahJumlah(int tambah) { this.jumlah += tambah; }
    public double getSubtotal() { return barang.getHarga() * jumlah; }
}
