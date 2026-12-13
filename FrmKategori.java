package salwa.view;

import salwa.dao.KategoriObatDao;
import salwa.model.KategoriObat;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.Objects;
import java.util.regex.Pattern;

public class FrmKategori extends JPanel {
    private final KategoriObatDao dao = new KategoriObatDao();
    private final JTextField txtId = new JTextField(20);
    private final JTextField txtNama = new JTextField(20);
    private final JTextField txtKet = new JTextField(20);
    private final JTextField txtCari = new JTextField(20);
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"ID Kategori", "Nama Kategori", "Keterangan"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public FrmKategori() {
        setLayout(new BorderLayout());
        JPanel top = new JPanel(new BorderLayout());
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 7));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("ID Kategori")); form.add(txtId);
        form.add(new JLabel("Nama Kategori")); form.add(txtNama);
        form.add(new JLabel("Keterangan")); form.add(txtKet);
        top.add(form, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersih");
        btns.add(btnTambah); btns.add(btnUbah); btns.add(btnHapus); btns.add(btnBersih);
        top.add(btns, BorderLayout.SOUTH);

        btnTambah.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersih());

        table.setRowHeight(25);
        table.setAutoCreateRowSorter(true);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int r = table.convertRowIndexToModel(table.getSelectedRow());
                txtId.setText(Objects.toString(model.getValueAt(r, 0), ""));
                txtNama.setText(Objects.toString(model.getValueAt(r, 1), ""));
                txtKet.setText(Objects.toString(model.getValueAt(r, 2), ""));
                txtId.setEditable(false);
            }
        });

        JPanel center = new JPanel(new BorderLayout());
        JPanel searchPanel = new JPanel(new GridLayout(0, 2, 10, 7));
        searchPanel.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        searchPanel.add(new JLabel("Cari Kategori")); searchPanel.add(txtCari);
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            void filter() {
                ((TableRowSorter<?>) table.getRowSorter()).setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(txtCari.getText())));
            }
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });
        center.add(searchPanel, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        loadData();
    }

    private void loadData() {
        try {
            model.setRowCount(0);
            for (KategoriObat k : dao.findAll()) {
                model.addRow(new Object[]{k.getIdKategori(), k.getNamaKategori(), k.getKeterangan()});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void simpan() {
        try {
            if (txtId.getText().trim().isEmpty() || txtNama.getText().trim().isEmpty()) {
                throw new IllegalArgumentException("Kolom ID dan Nama Kategori wajib diisi");
            }
            dao.insert(new KategoriObat(txtId.getText().trim(), txtNama.getText().trim(), txtKet.getText().trim()));
            loadData(); bersih();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void ubah() {
        try {
            if (table.getSelectedRow() < 0) throw new IllegalArgumentException("Pilih baris terlebih dahulu");
            if (txtNama.getText().trim().isEmpty()) throw new IllegalArgumentException("Nama Kategori wajib diisi");
            dao.update(new KategoriObat(txtId.getText().trim(), txtNama.getText().trim(), txtKet.getText().trim()));
            loadData(); bersih();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hapus() {
        try {
            if (table.getSelectedRow() < 0) throw new IllegalArgumentException("Pilih baris terlebih dahulu");
            int r = table.convertRowIndexToModel(table.getSelectedRow());
            if (JOptionPane.showConfirmDialog(this, "Hapus data kategori?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                dao.delete(model.getValueAt(r, 0).toString());
                loadData(); bersih();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void bersih() {
        txtId.setText(""); txtNama.setText(""); txtKet.setText("");
        txtId.setEditable(true); table.clearSelection();
    }
}
