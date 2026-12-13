package salwa.view;

import salwa.dao.TransaksiStokDao;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.Set;
import java.util.regex.Pattern;

public class FrmMonitoring extends JPanel {
    private final TransaksiStokDao dao = new TransaksiStokDao();
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"Kode", "Obat", "Batch", "ED", "Qty Batch", "Stok", "Minimum", "Status Stok", "Status ED"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public FrmMonitoring() {
        setLayout(new BorderLayout());
        table.setRowHeight(25);
        table.setAutoCreateRowSorter(true);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                if (!s) {
                    comp.setForeground(Set.of("KRITIS", "KEDALUWARSA", "NEAR ED").contains(String.valueOf(v)) ? Color.RED : Color.BLACK);
                }
                return comp;
            }
        });

        JTextField txtCari = new JTextField(25);
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            void filter() {
                ((TableRowSorter<?>) table.getRowSorter()).setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(txtCari.getText())));
            }
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Cari kode / nama obat:"));
        top.add(txtCari);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> loadData());
        bottom.add(btnRefresh);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        loadData();
    }

    private void loadData() {


        try {
            model.setRowCount(0);
            for (Object[] row : dao.monitoringStok()) {
                model.addRow(row);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }
}
