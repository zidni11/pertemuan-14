import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {
    private static final int PERSEN_DISKON_UTAMA = 15;
    private static final int PERSEN_DISKON_POLIMORFIK = 25;
    private static final int PERSEN_DISKON_NOL = 0;
    private static final int JUMLAH_TRANSAKSI_DIHARAPKAN = 6;

    public static void main(String[] args)
            throws IOException, ClassNotFoundException, TransaksiTidakValidException {
        cetakJudul("DEMO PEMBAYARAN - PERTEMUAN 13");

        Checkout checkout = new Checkout();

        Transfer transferBca = new Transfer("TRX001", 150000, "BCA");
        Transfer transferMandiri = new Transfer("TRX004", 250000, "Mandiri");
        EWallet ewalletGoPay = new EWallet("TRX002", 75000, "GoPay");
        EWallet ewalletOvo = new EWallet("TRX005", 120000, "OVO");
        COD codBerbayar = new COD("TRX003", 90000, "Jl. Merdeka No. 10");
        COD codGratisOngkir = new COD("TRX006", 150000, "Jl. Sudirman No. 25");

        Produk produk1 = new Produk("PRD01", "Mechanical Keyboard", 450000);
        Produk produk2 = new Produk("PRD02", "Wireless Mouse", 150000);
        Produk produk3 = new Produk("PRD03", "Monitor 24 Inch", 1250000);

        ujiDapatDibayar(1, transferBca, transferMandiri, ewalletGoPay, ewalletOvo,
                codBerbayar, codGratisOngkir);
        ujiDapatDiskon(2, checkout, produk1, produk2, produk3);
        ujiProsesCheckout(3, checkout, transferBca, ewalletGoPay, codBerbayar);
        ujiCetakBukti(4, checkout, transferBca, transferMandiri, ewalletGoPay,
                ewalletOvo, codBerbayar, codGratisOngkir);
        ujiStruk(5, ewalletGoPay, ewalletOvo, codBerbayar, codGratisOngkir);
        ujiInvoice(6, transferBca, transferMandiri);
        ujiJumlahTransaksi(7, JUMLAH_TRANSAKSI_DIHARAPKAN);
        ujiStatusPesanan(8, transferBca);
        ujiWrapper(9, transferBca, ewalletGoPay);
        ujiCustomException(10, transferBca);
        ujiRiwayatTransaksi(11);
    }

    private static void cetakJudul(String teks) {
        System.out.println(Pembayaran.GARIS_PEMISAH);
        System.out.println(teks);
        System.out.println(Pembayaran.GARIS_PEMISAH);
        System.out.println();
    }

    private static void cetakSubJudul(int nomor, String teks) {
        System.out.println("[" + nomor + "] === " + teks + " ===");
        System.out.println(Pembayaran.GARIS_PEMISAH);
    }

    private static void ujiDapatDibayar(int nomor, DapatDibayar... daftar) {
        cetakSubJudul(nomor, "DapatDibayar");
        for (DapatDibayar item : daftar) {
            System.out.println("  " + item.getClass().getSimpleName() + " -> Total: "
                    + Pembayaran.formatRupiah(item.hitungTotalBayar()));
        }
        System.out.println();
    }

    private static void ujiDapatDiskon(int nomor, Checkout checkout,
            Produk produk1, Produk produk2, Produk produk3) {
        cetakSubJudul(nomor, "DapatDiskon");
        System.out.println(produk1);
        System.out.println("  Diskon " + PERSEN_DISKON_UTAMA + "%        : "
                + Pembayaran.formatRupiah(produk1.hitungDiskon(PERSEN_DISKON_UTAMA)));
        System.out.println("  Harga setelah " + PERSEN_DISKON_UTAMA + "% : "
                + Pembayaran.formatRupiah(produk1.hitungHargaSetelahDiskon(PERSEN_DISKON_UTAMA)));

        System.out.println("-- Diskon polimorfik via Checkout (" + PERSEN_DISKON_POLIMORFIK + "%) --");
        checkout.terapkanDiskon(List.of(produk3), PERSEN_DISKON_POLIMORFIK);

        System.out.println("-- Diskon nol persen (" + PERSEN_DISKON_NOL + "%) --");
        checkout.terapkanDiskon(List.of(produk2), PERSEN_DISKON_NOL);
        System.out.println();
    }

    private static void ujiProsesCheckout(int nomor, Checkout checkout, Pembayaran... daftar) {
        cetakSubJudul(nomor, "Proses Checkout (template method)");
        checkout.prosesCheckout(List.of(daftar));
        System.out.println();
    }

    private static void ujiCetakBukti(int nomor, Checkout checkout, CetakBukti... daftar) {
        cetakSubJudul(nomor, "CetakBukti (polimorfik)");
        checkout.cetakDaftarBukti(List.of(daftar));
        System.out.println();
    }

    private static void ujiStruk(int nomor, Struk... daftar) {
        cetakSubJudul(nomor, "Struk (extends CetakBukti)");
        for (Struk struk : daftar) {
            struk.cetakStruk();
            System.out.println(Pembayaran.GARIS_PEMISAH);
        }
        System.out.println();
    }

    private static void ujiInvoice(int nomor, Invoice... daftar) {
        cetakSubJudul(nomor, "Invoice (extends CetakBukti)");
        for (Invoice invoice : daftar) {
            invoice.cetakInvoice();
            System.out.println(Pembayaran.GARIS_PEMISAH);
        }
        System.out.println();
    }

    private static void ujiJumlahTransaksi(int nomor, int jumlahDiharapkan) {
        cetakSubJudul(nomor, "jumlahTransaksi (static)");
        Integer jumlah = Pembayaran.getJumlahTransaksi(); // autoboxing int -> Integer
        System.out.println("  Jumlah transaksi dibuat : " + jumlah);
        System.out.println("  Sesuai perkiraan        : " + jumlah.equals(jumlahDiharapkan));
        System.out.println();
    }

    private static void ujiStatusPesanan(int nomor, Pembayaran pembayaran)
            throws TransaksiTidakValidException {
        cetakSubJudul(nomor, "StatusPesanan");
        StatusPesanan status = pembayaran.getStatus();
        System.out.println("  Awal : " + status + " - " + status.getKeterangan());
        while (status != StatusPesanan.SELESAI) {
            status = pembayaran.majukanStatus();
            System.out.println("  Next : " + status + " - " + status.getKeterangan());
        }
        System.out.println();
    }

    private static void ujiWrapper(int nomor, Transfer transfer, EWallet ewallet) {
        cetakSubJudul(nomor, "Wrapper Class & Autoboxing");
        Double totalTransfer = transfer.hitungTotalBayar(); // autoboxing double -> Double
        Double totalEWallet = ewallet.hitungTotalBayar();   // autoboxing double -> Double
        double selisih = totalTransfer - totalEWallet;      // unboxing Double -> double

        System.out.println("  Total transfer (Double) : " + Pembayaran.formatRupiah(totalTransfer));
        System.out.println("  Total e-wallet (Double) : " + Pembayaran.formatRupiah(totalEWallet));
        System.out.println("  Selisih (unboxing)      : " + Pembayaran.formatRupiah(selisih));
        System.out.println("  Total sama? (.equals()) : " + totalTransfer.equals(totalEWallet));

        Integer kecilA = 100;
        Integer kecilB = 100;
        Integer besarA = 200;
        Integer besarB = 200;

        System.out.println("  100 == 100 (dalam cache)   : " + (kecilA == kecilB));
        System.out.println("  200 == 200 (di luar cache) : " + (besarA == besarB));
        System.out.println("  200.equals(200)            : " + besarA.equals(besarB));
        System.out.println();
    }

    private static void ujiCustomException(int nomor, Pembayaran transaksi)
            throws TransaksiTidakValidException {
        cetakSubJudul(nomor, "Custom Exception");
        try {
            new Transfer("TRX-BATAS", Pembayaran.BATAS_MAKSIMAL_TRANSAKSI + 1, "BCA")
                    .validasiTransaksi();
            System.out.println("  Tidak ada exception nominal (tidak diharapkan)");
        } catch (TransaksiTidakValidException e) {
            System.out.println("  Nominal melebihi batas : " + e.getMessage());
        }

        while (transaksi.getStatus() != StatusPesanan.SELESAI) {
            transaksi.majukanStatus();
        }
        try {
            transaksi.majukanStatus();
            System.out.println("  Status berhasil dimajukan (tidak diharapkan)");
        } catch (TransaksiTidakValidException e) {
            System.out.println("  Status sudah selesai   : " + e.getMessage());
        }
        System.out.println();
    }

    private static void ujiRiwayatTransaksi(int nomor)
            throws IOException, ClassNotFoundException, TransaksiTidakValidException {
        cetakSubJudul(nomor, "Riwayat Transaksi (Serializable)");
        Path berkas = Files.createTempFile("riwayat-transaksi-", ".ser");
        Path berkasTidakAda = berkas.resolveSibling("riwayat-tidak-ada.ser");
        try {
            RiwayatTransaksi riwayat = new RiwayatTransaksi(berkas);
            List<Pembayaran> transaksi = List.of(
                    new Transfer("TRX-R1", 150_000, "BCA"),
                    new EWallet("TRX-R2", 75_000, "GoPay"),
                    new COD("TRX-R3", 90_000, "Jl. Merdeka No. 10"),
                    new EWallet("TRX-R4", 120_000, "OVO"));

            riwayat.simpan(transaksi);
            List<Pembayaran> hasil = riwayat.muat();
            System.out.println("  Disimpan              : " + transaksi.size() + " transaksi");
            System.out.println("  Dimuat kembali        : " + hasil.size() + " transaksi");
            for (int i = 0; i < hasil.size(); i++) {
                Pembayaran p = hasil.get(i);
                System.out.println("  " + (i + 1) + ". " + p.getNomor() + " | "
                        + p.getClass().getSimpleName() + " | "
                        + Pembayaran.formatRupiah(p.hitungTotalBayar()));
            }

            Files.deleteIfExists(berkasTidakAda);
            List<Pembayaran> hasilKosong = new RiwayatTransaksi(berkasTidakAda).muat();
            System.out.println("  Berkas belum tersedia : " + hasilKosong.size()
                    + " transaksi (list kosong)");
        } finally {
            Files.deleteIfExists(berkas);
        }
        System.out.println();
    }
}
