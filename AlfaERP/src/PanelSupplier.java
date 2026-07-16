import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

public class PanelSupplier extends JPanel {

    private final AppFrame app;
    private DefaultTableModel model;
    private JTable tbl;
    private JTextField txtCari;
    private JComboBox<String> cboStatus;

    // Kolom Aksi ada di index 6 (setelah Status di index 5)
    private static final int COL_AKSI = 6;
    private static final int BTN_W    = 26;
    private static final int BTN_H    = 26;
    private static final int BTN_GAP  = 4;
    private static final int MARGIN_X = 6;
    
    // 3 tombol: Edit, Toggle Status, Hapus
    private static final int AKSI_COL_WIDTH = MARGIN_X + (BTN_W * 3) + (BTN_GAP * 2) + 6;

    public PanelSupplier(AppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(Theme.PAGE_BG);
        build();
    }

    private void build() {
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(Theme.PAGE_BG);
        hdr.setBorder(new EmptyBorder(16, 18, 10, 18));

        JPanel hdrLeft = new JPanel();
        hdrLeft.setLayout(new BoxLayout(hdrLeft, BoxLayout.Y_AXIS));
        hdrLeft.setBackground(Theme.PAGE_BG);
        JLabel lJudul = new JLabel("Manajemen Supplier");
        lJudul.setFont(new Font("Arial", Font.BOLD, 17));
        lJudul.setForeground(Theme.NAVY);
        JLabel lBread = new JLabel("Supplier / Daftar Supplier");
        lBread.setFont(Theme.F_SMALL);
        lBread.setForeground(new Color(0x003DA5));
        hdrLeft.add(lJudul);
        hdrLeft.add(Box.createVerticalStrut(2));
        hdrLeft.add(lBread);

        JButton btnTambah = Theme.btnPrimer("+ Tambah Supplier");
        btnTambah.addActionListener(e -> modalSupplier(0));

        hdr.add(hdrLeft,   BorderLayout.WEST);
        hdr.add(btnTambah, BorderLayout.EAST);
        add(hdr, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBackground(Theme.PAGE_BG);
        content.setBorder(new EmptyBorder(0, 18, 14, 18));
        content.add(buatFilterBar(), BorderLayout.NORTH);
        content.add(buatTabel(),     BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    private JPanel buatFilterBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.setBackground(Theme.PAGE_BG);
        bar.setBorder(new EmptyBorder(0, 0, 6, 0));

        JPanel searchWrap = new JPanel(new BorderLayout());
        searchWrap.setBackground(Color.WHITE);
        searchWrap.setBorder(BorderFactory.createLineBorder(new Color(0xCCCCCC), 1));
        searchWrap.setPreferredSize(new Dimension(260, 36));

        JLabel icoSearch = new JLabel("  \uD83D\uDD0D ");
        icoSearch.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        icoSearch.setForeground(new Color(0x999999));

        txtCari = new JTextField();
        txtCari.setFont(Theme.F_BODY);
        txtCari.setBorder(new EmptyBorder(4, 2, 4, 8));
        txtCari.putClientProperty("JTextField.placeholderText", "Cari nama supplier / jenis barang...");
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { muatData(); }
            public void removeUpdate(DocumentEvent e)  { muatData(); }
            public void changedUpdate(DocumentEvent e) {}
        });

        searchWrap.add(icoSearch, BorderLayout.WEST);
        searchWrap.add(txtCari,   BorderLayout.CENTER);
        bar.add(searchWrap);

        // Filter status: Semua / Aktif / Nonaktif
        cboStatus = new JComboBox<>(new String[]{"Semua Status", "Aktif", "Nonaktif"});
        cboStatus.setFont(Theme.F_BODY);
        cboStatus.setPreferredSize(new Dimension(140, 34));
        cboStatus.setFocusable(false);
        cboStatus.addActionListener(e -> muatData());
        bar.add(cboStatus);

        return bar;
    }

    private JScrollPane buatTabel() {
        // Kolom: No | Nama | Telepon | Alamat | Jenis Barang | Status | Aksi | ID(hidden)
        String[] kolom = {"No", "Nama Supplier", "Telepon", "Alamat", "Jenis Barang", "Status", "Aksi", "ID"};
        model = new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tbl = new JTable(model);
        tbl.setFont(Theme.F_BODY);
        tbl.setRowHeight(44);
        tbl.setShowGrid(false);
        tbl.setIntercellSpacing(new Dimension(0, 0));
        tbl.setFillsViewportHeight(true);
        tbl.setSelectionBackground(Theme.ROW_SELECT);
        tbl.setSelectionForeground(Theme.TEXT_PRI);
        tbl.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tbl.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tbl.getTableHeader().setBackground(Theme.NAVY);
        tbl.getTableHeader().setForeground(Color.WHITE);
        tbl.getTableHeader().setPreferredSize(new Dimension(0, 38));
        tbl.getTableHeader().setReorderingAllowed(false);

        // Sembunyikan kolom ID (index 7)
        Theme.hideCol(tbl, 7);

        // Lebar kolom
        tbl.getColumnModel().getColumn(0).setPreferredWidth(40);
        tbl.getColumnModel().getColumn(0).setMaxWidth(50);
        tbl.getColumnModel().getColumn(1).setPreferredWidth(180);
        tbl.getColumnModel().getColumn(2).setPreferredWidth(120);
        tbl.getColumnModel().getColumn(3).setPreferredWidth(200);
        tbl.getColumnModel().getColumn(4).setPreferredWidth(140);
        tbl.getColumnModel().getColumn(5).setPreferredWidth(80);
        tbl.getColumnModel().getColumn(6).setPreferredWidth(AKSI_COL_WIDTH);
        tbl.getColumnModel().getColumn(6).setMaxWidth(AKSI_COL_WIDTH + 20);

        // Renderer default (zebra) + baris nonaktif ditampilkan lebih pudar
        tbl.setDefaultRenderer(Object.class, (t, v, s, f, row, c) -> {
            JLabel lb = new JLabel(v == null ? "" : v.toString());
            lb.setFont(Theme.F_BODY);
            lb.setForeground(isNonaktif(row) ? Theme.TEXT_SEC : Theme.TEXT_PRI);
            lb.setBorder(new EmptyBorder(0, 12, 0, 12));
            lb.setOpaque(true);
            lb.setBackground(bgRow(s, row));
            return lb;
        });

        // Kolom No — center abu
        tbl.getColumnModel().getColumn(0).setCellRenderer((t, v, s, f, row, c) -> {
            JLabel lb = new JLabel(v == null ? "" : v.toString(), SwingConstants.CENTER);
            lb.setFont(Theme.F_BODY);
            lb.setForeground(Theme.TEXT_SEC);
            lb.setOpaque(true);
            lb.setBackground(bgRow(s, row));
            return lb;
        });

        // Kolom Status — badge
        tbl.getColumnModel().getColumn(5).setCellRenderer((t, v, s, f, row, c) -> {
            JLabel lb = Theme.badge(v == null ? "" : v.toString());
            if (s) { lb.setBackground(Theme.ROW_SELECT); lb.setForeground(Theme.TEXT_PRI); }
            return lb;
        });

        // Kolom Aksi — ikon ✎ (edit), ⏻ (toggle status), 🗑 (hapus)
        tbl.getColumnModel().getColumn(COL_AKSI).setCellRenderer(new AksiRenderer());

        // Mouse listener klik tombol Aksi
        tbl.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int row = tbl.rowAtPoint(e.getPoint());
                int col = tbl.columnAtPoint(e.getPoint());
                if (row < 0 || col != COL_AKSI) return;
                Rectangle rect   = tbl.getCellRect(row, col, true);
                int xInCell      = e.getX() - rect.x;

                int editStart    = MARGIN_X;
                int editEnd      = editStart + BTN_W;
                int toggleStart  = editEnd + BTN_GAP;
                int toggleEnd    = toggleStart + BTN_W;
                int hapusStart   = toggleEnd + BTN_GAP;
                int hapusEnd     = hapusStart + BTN_W;

                if (xInCell >= editStart && xInCell <= editEnd) {
                    editSupplier(row);
                } else if (xInCell >= toggleStart && xInCell <= toggleEnd) {
                    toggleStatusSupplier(row);
                } else if (xInCell >= hapusStart && xInCell <= hapusEnd) {
                    hapusSupplier(row);
                }
            }
        });

        // Kursor hand di kolom Aksi
        tbl.addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                int col = tbl.columnAtPoint(e.getPoint());
                tbl.setCursor(col == COL_AKSI
                    ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                    : Cursor.getDefaultCursor());
            }
        });

        JScrollPane scroll = new JScrollPane(tbl);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    private boolean isNonaktif(int row) {
        if (row < 0 || row >= model.getRowCount()) return false;
        Object st = model.getValueAt(row, 5);
        return st != null && "nonaktif".equalsIgnoreCase(st.toString());
    }

    private Color bgRow(boolean sel, int row) {
        return sel ? Theme.ROW_SELECT : (row % 2 == 0 ? Color.WHITE : new Color(0xF7FAFD));
    }

    // ── Renderer ikon ✎, ⏻, dan 🗑 ──────────────────────────────────────
    private class AksiRenderer implements TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object val, boolean sel, boolean foc, int row, int col) {
            JPanel p = new JPanel(new FlowLayout(
                FlowLayout.CENTER, BTN_GAP, (tbl.getRowHeight() - BTN_H) / 2));
            p.setOpaque(true);
            p.setBackground(bgRow(sel, row));
            p.setBorder(new EmptyBorder(0, MARGIN_X - BTN_GAP, 0, 0));

            boolean nonaktif = isNonaktif(row);

            p.add(renderIkonBtn("✎", new Color(0x2E75B6), new Color(0xE8F1FA), "Edit supplier"));

            if (nonaktif) {
                // Sedang nonaktif -> tombol untuk MENGAKTIFKAN kembali
                p.add(renderIkonBtn("▶", new Color(0x1E8E3E), new Color(0xE6F4EA), "Aktifkan supplier"));
            } else {
                // Sedang aktif -> tombol untuk MENONAKTIFKAN
                p.add(renderIkonBtn("⏸", new Color(0xB8860B), new Color(0xFDF3E0), "Nonaktifkan supplier"));
            }

            p.add(renderIkonBtn("🗑", new Color(0xA32D2D), new Color(0xFCEBEB), "Hapus supplier"));
            return p;
        }

        private JButton renderIkonBtn(String ikon, Color fg, Color bg, String tooltip) {
            JButton b = new JButton(ikon);
            b.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 11));
            b.setForeground(fg);
            b.setBackground(bg);
            b.setOpaque(true);
            b.setFocusPainted(false);
            b.setToolTipText(tooltip);
            b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(fg, 1),
                new EmptyBorder(4, 4, 0, 4)));
            b.setPreferredSize(new Dimension(BTN_W, BTN_H));
            return b;
        }
    }

    // ── Modal Tambah / Edit ─────────────────────────────────────────────
    private void modalSupplier(int idEdit) {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), true);
        dlg.setUndecorated(true);
        dlg.setSize(460, 460);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xBBBBBB), 1),
            new EmptyBorder(28, 32, 26, 32)));

        // Header dialog
        JPanel hdrDlg = new JPanel(new BorderLayout());
        hdrDlg.setBackground(Color.WHITE);
        hdrDlg.setBorder(new EmptyBorder(0, 0, 22, 0));
        JLabel lJudul = new JLabel(idEdit == 0 ? "Tambah Supplier Baru" : "Edit Supplier");
        lJudul.setFont(new Font("Arial", Font.BOLD, 16));
        lJudul.setForeground(new Color(0x1A1A2E));
        JButton btnX = new JButton("\u2715");
        btnX.setFont(new Font("Segoe UI Symbol", Font.BOLD, 12));
        btnX.setForeground(new Color(0x888888));
        btnX.setContentAreaFilled(false); btnX.setBorderPainted(false); btnX.setFocusPainted(false);
        btnX.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnX.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnX.setForeground(new Color(0x333333)); }
            public void mouseExited(MouseEvent e)  { btnX.setForeground(new Color(0x888888)); }
        });
        btnX.addActionListener(e -> dlg.dispose());
        hdrDlg.add(lJudul, BorderLayout.WEST);
        hdrDlg.add(btnX,   BorderLayout.EAST);

        // Body form
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(Color.WHITE);

        Border bNormal = BorderFactory.createLineBorder(new Color(0xCCCCCC), 1);
        Border bFokus  = BorderFactory.createLineBorder(new Color(0x4A90D9), 2);

        JLabel    lNama   = modalLabel("Nama Supplier *");
        JTextField fNama  = modalField("Masukkan nama supplier...", bNormal, bFokus);

        JLabel    lTelp   = modalLabel("Telepon");
        JTextField fTelp  = modalFieldTelepon("08xx-xxxx-xxxx", bNormal, bFokus);

        JLabel    lAlamat = modalLabel("Alamat");
        JTextArea fAlamat = new JTextArea(3, 1);
        fAlamat.setFont(Theme.F_BODY);
        fAlamat.setLineWrap(true);
        fAlamat.setWrapStyleWord(true);
        fAlamat.setBorder(new EmptyBorder(6, 10, 6, 10));
        JScrollPane scrollAlamat = new JScrollPane(fAlamat);
        scrollAlamat.setAlignmentX(LEFT_ALIGNMENT);
        scrollAlamat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        scrollAlamat.setBorder(bNormal);
        fAlamat.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { scrollAlamat.setBorder(bFokus); }
            public void focusLost(FocusEvent e)   { scrollAlamat.setBorder(bNormal); }
        });

        JLabel    lJenis  = modalLabel("Jenis Barang");
        JTextField fJenis = modalField("Contoh: Makanan & Minuman", bNormal, bFokus);

        // Isi data jika mode edit
        if (idEdit > 0) {
            try (Connection con = KoneksiDB.get();
                 PreparedStatement ps = con.prepareStatement(
                     "SELECT nama, telepon, IFNULL(alamat,''), IFNULL(jenis_barang,'') FROM tb_supplier WHERE id=?")) {
                ps.setInt(1, idEdit);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    fNama.setText(rs.getString(1));
                    fTelp.setText(rs.getString(2));
                    fAlamat.setText(rs.getString(3));
                    fJenis.setText(rs.getString(4));
                }
            } catch (Exception ex) { ex.printStackTrace(); }
        }

        body.add(lNama);        body.add(Box.createVerticalStrut(6));
        body.add(fNama);        body.add(Box.createVerticalStrut(14));
        body.add(lTelp);        body.add(Box.createVerticalStrut(6));
        body.add(fTelp);        body.add(Box.createVerticalStrut(14));
        body.add(lAlamat);      body.add(Box.createVerticalStrut(6));
        body.add(scrollAlamat); body.add(Box.createVerticalStrut(14));
        body.add(lJenis);       body.add(Box.createVerticalStrut(6));
        body.add(fJenis);

        // Footer dialog
        JPanel ftrDlg = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        ftrDlg.setBackground(Color.WHITE);
        ftrDlg.setBorder(new EmptyBorder(22, 0, 0, 0));

        JButton btnBatal = new JButton("Batal");
        btnBatal.setFont(new Font("Arial", Font.PLAIN, 12));
        btnBatal.setForeground(Theme.TEXT_PRI);
        btnBatal.setBackground(Color.WHITE);
        btnBatal.setFocusPainted(false); btnBatal.setOpaque(true);
        btnBatal.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xCCCCCC), 1),
            new EmptyBorder(8, 20, 8, 20)));
        btnBatal.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnBatal.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnBatal.setBackground(new Color(0xF5F5F5)); }
            public void mouseExited(MouseEvent e)  { btnBatal.setBackground(Color.WHITE); }
        });
        btnBatal.addActionListener(e -> dlg.dispose());

        JButton btnSimpan = new JButton("Simpan");
        btnSimpan.setFont(new Font("Arial", Font.BOLD, 12));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setBackground(Theme.NAVY);
        btnSimpan.setFocusPainted(false); btnSimpan.setOpaque(true);
        btnSimpan.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.NAVY, 1),
            new EmptyBorder(8, 20, 8, 20)));
        btnSimpan.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSimpan.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnSimpan.setBackground(new Color(0x162B47)); }
            public void mouseExited(MouseEvent e)  { btnSimpan.setBackground(Theme.NAVY); }
        });
        btnSimpan.addActionListener(e -> {
            String nm  = fNama.getText().trim();
            String tlp = fTelp.getText().trim();
            String al  = Theme.capitalize(fAlamat.getText().trim());
            String jb  = Theme.capitalize(fJenis.getText().trim());
            if (nm.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Nama supplier wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try (Connection con = KoneksiDB.get()) {
                String sql = idEdit == 0
                    ? "INSERT INTO tb_supplier(nama,telepon,alamat,jenis_barang,status) VALUES(?,?,?,?,'aktif')"
                    : "UPDATE tb_supplier SET nama=?,telepon=?,alamat=?,jenis_barang=? WHERE id=" + idEdit;
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1,nm); ps.setString(2,tlp); ps.setString(3,al); ps.setString(4,jb);
                ps.executeUpdate();
                dlg.dispose(); muatData();
                JOptionPane.showMessageDialog(app,
                    idEdit == 0 ? "Supplier berhasil ditambahkan!" : "Supplier berhasil diperbarui!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Gagal menyimpan: " + ex.getMessage());
            }
        });

        ftrDlg.add(btnBatal); ftrDlg.add(btnSimpan);

        JPanel bodyWrap = new JPanel(new BorderLayout());
        bodyWrap.setBackground(Color.WHITE);
        bodyWrap.add(hdrDlg, BorderLayout.NORTH);
        bodyWrap.add(body,   BorderLayout.CENTER);
        bodyWrap.add(ftrDlg, BorderLayout.SOUTH);
        card.add(bodyWrap, BorderLayout.CENTER);
        dlg.add(card, BorderLayout.CENTER);
        dlg.setVisible(true);
    }

    private JLabel modalLabel(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(new Font("Arial", Font.PLAIN, 12));
        l.setForeground(new Color(0x333333));
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JTextField modalField(String placeholder, Border bNormal, Border bFokus) {
        JTextField f = new JTextField();
        f.setFont(Theme.F_BODY);
        f.setAlignmentX(LEFT_ALIGNMENT);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        f.setBorder(BorderFactory.createCompoundBorder(bNormal, new EmptyBorder(6, 10, 6, 10)));
        f.putClientProperty("JTextField.placeholderText", placeholder);
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(bFokus, new EmptyBorder(5, 9, 5, 9)));
            }
            public void focusLost(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(bNormal, new EmptyBorder(6, 10, 6, 10)));
            }
        });
        return f;
    }

    private JTextField modalFieldTelepon(String placeholder, Border bNormal, Border bFokus) {
    JTextField f = new JTextField();
    f.setFont(Theme.F_BODY);
    f.setAlignmentX(LEFT_ALIGNMENT);
    f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
    f.setBorder(BorderFactory.createCompoundBorder(bNormal, new EmptyBorder(6, 10, 6, 10)));
    f.putClientProperty("JTextField.placeholderText", placeholder);

    // Hanya izinkan angka, spasi, +, -, (, )
    ((javax.swing.text.AbstractDocument) f.getDocument())
        .setDocumentFilter(new javax.swing.text.DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset,
                    String text, javax.swing.text.AttributeSet attr)
                    throws javax.swing.text.BadLocationException {
                if (text != null && text.matches("[0-9\\s\\+\\-\\(\\)]*"))
                    super.insertString(fb, offset, text, attr);
            }
            @Override
            public void replace(FilterBypass fb, int offset, int length,
                    String text, javax.swing.text.AttributeSet attr)
                    throws javax.swing.text.BadLocationException {
                if (text != null && text.matches("[0-9\\s\\+\\-\\(\\)]*"))
                    super.replace(fb, offset, length, text, attr);
            }
        });

    f.addFocusListener(new FocusAdapter() {
        public void focusGained(FocusEvent e) {
            f.setBorder(BorderFactory.createCompoundBorder(bFokus, new EmptyBorder(5, 9, 5, 9)));
        }
        public void focusLost(FocusEvent e) {
            f.setBorder(BorderFactory.createCompoundBorder(bNormal, new EmptyBorder(6, 10, 6, 10)));
        }
    });
    return f;
}

    // ── Load data ───────────────────────────────────────────────────────
    public void refresh() { muatData(); }

    private void muatData() {
        model.setRowCount(0);
        String kw = txtCari == null ? "" : txtCari.getText().trim();
        String statusFilter = cboStatus == null ? "Semua Status" : (String) cboStatus.getSelectedItem();

        StringBuilder sql = new StringBuilder(
            "SELECT id, nama, telepon, IFNULL(alamat,'—'), IFNULL(jenis_barang,'—'), status " +
            "FROM tb_supplier WHERE (nama LIKE ? OR jenis_barang LIKE ?)");

        if (statusFilter != null && !statusFilter.equals("Semua Status")) {
            sql.append(" AND status = ?");
        }
        sql.append(" ORDER BY nama ASC");

        int no = 1;
        try (Connection con = KoneksiDB.get();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            ps.setString(1, "%" + kw + "%");
            ps.setString(2, "%" + kw + "%");
            if (statusFilter != null && !statusFilter.equals("Semua Status")) {
                ps.setString(3, statusFilter.toLowerCase());
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    no++,
                    rs.getString(2),   // nama
                    rs.getString(3),   // telepon
                    rs.getString(4),   // alamat
                    rs.getString(5),   // jenis_barang
                    rs.getString(6),   // status  → kolom 5
                    "",                // aksi    → kolom 6 (COL_AKSI)
                    rs.getInt(1)       // id      → kolom 7 (hidden)
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // ── Edit, Toggle Status & Hapus ─────────────────────────────────────
    private void editSupplier(int row) {
        if (row < 0 || row >= model.getRowCount()) return;
        int id = (int) model.getValueAt(row, 7);
        modalSupplier(id);
    }

    private void toggleStatusSupplier(int row) {
        if (row < 0 || row >= model.getRowCount()) return;
        int    id     = (int)    model.getValueAt(row, 7);
        String nm     = (String) model.getValueAt(row, 1);
        String status = (String) model.getValueAt(row, 5);
        boolean sedangAktif = "aktif".equalsIgnoreCase(status);
        String statusBaru   = sedangAktif ? "nonaktif" : "aktif";

        String pesanKonfirmasi = sedangAktif
            ? "Nonaktifkan supplier \"" + nm + "\"?"
            : "Aktifkan kembali supplier \"" + nm + "\"?";

        int ok = JOptionPane.showConfirmDialog(app,
            pesanKonfirmasi, "Konfirmasi",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;

        try (Connection con = KoneksiDB.get();
             PreparedStatement ps = con.prepareStatement(
                 "UPDATE tb_supplier SET status=? WHERE id=?")) {
            ps.setString(1, statusBaru);
            ps.setInt(2, id);
            ps.executeUpdate();
            muatData();
            JOptionPane.showMessageDialog(app,
                sedangAktif
                    ? "Supplier \"" + nm + "\" dinonaktifkan."
                    : "Supplier \"" + nm + "\" diaktifkan kembali.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(app, "Gagal mengubah status: " + e.getMessage());
        }
    }

    private void hapusSupplier(int row) {
    if (row < 0 || row >= model.getRowCount()) return;
    int    id = (int)    model.getValueAt(row, 7);
    String nm = (String) model.getValueAt(row, 1);
    String statusSaat = (String) model.getValueAt(row, 5);

    int ok = JOptionPane.showConfirmDialog(app,
        "Hapus supplier \"" + nm + "\"?", "Konfirmasi",
        JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
    if (ok != JOptionPane.YES_OPTION) return;

    try (Connection con = KoneksiDB.get()) {
        ResultSet rs = con.createStatement().executeQuery(
            "SELECT COUNT(*) FROM tb_pembelian WHERE id_supplier=" + id);
        if (rs.next() && rs.getInt(1) > 0) {
            // Sudah ada riwayat PO — tawarkan nonaktifkan langsung
            int pilih = JOptionPane.showOptionDialog(app,
                "Supplier \"" + nm + "\" memiliki riwayat PO\ndan tidak dapat dihapus.\n\n" +
                "Apakah ingin menonaktifkan supplier ini?",
                "Tidak Dapat Dihapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null,
                new Object[]{"Nonaktifkan Sekarang", "Batal"},
                "Nonaktifkan Sekarang");

            if (pilih == JOptionPane.YES_OPTION) {
                if ("nonaktif".equalsIgnoreCase(statusSaat)) {
                    JOptionPane.showMessageDialog(app,
                        "Supplier ini sudah berstatus nonaktif.",
                        "Info", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                con.createStatement().executeUpdate(
                    "UPDATE tb_supplier SET status='nonaktif' WHERE id=" + id);
                muatData();
                JOptionPane.showMessageDialog(app,
                    "Supplier \"" + nm + "\" berhasil dinonaktifkan.");
            }
            return;
        }
        // Tidak ada riwayat PO — hapus langsung
        con.createStatement().executeUpdate("DELETE FROM tb_supplier WHERE id=" + id);
        muatData();
        JOptionPane.showMessageDialog(app, "Supplier berhasil dihapus.");
    } catch (Exception e) {
        JOptionPane.showMessageDialog(app, "Gagal: " + e.getMessage());
    }
}
}