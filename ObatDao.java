package salwa.dao;

import salwa.model.BatchObat;
import salwa.model.Obat;
import salwa.util.KoneksiDB;
import salwa.util.SessionUser;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ObatDao {
    public List<Obat> findAll() throws Exception {
        List<Obat> list = new ArrayList<>();
        String sql = "SELECT o.kode_obat, o.nama_obat, o.id_kategori, o.id_supplier, o.satuan, " +
                     "o.harga_beli, o.harga_jual, o.stok_minimal, s.jumlah_tersedia " +
                     "FROM obat o JOIN stok_obat s USING(kode_obat) ORDER BY o.kode_obat";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Obat o = new Obat();
                o.setKodeObat(rs.getString("kode_obat"));
                o.setNamaObat(rs.getString("nama_obat"));
                o.setIdKategori(rs.getString("id_kategori"));
                o.setIdSupplier(rs.getString("id_supplier"));
                o.setSatuan(rs.getString("satuan"));
                o.setHargaBeli(rs.getBigDecimal("harga_beli"));
                o.setHargaJual(rs.getBigDecimal("harga_jual"));
                o.setStokMinimal(rs.getInt("stok_minimal"));
                o.setJumlahTersedia(rs.getInt("jumlah_tersedia"));
                list.add(o);
            }
        }
        return list;
    }

    public List<Obat> search(String keyword) throws Exception {
        List<Obat> list = new ArrayList<>();
        String sql = "SELECT o.kode_obat, o.nama_obat, o.id_kategori, o.id_supplier, o.satuan, " +
                     "o.harga_beli, o.harga_jual, o.stok_minimal, s.jumlah_tersedia " +
                     "FROM obat o JOIN stok_obat s USING(kode_obat) " +
                     "WHERE o.kode_obat LIKE ? OR o.nama_obat LIKE ? ORDER BY o.kode_obat";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Obat o = new Obat();
                    o.setKodeObat(rs.getString("kode_obat"));
                    o.setNamaObat(rs.getString("nama_obat"));
                    o.setIdKategori(rs.getString("id_kategori"));
                    o.setIdSupplier(rs.getString("id_supplier"));
                    o.setSatuan(rs.getString("satuan"));
                    o.setHargaBeli(rs.getBigDecimal("harga_beli"));
                    o.setHargaJual(rs.getBigDecimal("harga_jual"));
                    o.setStokMinimal(rs.getInt("stok_minimal"));
                    o.setJumlahTersedia(rs.getInt("jumlah_tersedia"));
                    list.add(o);
                }
            }
        }
        return list;
    }

    public void insert(Obat o) throws Exception {
        SessionUser.requireAdmin();
        String sqlObat = "INSERT INTO obat (kode_obat, id_kategori, id_supplier, nama_obat, satuan, harga_beli, harga_jual, stok_minimal) VALUES (?,?,?,?,?,?,?,?)";
        String sqlStok = "INSERT INTO stok_obat (kode_obat, jumlah_tersedia) VALUES (?, 0)";
        try (Connection c = KoneksiDB.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps1 = c.prepareStatement(sqlObat);
                 PreparedStatement ps2 = c.prepareStatement(sqlStok)) {
                ps1.setString(1, o.getKodeObat());
                ps1.setString(2, o.getIdKategori());
                ps1.setString(3, o.getIdSupplier());
                ps1.setString(4, o.getNamaObat());
                ps1.setString(5, o.getSatuan());
                ps1.setBigDecimal(6, o.getHargaBeli());
                ps1.setBigDecimal(7, o.getHargaJual());
                ps1.setInt(8, o.getStokMinimal());
                ps1.executeUpdate();

                ps2.setString(1, o.getKodeObat());
                ps2.executeUpdate();
                c.commit();
            } catch (Exception e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void update(Obat o) throws Exception {
        SessionUser.requireAdmin();
        String sql = "UPDATE obat SET id_kategori=?, id_supplier=?, nama_obat=?, satuan=?, harga_beli=?, harga_jual=?, stok_minimal=? WHERE kode_obat=?";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, o.getIdKategori());
            ps.setString(2, o.getIdSupplier());
            ps.setString(3, o.getNamaObat());
            ps.setString(4, o.getSatuan());
            ps.setBigDecimal(5, o.getHargaBeli());
            ps.setBigDecimal(6, o.getHargaJual());
            ps.setInt(7, o.getStokMinimal());
            ps.setString(8, o.getKodeObat());
            ps.executeUpdate();
        }
    }

    public void delete(String kodeObat) throws Exception {
        SessionUser.requireAdmin();
        String sql = "DELETE FROM obat WHERE kode_obat=? AND NOT EXISTS (SELECT 1 FROM batch_obat WHERE kode_obat=? AND jumlah_batch > 0)";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kodeObat);
            ps.setString(2, kodeObat);
            if (ps.executeUpdate() != 1) {
                throw new IllegalStateException("Obat gagal dihapus karena stok masih tersedia");
            }
        }
    }

    public List<BatchObat> findBatchesByObat(String kodeObat) throws Exception {
        List<BatchObat> list = new ArrayList<>();
        String sql = "SELECT id_batch, kode_obat, no_batch, tgl_kadaluarsa, jumlah_batch FROM batch_obat WHERE kode_obat=? ORDER BY tgl_kadaluarsa";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kodeObat);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BatchObat b = new BatchObat();
                    b.setIdBatch(rs.getInt("id_batch"));
                    b.setKodeObat(rs.getString("kode_obat"));
                    b.setNoBatch(rs.getString("no_batch"));
                    b.setTglKadaluarsa(rs.getDate("tgl_kadaluarsa").toLocalDate());
                    b.setJumlahBatch(rs.getInt("jumlah_batch"));
                    list.add(b);
                }
            }
        }
        return list;
    }

    public void insertBatch(BatchObat b) throws Exception {
        SessionUser.requireAdmin();
        String sql = "INSERT INTO batch_obat (kode_obat, no_batch, tgl_kadaluarsa, jumlah_batch) VALUES (?,?,?,0)";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, b.getKodeObat());
            ps.setString(2, b.getNoBatch());
            ps.setDate(3, Date.valueOf(b.getTglKadaluarsa()));
            ps.executeUpdate();
        }
    }

    public void updateBatch(BatchObat b) throws Exception {
        SessionUser.requireAdmin();
        String sql = "UPDATE batch_obat SET no_batch=?, tgl_kadaluarsa=? WHERE id_batch=? AND kode_obat=?";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, b.getNoBatch());
            ps.setDate(2, Date.valueOf(b.getTglKadaluarsa()));
            ps.setInt(3, b.getIdBatch());
            ps.setString(4, b.getKodeObat());
            ps.executeUpdate();
        }
    }

    public void deleteBatch(int idBatch) throws Exception {
        SessionUser.requireAdmin();
        String sql = "DELETE FROM batch_obat WHERE id_batch=? AND jumlah_batch=0";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idBatch);
            if (ps.executeUpdate() != 1) {
                throw new IllegalStateException("Batch masih memiliki stok");
            }
        }
    }
}
