import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Menyimpan dan memuat riwayat transaksi ke/dari berkas serialisasi.
 */
public class RiwayatTransaksi {
    private static final String PESAN_BERKAS_NULL = "Path berkas tidak boleh null";
    private static final String PESAN_DAFTAR_NULL = "Daftar transaksi tidak boleh null";
    private static final String PESAN_TRANSAKSI_NULL = "Daftar transaksi tidak boleh berisi null";
    private static final String PESAN_FORMAT_TIDAK_VALID = "Isi berkas riwayat transaksi tidak valid";

    private final Path berkas;

    /**
     * Membuat pengelola riwayat transaksi untuk berkas tertentu.
     *
     * @param berkas path berkas riwayat
     */
    public RiwayatTransaksi(Path berkas) {
        if (berkas == null) {
            throw new IllegalArgumentException(PESAN_BERKAS_NULL);
        }
        this.berkas = berkas;
    }

    /**
     * Menyimpan daftar transaksi ke berkas.
     *
     * @param daftarTransaksi daftar transaksi yang akan disimpan
     * @throws IOException jika terjadi kegagalan penulisan berkas
     * @throws TransaksiTidakValidException jika ada transaksi yang tidak valid
     */
    public void simpan(List<Pembayaran> daftarTransaksi)
            throws IOException, TransaksiTidakValidException {
        if (daftarTransaksi == null) {
            throw new IllegalArgumentException(PESAN_DAFTAR_NULL);
        }

        List<Pembayaran> salinan = new ArrayList<>();
        for (Pembayaran transaksi : daftarTransaksi) {
            if (transaksi == null) {
                throw new IllegalArgumentException(PESAN_TRANSAKSI_NULL);
            }
            transaksi.validasiTransaksi();
            salinan.add(transaksi);
        }

        Path induk = berkas.toAbsolutePath().getParent();
        if (induk != null) {
            Files.createDirectories(induk);
        }

        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(berkas))) {
            output.writeObject(salinan);
        }
    }

    /**
     * Memuat daftar transaksi dari berkas. Jika berkas belum ada, kembalikan
     * list kosong.
     *
     * @return daftar transaksi hasil pemuatan
     * @throws IOException jika terjadi kegagalan pembacaan atau format tidak valid
     * @throws ClassNotFoundException jika class transaksi tidak ditemukan
     */
    public List<Pembayaran> muat() throws IOException, ClassNotFoundException {
        if (Files.notExists(berkas)) {
            return new ArrayList<>();
        }

        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(berkas))) {
            Object data = input.readObject();
            if (!(data instanceof List)) {
                throw new IOException(PESAN_FORMAT_TIDAK_VALID);
            }

            List<Pembayaran> hasil = new ArrayList<>();
            for (Object item : (List<?>) data) {
                if (!(item instanceof Pembayaran)) {
                    throw new IOException(PESAN_FORMAT_TIDAK_VALID);
                }
                hasil.add((Pembayaran) item);
            }
            return hasil;
        }
    }

    public Path getBerkas() {
        return berkas;
    }
}
