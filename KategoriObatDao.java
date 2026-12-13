package salwa.dao;

import salwa.model.KategoriObat;
import salwa.util.KoneksiDB;
import salwa.util.SessionUser;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KategoriObatDao {
    public List<KategoriObat> findAll() throws Exception {
        List<KategoriObat> list = new ArrayList<>();
        String sql = "SELECT id_kategori, nama_kategori, keterangan FROM kategori_obat ORDER BY id_kategori";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new KategoriObat(
                    rs.getString("id_kategori"),
                    rs.getString("nama_kategori"),
                    rs.getString("keterangan")
                ));
            }
        }
        return list;
    }

    public void insert(KategoriObat k) throws Exception {
        SessionUser.requireAdmin();
        String sql = "INSERT INTO kategori_obat (id_kategori, nama_kategori, keterangan) VALUES (?,?,?)";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getIdKategori());
            ps.setString(2, k.getNamaKategori());
            ps.setString(3, k.getKeterangan());
            ps.executeUpdate();
        }
    }

    public void update(KategoriObat k) throws Exception {
        SessionUser.requireAdmin();
        String sql = "UPDATE kategori_obat SET nama_kategori=?, keterangan=? WHERE id_kategori=?";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getNamaKategori());
            ps.setString(2, k.getKeterangan());
            ps.setString(3, k.getIdKategori());
            ps.executeUpdate();
        }
    }

    public void delete(String idKategori) throws Exception {
        SessionUser.requireAdmin();
        String sql = "DELETE FROM kategori_obat WHERE id_kategori=?";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, idKategori);
            ps.executeUpdate();
        }
    }
}
