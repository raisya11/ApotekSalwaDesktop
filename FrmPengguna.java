package salwa.view;

import salwa.dao.PenggunaDao;
import salwa.model.Pengguna;
import salwa.util.SessionUser;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Objects;

public class FrmPengguna extends JPanel {
    private final PenggunaDao dao = new PenggunaDao();
    private final JTextField txtId = new JTextField(20);
    private final JTextField txtNama = new JTextField(20);
    private final JTextField txtUser = new JTextField(20);
    private final JComboBox<String> cmbPeran = new JComboBox<>(new String[]{"Admin", "Pemilik"});
    private final JComboBox<String> cmbAktif = new JComboBox<>(new String[]{"1", "0"});
    private final JPasswordField txtPass = new JPasswordField(20);
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Nama Lengkap", "Username", "Peran", "Aktif"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public FrmPengguna() {
        setLayout(new BorderLayout());
        JPanel top = new JPanel(new BorderLayout());
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 7));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("ID Pengguna")); form.add(txtId);
        form.add(new JLabel("Nama Lengkap")); form.add(txtNama);
        form.add(new JLabel("Username")); form.add(txtUser);
        form.add(new JLabel("Peran")); form.add(cmbPeran);
        form.add(new JLabel("Aktif (1=Ya, 0=Tidak)")); form.add(cmbAktif);
        form.add(new JLabel("Kata Sandi (kosong = tidak diubah)")); form.add(txtPass);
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
                txtUser.setText(Objects.toString(model.getValueAt(r, 2), ""));
                cmbPeran.setSelectedItem(Objects.toString(model.getValueAt(r, 3), "Admin"));
                cmbAktif.setSelectedItem(Objects.toString(model.getValueAt(r, 4), "1"));
                txtPass.setText("");
                txtId.setEditable(false);
            }
        });

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        loadData();
    }

    private void loadData() {
        try {
            model.setRowCount(0);
            for (Pengguna p : dao.findAll()) {
                model.addRow(new Object[]{p.getIdPengguna(), p.getNamaLengkap(), p.getUsername(), p.getPeran(), p.getAktif()});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void simpan() {
        try {
            String pw = new String(txtPass.getPassword());
            if (txtId.getText().trim().isEmpty() || txtNama.getText().trim().isEmpty() || txtUser.getText().trim().isEmpty()) {
                throw new IllegalArgumentException("Semua kolom wajib diisi");
            }
            if (pw.length() < 6) throw new IllegalArgumentException("Kata sandi minimal 6 karakter");
            Pengguna p = new Pengguna(txtId.getText().trim(), txtNama.getText().trim(), txtUser.getText().trim(),
                    cmbPeran.getSelectedItem().toString(), Integer.parseInt(cmbAktif.getSelectedItem().toString()));
            p.setKataSandi(pw);
            dao.insert(p);
            loadData(); bersih();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void ubah() {
        try {
            if (table.getSelectedRow() < 0) throw new IllegalArgumentException("Pilih baris terlebih dahulu");
            String id = txtId.getText().trim();
            if (id.equals(SessionUser.idPengguna) && (!"Pemilik".equals(cmbPeran.getSelectedItem()) || !"1".equals(cmbAktif.getSelectedItem()))) {
                throw new IllegalArgumentException("Tidak dapat menonaktifkan atau mengubah peran akun sendiri");
            }
            String pw = new String(txtPass.getPassword());
            boolean updPass = !pw.isEmpty();
            if (updPass && pw.length() < 6) throw new IllegalArgumentException("Kata sandi minimal 6 karakter");
            Pengguna p = new Pengguna(id, txtNama.getText().trim(), txtUser.getText().trim(),
                    cmbPeran.getSelectedItem().toString(), Integer.parseInt(cmbAktif.getSelectedItem().toString()));
            p.setKataSandi(pw);
            dao.update(p, updPass);
            loadData(); bersih();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hapus() {
        try {
            if (table.getSelectedRow() < 0) throw new IllegalArgumentException("Pilih baris terlebih dahulu");
            int r = table.convertRowIndexToModel(table.getSelectedRow());
            String id = model.getValueAt(r, 0).toString();
            if (id.equals(SessionUser.idPengguna)) throw new IllegalArgumentException("Tidak dapat menghapus akun sendiri");
            if (JOptionPane.showConfirmDialog(this, "Hapus akun pengguna?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                dao.delete(id);
                loadData(); bersih();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void bersih() {
        txtId.setText(""); txtNama.setText(""); txtUser.setText(""); txtPass.setText("");
        txtId.setEditable(true); table.clearSelection();
    }
}
