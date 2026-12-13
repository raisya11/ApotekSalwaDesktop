package salwa.model;

public class Pengguna {
    private String idPengguna;
    private String namaLengkap;
    private String username;
    private String kataSandi;
    private String peran;
    private int aktif;

    public Pengguna() {}

    public Pengguna(String idPengguna, String namaLengkap, String username, String peran, int aktif) {
        this.idPengguna = idPengguna;
        this.namaLengkap = namaLengkap;
        this.username = username;
        this.peran = peran;
        this.aktif = aktif;
    }

    public String getIdPengguna() { return idPengguna; }
    public void setIdPengguna(String idPengguna) { this.idPengguna = idPengguna; }
    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getKataSandi() { return kataSandi; }
    public void setKataSandi(String kataSandi) { this.kataSandi = kataSandi; }
    public String getPeran() { return peran; }
    public void setPeran(String peran) { this.peran = peran; }
    public int getAktif() { return aktif; }
    public void setAktif(int aktif) { this.aktif = aktif; }
}
