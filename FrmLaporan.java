package salwa.view;

import salwa.dao.TransaksiStokDao;
import salwa.util.PdfExporter;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

public class FrmLaporan extends JPanel {
    private final int type;
    private final TransaksiStokDao dao = new TransaksiStokDao();
    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField txtStart = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 12);
    private final JTextField txtEnd = new JTextField(LocalDate.now().toString(), 12);

    private static final String[] TITLES = {
        "Data Obat, Kategori dan Supplier",
        "Rekap Stok Masuk / Keluar",
        "Obat Mendekati dan Lewat Kedaluwarsa"
    };

    private static final String[][] HEADERS = {
        {"Kode", "Obat", "Kategori", "Supplier", "Satuan", "Harga Beli", "Harga Jual", "Stok"},
        {"Transaksi", "Tanggal", "Jenis", "Petugas", "Obat", "Batch", "Qty", "Subtotal", "Stok Kini"},
        {"Kode", "Obat", "Batch", "ED", "Qty Batch", "Stok", "Minimum", "Status Stok", "Status ED"}
    };

    public FrmLaporan(int type) {
        this.type = type;
        this.model = new DefaultTableModel(HEADERS[type], 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        this.table = new JTable(model);
        table.setRowHeight(25);
        setLayout(new BorderLayout());

        if (type == 1) {
            JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
            filter.add(new JLabel("Dari (yyyy-MM-dd):")); filter.add(txtStart);
            filter.add(new JLabel("Sampai (yyyy-MM-dd):")); filter.add(txtEnd);
            add(filter, BorderLayout.NORTH);
        }

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTampil = new JButton("Tampilkan");
        JButton btnPdf = new JButton("Simpan PDF");
        btnTampil.addActionListener(e -> loadData());
        btnPdf.addActionListener(e -> exportPdf());
        btns.add(btnTampil); btns.add(btnPdf);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(btns, BorderLayout.SOUTH);
        loadData();
    }

    private void loadData() {
        try {
            model.setRowCount(0);
            if (type == 0) {


                for (Object[] r : dao.laporanMaster()) model.addRow(r);
            } else if (type == 1) {
                LocalDate a = LocalDate.parse(txtStart.getText().trim());
                LocalDate b = LocalDate.parse(txtEnd.getText().trim());
                if (a.isAfter(b)) throw new IllegalArgumentException("Rentang tanggal tidak valid");


                for (Object[] r : dao.laporanMutasi(a, b)) model.addRow(r);
            } else {


                for (Object[] r : dao.laporanKedaluwarsa()) model.addRow(r);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void exportPdf() {
        try {
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File("Laporan-Apotek-" + (type + 1) + ".pdf"));
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                Path path = fc.getSelectedFile().toPath();
                if (!path.toString().toLowerCase().endsWith(".pdf")) {
                    path = Path.of(path + ".pdf");
                }
                if (Files.exists(path) && JOptionPane.showConfirmDialog(this, "Timpa file?", "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                    return;
                }
                PdfExporter.exportTable(path, TITLES[type], model);
                JOptionPane.showMessageDialog(this, "PDF tersimpan: " + path);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }
}
