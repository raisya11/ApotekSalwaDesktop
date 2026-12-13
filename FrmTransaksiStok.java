package salwa.view;

import salwa.dao.ObatDao;
import salwa.dao.TransaksiStokDao;
import salwa.model.BatchObat;
import salwa.model.DetailTransaksi;
import salwa.model.Obat;
import salwa.model.TransaksiStok;
import salwa.util.SessionUser;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FrmTransaksiStok extends JPanel {
    private final String jenisTransaksi;
    private final ObatDao obatDao = new ObatDao();
    private final TransaksiStokDao trxDao = new TransaksiStokDao();

    private final JTextField txtNoTrx = new JTextField(20);
    private final JTextField txtKeterangan = new JTextField(20);
    private final JComboBox<Obat> cmbObat = new JComboBox<>();
    private final JComboBox<BatchObat> cmbBatch = new JComboBox<>();
    private final JTextField txtJumlah = new JTextField("1", 10);
    private final JLabel lblTotal = new JLabel("TOTAL NILAI TRANSAKSI: Rp 0");

    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"Kode Obat", "Nama Obat", "ID Batch", "No. Batch", "Jumlah", "Subtotal"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public FrmTransaksiStok(String jenisTransaksi) {
        this.jenisTransaksi = jenisTransaksi;
        setLayout(new BorderLayout());

        txtNoTrx.setEditable(false);
        txtNoTrx.setText(generateNoTransaksi());

        JPanel top = new JPanel(new BorderLayout());
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 7));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("Nomor Transaksi")); form.add(txtNoTrx);
        form.add(new JLabel("Tanggal")); form.add(new JLabel(LocalDate.now().toString()));
        form.add(new JLabel("Jenis Transaksi")); form.add(new JLabel(jenisTransaksi));
        form.add(new JLabel("Keterangan")); form.add(txtKeterangan);
        form.add(new JLabel("Obat")); form.add(cmbObat);
        form.add(new JLabel("Batch")); form.add(cmbBatch);
        form.add(new JLabel("Jumlah (Qty)")); form.add(txtJumlah);
        top.add(form, BorderLayout.CENTER);

        JPanel detailBtns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambahItem = new JButton("Tambah ke Rincian");
        JButton btnHapusItem = new JButton("Hapus Rincian");
        detailBtns.add(btnTambahItem); detailBtns.add(btnHapusItem);
        top.add(detailBtns, BorderLayout.SOUTH);

        cmbObat.addActionListener(e -> muatBatch());
        btnTambahItem.addActionListener(e -> tambahRincian());
        btnHapusItem.addActionListener(e -> hapusRincian());

        table.setRowHeight(25);
        JPanel bottom = new JPanel(new BorderLayout());
        JPanel saveBtns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSimpan = new JButton("Simpan Transaksi");
        JButton btnBatal = new JButton("Batal");
        btnSimpan.addActionListener(e -> simpanTransaksi());
        btnBatal.addActionListener(e -> { model.setRowCount(0); txtKeterangan.setText(""); hitungTotal(); });
        saveBtns.add(btnSimpan); saveBtns.add(btnBatal);

        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 14f));
        lblTotal.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 15));
        bottom.add(saveBtns, BorderLayout.WEST);
        bottom.add(lblTotal, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        muatObat();
    }

    private String generateNoTransaksi() {
        return "TRX-" + LocalDate.now().toString().replace("-", "") + "-" + UUID.randomUUID().toString().substring(0, 7);
    }

    private void muatObat() {
        try {
            cmbObat.removeAllItems();
            for (Obat o : obatDao.findAll()) cmbObat.addItem(o);
            muatBatch();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void muatBatch() {
        try {
            cmbBatch.removeAllItems();
            Obat selected = (Obat) cmbObat.getSelectedItem();
            if (selected != null) {
                for (BatchObat b : obatDao.findBatchesByObat(selected.getKodeObat())) {
                    cmbBatch.addItem(b);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void tambahRincian() {
        try {
            Obat o = (Obat) cmbObat.getSelectedItem();
            BatchObat b = (BatchObat) cmbBatch.getSelectedItem();
            if (o == null || b == null) throw new IllegalArgumentException("Pilih obat dan batch terlebih dahulu");
            int qty = Integer.parseInt(txtJumlah.getText().trim());
            if (qty <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari 0");

            long pending = 0;
            for (int i = 0; i < model.getRowCount(); i++) {
                if (Integer.parseInt(model.getValueAt(i, 2).toString()) == b.getIdBatch()) {
                    pending += Integer.parseInt(model.getValueAt(i, 4).toString());
                }
            }
            if ("Keluar".equals(jenisTransaksi)) {
                if (pending + qty > b.getJumlahBatch()) {
                    throw new IllegalArgumentException("Stok obat tidak mencukupi pada batch ini");
                }
                if (b.getTglKadaluarsa().isBefore(LocalDate.now())) {
                    String ket = txtKeterangan.getText().toLowerCase();
                    if (!ket.contains("retur") && !ket.contains("musnah")) {
                        throw new IllegalArgumentException("Batch kedaluwarsa hanya untuk retur / musnah");
                    }
                }
            }
            BigDecimal harga = "Masuk".equals(jenisTransaksi) ? o.getHargaBeli() : o.getHargaJual();
            BigDecimal subtotal = harga.multiply(BigDecimal.valueOf(qty));
            model.addRow(new Object[]{o.getKodeObat(), o.getNamaObat(), b.getIdBatch(), b.getNoBatch(), qty, subtotal});
            hitungTotal();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hapusRincian() {
        if (table.getSelectedRow() >= 0) {
            model.removeRow(table.getSelectedRow());
            hitungTotal();
        }
    }

    private void hitungTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < model.getRowCount(); i++) {
            total = total.add(new BigDecimal(model.getValueAt(i, 5).toString()));
        }
        lblTotal.setText("TOTAL NILAI TRANSAKSI: Rp " + total.toPlainString());
    }

    private void simpanTransaksi() {
        try {
            if (model.getRowCount() == 0) throw new IllegalArgumentException("Rincian obat belum diisi");
            TransaksiStok trx = new TransaksiStok();
            trx.setNoTransaksi(txtNoTrx.getText());
            trx.setIdPengguna(SessionUser.idPengguna);
            trx.setJenisTransaksi(jenisTransaksi);
            trx.setKeterangan(txtKeterangan.getText().trim());

            List<DetailTransaksi> list = new ArrayList<>();
            for (int i = 0; i < model.getRowCount(); i++) {
                list.add(new DetailTransaksi(
                    model.getValueAt(i, 0).toString(),
                    Integer.parseInt(model.getValueAt(i, 2).toString()),
                    Integer.parseInt(model.getValueAt(i, 4).toString()),
                    new BigDecimal(model.getValueAt(i, 5).toString())
                ));
            }
            trx.setDetails(list);
            trxDao.simpanTransaksi(trx);

            model.setRowCount(0);
            txtNoTrx.setText(generateNoTransaksi());
            txtKeterangan.setText("");
            hitungTotal();
            muatBatch();
            JOptionPane.showMessageDialog(this, "Transaksi berhasil disimpan");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }
}
