import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

public class PanelDashboard extends JPanel {

    private final AppFrame app;
    private JLabel lblPenjualan, lblStokKritis, lblPendapatan;
    private JLabel lblSubPenjualan, lblSubStok, lblSubPendapatan;
    private DefaultTableModel model;
    private JTable tbl;

    private static final int COL_AKSI  = 5;
    private static final int BTN_H     = 24;

    public PanelDashboard(AppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(Theme.PAGE_BG);
        build();
    }

    private void build() {
        String tgl = new SimpleDateFormat("EEEE, dd MMMM yyyy",
            new Locale("id", "ID")).format(new Date());

        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(Theme.PAGE_BG);
        hdr.setBorder(new EmptyBorder(16, 18, 10, 18));
        JLabel lJudul = new JLabel("Dashboard");
        lJudul.setFont(new Font("Arial", Font.BOLD, 18));
        lJudul.setForeground(Theme.NAVY);
        JLabel lTgl = new JLabel(tgl);
        lTgl.setFont(Theme.F_SMALL);
        lTgl.setForeground(new Color(0x003DA5));
        JPanel hdrLeft = new JPanel();
        hdrLeft.setLayout(new BoxLayout(hdrLeft, BoxLayout.Y_AXIS));
        hdrLeft.setBackground(Theme.PAGE_BG);
        hdrLeft.add(lJudul); hdrLeft.add(lTgl);
        hdr.add(hdrLeft, BorderLayout.WEST);
        add(hdr, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(Theme.PAGE_BG);
        content.setBorder(new EmptyBorder(0, 18, 16, 18));

        // ── Stat Cards ──
        lblPenjualan  = new JLabel("0");
        lblStokKritis = new JLabel("0");
        lblPendapatan = new JLabel("0");
        lblSubPenjualan  = new JLabel("transaksi hari ini");
        lblSubStok       = new JLabel("barang di bawah minimum");
        lblSubPendapatan = new JLabel("Rp 0 hari ini");

        JPanel cards = new JPanel(new GridLayout(1, 3, 12, 0));
        cards.setBackground(Theme.PAGE_BG);
        cards.add(buatStatCard("Transaksi Hari Ini", lblPenjualan,  lblSubPenjualan,  Theme.NAVY));
        cards.add(buatStatCard("Stok Kritis",        lblStokKritis, lblSubStok,       Theme.RED));
        cards.add(buatStatCard("Pendapatan",          lblPendapatan, lblSubPendapatan, Theme.GREEN));

        // ── Header tabel ──
        JPanel tblPanel = new JPanel(new BorderLayout(0, 8));
        tblPanel.setBackground(Theme.PAGE_BG);

        JPanel tblHdr = new JPanel(new BorderLayout());
        tblHdr.setBackground(Theme.PAGE_BG);
        tblHdr.setBorder(new EmptyBorder(0, 0, 6, 0));

        JLabel lTbl = new JLabel("Transaksi Terbaru");
        lTbl.setFont(new Font("Arial", Font.BOLD, 14));
        lTbl.setForeground(Theme.NAVY);

        JButton btnLihatSemua = new JButton("Lihat Semua");
        btnLihatSemua.setFont(new Font("Arial", Font.PLAIN, 12));
        btnLihatSemua.setForeground(Theme.NAVY);
        btnLihatSemua.setBackground(Color.WHITE);
        btnLihatSemua.setFocusPainted(false);
        btnLihatSemua.setOpaque(true);
        btnLihatSemua.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xCCCCCC), 1),
            new EmptyBorder(4, 12, 4, 12)
        ));
        btnLihatSemua.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLihatSemua.addActionListener(e -> lihatSemuaTransaksi());

        tblHdr.add(lTbl,         BorderLayout.WEST);
        tblHdr.add(btnLihatSemua, BorderLayout.EAST);

        // ── Tabel ──
        // Kolom: No Transaksi | Kasir | Total | Metode | Tanggal | Aksi | ID(hidden)
        String[] kolom = {"No Transaksi", "Kasir", "Total", "Metode", "Tanggal", "Aksi", "ID"};
        model = new DefaultTableModel(kolom, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tbl = new JTable(model);
        Theme.styleTable(tbl);
        tbl.setRowHeight(36);
        Theme.hideCol(tbl, 6);

        tbl.getColumnModel().getColumn(0).setPreferredWidth(110);
        tbl.getColumnModel().getColumn(1).setPreferredWidth(140);
        tbl.getColumnModel().getColumn(2).setPreferredWidth(110);
        tbl.getColumnModel().getColumn(3).setPreferredWidth(80);
        tbl.getColumnModel().getColumn(4).setPreferredWidth(130);
        tbl.getColumnModel().getColumn(5).setPreferredWidth(80);
        tbl.getColumnModel().getColumn(5).setMaxWidth(90);

        // Badge metode bayar
        tbl.getColumnModel().getColumn(3).setCellRenderer((t, v, s, f, row, col) -> {
            JLabel lb = Theme.badge(v == null ? "" : v.toString());
            if (s) { lb.setBackground(Theme.ROW_SELECT); lb.setForeground(Theme.TEXT_PRI); }
            return lb;
        });

        // Renderer kolom Aksi — tombol Detail
        tbl.getColumnModel().getColumn(COL_AKSI).setCellRenderer((t, v, s, f, row, col) -> {
            Color rowBg = s ? Theme.ROW_SELECT :
                (row % 2 == 0 ? Color.WHITE : new Color(0xFFFBF0));
            JPanel outer = new JPanel(new GridBagLayout());
            outer.setOpaque(true);
            outer.setBackground(rowBg);
            JButton btn = buatBtnDetail();
            outer.add(btn);
            return outer;
        });

        // Mouse listener klik tombol Detail
        tbl.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = tbl.rowAtPoint(e.getPoint());
                int col = tbl.columnAtPoint(e.getPoint());
                if (row < 0 || col != COL_AKSI) return;
                tampilDetailTransaksi(row);
            }
        });

        // Kursor hand di kolom Aksi
        tbl.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent e) {
                int col = tbl.columnAtPoint(e.getPoint());
                tbl.setCursor(col == COL_AKSI
                    ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                    : Cursor.getDefaultCursor());
            }
        });

        tblPanel.add(tblHdr,          BorderLayout.NORTH);
        tblPanel.add(Theme.scroll(tbl), BorderLayout.CENTER);

        content.add(cards,    BorderLayout.NORTH);
        content.add(tblPanel, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    // ── Tombol Detail ───────────────────────────────────────────────────────
    private JButton buatBtnDetail() {
        JButton b = new JButton("Detail");
        b.setFont(new Font("Arial", Font.PLAIN, 11));
        b.setForeground(Theme.BLUE);
        b.setBackground(Color.WHITE);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BLUE, 1),
            new EmptyBorder(3, 10, 3, 10)
        ));
        b.setPreferredSize(new Dimension(64, BTN_H));
        return b;
    }

    // ── Stat Card ────────────────────────────────────────────────────────────
    private JPanel buatStatCard(String label, JLabel lblNilai, JLabel lblSub, Color warna) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            new EmptyBorder(14, 16, 14, 16)
        ));
        JLabel lLabel = new JLabel(label);
        lLabel.setFont(Theme.F_SMALL);
        lLabel.setForeground(Theme.TEXT_SEC);
        lblNilai.setFont(new Font("Arial", Font.BOLD, 28));
        lblNilai.setForeground(warna);
        lblSub.setFont(new Font("Arial", Font.PLAIN, 11));
        lblSub.setForeground(Theme.TEXT_SEC);
        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBackground(Color.WHITE);
        bottom.add(lblNilai);
        bottom.add(lblSub);
        card.add(lLabel,  BorderLayout.NORTH);
        card.add(bottom,  BorderLayout.CENTER);
        return card;
    }

    // ══════════════════════════════════════════════════════════════════════
    // REFRESH
    // ══════════════════════════════════════════════════════════════════════
    public void refresh() {
        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        try (Connection con = KoneksiDB.get()) {
            // Transaksi hari ini
            ResultSet r1 = con.createStatement().executeQuery(
                "SELECT COUNT(*) FROM tb_penjualan WHERE DATE(tgl_jual)='" + today + "'");
            if (r1.next()) lblPenjualan.setText(r1.getString(1));

            // Stok kritis
            try {
                if (Pengaturan.notifStokKritis) {
                    ResultSet r2 = con.createStatement().executeQuery(
                        "SELECT COUNT(*) FROM tb_stok s JOIN tb_barang b ON s.id_barang=b.id " +
                        "WHERE s.jumlah_stok <= b.stok_minimum");
                    if (r2.next()) lblStokKritis.setText(r2.getString(1));
                    lblStokKritis.setForeground(Theme.RED);
                    lblSubStok.setText("barang di bawah minimum");
                } else {
                    lblStokKritis.setText("—");
                    lblStokKritis.setForeground(Theme.TEXT_HINT);
                    lblSubStok.setText("notifikasi stok kritis dimatikan");
                }
            } catch (Exception ex) {
                // Jika class Pengaturan belum ada, tetap tampilkan stok kritis
                ResultSet r2 = con.createStatement().executeQuery(
                    "SELECT COUNT(*) FROM tb_stok s JOIN tb_barang b ON s.id_barang=b.id " +
                    "WHERE s.jumlah_stok <= b.stok_minimum");
                if (r2.next()) lblStokKritis.setText(r2.getString(1));
                lblStokKritis.setForeground(Theme.RED);
            }

            // Pendapatan hari ini
            ResultSet r3 = con.createStatement().executeQuery(
                "SELECT IFNULL(SUM(total_harga),0) FROM tb_penjualan WHERE DATE(tgl_jual)='" + today + "'");
            double pend = 0;
            if (r3.next()) pend = r3.getDouble(1);
            lblPendapatan.setText(formatSingkat(pend));
            lblSubPendapatan.setText("Rp " + String.format("%,.0f", pend) + " hari ini");

        } catch (Exception e) { e.printStackTrace(); }

        muatTabel();
    }

    private void muatTabel() {
        model.setRowCount(0);
        String sql =
            "SELECT p.id, p.no_transaksi, u.nama_lengkap, p.total_harga, " +
            "p.metode_bayar, p.tgl_jual " +
            "FROM tb_penjualan p JOIN tb_pengguna u ON p.id_kasir = u.id " +
            "ORDER BY p.id DESC LIMIT 10";
        try (Connection con = KoneksiDB.get();
             ResultSet rs = con.createStatement().executeQuery(sql)) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString(2),                                          // No Transaksi
                    rs.getString(3),                                          // Kasir
                    "Rp " + String.format("%,.0f", rs.getDouble(4)),          // Total
                    rs.getString(5),                                          // Metode
                    sdf.format(rs.getTimestamp(6)),                           // Tanggal
                    "",                                                       // Aksi
                    rs.getInt(1)                                              // ID (hidden)
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // ══════════════════════════════════════════════════════════════════════
    // DIALOG DETAIL TRANSAKSI — breakdown item barang
    // ══════════════════════════════════════════════════════════════════════
    private void tampilDetailTransaksi(int row) {
        if (row < 0 || row >= model.getRowCount()) return;

        int    idTrx   = (int)    model.getValueAt(row, 6);
        String noTrx   = (String) model.getValueAt(row, 0);
        String kasir   = (String) model.getValueAt(row, 1);
        String total   = (String) model.getValueAt(row, 2);
        String metode  = (String) model.getValueAt(row, 3);
        String tanggal = (String) model.getValueAt(row, 4);

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            "Detail Transaksi — " + noTrx, true);
        dlg.setSize(560, 460);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        // ── Header dialog ──
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(Theme.LIGHT_BLUE);
        hdr.setBorder(new EmptyBorder(12, 16, 12, 16));
        JLabel lHdr = new JLabel("Detail Transaksi");
        lHdr.setFont(new Font("Arial", Font.BOLD, 14));
        lHdr.setForeground(Theme.NAVY);
        JLabel lNo = new JLabel(noTrx);
        lNo.setFont(new Font("Courier New", Font.BOLD, 13));
        lNo.setForeground(Theme.BLUE);
        hdr.add(lHdr, BorderLayout.WEST);
        hdr.add(lNo,  BorderLayout.EAST);
        dlg.add(hdr, BorderLayout.NORTH);

        // ── Body ──
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(16, 20, 12, 20));

        // Info ringkas transaksi
        JPanel infoBox = new JPanel(new GridLayout(2, 4, 12, 6));
        infoBox.setBackground(new Color(0xFAFAFA));
        infoBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            new EmptyBorder(10, 14, 10, 14)
        ));

        String[][] infos = {
            {"Kasir",    kasir},
            {"Tanggal",  tanggal},
            {"Metode",   Theme.capitalize(metode)},
            {"Total",    total},
        };
        for (String[] info : infos) {
            JLabel lKey = new JLabel(info[0]);
            lKey.setFont(new Font("Arial", Font.BOLD, 11));
            lKey.setForeground(Theme.TEXT_SEC);
            JLabel lVal = new JLabel(info[1]);
            lVal.setFont(new Font("Arial", Font.PLAIN, 12));
            lVal.setForeground(Theme.TEXT_PRI);
            infoBox.add(lKey);
            infoBox.add(lVal);
        }

        // Tabel item barang
        JLabel lItem = new JLabel("Rincian Barang");
        lItem.setFont(Theme.F_HEAD);
        lItem.setForeground(Theme.NAVY);

        String[] kolom = {"Nama Barang", "Jumlah", "Harga Satuan", "Subtotal"};
        DefaultTableModel mdlItem = new DefaultTableModel(kolom, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblItem = new JTable(mdlItem);
        Theme.styleTable(tblItem);
        tblItem.setRowHeight(30);
        tblItem.getColumnModel().getColumn(0).setPreferredWidth(220);
        tblItem.getColumnModel().getColumn(1).setPreferredWidth(70);
        tblItem.getColumnModel().getColumn(2).setPreferredWidth(110);
        tblItem.getColumnModel().getColumn(3).setPreferredWidth(110);

        // Renderer kolom Subtotal — bold biru
        tblItem.getColumnModel().getColumn(3).setCellRenderer((t, v, s, f, r, c) -> {
            JLabel lb = new JLabel(v == null ? "" : v.toString(), SwingConstants.RIGHT);
            lb.setFont(new Font("Arial", Font.BOLD, 12));
            lb.setForeground(Theme.BLUE);
            lb.setBorder(new EmptyBorder(0, 0, 0, 12));
            lb.setOpaque(true);
            lb.setBackground(s ? Theme.ROW_SELECT :
                (r % 2 == 0 ? Color.WHITE : new Color(0xFFFBF0)));
            return lb;
        });

        // Muat item dari DB
        double grandTotal = 0;
        try (Connection con = KoneksiDB.get();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT b.nama_barang, d.jumlah, d.harga_jual, d.subtotal " +
                 "FROM tb_detail_penjualan d JOIN tb_barang b ON d.id_barang = b.id " +
                 "WHERE d.id_penjualan = ? ORDER BY b.nama_barang")) {
            ps.setInt(1, idTrx);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                double sub = rs.getDouble(4);
                grandTotal += sub;
                mdlItem.addRow(new Object[]{
                    rs.getString(1),
                    (int) rs.getDouble(2) + " pcs",
                    "Rp " + String.format("%,.0f", rs.getDouble(3)),
                    "Rp " + String.format("%,.0f", sub)
                });
            }
        } catch (Exception e) { e.printStackTrace(); }

        // Total bar bawah tabel
        JPanel totalBar = new JPanel(new BorderLayout());
        totalBar.setBackground(Theme.LIGHT_BLUE);
        totalBar.setBorder(new EmptyBorder(10, 14, 10, 14));
        JLabel lTotLbl = new JLabel("TOTAL TRANSAKSI");
        lTotLbl.setFont(new Font("Arial", Font.BOLD, 12));
        lTotLbl.setForeground(Theme.NAVY);
        JLabel lTotVal = new JLabel("Rp " + String.format("%,.0f", grandTotal));
        lTotVal.setFont(new Font("Arial", Font.BOLD, 16));
        lTotVal.setForeground(Theme.NAVY);
        totalBar.add(lTotLbl, BorderLayout.WEST);
        totalBar.add(lTotVal, BorderLayout.EAST);

        JLabel lJml = new JLabel(mdlItem.getRowCount() + " jenis barang");
        lJml.setFont(Theme.F_SMALL);
        lJml.setForeground(Theme.TEXT_SEC);

        JPanel tblWrap = new JPanel(new BorderLayout(0, 0));
        tblWrap.setBackground(Color.WHITE);
        tblWrap.add(lItem,               BorderLayout.NORTH);
        tblWrap.add(Theme.scroll(tblItem), BorderLayout.CENTER);
        tblWrap.add(totalBar,            BorderLayout.SOUTH);

        body.add(infoBox, BorderLayout.NORTH);
        body.add(tblWrap, BorderLayout.CENTER);
        dlg.add(body, BorderLayout.CENTER);

        // ── Footer dialog ──
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setBorder(new EmptyBorder(8, 20, 12, 20));
        footer.add(lJml, BorderLayout.WEST);
        JButton btnTutup = Theme.btnSekunder("Tutup");
        btnTutup.addActionListener(e -> dlg.dispose());
        footer.add(btnTutup, BorderLayout.EAST);
        dlg.add(footer, BorderLayout.SOUTH);

        dlg.setVisible(true);
    }

    // ══════════════════════════════════════════════════════════════════════
    // DIALOG LIHAT SEMUA TRANSAKSI — dengan filter tanggal
    // ══════════════════════════════════════════════════════════════════════
    private void lihatSemuaTransaksi() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            "Semua Transaksi Penjualan", true);
        dlg.setSize(820, 540);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        // Header
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(Theme.LIGHT_BLUE);
        hdr.setBorder(new EmptyBorder(10, 16, 10, 16));
        JLabel lHdr = new JLabel("Semua Transaksi Penjualan");
        lHdr.setFont(new Font("Arial", Font.BOLD, 14));
        lHdr.setForeground(Theme.NAVY);
        hdr.add(lHdr, BorderLayout.WEST);
        dlg.add(hdr, BorderLayout.NORTH);

        // Filter tanggal
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        filterBar.setBackground(Color.WHITE);
        filterBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));

        JTextField fDari = Theme.inputField();
        fDari.setPreferredSize(new Dimension(110, 34));
        fDari.setText(new SimpleDateFormat("01/MM/yyyy").format(new Date()));
        JTextField fSampai = Theme.inputField();
        fSampai.setPreferredSize(new Dimension(110, 34));
        fSampai.setText(new SimpleDateFormat("dd/MM/yyyy").format(new Date()));

        String[] kolom2 = {"No Transaksi", "Kasir", "Total", "Metode", "Tanggal", "Aksi", "ID"};
        DefaultTableModel mdlSemua = new DefaultTableModel(kolom2, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblSemua = new JTable(mdlSemua);
        Theme.styleTable(tblSemua);
        tblSemua.setRowHeight(34);
        Theme.hideCol(tblSemua, 6);
        tblSemua.getColumnModel().getColumn(0).setPreferredWidth(110);
        tblSemua.getColumnModel().getColumn(1).setPreferredWidth(140);
        tblSemua.getColumnModel().getColumn(2).setPreferredWidth(110);
        tblSemua.getColumnModel().getColumn(3).setPreferredWidth(80);
        tblSemua.getColumnModel().getColumn(4).setPreferredWidth(130);
        tblSemua.getColumnModel().getColumn(5).setPreferredWidth(80);
        tblSemua.getColumnModel().getColumn(5).setMaxWidth(90);

        tblSemua.getColumnModel().getColumn(3).setCellRenderer((t, v, s, f, row, col) -> {
            JLabel lb = Theme.badge(v == null ? "" : v.toString());
            if (s) { lb.setBackground(Theme.ROW_SELECT); lb.setForeground(Theme.TEXT_PRI); }
            return lb;
        });

        tblSemua.getColumnModel().getColumn(5).setCellRenderer((t, v, s, f, row, col) -> {
            Color rowBg = s ? Theme.ROW_SELECT :
                (row % 2 == 0 ? Color.WHITE : new Color(0xFFFBF0));
            JPanel outer = new JPanel(new GridBagLayout());
            outer.setOpaque(true);
            outer.setBackground(rowBg);
            outer.add(buatBtnDetail());
            return outer;
        });

        JLabel lblTotal = new JLabel("Total: 0 transaksi");
        lblTotal.setFont(Theme.F_SMALL);
        lblTotal.setForeground(Theme.TEXT_SEC);

        // Runnable muat data
        Runnable muatSemua = () -> {
            mdlSemua.setRowCount(0);
            String dari   = fDari.getText().trim();
            String sampai = fSampai.getText().trim();
            String sql =
                "SELECT p.id, p.no_transaksi, u.nama_lengkap, p.total_harga, " +
                "p.metode_bayar, p.tgl_jual " +
                "FROM tb_penjualan p JOIN tb_pengguna u ON p.id_kasir = u.id " +
                "WHERE DATE(p.tgl_jual) BETWEEN STR_TO_DATE(?,'%d/%m/%Y') " +
                "AND STR_TO_DATE(?,'%d/%m/%Y') " +
                "ORDER BY p.id DESC";
            try (Connection con = KoneksiDB.get();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, dari); ps.setString(2, sampai);
                ResultSet rs = ps.executeQuery();
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
                while (rs.next()) {
                    mdlSemua.addRow(new Object[]{
                        rs.getString(2),
                        rs.getString(3),
                        "Rp " + String.format("%,.0f", rs.getDouble(4)),
                        rs.getString(5),
                        sdf.format(rs.getTimestamp(6)),
                        "",
                        rs.getInt(1)
                    });
                }
            } catch (Exception e) { e.printStackTrace(); }
            lblTotal.setText("Total: " + mdlSemua.getRowCount() + " transaksi");
        };

        // Klik tombol Detail di dialog semua transaksi
        tblSemua.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = tblSemua.rowAtPoint(e.getPoint());
                int col = tblSemua.columnAtPoint(e.getPoint());
                if (row < 0 || col != 5) return;
                int    idTrx   = (int)    mdlSemua.getValueAt(row, 6);
                String noTrx   = (String) mdlSemua.getValueAt(row, 0);
                String kasir   = (String) mdlSemua.getValueAt(row, 1);
                String total   = (String) mdlSemua.getValueAt(row, 2);
                String metode  = (String) mdlSemua.getValueAt(row, 3);
                String tanggal = (String) mdlSemua.getValueAt(row, 4);
                tampilDetailDariModel(dlg, idTrx, noTrx, kasir, total, metode, tanggal);
            }
        });
        tblSemua.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent e) {
                int col = tblSemua.columnAtPoint(e.getPoint());
                tblSemua.setCursor(col == 5
                    ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                    : Cursor.getDefaultCursor());
            }
        });

        JButton btnCari = Theme.btnPrimer("Tampilkan");
        btnCari.addActionListener(e -> muatSemua.run());

        filterBar.add(new JLabel("Dari :"));   filterBar.add(fDari);
        filterBar.add(new JLabel("Sampai :")); filterBar.add(fSampai);
        filterBar.add(btnCari);

        JPanel bodyDlg = new JPanel(new BorderLayout());
        bodyDlg.setBackground(Color.WHITE);
        bodyDlg.add(filterBar,             BorderLayout.NORTH);
        bodyDlg.add(Theme.scroll(tblSemua), BorderLayout.CENTER);
        dlg.add(bodyDlg, BorderLayout.CENTER);

        JPanel ftrDlg = new JPanel(new BorderLayout());
        ftrDlg.setBackground(Color.WHITE);
        ftrDlg.setBorder(new EmptyBorder(8, 16, 10, 16));
        ftrDlg.add(lblTotal, BorderLayout.WEST);
        JButton btnTutup = Theme.btnSekunder("Tutup");
        btnTutup.addActionListener(e -> dlg.dispose());
        ftrDlg.add(btnTutup, BorderLayout.EAST);
        dlg.add(ftrDlg, BorderLayout.SOUTH);

        // Muat data hari ini saat dialog dibuka
        muatSemua.run();
        dlg.setVisible(true);
    }

    // ── Detail dari dialog Lihat Semua (parent berbeda) ────────────────────
    private void tampilDetailDariModel(JDialog parent, int idTrx, String noTrx,
                                       String kasir, String total,
                                       String metode, String tanggal) {
        JDialog dlg = new JDialog(parent, "Detail — " + noTrx, true);
        dlg.setSize(560, 460);
        dlg.setLocationRelativeTo(parent);
        dlg.setLayout(new BorderLayout());

        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(Theme.LIGHT_BLUE);
        hdr.setBorder(new EmptyBorder(12, 16, 12, 16));
        JLabel lHdr = new JLabel("Detail Transaksi");
        lHdr.setFont(new Font("Arial", Font.BOLD, 14));
        lHdr.setForeground(Theme.NAVY);
        JLabel lNo = new JLabel(noTrx);
        lNo.setFont(new Font("Courier New", Font.BOLD, 13));
        lNo.setForeground(Theme.BLUE);
        hdr.add(lHdr, BorderLayout.WEST);
        hdr.add(lNo,  BorderLayout.EAST);
        dlg.add(hdr, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(16, 20, 12, 20));

        JPanel infoBox = new JPanel(new GridLayout(2, 4, 12, 6));
        infoBox.setBackground(new Color(0xFAFAFA));
        infoBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            new EmptyBorder(10, 14, 10, 14)
        ));
        String[][] infos = {
            {"Kasir", kasir}, {"Tanggal", tanggal},
            {"Metode", Theme.capitalize(metode)}, {"Total", total}
        };
        for (String[] info : infos) {
            JLabel lKey = new JLabel(info[0]);
            lKey.setFont(new Font("Arial", Font.BOLD, 11));
            lKey.setForeground(Theme.TEXT_SEC);
            JLabel lVal = new JLabel(info[1]);
            lVal.setFont(new Font("Arial", Font.PLAIN, 12));
            lVal.setForeground(Theme.TEXT_PRI);
            infoBox.add(lKey); infoBox.add(lVal);
        }

        JLabel lItem = new JLabel("Rincian Barang");
        lItem.setFont(Theme.F_HEAD); lItem.setForeground(Theme.NAVY);

        String[] kolom = {"Nama Barang", "Jumlah", "Harga Satuan", "Subtotal"};
        DefaultTableModel mdlItem = new DefaultTableModel(kolom, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblItem = new JTable(mdlItem);
        Theme.styleTable(tblItem);
        tblItem.setRowHeight(30);
        tblItem.getColumnModel().getColumn(0).setPreferredWidth(220);
        tblItem.getColumnModel().getColumn(1).setPreferredWidth(70);
        tblItem.getColumnModel().getColumn(2).setPreferredWidth(110);
        tblItem.getColumnModel().getColumn(3).setPreferredWidth(110);
        tblItem.getColumnModel().getColumn(3).setCellRenderer((t, v, s, f, r, c) -> {
            JLabel lb = new JLabel(v == null ? "" : v.toString(), SwingConstants.RIGHT);
            lb.setFont(new Font("Arial", Font.BOLD, 12));
            lb.setForeground(Theme.BLUE);
            lb.setBorder(new EmptyBorder(0, 0, 0, 12));
            lb.setOpaque(true);
            lb.setBackground(s ? Theme.ROW_SELECT :
                (r % 2 == 0 ? Color.WHITE : new Color(0xFFFBF0)));
            return lb;
        });

        double grandTotal = 0;
        try (Connection con = KoneksiDB.get();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT b.nama_barang, d.jumlah, d.harga_jual, d.subtotal " +
                 "FROM tb_detail_penjualan d JOIN tb_barang b ON d.id_barang = b.id " +
                 "WHERE d.id_penjualan = ? ORDER BY b.nama_barang")) {
            ps.setInt(1, idTrx);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                double sub = rs.getDouble(4);
                grandTotal += sub;
                mdlItem.addRow(new Object[]{
                    rs.getString(1),
                    (int) rs.getDouble(2) + " pcs",
                    "Rp " + String.format("%,.0f", rs.getDouble(3)),
                    "Rp " + String.format("%,.0f", sub)
                });
            }
        } catch (Exception e) { e.printStackTrace(); }

        JPanel totalBar = new JPanel(new BorderLayout());
        totalBar.setBackground(Theme.LIGHT_BLUE);
        totalBar.setBorder(new EmptyBorder(10, 14, 10, 14));
        JLabel lTotLbl = new JLabel("TOTAL TRANSAKSI");
        lTotLbl.setFont(new Font("Arial", Font.BOLD, 12));
        lTotLbl.setForeground(Theme.NAVY);
        JLabel lTotVal = new JLabel("Rp " + String.format("%,.0f", grandTotal));
        lTotVal.setFont(new Font("Arial", Font.BOLD, 16));
        lTotVal.setForeground(Theme.NAVY);
        totalBar.add(lTotLbl, BorderLayout.WEST);
        totalBar.add(lTotVal, BorderLayout.EAST);

        JPanel tblWrap = new JPanel(new BorderLayout(0, 0));
        tblWrap.setBackground(Color.WHITE);
        tblWrap.add(lItem, BorderLayout.NORTH);
        tblWrap.add(Theme.scroll(tblItem), BorderLayout.CENTER);
        tblWrap.add(totalBar, BorderLayout.SOUTH);

        body.add(infoBox, BorderLayout.NORTH);
        body.add(tblWrap, BorderLayout.CENTER);
        dlg.add(body, BorderLayout.CENTER);

        JPanel ftr = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        ftr.setBackground(Color.WHITE);
        ftr.setBorder(new EmptyBorder(6, 16, 10, 16));
        JButton btnTutup = Theme.btnSekunder("Tutup");
        btnTutup.addActionListener(e -> dlg.dispose());
        ftr.add(btnTutup);
        dlg.add(ftr, BorderLayout.SOUTH);

        dlg.setVisible(true);
    }

    private String formatSingkat(double val) {
        if (val >= 1_000_000) return String.format("%.1fM", val / 1_000_000);
        if (val >= 1_000)     return String.format("%.0fK", val / 1_000);
        return String.format("%.0f", val);
    }
}