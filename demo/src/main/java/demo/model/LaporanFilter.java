package demo.model;

import java.util.List;

/** Option filtering yang sedang dipakai + isi dropdown-nya*/
public class LaporanFilter {
    // yang sedang dipilih ("" = tidak lagi dipakai)
    public final String jenis;
    public final String provinsi;
    public final String tanggal; // yyyy-MM-dd

    // isi dropdown
    public final List<Option> optionJenis;
    public final List<Option> optionProvinsi;

    public final String query; // "&jenis=1&tanggal=..." untuk link pagenav (arrow) halaman; "" =
    //  tanpa filter
    public final boolean usingFilter; // min. using 1 filter = true

    public LaporanFilter(String jenis, String provinsi, String tanggal,
                         List<Option> optionJenis, List<Option> optionProvinsi, String query) {
        this.jenis = jenis;
        this.provinsi = provinsi;
        this.tanggal = tanggal;
        this.optionJenis = optionJenis;
        this.optionProvinsi = optionProvinsi;
        this.query = query;
        this.usingFilter = !query.isEmpty();
    }

    public String getJenis() {return jenis;}
    public String getProvinsi() {return provinsi;}
    public String getTanggal() {return tanggal;}
    public List<Option> getOptionJenis() {return optionJenis;}
    public List<Option> getOptionProvinsi() {return optionProvinsi;}
    public String getQuery() {return query;}
    public boolean usingFilter() {return usingFilter;}
}