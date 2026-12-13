package salwa.util;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Objects;
import javax.swing.table.TableModel;

public final class PdfExporter {
    private PdfExporter() {}

    private static byte[] bytes(String s) {
        return s.getBytes(StandardCharsets.ISO_8859_1);
    }

    private static String esc(String s) {
        return s.replaceAll("[^\\x20-\\x7e]", "?")
                .replace("\\", "\\\\")
                .replace("(", "\\(")
                .replace(")", "\\)");
    }

    private static void line(StringBuilder b, int x, int y, int size, String s) {
        b.append("BT /F1 ").append(size).append(" Tf ")
         .append(x).append(' ').append(y).append(" Td (")
         .append(esc(s)).append(") Tj ET\n");
    }

    public static void exportTable(Path path, String title, TableModel m) throws Exception {
        var pages = new ArrayList<String>();
        int cols = m.getColumnCount();
        int w = 780 / cols;
        int cap = Math.max(8, (w - 8) / 5);
        StringBuilder b = new StringBuilder();
        int y = 0;

        for (int r = -1; r < m.getRowCount(); r++) {
            String[][] cells = new String[cols][];
            int h = 1;
            for (int c = 0; c < cols; c++) {
                String s = r < 0 ? m.getColumnName(c) : Objects.toString(m.getValueAt(r, c), "");
                var parts = new ArrayList<String>();
                while (s.length() > cap) {
                    parts.add(s.substring(0, cap));
                    s = s.substring(cap);
                }
                parts.add(s);
                cells[c] = parts.toArray(String[]::new);
                h = Math.max(h, cells[c].length);
            }
            if (y - h * 12 < 40) {
                if (b.length() > 0) pages.add(b.toString());
                b = new StringBuilder();
                line(b, 30, 565, 16, "APOTEK SALWA - " + title);
                line(b, 30, 545, 10, "Dicetak: " + LocalDate.now() + " | Halaman " + (pages.size() + 1));
                y = 520;
                if (r >= 0) {
                    for (int c = 0; c < cols; c++) line(b, 30 + c * w, y, 9, m.getColumnName(c));
                    y -= 20;
                }
            }
            for (int c = 0; c < cols; c++) {
                for (int k = 0; k < cells[c].length; k++) {
                    line(b, 30 + c * w, y - k * 12, 9, cells[c][k]);
                }
            }
            y -= h * 12 + 7;
        }
        pages.add(b.toString());

        var objs = new ArrayList<byte[]>();
        objs.add(bytes("<< /Type /Catalog /Pages 2 0 R >>"));
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < pages.size(); i++) kids.append(4 + i * 2).append(" 0 R ");
        objs.add(bytes("<< /Type /Pages /Count " + pages.size() + " /Kids [" + kids + "] >>"));
        objs.add(bytes("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>"));
        for (int i = 0; i < pages.size(); i++) {
            objs.add(bytes("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 842 595] /Resources << /Font << /F1 3 0 R >> >> /Contents " + (5 + i * 2) + " 0 R >>"));
            String s = pages.get(i);
            objs.add(bytes("<< /Length " + bytes(s).length + " >>\nstream\n" + s + "endstream"));
        }

        var out = new ByteArrayOutputStream();
        out.write(bytes("%PDF-1.4\n"));
        var offsets = new ArrayList<Integer>();
        for (int i = 0; i < objs.size(); i++) {
            offsets.add(out.size());
            out.write(bytes((i + 1) + " 0 obj\n"));
            out.write(objs.get(i));
            out.write(bytes("\nendobj\n"));
        }
        int x = out.size();
        out.write(bytes("xref\n0 " + (objs.size() + 1) + "\n0000000000 65535 f \n"));
        for (int o : offsets) {
            out.write(bytes(String.format(Locale.ROOT, "%010d 00000 n \n", o)));
        }
        out.write(bytes("trailer\n<< /Size " + (objs.size() + 1) + " /Root 1 0 R >>\nstartxref\n" + x + "\n%%EOF\n"));
        Files.write(path, out.toByteArray());
    }
}
