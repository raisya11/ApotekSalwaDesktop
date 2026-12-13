package salwa.dao;

import salwa.model.DetailTransaksi;
import salwa.model.TransaksiStok;
import salwa.util.KoneksiDB;
import salwa.util.SessionUser;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransaksiStokDao {
    public void simpanTransaksi(TransaksiStok trx) throws Exception {
        SessionUser.requireAdmin();
        if (trx == null || !java.util.Objects.equals(SessionUser.idPengguna, trx.getIdPengguna()))
            throw new IllegalArgumentException("Pengguna transaksi tidak valid");
        if (!"Masuk".equals(trx.getJenisTransaksi()) && !"Keluar".equals(trx.getJenisTransaksi()))
            throw new IllegalArgumentException("Jenis transaksi tidak valid");
        if (trx.getDetails() == null || trx.getDetails().isEmpty())
            throw new IllegalArgumentException("Rincian obat belum diisi");
        for (DetailTransaksi item : trx.getDetails()) {
            if (item == null || item.getJumlah() <= 0 || item.getIdBatch() <= 0 || item.getKodeObat() == null)
                throw new IllegalArgumentException("Rincian obat tidak valid; jumlah harus positif");
        }
        String sqlHeader = "INSERT INTO transaksi_stok (no_transaksi, id_pengguna, tgl_transaksi, jenis_transaksi, keterangan) VALUES (?, ?, CURDATE(), ?, ?)";
        String sqlLockBatch = "SELECT b.jumlah_batch, b.tgl_kadaluarsa, o.harga_beli, o.harga_jual " +
                              "FROM batch_obat b JOIN obat o USING(kode_obat) WHERE b.id_batch=? AND b.kode_obat=? FOR UPDATE";
        String sqlUpdateBatch = "UPDATE batch_obat SET jumlah_batch = jumlah_batch + ? WHERE id_batch=?";
        String sqlSyncStok = "UPDATE stok_obat SET jumlah_tersedia = jumlah_tersedia + ?, terakhir_update=NOW() WHERE kode_obat=? AND jumlah_tersedia + ? >= 0";
        String sqlDetail = "INSERT INTO detail_transaksi (no_transaksi, kode_obat, id_batch, jumlah, subtotal) VALUES (?, ?, ?, ?, ?)";

        try (Connection c = KoneksiDB.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement psHeader = c.prepareStatement(sqlHeader)) {
                    psHeader.setString(1, trx.getNoTransaksi());
                    psHeader.setString(2, trx.getIdPengguna());
                    psHeader.setString(3, trx.getJenisTransaksi());
                    psHeader.setString(4, trx.getKeterangan());
                    psHeader.executeUpdate();
                }

                boolean isMasuk = "Masuk".equals(trx.getJenisTransaksi());
                for (DetailTransaksi d : trx.getDetails()) {
                    int stokBatch;
                    LocalDate tglEd;
                    BigDecimal harga;
                    try (PreparedStatement psLock = c.prepareStatement(sqlLockBatch)) {
                        psLock.setInt(1, d.getIdBatch());
                        psLock.setString(2, d.getKodeObat());
                        try (ResultSet rs = psLock.executeQuery()) {
                            if (!rs.next()) {
                                throw new IllegalStateException("Batch obat tidak ditemukan");
                            }
                            stokBatch = rs.getInt("jumlah_batch");
                            tglEd = rs.getDate("tgl_kadaluarsa").toLocalDate();
                            harga = isMasuk ? rs.getBigDecimal("harga_beli") : rs.getBigDecimal("harga_jual");
                        }
                    }

                    int delta = isMasuk ? d.getJumlah() : -d.getJumlah();
                    if ((long) stokBatch + delta < 0 || (long) stokBatch + delta > Integer.MAX_VALUE) {
                        throw new IllegalArgumentException("Stok obat tidak mencukupi pada batch terpilih");
                    }
                    if (!isMasuk && tglEd.isBefore(LocalDate.now())) {
                        String ket = trx.getKeterangan() == null ? "" : trx.getKeterangan().toLowerCase();
                        if (!ket.contains("retur") && !ket.contains("musnah")) {
                            throw new IllegalArgumentException("Batch kedaluwarsa hanya boleh dikeluarkan untuk retur / musnah");
                        }
                    }

                    try (PreparedStatement psUpdBatch = c.prepareStatement(sqlUpdateBatch)) {
                        psUpdBatch.setInt(1, delta);
                        psUpdBatch.setInt(2, d.getIdBatch());
                        if (psUpdBatch.executeUpdate() != 1) throw new IllegalStateException("Batch gagal diperbarui");
                    }

                    try (PreparedStatement psSync = c.prepareStatement(sqlSyncStok)) {
                        psSync.setInt(1, delta);
                        psSync.setString(2, d.getKodeObat());
                        psSync.setInt(3, delta);
                        if (psSync.executeUpdate() != 1) throw new IllegalStateException("Saldo stok tidak konsisten");
                    }

                    BigDecimal subtotal = harga.multiply(BigDecimal.valueOf(d.getJumlah()));
                    try (PreparedStatement psDet = c.prepareStatement(sqlDetail)) {
                        psDet.setString(1, trx.getNoTransaksi());
                        psDet.setString(2, d.getKodeObat());
                        psDet.setInt(3, d.getIdBatch());
                        psDet.setInt(4, d.getJumlah());
                        psDet.setBigDecimal(5, subtotal);
                        psDet.executeUpdate();
                    }
                }
                c.commit();
            } catch (Exception e) {
                try { c.rollback(); } catch (SQLException rollbackError) { e.addSuppressed(rollbackError); }
                throw e;
            }
        }
    }

    public Object[] getDashboardSummary() throws Exception {
        String sql = "SELECT " +
            "(SELECT COUNT(*) FROM obat), " +
            "(SELECT COUNT(*) FROM obat o JOIN stok_obat s USING(kode_obat) WHERE s.jumlah_tersedia <= o.stok_minimal), " +
            "(SELECT COUNT(*) FROM batch_obat WHERE jumlah_batch > 0 AND tgl_kadaluarsa <= DATE_ADD(CURDATE(), INTERVAL 180 DAY)), " +
            "(SELECT COUNT(*) FROM transaksi_stok WHERE tgl_transaksi = CURDATE())";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new Object[]{rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getInt(4)};
            }
        }
        return new Object[]{0, 0, 0, 0};
    }

    public List<Object[]> laporanMaster() throws Exception {
        String sql = "SELECT o.kode_obat, o.nama_obat, k.nama_kategori, p.nama_supplier, o.satuan, o.harga_beli, o.harga_jual, s.jumlah_tersedia " +
                             "FROM obat o JOIN kategori_obat k USING(id_kategori) JOIN supplier p USING(id_supplier) JOIN stok_obat s USING(kode_obat)";
        return queryRows(sql);
    }

    public List<Object[]> laporanMutasi(LocalDate awal, LocalDate akhir) throws Exception {
        String sql = "SELECT t.no_transaksi, t.tgl_transaksi, t.jenis_transaksi, u.nama_lengkap, o.nama_obat, b.no_batch, d.jumlah, d.subtotal, s.jumlah_tersedia " +
                             "FROM transaksi_stok t JOIN pengguna u USING(id_pengguna) JOIN detail_transaksi d USING(no_transaksi) " +
                             "JOIN obat o ON o.kode_obat=d.kode_obat JOIN batch_obat b ON b.id_batch=d.id_batch JOIN stok_obat s ON s.kode_obat=o.kode_obat " +
                             "WHERE t.tgl_transaksi BETWEEN ? AND ? ORDER BY t.tgl_transaksi";
        return queryRows(sql, awal.toString(), akhir.toString());
    }

    public List<Object[]> laporanKedaluwarsa() throws Exception {
        String sql = "SELECT o.kode_obat, o.nama_obat, b.no_batch, b.tgl_kadaluarsa, b.jumlah_batch, s.jumlah_tersedia, o.stok_minimal, " +
                             "CASE WHEN s.jumlah_tersedia <= o.stok_minimal THEN 'KRITIS' ELSE 'AMAN' END, " +
                             "CASE WHEN b.tgl_kadaluarsa < CURDATE() THEN 'KEDALUWARSA' WHEN b.tgl_kadaluarsa <= DATE_ADD(CURDATE(), INTERVAL 180 DAY) THEN 'NEAR ED' ELSE 'AMAN' END " +
                             "FROM obat o JOIN stok_obat s USING(kode_obat) LEFT JOIN batch_obat b USING(kode_obat) " +
                             "WHERE b.jumlah_batch > 0 AND b.tgl_kadaluarsa <= DATE_ADD(CURDATE(), INTERVAL 180 DAY) ORDER BY b.tgl_kadaluarsa";
        return queryRows(sql);
    }

    public List<Object[]> monitoringStok() throws Exception {
        String sql = "SELECT o.kode_obat, o.nama_obat, b.no_batch, b.tgl_kadaluarsa, b.jumlah_batch, " +
                     "s.jumlah_tersedia, o.stok_minimal, " +
                     "CASE WHEN s.jumlah_tersedia <= o.stok_minimal THEN 'KRITIS' ELSE 'AMAN' END, " +
                     "CASE WHEN b.tgl_kadaluarsa < CURDATE() THEN 'KEDALUWARSA' " +
                     "WHEN b.tgl_kadaluarsa <= DATE_ADD(CURDATE(), INTERVAL 180 DAY) THEN 'NEAR ED' ELSE 'AMAN' END " +
                     "FROM obat o JOIN stok_obat s USING(kode_obat) LEFT JOIN batch_obat b USING(kode_obat)";
        return queryRows(sql);
    }

    private List<Object[]> queryRows(String sql, Object... args) throws Exception {
        List<Object[]> list = new ArrayList<>();
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) {
                ps.setObject(i + 1, args[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                int cols = rs.getMetaData().getColumnCount();
                while (rs.next()) {
                    Object[] row = new Object[cols];
                    for (int i = 0; i < cols; i++) {
                        row[i] = rs.getObject(i + 1);
                    }
                    list.add(row);
                }
            }
        }
        return list;
    }
}
