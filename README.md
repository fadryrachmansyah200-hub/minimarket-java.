# Sistem Penjualan Minimarket (Java OOP + MySQL)

Latihan pemrograman berorientasi objek: **interface**, **implementasi polymorphism**, dan **koneksi JDBC ke MySQL**.

## Struktur Class

| Class | Keterangan |
|-------|-----------|
| `Transaksi` (interface) | Kontrak `prosesTransaksi()` |
| `Barang` | Data barang + `kurangiStok()` / `tambahStok()` |
| `PenjualanReguler` | Implementasi transaksi tanpa diskon |
| `PenjualanMember` | Implementasi transaksi dengan diskon member 10% |
| `KoneksiDB` | `getConnection()` ke database `db_minimarket` |
| `ItemTransaksi`, `TransaksiHelper` | Pendukung: keranjang, struk, simpan ke DB |
| `Main` | Input barang, transaksi (member + paket bundling), cetak struk |

## Cara Menjalankan

1. Import `database/db_minimarket.sql` ke MySQL.
2. Download [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) dan taruh file `.jar` di folder `lib/`.
3. Sesuaikan user/password di `src/KoneksiDB.java` bila perlu.
4. Compile & run:

```bash
javac -d out src/*.java

# Linux / macOS
java -cp "out:lib/*" Main

# Windows
java -cp "out;lib/*" Main
```

> Jika MySQL belum aktif, program tetap berjalan (tanpa penyimpanan ke database).

## Contoh Output

```
=== INPUT DATA BARANG ===
ID Barang : BRG001
Nama Barang : Aqua 600ml
Harga : 3000
Stok : 50
Data barang berhasil disimpan!

=== TRANSAKSI PENJUALAN ===
Kode Member (kosongkan jika non-member): MBR001
Pilih Paket Bundling? (Y/T): Y
Paket tersedia:
1. Hemat Sehat (Aqua + Roti) - Rp 8.000
Pilih Paket: 1
=== PENJUALAN MEMBER ===
Total Belanja : Rp 8.000
Diskon Member : Rp 800
Total Bayar : Rp 7.200
Metode Bayar : Tunai

=== STRUK TRANSAKSI ===
No. Transaksi : TRS001
...
Terima Kasih...
```
