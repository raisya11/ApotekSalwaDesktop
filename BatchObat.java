package salwa.model;

import java.time.LocalDate;

public class BatchObat {
    private int idBatch;
    private String kodeObat;
    private String noBatch;
    private LocalDate tglKadaluarsa;
    private int jumlahBatch;

    public BatchObat() {}

    public int getIdBatch() { return idBatch; }
    public void setIdBatch(int idBatch) { this.idBatch = idBatch; }
    public String getKodeObat() { return kodeObat; }
    public void setKodeObat(String kodeObat) { this.kodeObat = kodeObat; }
    public String getNoBatch() { return noBatch; }
    public void setNoBatch(String noBatch) { this.noBatch = noBatch; }
    public LocalDate getTglKadaluarsa() { return tglKadaluarsa; }
    public void setTglKadaluarsa(LocalDate tglKadaluarsa) { this.tglKadaluarsa = tglKadaluarsa; }
    public int getJumlahBatch() { return jumlahBatch; }
    public void setJumlahBatch(int jumlahBatch) { this.jumlahBatch = jumlahBatch; }

    @Override
    public String toString() {
        return noBatch + " / " + tglKadaluarsa + " / stok " + jumlahBatch;
    }
}
