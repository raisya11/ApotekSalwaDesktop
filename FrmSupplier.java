package salwa.view;

import salwa.dao.SupplierDao;
import salwa.model.Supplier;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.Objects;
import java.util.regex.Pattern;

public class FrmSupplier extends JPanel {
    private final SupplierDao dao = new SupplierDao();
    private final JTextField txtId = new JTextField(20);
    private final JTextField txtNama = new JTextField(20);
    private final JTextField txtAlamat = new JTextField(20);
    private final JTextField txtTelp = new JTextField(20);
    private final JTextField txtCari = new JTextField(20);
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"ID Supplier", "Nama Supplier", "Alamat", "No. Telp"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public FrmSupplier() {
        setLayout(new BorderLayout());
        JPanel top = new JPanel(new BorderLayout());
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 7));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("ID Supplier")); form.add(txtId);
        form.add(new JLabel("Nama Supplier")); form.add(txtNama);
        form.add(new JLabel("Alamat")); form.add(txtAlamat);
        form.add(new JLabel("No. Telepon")); form.add(txtTelp);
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
                txtAlamat.setText(Objects.toString(model.getValueAt(r, 2), ""));
                txtTelp.setText(Objects.toString(model.getValueAt(r, 3), ""));
                txtId.setEditable(false);
            }
        });

        JPanel center = new JPanel(new BorderLayout());
        JPanel searchPanel = new JPanel(new GridLayout(0, 2, 10, 7));
        searchPanel.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        searchPanel.add(new JLabel("Cari Supplier")); searchPanel.add(txtCari);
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
            for (Supplier s : dao.findAll()) {
                model.addRow(new Object[]{s.getIdSupplier(), s.getNamaSupplier(), s.getAlamat(), s.getNoTelp()});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void simpan() {
        try {
            if (txtId.getText().trim().isEmpty() || txtNama.getText().trim().isEmpty()) {
                throw new IllegalArgumentException("Kolom ID dan Nama Supplier wajib diisi");
            }
            dao.insert(new Supplier(txtId.getText().trim(), txtNama.getText().trim(), txtAlamat.getText().trim(), txtTelp.getText().trim()));
            loadData(); bersih();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void ubah() {
        try {
            if (table.getSelectedRow() < 0) throw new IllegalArgumentException("Pilih baris terlebih dahulu");
            if (txtNama.getText().trim().isEmpty()) throw new IllegalArgumentException("Nama Supplier wajib diisi");
            dao.update(new Supplier(txtId.getText().trim(), txtNama.getText().trim(), txtAlamat.getText().trim(), txtTelp.getText().trim()));
            loadData(); bersih();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hapus() {
        try {
            if (table.getSelectedRow() < 0) throw new IllegalArgumentException("Pilih baris terlebih dahulu");
            int r = table.convertRowIndexToModel(table.getSelectedRow());
            if (JOptionPane.showConfirmDialog(this, "Hapus data supplier?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                dao.delete(model.getValueAt(r, 0).toString());
                loadData(); bersih();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void bersih() {
        txtId.setText(""); txtNama.setText(""); txtAlamat.setText(""); txtTelp.setText("");
        txtId.setEditable(true); table.clearSelection();
    }
}
