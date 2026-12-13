package salwa.dao;

import salwa.model.Supplier;
import salwa.util.KoneksiDB;
import salwa.util.SessionUser;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SupplierDao {
    public List<Supplier> findAll() throws Exception {
        List<Supplier> list = new ArrayList<>();
        String sql = "SELECT id_supplier, nama_supplier, alamat, no_telp FROM supplier ORDER BY id_supplier";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Supplier(
                    rs.getString("id_supplier"),
                    rs.getString("nama_supplier"),
                    rs.getString("alamat"),
                    rs.getString("no_telp")
                ));
            }
        }
        return list;
    }

    public void insert(Supplier s) throws Exception {
        SessionUser.requireAdmin();
        String sql = "INSERT INTO supplier (id_supplier, nama_supplier, alamat, no_telp) VALUES (?,?,?,?)";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getIdSupplier());
            ps.setString(2, s.getNamaSupplier());
            ps.setString(3, s.getAlamat());
            ps.setString(4, s.getNoTelp());
            ps.executeUpdate();
        }
    }

    public void update(Supplier s) throws Exception {
        SessionUser.requireAdmin();
        String sql = "UPDATE supplier SET nama_supplier=?, alamat=?, no_telp=? WHERE id_supplier=?";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getNamaSupplier());
            ps.setString(2, s.getAlamat());
            ps.setString(3, s.getNoTelp());
            ps.setString(4, s.getIdSupplier());
            ps.executeUpdate();
        }
    }

    public void delete(String idSupplier) throws Exception {
        SessionUser.requireAdmin();
        String sql = "DELETE FROM supplier WHERE id_supplier=?";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, idSupplier);
            ps.executeUpdate();
        }
    }
}
