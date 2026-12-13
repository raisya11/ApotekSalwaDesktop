package salwa.model;

public class KategoriObat {
    private String idKategori;
    private String namaKategori;
    private String keterangan;

    public KategoriObat() {}

    public KategoriObat(String idKategori, String namaKategori, String keterangan) {
        this.idKategori = idKategori;
        this.namaKategori = namaKategori;
        this.keterangan = keterangan;
    }

    public String getIdKategori() { return idKategori; }
    public void setIdKategori(String idKategori) { this.idKategori = idKategori; }
    public String getNamaKategori() { return namaKategori; }
    public void setNamaKategori(String namaKategori) { this.namaKategori = namaKategori; }
    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }

    @Override
    public String toString() { return idKategori + " - " + namaKategori; }
}
