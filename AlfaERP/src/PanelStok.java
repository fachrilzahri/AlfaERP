import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

public class PanelStok extends JPanel {

    private final AppFrame app;
    private DefaultTableModel model;
    private JTable tbl;
    private JTextField txtCari;
    private JComboBox<String> cmbFilter;
    private JLabel lblTotalKritis;

    public PanelStok(AppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(Theme.PAGE_BG);
        build();
    }

    private void build() {
        JPanel hdr = Theme.pageHeader("Monitoring Stok", "Stok / Pantau Stok Barang");
        add(hdr, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBackground(Theme.PAGE_BG);
        content.setBorder(new EmptyBorder(0, 18, 14, 18));

        content.add(buatFilterBar(), BorderLayout.NORTH);
        content.add(buatTabel(), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    private JPanel buatFilterBar() {
        JPanel bar = new JPanel(new BorderLayout(8, 0));
        bar.setBackground(Theme.PAGE_BG);
        bar.setBorder(new EmptyBorder(0, 0, 6, 0));

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kiri.setBackground(Theme.PAGE_BG);
        txtCari = Theme.inputField();
        txtCari.setPreferredSize(new Dimension(220, 36));
        txtCari.putClientProperty("JTextField.placeholderText", "Cari nama / kode barang...");
        txtCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { muatData(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { muatData(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) {}
        });
        cmbFilter = new JComboBox<>(new String[]{"Semua Status", "Stok Kritis", "Stok Aman"});
        cmbFilter.setFont(Theme.F_BODY);
        cmbFilter.setPreferredSize(new Dimension(150, 36));
        cmbFilter.addActionListener(e -> muatData());

        kiri.add(new JLabel("Cari:")); kiri.add(txtCari);
        kiri.add(new JLabel("Filter:")); kiri.add(cmbFilter);

        lblTotalKritis = new JLabel("0 barang kritis");
        lblTotalKritis.setFont(new Font("Arial", Font.BOLD, 12));
        lblTotalKritis.setForeground(Theme.RED);

        bar.add(kiri, BorderLayout.WEST);
        bar.add(lblTotalKritis, BorderLayout.EAST);
        return bar;
    }

    private JScrollPane buatTabel() {
        String[] kolom = {"Kode", "Nama Barang", "Kategori", "Stok Terkini", "Stok Minimum", "Status"};
        model = new DefaultTableModel(kolom, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tbl = new JTable(model);
        Theme.styleTable(tbl);
        tbl.setRowHeight(36);
        tbl.getColumnModel().getColumn(0).setPreferredWidth(80);
        tbl.getColumnModel().getColumn(1).setPreferredWidth(220);
        tbl.getColumnModel().getColumn(2).setPreferredWidth(120);
        tbl.getColumnModel().getColumn(3).setPreferredWidth(100);
        tbl.getColumnModel().getColumn(4).setPreferredWidth(100);
        tbl.getColumnModel().getColumn(5).setPreferredWidth(100);

        // Highlight baris merah HANYA jika notifikasi stok kritis diaktifkan
        tbl.setDefaultRenderer(Object.class, (table, val, sel, foc, row, col) -> {
            JLabel lb = new JLabel(val == null ? "" : val.toString());
            lb.setFont(Theme.F_BODY);
            lb.setBorder(new EmptyBorder(0, 10, 0, 10));
            lb.setOpaque(true);

            boolean kritis = isKritis(row) && Pengaturan.notifStokKritis;
            Color bg;
            if (sel) bg = Theme.ROW_SELECT;
            else if (kritis) bg = new Color(0xFCE8E8);
            else bg = (row % 2 == 0 ? Color.WHITE : new Color(0xF7FAFD));

            lb.setBackground(bg);
            lb.setForeground(kritis && !sel ? Theme.RED : Theme.TEXT_PRI);
            return lb;
        });

        // Badge status juga hanya menampilkan "Kritis" kalau notifikasi aktif;
        // kalau dimatikan, semua item tampil netral sebagai "Aman" secara visual
        tbl.getColumnModel().getColumn(5).setCellRenderer((table, val, sel, foc, row, col) -> {
            boolean kritis = isKritis(row) && Pengaturan.notifStokKritis;
            JLabel lb = new JLabel(kritis ? "Kritis" : "Aman", SwingConstants.CENTER);
            lb.setFont(new Font("Arial", Font.BOLD, 10));
            lb.setOpaque(true);
            lb.setBorder(new EmptyBorder(3, 10, 3, 10));
            if (kritis) { lb.setBackground(Theme.RED_BG); lb.setForeground(Theme.RED); }
            else        { lb.setBackground(Theme.GREEN_BG); lb.setForeground(Theme.GREEN); }
            if (sel) { lb.setBackground(Theme.ROW_SELECT); }
            return lb;
        });

        JScrollPane scroll = new JScrollPane(tbl);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    private boolean isKritis(int row) {
        if (row < 0 || row >= model.getRowCount()) return false;
        try {
            double stok = Double.parseDouble(model.getValueAt(row, 3).toString());
            double minStok = Double.parseDouble(model.getValueAt(row, 4).toString());
            return stok <= minStok;
        } catch (Exception e) { return false; }
    }

    public void refresh() { muatData(); }

    private void muatData() {
        model.setRowCount(0);
        String kw = txtCari == null ? "" : txtCari.getText().trim();
        String filter = cmbFilter == null ? "Semua Status" : (String) cmbFilter.getSelectedItem();

        String sql = "SELECT b.kode_barang, b.nama_barang, b.kategori, s.jumlah_stok, b.stok_minimum " +
                     "FROM tb_barang b JOIN tb_stok s ON b.id = s.id_barang " +
                     "WHERE (b.nama_barang LIKE ? OR b.kode_barang LIKE ?) " +
                     "ORDER BY b.kode_barang DESC";

        int kritisCount = 0;
        try (Connection con = KoneksiDB.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + kw + "%");
            ps.setString(2, "%" + kw + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                double stok = rs.getDouble(4);
                double minStok = rs.getDouble(5);
                boolean kritis = stok <= minStok;
                if (kritis) kritisCount++;

                // Filter dropdown tetap berfungsi berdasarkan kondisi stok
                // asli, terlepas dari toggle notifikasi (biar tetap bisa
                // dipakai untuk keperluan pengecekan manual)
                if ("Stok Kritis".equals(filter) && !kritis) continue;
                if ("Stok Aman".equals(filter) && kritis) continue;

                model.addRow(new Object[]{
                    rs.getString(1), rs.getString(2), rs.getString(3),
                    String.format("%.0f", stok), String.format("%.0f", minStok), ""
                });
            }
        } catch (Exception e) { e.printStackTrace(); }

        if (Pengaturan.notifStokKritis) {
            lblTotalKritis.setText(kritisCount + " barang kritis");
            lblTotalKritis.setForeground(Theme.RED);
        } else {
            lblTotalKritis.setText("Notifikasi stok kritis dimatikan");
            lblTotalKritis.setForeground(Theme.TEXT_HINT);
        }
    }
}