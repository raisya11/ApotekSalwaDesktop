package salwa.dao;

import salwa.model.Pengguna;
import salwa.util.KoneksiDB;
import salwa.util.SessionUser;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PenggunaDao {
    public Pengguna login(String username, String plainPassword) throws Exception {
        String sql = "SELECT id_pengguna, nama_lengkap, username, peran, aktif FROM pengguna WHERE username=? AND kata_sandi=? AND aktif=1";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, KoneksiDB.hashSHA256(plainPassword));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Pengguna(
                        rs.getString("id_pengguna"),
                        rs.getString("nama_lengkap"),
                        rs.getString("username"),
                        rs.getString("peran"),
                        rs.getInt("aktif")
                    );
                }
            }
        }
        return null;
    }

    public boolean gantiPassword(String idPengguna, String oldPass, String newPass) throws Exception {
        String sql = "UPDATE pengguna SET kata_sandi=? WHERE id_pengguna=? AND kata_sandi=?";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, KoneksiDB.hashSHA256(newPass));
            ps.setString(2, idPengguna);
            ps.setString(3, KoneksiDB.hashSHA256(oldPass));
            return ps.executeUpdate() == 1;
        }
    }

    public List<Pengguna> findAll() throws Exception {
        List<Pengguna> list = new ArrayList<>();
        String sql = "SELECT id_pengguna, nama_lengkap, username, peran, aktif FROM pengguna ORDER BY id_pengguna";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Pengguna(
                    rs.getString("id_pengguna"),
                    rs.getString("nama_lengkap"),
                    rs.getString("username"),
                    rs.getString("peran"),
                    rs.getInt("aktif")
                ));
            }
        }
        return list;
    }

    public void insert(Pengguna p) throws Exception {
        SessionUser.requirePemilik();
        String sql = "INSERT INTO pengguna (id_pengguna, nama_lengkap, username, kata_sandi, peran, aktif) VALUES (?,?,?,?,?,?)";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getIdPengguna());
            ps.setString(2, p.getNamaLengkap());
            ps.setString(3, p.getUsername());
            ps.setString(4, KoneksiDB.hashSHA256(p.getKataSandi()));
            ps.setString(5, p.getPeran());
            ps.setInt(6, p.getAktif());
            ps.executeUpdate();
        }
    }

    public void update(Pengguna p, boolean updatePassword) throws Exception {
        SessionUser.requirePemilik();
        String sql = updatePassword
            ? "UPDATE pengguna SET nama_lengkap=?, username=?, peran=?, aktif=?, kata_sandi=? WHERE id_pengguna=?"
            : "UPDATE pengguna SET nama_lengkap=?, username=?, peran=?, aktif=? WHERE id_pengguna=?";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNamaLengkap());
            ps.setString(2, p.getUsername());
            ps.setString(3, p.getPeran());
            ps.setInt(4, p.getAktif());
            if (updatePassword) {
                ps.setString(5, KoneksiDB.hashSHA256(p.getKataSandi()));
                ps.setString(6, p.getIdPengguna());
            } else {
                ps.setString(5, p.getIdPengguna());
            }
            ps.executeUpdate();
        }
    }

    public void delete(String idPengguna) throws Exception {
        SessionUser.requirePemilik();
        String sql = "DELETE FROM pengguna WHERE id_pengguna=?";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, idPengguna);
            ps.executeUpdate();
        }
    }
}
