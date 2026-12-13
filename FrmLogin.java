package salwa.view;

import salwa.dao.PenggunaDao;
import salwa.model.Pengguna;
import salwa.util.SessionUser;
import javax.swing.*;
import java.awt.*;

public class FrmLogin extends JFrame {
    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);
    private final PenggunaDao penggunaDao = new PenggunaDao();

    public FrmLogin() {
        setTitle("Apotek Salwa - Masuk Aplikasi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));

        JLabel lblHeader = new JLabel("MANAJEMEN STOK DAN KADALUARSA OBAT", SwingConstants.CENTER);
        lblHeader.setForeground(new Color(32, 94, 133));
        lblHeader.setFont(lblHeader.getFont().deriveFont(Font.BOLD, 17f));
        panel.add(lblHeader, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 7));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("Username"));
        form.add(txtUsername);
        form.add(new JLabel("Kata Sandi"));
        form.add(txtPassword);
        panel.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnMasuk = new JButton("Masuk");
        JButton btnKeluar = new JButton("Keluar");
        btnMasuk.addActionListener(e -> prosesLogin());
        btnKeluar.addActionListener(e -> System.exit(0));
        actions.add(btnMasuk);
        actions.add(btnKeluar);
        panel.add(actions, BorderLayout.SOUTH);

        setContentPane(panel);
        getRootPane().setDefaultButton(btnMasuk);
        setSize(590, 260);
        setLocationRelativeTo(null);
    }

    private void prosesLogin() {
        try {
            String user = txtUsername.getText().trim();
            String pass = new String(txtPassword.getPassword());
            if (user.isEmpty() || pass.isEmpty()) {
                throw new IllegalArgumentException("Username dan kata sandi wajib diisi");
            }
            Pengguna p = penggunaDao.login(user, pass);
            if (p == null) {
                throw new IllegalArgumentException("Username atau kata sandi salah / akun nonaktif");
            }
            SessionUser.idPengguna = p.getIdPengguna();
            SessionUser.namaLengkap = p.getNamaLengkap();
            SessionUser.peran = p.getPeran();
            dispose();
            new FrmUtama().setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new FrmLogin().setVisible(true);
        });
    }
}
