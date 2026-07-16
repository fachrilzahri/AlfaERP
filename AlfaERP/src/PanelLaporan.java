import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

public class PanelLaporan extends JPanel {

    private final AppFrame app;
    private DefaultTableModel model;
    private JTable tbl;
    private JTextField fDari, fSampai;
    private JComboBox<String> cmbJenis;
    private JLabel lblTotalTransaksi, lblTotalPendapatan, lblRataHari;
    private JLabel lblTotalPendapatanFooter;

    public PanelLaporan(AppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(Theme.PAGE_BG);
        build();
    }

    private void build() {
        JPanel hdr = Theme.pageHeader("Laporan", "Laporan / Rekap Penjualan");
        add(hdr, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(Theme.PAGE_BG);
        content.setBorder(new EmptyBorder(0, 18, 14, 18));

        content.add(buatStatCards(), BorderLayout.NORTH);
        content.add(buatTabelPanel(), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    // ── Stat cards ────────────────────────────────────────────────────────
    private JPanel buatStatCards() {
        JPanel cards = new JPanel(new GridLayout(1, 3, 12, 0));
        cards.setBackground(Theme.PAGE_BG);
        cards.setBorder(new EmptyBorder(0, 0, 8, 0));

        lblTotalTransaksi  = new JLabel("0");
        lblTotalPendapatan = new JLabel("Rp 0");
        lblRataHari        = new JLabel("Rp 0");

        cards.add(buatCard("Total Transaksi",   lblTotalTransaksi,  Theme.NAVY));
        cards.add(buatCard("Total Pendapatan",  lblTotalPendapatan, Theme.GREEN));
        cards.add(buatCard("Rata-rata / Hari",  lblRataHari,        Theme.BLUE));
        return cards;
    }

    private JPanel buatCard(String label, JLabel lblNilai, Color warna) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            new EmptyBorder(14, 16, 14, 16)));
        JLabel l = new JLabel(label);
        l.setFont(Theme.F_SMALL); l.setForeground(Theme.TEXT_SEC);
        lblNilai.setFont(new Font("Arial", Font.BOLD, 20));
        lblNilai.setForeground(warna);
        card.add(l, BorderLayout.NORTH);
        card.add(lblNilai, BorderLayout.CENTER);
        return card;
    }

    // ── Filter + Tabel ───────────────────────────────────────────────────
    private JPanel buatTabelPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Theme.PAGE_BG);

        // Filter bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        filterBar.setBackground(Color.WHITE);
        filterBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            new EmptyBorder(6, 10, 6, 10)));

        fDari   = Theme.inputField(); fDari.setPreferredSize(new Dimension(120, 34));
        fSampai = Theme.inputField(); fSampai.setPreferredSize(new Dimension(120, 34));
        fDari.setText(new SimpleDateFormat("01/MM/yyyy").format(new Date()));
        fSampai.setText(new SimpleDateFormat("dd/MM/yyyy").format(new Date()));

        cmbJenis = new JComboBox<>(new String[]{"Penjualan", "Pembelian"});
        cmbJenis.setFont(Theme.F_BODY);
        cmbJenis.setPreferredSize(new Dimension(130, 34));

        JButton btnTampil = new JButton("Tampilkan");
        btnTampil.setFont(new Font("Arial", Font.PLAIN, 12));
        btnTampil.setForeground(Color.WHITE);
        btnTampil.setBackground(Theme.NAVY);
        btnTampil.setFocusPainted(false);
        btnTampil.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x1F3A5F), 1),
            new EmptyBorder(9, 12, 9, 12)
        ));
        
        JButton btnExport = new JButton("Export CSV");
        btnExport.setFont(new Font("Arial", Font.PLAIN, 12));
        btnExport.setForeground(Theme.NAVY);
        btnExport.setBackground(Color.WHITE);
        btnExport.setFocusPainted(false);
        btnExport.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xCCCCCC), 1),
            new EmptyBorder(9, 12, 9, 12)
        ));
        
        btnTampil.addActionListener(e -> muatData());
        btnExport.addActionListener(e -> exportCSV());

        filterBar.add(new JLabel("Dari:"));   filterBar.add(fDari);
        filterBar.add(new JLabel("Sampai:")); filterBar.add(fSampai);
        filterBar.add(new JLabel("Jenis:"));  filterBar.add(cmbJenis);
        filterBar.add(btnTampil);
        filterBar.add(btnExport);

        // Tabel
        String[] kolom = {"No", "Tgl", "No. Transaksi", "Kasir / Petugas", "Item", "Total", "Metode"};
        model = new DefaultTableModel(kolom, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tbl = new JTable(model);
        Theme.styleTable(tbl);
        tbl.setRowHeight(30);
        tbl.getColumnModel().getColumn(0).setPreferredWidth(36);
        tbl.getColumnModel().getColumn(0).setMaxWidth(44);
        tbl.getColumnModel().getColumn(1).setPreferredWidth(130);
        tbl.getColumnModel().getColumn(2).setPreferredWidth(110);
        tbl.getColumnModel().getColumn(3).setPreferredWidth(160);
        tbl.getColumnModel().getColumn(4).setPreferredWidth(50);
        tbl.getColumnModel().getColumn(5).setPreferredWidth(110);
        tbl.getColumnModel().getColumn(6).setPreferredWidth(90);

        tbl.getColumnModel().getColumn(0).setCellRenderer((t, v, s, f, row, c) -> {
            JLabel lb = new JLabel(v == null ? "" : v.toString(), SwingConstants.CENTER);
            lb.setFont(Theme.F_BODY); lb.setForeground(Theme.TEXT_SEC);
            lb.setOpaque(true);
            lb.setBackground(s ? Theme.ROW_SELECT : (row % 2 == 0 ? Color.WHITE : new Color(0xF7FAFD)));
            return lb;
        });
        tbl.getColumnModel().getColumn(5).setCellRenderer((t, v, s, f, row, c) -> {
            JLabel lb = new JLabel(v == null ? "" : v.toString());
            lb.setFont(new Font("Arial", Font.BOLD, 12));
            lb.setForeground(Theme.GREEN);
            lb.setBorder(new EmptyBorder(0, 10, 0, 10));
            lb.setOpaque(true);
            lb.setBackground(s ? Theme.ROW_SELECT : (row % 2 == 0 ? Color.WHITE : new Color(0xF7FAFD)));
            return lb;
        });
        tbl.getColumnModel().getColumn(6).setCellRenderer((t, v, s, f, row, c) -> {
            JLabel lb = Theme.badge(v == null ? "" : v.toString());
            if (s) { lb.setBackground(Theme.ROW_SELECT); lb.setForeground(Theme.TEXT_PRI); }
            return lb;
        });

        // Footer total — DIUBAH: pakai label terpisah (lblTotalPendapatanFooter),
        // bukan lblTotalPendapatan yang sudah dipakai di kartu statistik atas
        lblTotalPendapatanFooter = new JLabel("Rp 0");
        lblTotalPendapatanFooter.setFont(new Font("Arial", Font.BOLD, 16));
        lblTotalPendapatanFooter.setForeground(Theme.NAVY);

        JPanel totalBar = new JPanel(new BorderLayout());
        totalBar.setBackground(Theme.LIGHT_BLUE);
        totalBar.setBorder(new EmptyBorder(10, 14, 10, 14));
        JLabel lTotLbl = new JLabel("TOTAL PENDAPATAN PERIODE");
        lTotLbl.setFont(new Font("Arial", Font.BOLD, 12)); lTotLbl.setForeground(Theme.NAVY);
        totalBar.add(lTotLbl, BorderLayout.WEST);
        totalBar.add(lblTotalPendapatanFooter, BorderLayout.EAST);

        panel.add(filterBar,            BorderLayout.NORTH);
        panel.add(Theme.scroll(tbl),    BorderLayout.CENTER);
        panel.add(totalBar,             BorderLayout.SOUTH);
        return panel;
    }

    public void refresh() { muatData(); }

    private void muatData() {
        String dari   = fDari.getText().trim();
        String sampai = fSampai.getText().trim();
        if (dari.isEmpty() || sampai.isEmpty()) {
            JOptionPane.showMessageDialog(app, "Tanggal dari dan sampai wajib diisi!");
            return;
        }

        String jenis = (String) cmbJenis.getSelectedItem();
        model.setRowCount(0);
        double total = 0;
        int cnt = 0;

        if ("Penjualan".equals(jenis)) {
            String sql =
                "SELECT p.tgl_jual, p.no_transaksi, u.nama_lengkap, " +
                "(SELECT COUNT(*) FROM tb_detail_penjualan d WHERE d.id_penjualan=p.id), " +
                "p.total_harga, p.metode_bayar " +
                "FROM tb_penjualan p JOIN tb_pengguna u ON p.id_kasir = u.id " +
                "WHERE DATE(p.tgl_jual) BETWEEN STR_TO_DATE(?,'%d/%m/%Y') AND STR_TO_DATE(?,'%d/%m/%Y') " +
                "ORDER BY p.tgl_jual DESC";
            try (Connection con = KoneksiDB.get(); PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, dari); ps.setString(2, sampai);
                ResultSet rs = ps.executeQuery();
                int no = 1;
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
                while (rs.next()) {
                    double t = rs.getDouble(5); total += t; cnt++;
                    model.addRow(new Object[]{
                        no++, sdf.format(rs.getTimestamp(1)),
                        rs.getString(2), rs.getString(3),
                        rs.getInt(4) + " item",
                        "Rp " + String.format("%,.0f", t),
                        Theme.capitalize(rs.getString(6))
                    });
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(app, "Gagal memuat data: " + e.getMessage());
                return;
            }
        } else {
            // Pembelian
            String sql =
                "SELECT p.tgl_pesan, p.no_pesanan, s.nama, " +
                "(SELECT COUNT(*) FROM tb_detail_pembelian d WHERE d.id_pembelian=p.id), " +
                "(SELECT IFNULL(SUM(d.jumlah_pesan * d.harga_beli),0) FROM tb_detail_pembelian d WHERE d.id_pembelian=p.id), " +
                "p.status " +
                "FROM tb_pembelian p JOIN tb_supplier s ON p.id_supplier = s.id " +
                "WHERE DATE(p.tgl_pesan) BETWEEN STR_TO_DATE(?,'%d/%m/%Y') AND STR_TO_DATE(?,'%d/%m/%Y') " +
                "ORDER BY p.tgl_pesan DESC";
            try (Connection con = KoneksiDB.get(); PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, dari); ps.setString(2, sampai);
                ResultSet rs = ps.executeQuery();
                int no = 1;
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
                while (rs.next()) {
                    double t = rs.getDouble(5); total += t; cnt++;
                    model.addRow(new Object[]{
                        no++, sdf.format(rs.getTimestamp(1)),
                        rs.getString(2), rs.getString(3),
                        rs.getInt(4) + " item",
                        "Rp " + String.format("%,.0f", t),
                        Theme.capitalize(rs.getString(6))
                    });
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(app, "Gagal memuat data: " + e.getMessage());
                return;
            }
        }

        lblTotalTransaksi.setText(String.valueOf(cnt));
        // DIUBAH — update kedua label secara terpisah (kartu atas & footer tabel)
        lblTotalPendapatan.setText("Rp " + String.format("%,.0f", total));
        lblTotalPendapatanFooter.setText("Rp " + String.format("%,.0f", total));

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            long diff = Math.max(1, (sdf.parse(sampai).getTime() - sdf.parse(dari).getTime()) / 86400000L + 1);
            lblRataHari.setText("Rp " + String.format("%,.0f", total / diff));
        } catch (Exception ignored) {}
    }

    private void exportCSV() {
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(app, "Tidak ada data untuk diekspor!");
            return;
        }
        JFileChooser fc = new JFileChooser();
        String jenis = (String) cmbJenis.getSelectedItem();
        fc.setSelectedFile(new java.io.File(
            "laporan_" + (jenis != null ? jenis.toLowerCase() : "data") + "_" +
            new SimpleDateFormat("yyyyMMdd").format(new Date()) + ".csv"));
        if (fc.showSaveDialog(app) != JFileChooser.APPROVE_OPTION) return;
        try (java.io.PrintWriter pw = new java.io.PrintWriter(fc.getSelectedFile(), "UTF-8")) {
            StringBuilder h = new StringBuilder();
            for (int c = 0; c < model.getColumnCount(); c++) {
                if (c > 0) h.append(",");
                h.append(model.getColumnName(c));
            }
            pw.println(h);
            for (int r = 0; r < model.getRowCount(); r++) {
                StringBuilder row = new StringBuilder();
                for (int c = 0; c < model.getColumnCount(); c++) {
                    if (c > 0) row.append(",");
                    Object val = model.getValueAt(r, c);
                    row.append(val == null ? "" : val.toString().replace(",", "."));
                }
                pw.println(row);
            }
            JOptionPane.showMessageDialog(app,
                "Export berhasil!\n" + fc.getSelectedFile().getAbsolutePath());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(app, "Gagal export: " + e.getMessage());
        }
    }
}