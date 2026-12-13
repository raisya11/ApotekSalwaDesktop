package salwa.util;

public final class SessionUser {
    public static String idPengguna;
    public static String namaLengkap;
    public static String peran;

    private SessionUser() {}

    public static void requireAdmin() {
        if (!isAdmin() || idPengguna == null) throw new SecurityException("Akses khusus Admin");
    }
    public static void requirePemilik() {
        if (!isPemilik() || idPengguna == null) throw new SecurityException("Akses khusus Pemilik");
    }
    public static void clear() {
        idPengguna = null; namaLengkap = null; peran = null;
    }

    public static boolean isAdmin() {
        return "Admin".equals(peran);
    }

    public static boolean isPemilik() {
        return "Pemilik".equals(peran);
    }
}
