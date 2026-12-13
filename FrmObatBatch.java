package salwa.view;

import salwa.dao.KategoriObatDao;
import salwa.dao.ObatDao;
import salwa.dao.SupplierDao;
import salwa.model.BatchObat;
import salwa.model.KategoriObat;
import salwa.model.Obat;
import salwa.model.Supplier;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class FrmObatBatch extends JPanel {
    private final FrmUtama parentFrame;
    private final ObatDao obatDao = new ObatDao();
    private final KategoriObatDao kategoriDao = new KategoriObatDao();
    private final SupplierDao supplierDao = new SupplierDao();

    private final JTextField txtKode = new JTextField(20);
    private final JTextField txtNama = new JTextField(20);
    private final JComboBox<KategoriObat> cmbKategori = new JComboBox<>();
    private final JComboBox<Supplier> cmbSupplier = new JComboBox<>();
    private final JTextField txtSatuan = new JTextField(20);
    private final JTextField txtHargaBeli = new JTextField(20);
    private final JTextField txtHargaJual = new JTextField(20);
    private final JTextField txtStokMin = new JTextField(20);
    private final JTextField txtCari = new JTextField(20);

    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"Kode", "Nama", "Kategori ID", "Supplier ID", "Satuan", "Harga Beli", "Harga Jual", "Minimum", "Stok"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public FrmObatBatch(FrmUtama parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new BorderLayout());
        muatCombo();

        JPanel top = new JPanel(new BorderLayout());
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 7));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("Kode Obat")); form.add(txtKode);
        form.add(new JLabel("Nama Obat")); form.add(txtNama);
        form.add(new JLabel("Kategori")); form.add(cmbKategori);
        form.add(new JLabel("Supplier")); form.add(cmbSupplier);
        form.add(new JLabel("Satuan")); form.add(txtSatuan);
        form.add(new JLabel("Harga Beli")); form.add(txtHargaBeli);
        form.add(new JLabel("Harga Jual")); form.add(txtHargaJual);
        form.add(new JLabel("Stok Minimal")); form.add(txtStokMin);
        top.add(form, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersih");
        JButton btnBatch = new JButton("Kelola Batch");
        btns.add(btnTambah); btns.add(btnUbah); btns.add(btnHapus); btns.add(btnBersih); btns.add(btnBatch);
        top.add(btns, BorderLayout.SOUTH);

        btnTambah.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersih());
        btnBatch.addActionListener(e -> bukaKelolaBatch());

        table.setRowHeight(25);
        table.setAutoCreateRowSorter(true);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int r = table.convertRowIndexToModel(table.getSelectedRow());
                txtKode.setText(model.getValueAt(r, 0).toString());
                txtNama.setText(model.getValueAt(r, 1).toString());
                pilihKategori(model.getValueAt(r, 2).toString());
                pilihSupplier(model.getValueAt(r, 3).toString());
                txtSatuan.setText(model.getValueAt(r, 4).toString());
                txtHargaBeli.setText(model.getValueAt(r, 5).toString());
                txtHargaJual.setText(model.getValueAt(r, 6).toString());
                txtStokMin.setText(model.getValueAt(r, 7).toString());
                txtKode.setEditable(false);
            }
        });

        JPanel center = new JPanel(new BorderLayout());
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Cari Obat (Kode / Nama):"));
        searchPanel.add(txtCari);
        JButton btnCari = new JButton("Telusuri");
        btnCari.addActionListener(e -> cariData());
        searchPanel.add(btnCari);
        center.add(searchPanel, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        loadData();
    }

    private void muatCombo() {
        try {
            cmbKategori.removeAllItems();
            for (KategoriObat k : kategoriDao.findAll()) cmbKategori.addItem(k);
            cmbSupplier.removeAllItems();
            for (Supplier s : supplierDao.findAll()) cmbSupplier.addItem(s);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void pilihKategori(String id) {
        for (int i = 0; i < cmbKategori.getItemCount(); i++) {
            if (cmbKategori.getItemAt(i).getIdKategori().equals(id)) {
                cmbKategori.setSelectedIndex(i);
                break;
            }
        }
    }

    private void pilihSupplier(String id) {
        for (int i = 0; i < cmbSupplier.getItemCount(); i++) {
            if (cmbSupplier.getItemAt(i).getIdSupplier().equals(id)) {
                cmbSupplier.setSelectedIndex(i);
                break;
            }
        }
    }

    public void loadData() {
        try {
            isiTabel(obatDao.findAll());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void cariData() {
        try {
            isiTabel(obatDao.search(txtCari.getText().trim()));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void isiTabel(List<Obat> list) {
        model.setRowCount(0);
        for (Obat o : list) {
            model.addRow(new Object[]{
                o.getKodeObat(), o.getNamaObat(), o.getIdKategori(), o.getIdSupplier(),
                o.getSatuan(), o.getHargaBeli(), o.getHargaJual(), o.getStokMinimal(), o.getJumlahTersedia()
            });
        }
    }

    private Obat bacaForm() {
        String kode = txtKode.getText().trim();
        String nama = txtNama.getText().trim();
        String satuan = txtSatuan.getText().trim();
        if (kode.isEmpty() || nama.isEmpty() || satuan.isEmpty()) {
            throw new IllegalArgumentException("Kolom Kode, Nama Obat, dan Satuan wajib diisi");
        }
        BigDecimal beli = new BigDecimal(txtHargaBeli.getText().trim());
        BigDecimal jual = new BigDecimal(txtHargaJual.getText().trim());
        int min = Integer.parseInt(txtStokMin.getText().trim());
        if (beli.signum() < 0 || jual.signum() < 0 || min < 0) {
            throw new IllegalArgumentException("Harga dan stok minimal tidak boleh bernilai negatif");
        }
        KategoriObat kat = (KategoriObat) cmbKategori.getSelectedItem();
        Supplier sup = (Supplier) cmbSupplier.getSelectedItem();
        if (kat == null || sup == null) throw new IllegalArgumentException("Pilih kategori dan supplier");

        Obat o = new Obat();
        o.setKodeObat(kode);
        o.setNamaObat(nama);
        o.setIdKategori(kat.getIdKategori());
        o.setIdSupplier(sup.getIdSupplier());
        o.setSatuan(satuan);
        o.setHargaBeli(beli);
        o.setHargaJual(jual);
        o.setStokMinimal(min);
        return o;
    }

    private void simpan() {
        try {
            obatDao.insert(bacaForm());
            loadData(); bersih();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void ubah() {
        try {
            if (table.getSelectedRow() < 0) throw new IllegalArgumentException("Pilih baris obat terlebih dahulu");
            obatDao.update(bacaForm());
            loadData(); bersih();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hapus() {
        try {
            if (table.getSelectedRow() < 0) throw new IllegalArgumentException("Pilih baris obat terlebih dahulu");
            int r = table.convertRowIndexToModel(table.getSelectedRow());
            String kode = model.getValueAt(r, 0).toString();
            if (JOptionPane.showConfirmDialog(this, "Hapus obat kosong?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                obatDao.delete(kode);
                loadData(); bersih();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void bersih() {
        txtKode.setText(""); txtNama.setText(""); txtSatuan.setText("");
        txtHargaBeli.setText(""); txtHargaJual.setText(""); txtStokMin.setText("");
        txtKode.setEditable(true); table.clearSelection();
    }

    private void bukaKelolaBatch() {
        if (table.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris obat terlebih dahulu", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int r = table.convertRowIndexToModel(table.getSelectedRow());
        String kode = model.getValueAt(r, 0).toString();
        parentFrame.bukaInternalFrame("Batch - " + kode, buatPanelBatch(kode));
    }

    private JPanel buatPanelBatch(String kodeObat) {
        JPanel p = new JPanel(new BorderLayout());
        DefaultTableModel mBatch = new DefaultTableModel(new String[]{"ID", "Nomor Batch", "Tanggal ED", "Jumlah"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tBatch = new JTable(mBatch);
        tBatch.setRowHeight(25);
        JTextField txtNoBatch = new JTextField(20);
        JTextField txtEd = new JTextField(20);

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 7));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("Nomor Batch")); form.add(txtNoBatch);
        form.add(new JLabel("Tanggal ED (yyyy-MM-dd)")); form.add(txtEd);

        Runnable reloadBatch = () -> {
            try {
                mBatch.setRowCount(0);
                for (BatchObat b : obatDao.findBatchesByObat(kodeObat)) {
                    mBatch.addRow(new Object[]{b.getIdBatch(), b.getNoBatch(), b.getTglKadaluarsa(), b.getJumlahBatch()});
                }
                loadData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
            }
        };

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAdd = new JButton("Tambah Batch");
        JButton btnUpd = new JButton("Ubah");
        JButton btnDel = new JButton("Hapus");
        btns.add(btnAdd); btns.add(btnUpd); btns.add(btnDel);

        btnAdd.addActionListener(e -> {
            try {
                BatchObat b = new BatchObat();
                b.setKodeObat(kodeObat);
                b.setNoBatch(txtNoBatch.getText().trim());
                b.setTglKadaluarsa(LocalDate.parse(txtEd.getText().trim()));
                obatDao.insertBatch(b);
                reloadBatch.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnUpd.addActionListener(e -> {
            try {
                if (tBatch.getSelectedRow() < 0) throw new IllegalArgumentException("Pilih baris batch");
                int row = tBatch.getSelectedRow();
                BatchObat b = new BatchObat();
                b.setIdBatch(Integer.parseInt(mBatch.getValueAt(row, 0).toString()));
                b.setKodeObat(kodeObat);
                b.setNoBatch(txtNoBatch.getText().trim());
                b.setTglKadaluarsa(LocalDate.parse(txtEd.getText().trim()));
                obatDao.updateBatch(b);
                reloadBatch.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnDel.addActionListener(e -> {
            try {
                if (tBatch.getSelectedRow() < 0) throw new IllegalArgumentException("Pilih baris batch");
                int row = tBatch.getSelectedRow();
                obatDao.deleteBatch(Integer.parseInt(mBatch.getValueAt(row, 0).toString()));
                reloadBatch.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
            }
        });

        tBatch.getSelectionModel().addListSelectionListener(e -> {
            if (tBatch.getSelectedRow() >= 0) {
                int row = tBatch.getSelectedRow();
                txtNoBatch.setText(mBatch.getValueAt(row, 1).toString());
                txtEd.setText(mBatch.getValueAt(row, 2).toString());
            }
        });

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(btns, BorderLayout.SOUTH);
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(tBatch), BorderLayout.CENTER);
        p.add(new JLabel("Jumlah batch berubah melalui transaksi stok."), BorderLayout.SOUTH);
        reloadBatch.run();
        return p;
    }
}
