package salwa.model;

public class Supplier {
    private String idSupplier;
    private String namaSupplier;
    private String alamat;
    private String noTelp;

    public Supplier() {}

    public Supplier(String idSupplier, String namaSupplier, String alamat, String noTelp) {
        this.idSupplier = idSupplier;
        this.namaSupplier = namaSupplier;
        this.alamat = alamat;
        this.noTelp = noTelp;
    }

    public String getIdSupplier() { return idSupplier; }
    public void setIdSupplier(String idSupplier) { this.idSupplier = idSupplier; }
    public String getNamaSupplier() { return namaSupplier; }
    public void setNamaSupplier(String namaSupplier) { this.namaSupplier = namaSupplier; }
    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }
    public String getNoTelp() { return noTelp; }
    public void setNoTelp(String noTelp) { this.noTelp = noTelp; }

    @Override
    public String toString() { return idSupplier + " - " + namaSupplier; }
}
