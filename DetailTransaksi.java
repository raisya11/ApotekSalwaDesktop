package salwa.model;

import java.math.BigDecimal;

public class DetailTransaksi {
    private int idDetail;
    private String noTransaksi;
    private String kodeObat;
    private int idBatch;
    private int jumlah;
    private BigDecimal subtotal;

    public DetailTransaksi() {}

    public DetailTransaksi(String kodeObat, int idBatch, int jumlah, BigDecimal subtotal) {
        this.kodeObat = kodeObat;
        this.idBatch = idBatch;
        this.jumlah = jumlah;
        this.subtotal = subtotal;
    }

    public int getIdDetail() { return idDetail; }
    public void setIdDetail(int idDetail) { this.idDetail = idDetail; }
    public String getNoTransaksi() { return noTransaksi; }
    public void setNoTransaksi(String noTransaksi) { this.noTransaksi = noTransaksi; }
    public String getKodeObat() { return kodeObat; }
    public void setKodeObat(String kodeObat) { this.kodeObat = kodeObat; }
    public int getIdBatch() { return idBatch; }
    public void setIdBatch(int idBatch) { this.idBatch = idBatch; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { this.jumlah = jumlah; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
}
