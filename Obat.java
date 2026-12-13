package salwa.model;

import java.math.BigDecimal;

public class Obat {
    private String kodeObat;
    private String idKategori;
    private String idSupplier;
    private String namaObat;
    private String satuan;
    private BigDecimal hargaBeli;
    private BigDecimal hargaJual;
    private int stokMinimal;
    private int jumlahTersedia;

    public Obat() {}

    public String getKodeObat() { return kodeObat; }
    public void setKodeObat(String kodeObat) { this.kodeObat = kodeObat; }
    public String getIdKategori() { return idKategori; }
    public void setIdKategori(String idKategori) { this.idKategori = idKategori; }
    public String getIdSupplier() { return idSupplier; }
    public void setIdSupplier(String idSupplier) { this.idSupplier = idSupplier; }
    public String getNamaObat() { return namaObat; }
    public void setNamaObat(String namaObat) { this.namaObat = namaObat; }
    public String getSatuan() { return satuan; }
    public void setSatuan(String satuan) { this.satuan = satuan; }
    public BigDecimal getHargaBeli() { return hargaBeli; }
    public void setHargaBeli(BigDecimal hargaBeli) { this.hargaBeli = hargaBeli; }
    public BigDecimal getHargaJual() { return hargaJual; }
    public void setHargaJual(BigDecimal hargaJual) { this.hargaJual = hargaJual; }
    public int getStokMinimal() { return stokMinimal; }
    public void setStokMinimal(int stokMinimal) { this.stokMinimal = stokMinimal; }
    public int getJumlahTersedia() { return jumlahTersedia; }
    public void setJumlahTersedia(int jumlahTersedia) { this.jumlahTersedia = jumlahTersedia; }

    @Override
    public String toString() { return kodeObat + " - " + namaObat; }
}
