package demo.model;

import java.io.Serializable;
import java.util.List;

/*Hasil 1x impor: berhasil (berapa baris) atau gagal (show daftar masalah) */
public class HasilImpor implements Serializable {
    private final boolean berhasil;
    private final String pesan;
    private final List<String> daftarError; // beberapa error pertama
    private final int errorLain; // sisa error yang tidak dishow di daftarErro

    private HasilImpor(boolean berhasil, String pesan, List<String> daftarError, int errorLain) {
        this.berhasil = berhasil;
        this.pesan = pesan;
        this.daftarError = daftarError;
        this.errorLain = errorLain;
    }

    public static HasilImpor sukses(String label, int jumlah) {
        return new HasilImpor(true, "Berhasil mengimpor " + jumlah + " baris ke tabel " + label + ".", List.of(), 0);
    }

    public static HasilImpor gagal(String pesan, List<String> daftarError, int errorLain) {
        return new HasilImpor(false, pesan, daftarError, errorLain);
    }

    public boolean isBerhasil() { return berhasil; }
    public String getPesan() { return pesan; }
    public List<String> getDaftarError() { return daftarError; }
    public int getErrorLain() { return errorLain; }
}