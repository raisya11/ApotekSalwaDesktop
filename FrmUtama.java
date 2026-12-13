package salwa.view;

import salwa.dao.PenggunaDao;
import salwa.dao.TransaksiStokDao;
import salwa.util.SessionUser;
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class FrmUtama extends JFrame {
    public static final String TITLE = "Manajemen Stok dan Kadaluarsa Obat - Apotek Salwa";
    private final JDesktopPane desktopPane = new JDesktopPane();
    private final TransaksiStokDao trxDao = new TransaksiStokDao();
    private final PenggunaDao penggunaDao = new PenggunaDao();

    public FrmUtama() {
        setTitle(TITLE);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                keluar(false);
            }
        });

        desktopPane.setBackground(new Color(230, 235, 240));
        add(desktopPane, BorderLayout.CENTER);
        setupMenuBar();

        JLabel statusBar = new JLabel("  Pengguna: " + SessionUser.namaLengkap + " | Peran: " + SessionUser.peran);
        add(statusBar, BorderLayout.SOUTH);

        setSize(1100, 750);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        bukaDashboard();
    }

    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menuBerkas = new JMenu("Berkas");
        addMenuItem(menuBerkas, "Ganti Kata Sandi", this::gantiPassword);
        addMenuItem(menuBerkas, "Logout", () -> keluar(true));
        addMenuItem(menuBerkas, "Keluar Aplikasi", () -> keluar(false));
        menuBar.add(menuBerkas);

        JMenu menuMaster = new JMenu("Data Master");
        addMenuItem(menuMaster, "Data Kategori", () -> bukaInternalFrame("Data Kategori Obat", new FrmKategori()));
        addMenuItem(menuMaster, "Data Supplier", () -> bukaInternalFrame("Data Supplier", new FrmSupplier()));
        addMenuItem(menuMaster, "Data Obat & Batch", () -> bukaInternalFrame("Data Master Obat dan Batch Kedaluwarsa", new FrmObatBatch(this)));
        menuBar.add(menuMaster);

        JMenu menuTransaksi = new JMenu("Transaksi Stok");
        addMenuItem(menuTransaksi, "Stok Masuk", () -> bukaInternalFrame("Transaksi Stok Masuk", new FrmTransaksiStok("Masuk")));
        addMenuItem(menuTransaksi, "Stok Keluar", () -> bukaInternalFrame("Transaksi Stok Keluar", new FrmTransaksiStok("Keluar")));
        menuBar.add(menuTransaksi);

        JMenu menuPengaturan = new JMenu("Pengaturan");
        addMenuItem(menuPengaturan, "Data Pengguna", () -> bukaInternalFrame("Data Pengguna Sistem", new FrmPengguna()));
        menuBar.add(menuPengaturan);

        // Pembatasan hak akses berdasarkan peran (Role-Based Access Control)
        menuMaster.setEnabled(SessionUser.isAdmin());
        menuTransaksi.setEnabled(SessionUser.isAdmin());
        menuPengaturan.setEnabled(SessionUser.isPemilik());

        JMenu menuMonitoring = new JMenu("Monitoring");
        addMenuItem(menuMonitoring, "Persediaan & Kedaluwarsa", () -> bukaInternalFrame("Monitoring Stok dan Kedaluwarsa", new FrmMonitoring()));
        addMenuItem(menuMonitoring, "Ringkasan", this::bukaDashboard);
        menuBar.add(menuMonitoring);

        JMenu menuLaporan = new JMenu("Laporan");
        addMenuItem(menuLaporan, "Data Obat, Kategori & Supplier", () -> bukaInternalFrame("Laporan - Data Obat, Kategori dan Supplier", new FrmLaporan(0)));
        addMenuItem(menuLaporan, "Rekap Stok Masuk/Keluar", () -> bukaInternalFrame("Laporan - Rekap Stok Masuk / Keluar", new FrmLaporan(1)));
        addMenuItem(menuLaporan, "Obat Kedaluwarsa", () -> bukaInternalFrame("Laporan - Obat Mendekati dan Lewat Kedaluwarsa", new FrmLaporan(2)));
        menuBar.add(menuLaporan);

        JMenu menuBantuan = new JMenu("Bantuan");
        addMenuItem(menuBantuan, "Tentang", () -> JOptionPane.showMessageDialog(this, TITLE + "\nSDG 3 - Pemrograman Desktop"));
        menuBar.add(menuBantuan);

        setJMenuBar(menuBar);
    }

    private void addMenuItem(JMenu menu, String label, Runnable action) {
        JMenuItem item = new JMenuItem(label);
        item.addActionListener(e -> action.run());
        menu.add(item);
    }

    public void bukaInternalFrame(String title, JPanel panel) {
        JInternalFrame frame = new JInternalFrame(title, true, true, true, true);
        frame.setContentPane(panel);
        frame.setSize(Math.min(1050, Math.max(800, desktopPane.getWidth() - 25)),
                      Math.min(680, Math.max(500, desktopPane.getHeight() - 25)));
        desktopPane.add(frame);
        frame.setVisible(true);
        try {
            frame.setSelected(true);
        } catch (Exception ignored) {}
    }

    private void bukaDashboard() {
        try {
            Object[] r = trxDao.getDashboardSummary();
            JPanel p = new JPanel(new BorderLayout());
            JPanel cards = new JPanel(new GridLayout(2, 2, 15, 15));
            String[] labels = {"Total Jenis Obat", "Stok Menipis", "Batch Mendekati / Lewat ED", "Transaksi Hari Ini"};
            for (int i = 0; i < 4; i++) {
                JLabel l = new JLabel("<html>" + labels[i] + "<br><font size='7'>" + r[i] + "</font></html>", SwingConstants.CENTER);
                l.setOpaque(true);
                l.setBackground(Color.WHITE);
                l.setForeground(new Color(32, 94, 133));
                cards.add(l);
            }
            p.add(cards, BorderLayout.CENTER);
            JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton btnRefresh = new JButton("Refresh");
            btnRefresh.addActionListener(e -> bukaDashboard());
            JButton btnMon = new JButton("Monitoring");
            btnMon.addActionListener(e -> bukaInternalFrame("Monitoring Stok dan Kedaluwarsa", new FrmMonitoring()));
            btns.add(btnRefresh);
            btns.add(btnMon);
            p.add(btns, BorderLayout.SOUTH);
            bukaInternalFrame("Ringkasan Status Persediaan", p);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void gantiPassword() {
        JPasswordField oldP = new JPasswordField();
        JPasswordField newP = new JPasswordField();
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 7));
        form.add(new JLabel("Kata sandi lama"));
        form.add(oldP);
        form.add(new JLabel("Kata sandi baru"));
        form.add(newP);
        if (JOptionPane.showConfirmDialog(this, form, "Ganti Kata Sandi", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                String n = new String(newP.getPassword());
                if (n.length() < 6) throw new IllegalArgumentException("Minimal 6 karakter");
                if (!penggunaDao.gantiPassword(SessionUser.idPengguna, new String(oldP.getPassword()), n)) {
                    throw new IllegalArgumentException("Kata sandi lama salah");
                }
                JOptionPane.showMessageDialog(this, "Kata sandi berhasil diubah");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void keluar(boolean logout) {
        if (JOptionPane.showConfirmDialog(this, "Keluar?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            SessionUser.clear();
            dispose();
            if (logout) new FrmLogin().setVisible(true);
            else System.exit(0);
        }
    }
}
