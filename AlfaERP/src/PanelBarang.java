import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

public class PanelBarang extends JPanel {

    private final AppFrame app;
    private DefaultTableModel model;
    private JTable tbl;
    private JTextField txtCari;
    private JComboBox<String> cmbKategori;

    private JLabel           lblFormJudul;
    private JTextField       fKode, fNama, fHargaBeli, fHargaJual, fStokMin;
    private JComboBox<String> cmbKategoriForm;
    private JComboBox<String> cmbSupplierForm;              // BARU
    private Map<String, Integer> mapSupplierForm = new LinkedHashMap<>(); // BARU
    private int              idEdit = 0;

    private JPanel      mainPanel;
    private JPanel      formPanel;
    private JScrollPane formScroll;

    // Kolom: No,Kode,Nama,Kategori,Supplier,HargaBeli,HargaJual,Aksi,ID
    private static final int COL_AKSI = 7;   // digeser dari 6 -> 7 (ada kolom Supplier baru)
    private static final int COL_ID   = 8;   // digeser dari 7 -> 8
    private static final int BTN_W    = 28;
    private static final int BTN_H    = 26;
    private static final int BTN_GAP  = 4;
    private static final int MARGIN_X = 6;

    private static final String[] KATEGORI = {
        "Makanan", "Minuman", "Snack", "Sembako",
        "Kebersihan", "Perawatan & Kebersihan", "Lainnya"
    };

    public PanelBarang(AppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(Theme.PAGE_BG);
        build();
    }

    private void build() {
        // ── Header ──────────────────────────────────────────────────────
        JPanel hdr = Theme.pageHeader("Data Barang", "Barang / Daftar Barang");
        JButton btnTambah = Theme.btnPrimer("+ Tambah Barang");
        btnTambah.addActionListener(e -> bukaForm(0));
        hdr.add(btnTambah, BorderLayout.EAST);
        add(hdr, BorderLayout.NORTH);

        // ── Tabel (kiri) ────────────────────────────────────────────────
        JPanel tabelPanel = buatPanelTabel();

        // ── Form (kanan, fixed 360px) ────────────────────────────────────
        formPanel  = buatFormPanel();
        formScroll = new JScrollPane(formPanel);
        formScroll.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Theme.BORDER));
        formScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        formScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        formScroll.setPreferredSize(new Dimension(380, 0));
        formScroll.setMinimumSize(new Dimension(380, 0));
        formScroll.setMaximumSize(new Dimension(380, Integer.MAX_VALUE));
        formScroll.setVisible(false);

        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Theme.PAGE_BG);
        mainPanel.add(tabelPanel, BorderLayout.CENTER);
        mainPanel.add(formScroll, BorderLayout.EAST);
        add(mainPanel, BorderLayout.CENTER);
    }

    // ══════════════════════════════════════════════════════════════════════
    // PANEL TABEL (kiri)
    // ══════════════════════════════════════════════════════════════════════
    private JPanel buatPanelTabel() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(Theme.PAGE_BG);
        p.setBorder(new EmptyBorder(8, 18, 14, 14));

        // Filter
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterBar.setBackground(Theme.PAGE_BG);
        filterBar.setBorder(new EmptyBorder(0, 0, 6, 0));

        JPanel searchWrap = new JPanel(new BorderLayout());
        searchWrap.setBackground(Color.WHITE);
        searchWrap.setBorder(BorderFactory.createLineBorder(new Color(0xCCCCCC), 1));
        searchWrap.setPreferredSize(new Dimension(220, 36));
        JLabel icoSearch = new JLabel("  \uD83D\uDD0D ");
        icoSearch.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        icoSearch.setForeground(new Color(0x999999));
        txtCari = new JTextField();
        txtCari.setFont(Theme.F_BODY);
        txtCari.setBorder(new EmptyBorder(4, 2, 4, 8));
        txtCari.putClientProperty("JTextField.placeholderText", "Cari nama / kode barang...");
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { muatData(); }
            public void removeUpdate(DocumentEvent e)  { muatData(); }
            public void changedUpdate(DocumentEvent e) {}
        });
        searchWrap.add(icoSearch, BorderLayout.WEST);
        searchWrap.add(txtCari,   BorderLayout.CENTER);

        cmbKategori = new JComboBox<>();
        cmbKategori.addItem("Semua Kategori");
        for (String k : KATEGORI) cmbKategori.addItem(k);
        cmbKategori.setFont(Theme.F_BODY);
        cmbKategori.setPreferredSize(new Dimension(170, 36));
        cmbKategori.addActionListener(e -> muatData());

        filterBar.add(searchWrap);
        filterBar.add(cmbKategori);

        // Tabel — kolom Supplier ditambahkan agar terlihat jelas relasinya
        String[] kolom = {"No","Kode","Nama Barang","Kategori","Supplier","Harga Beli","Harga Jual","Aksi","ID"};
        model = new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tbl = new JTable(model);
        tbl.setFont(Theme.F_BODY);
        tbl.setRowHeight(40);
        tbl.setShowGrid(false);
        tbl.setIntercellSpacing(new Dimension(0, 0));
        tbl.setFillsViewportHeight(true);
        tbl.setSelectionBackground(Theme.ROW_SELECT);
        tbl.setSelectionForeground(Theme.TEXT_PRI);
        tbl.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tbl.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tbl.getTableHeader().setBackground(Theme.NAVY);
        tbl.getTableHeader().setForeground(Color.WHITE);
        tbl.getTableHeader().setPreferredSize(new Dimension(0, 36));
        tbl.getTableHeader().setReorderingAllowed(false);

        Theme.hideCol(tbl, COL_ID);

        tbl.getColumnModel().getColumn(0).setPreferredWidth(36);
        tbl.getColumnModel().getColumn(0).setMaxWidth(44);
        tbl.getColumnModel().getColumn(1).setPreferredWidth(75);
        tbl.getColumnModel().getColumn(2).setPreferredWidth(170);
        tbl.getColumnModel().getColumn(3).setPreferredWidth(110);
        tbl.getColumnModel().getColumn(4).setPreferredWidth(140); // Supplier
        tbl.getColumnModel().getColumn(5).setPreferredWidth(90);
        tbl.getColumnModel().getColumn(6).setPreferredWidth(90);
        tbl.getColumnModel().getColumn(COL_AKSI).setPreferredWidth(74);
        tbl.getColumnModel().getColumn(COL_AKSI).setMaxWidth(84);

        // Renderer default (zebra)
        tbl.setDefaultRenderer(Object.class, (t, v, s, f, row, c) -> {
            JLabel lb = new JLabel(v == null ? "" : v.toString());
            lb.setFont(Theme.F_BODY);
            lb.setForeground(Theme.TEXT_PRI);
            lb.setBorder(new EmptyBorder(0, 10, 0, 10));
            lb.setOpaque(true);
            lb.setBackground(bgRow(s, row));
            return lb;
        });

        // Kolom No — center abu
        tbl.getColumnModel().getColumn(0).setCellRenderer((t, v, s, f, row, c) -> {
            JLabel lb = new JLabel(v == null ? "" : v.toString(), SwingConstants.CENTER);
            lb.setFont(Theme.F_BODY); lb.setForeground(Theme.TEXT_SEC);
            lb.setOpaque(true); lb.setBackground(bgRow(s, row));
            return lb;
        });
       

        // Kolom Supplier — jika kosong (belum diisi), tandai merah sebagai peringatan
        tbl.getColumnModel().getColumn(4).setCellRenderer((t, v, s, f, row, c) -> {
            String teks = v == null ? "" : v.toString();
            JLabel lb = new JLabel(teks.isEmpty() ? "— belum diatur" : teks);
            lb.setFont(Theme.F_BODY);
            lb.setForeground(teks.isEmpty() ? Theme.RED : Theme.TEXT_PRI);
            lb.setBorder(new EmptyBorder(0, 10, 0, 10));
            lb.setOpaque(true); lb.setBackground(bgRow(s, row));
            return lb;
        });

        // Kolom Harga Jual — bold hijau
        tbl.getColumnModel().getColumn(6).setCellRenderer((t, v, s, f, row, c) -> {
            JLabel lb = new JLabel(v == null ? "" : v.toString());
            lb.setFont(new Font("Arial", Font.BOLD, 12));
            lb.setForeground(Theme.GREEN);
            lb.setBorder(new EmptyBorder(0, 10, 0, 10));
            lb.setOpaque(true); lb.setBackground(bgRow(s, row));
            return lb;
        });

        // Kolom Aksi — ikon ✎ dan 🗑
        tbl.getColumnModel().getColumn(COL_AKSI).setCellRenderer(new AksiRenderer());

        // Mouse listener
        tbl.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int row = tbl.rowAtPoint(e.getPoint());
                int col = tbl.columnAtPoint(e.getPoint());
                if (row < 0 || col != COL_AKSI) return;
                Rectangle rect  = tbl.getCellRect(row, col, true);
                int xInCell     = e.getX() - rect.x;
                int editStart   = MARGIN_X, editEnd = editStart + BTN_W;
                int hapusStart  = editEnd + BTN_GAP, hapusEnd = hapusStart + BTN_W;
                if (xInCell >= editStart && xInCell <= editEnd)        editBarang(row);
                else if (xInCell >= hapusStart && xInCell <= hapusEnd) hapusBarang(row);
            }
        });
        tbl.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseMoved(MouseEvent e) {
                int col = tbl.columnAtPoint(e.getPoint());
                tbl.setCursor(col == COL_AKSI
                    ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                    : Cursor.getDefaultCursor());
            }
        });

        JScrollPane scroll = new JScrollPane(tbl);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        scroll.getViewport().setBackground(Color.WHITE);

        p.add(filterBar, BorderLayout.NORTH);
        p.add(scroll,    BorderLayout.CENTER);
        return p;
    }

    // ══════════════════════════════════════════════════════════════════════
    // RENDERER IKON AKSI
    // ══════════════════════════════════════════════════════════════════════
    private class AksiRenderer implements TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object val, boolean sel, boolean foc, int row, int col) {
            JPanel p = new JPanel(new FlowLayout(
                FlowLayout.CENTER, BTN_GAP, (tbl.getRowHeight() - BTN_H) / 2));
            p.setOpaque(true);
            p.setBackground(bgRow(sel, row));
            p.setBorder(new EmptyBorder(0, MARGIN_X - BTN_GAP, 0, 0));
            p.add(renderIkonBtn("✎", new Color(0x2E75B6), new Color(0xE8F1FA)));
            p.add(renderIkonBtn("🗑", new Color(0xA32D2D), new Color(0xFCEBEB)));
            return p;
        }

        private JButton renderIkonBtn(String ikon, Color fg, Color bg) {
            JButton b = new JButton(ikon);
            b.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 11));
            b.setForeground(fg); b.setBackground(bg);
            b.setOpaque(true); b.setFocusPainted(false);
            b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(fg, 1),
                new EmptyBorder(4, 4, 0, 4)));
            b.setPreferredSize(new Dimension(BTN_W, BTN_H));
            return b;
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // FORM PANEL (kanan, fixed width)
    // ══════════════════════════════════════════════════════════════════════
    private JPanel buatFormPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(20, 20, 20, 16));

        Dimension d = new Dimension(Integer.MAX_VALUE, 36);

        // Judul + tombol X
        lblFormJudul = new JLabel("Tambah Barang aja");
        lblFormJudul.setFont(new Font("Arial", Font.BOLD, 14));
        lblFormJudul.setForeground(Theme.NAVY);
        lblFormJudul.setAlignmentX(LEFT_ALIGNMENT);

        JPanel judulRow = new JPanel(new BorderLayout());
        judulRow.setBackground(Color.WHITE);
        judulRow.setAlignmentX(LEFT_ALIGNMENT);
        judulRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        judulRow.add(lblFormJudul, BorderLayout.WEST);

        JSeparator sep = Theme.sep();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(LEFT_ALIGNMENT);

        // Field kode (read-only)
        JLabel lKode = buatLabel("Kode Barang (otomatis)");
        fKode = Theme.inputField();
        fKode.setEditable(false);
        fKode.setBackground(new Color(0xF0F0F0));
        fKode.setMaximumSize(d); fKode.setAlignmentX(LEFT_ALIGNMENT);

        // Nama
        JLabel lNama = buatLabel("Nama Barang *");
        fNama = Theme.inputField();
        fNama.setMaximumSize(d); fNama.setAlignmentX(LEFT_ALIGNMENT);

        // Supplier — BARU, wajib diisi, menentukan siapa pemasok barang ini
        JLabel lSupplier = buatLabel("Supplier Pemasok *");
        cmbSupplierForm = new JComboBox<>();
        cmbSupplierForm.setFont(Theme.F_BODY);
        cmbSupplierForm.setMaximumSize(d); cmbSupplierForm.setAlignmentX(LEFT_ALIGNMENT);

        // Kategori
        JLabel lKat = buatLabel("Kategori");
        cmbKategoriForm = new JComboBox<>(KATEGORI);
        cmbKategoriForm.setFont(Theme.F_BODY);
        cmbKategoriForm.setMaximumSize(d); cmbKategoriForm.setAlignmentX(LEFT_ALIGNMENT);

        // Harga Beli
        JLabel lHB = buatLabel("Harga Beli (Rp) *");
        fHargaBeli = Theme.inputField();
        fHargaBeli.setMaximumSize(d); fHargaBeli.setAlignmentX(LEFT_ALIGNMENT);

        // Harga Jual
        JLabel lHJ = buatLabel("Harga Jual (Rp) *");
        fHargaJual = Theme.inputField();
        fHargaJual.setMaximumSize(d); fHargaJual.setAlignmentX(LEFT_ALIGNMENT);

        // Stok Minimum
        JLabel lSM = buatLabel("Stok Minimum *");
        fStokMin = Theme.inputField();
        fStokMin.setText("10");
        fStokMin.setMaximumSize(d); fStokMin.setAlignmentX(LEFT_ALIGNMENT);

        // Tombol
        JPanel btnRow = new JPanel(new BorderLayout(8, 0));
        btnRow.setBackground(Color.WHITE);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnRow.setAlignmentX(LEFT_ALIGNMENT);

        JButton btnSimpan = Theme.btnPrimer("Simpan");
        JButton btnBatal  = Theme.btnSekunder("Batal");
        btnSimpan.addActionListener(e -> simpan());
        btnBatal.addActionListener(e  -> tutupForm());
        btnRow.add(btnSimpan, BorderLayout.CENTER);
        btnRow.add(btnBatal,  BorderLayout.EAST);

        // Info box
        JPanel infoBox = new JPanel(new BorderLayout(8, 0));
        infoBox.setBackground(Theme.LIGHT_BLUE);
        infoBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xBBCCDD), 1),
            new EmptyBorder(10, 12, 10, 12)));
        infoBox.setAlignmentX(LEFT_ALIGNMENT);
        infoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        JLabel txtInfo = new JLabel(
            "<html><b>Catatan</b><br>" +
            "Harga jual harus &ge; harga beli. Supplier wajib dipilih agar barang<br>" +
            "hanya bisa dipesan (PO) dari upplier yang benar. Kode barang<br>" +
            "digenerate otomatis.</html>");
        txtInfo.setFont(Theme.F_SMALL); txtInfo.setForeground(Theme.NAVY);
        infoBox.add(txtInfo, BorderLayout.CENTER);

        // Susun form
        p.add(judulRow);       p.add(Box.createVerticalStrut(10));
        p.add(sep);            p.add(Box.createVerticalStrut(14));
        tambah(p, lKode, fKode);
        tambah(p, lNama, fNama);
        tambahCmb(p, lSupplier, cmbSupplierForm);
        tambahCmb(p, lKat, cmbKategoriForm);
        tambah(p, lHB, fHargaBeli);
        tambah(p, lHJ, fHargaJual);
        tambah(p, lSM, fStokMin);
        p.add(Box.createVerticalStrut(18));
        p.add(btnRow);         p.add(Box.createVerticalStrut(16));
        p.add(infoBox);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JLabel buatLabel(String teks) {
        JLabel l = Theme.formLabel(teks); l.setAlignmentX(LEFT_ALIGNMENT); return l;
    }
    private void tambah(JPanel p, JLabel l, JTextField f) {
        p.add(l); p.add(Box.createVerticalStrut(4)); p.add(f); p.add(Box.createVerticalStrut(12));
    }
    private void tambahCmb(JPanel p, JLabel l, JComboBox<?> c) {
        p.add(l); p.add(Box.createVerticalStrut(4)); p.add(c); p.add(Box.createVerticalStrut(12));
    }

    private Color bgRow(boolean sel, int row) {
        return sel ? Theme.ROW_SELECT : (row % 2 == 0 ? Color.WHITE : new Color(0xF7FAFD));
    }

    // ══════════════════════════════════════════════════════════════════════
    // SUPPLIER — muat daftar supplier aktif ke cmbSupplierForm  (BARU)
    // ══════════════════════════════════════════════════════════════════════
    private void muatSupplierForm() {
        mapSupplierForm.clear();
        cmbSupplierForm.removeAllItems();
        cmbSupplierForm.addItem("-- Pilih Supplier --");
        try (Connection con = KoneksiDB.get();
             ResultSet rs = con.createStatement().executeQuery(
                 "SELECT id, nama FROM tb_supplier WHERE status='aktif' ORDER BY nama")) {
            while (rs.next()) {
                mapSupplierForm.put(rs.getString("nama"), rs.getInt("id"));
                cmbSupplierForm.addItem(rs.getString("nama"));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // ══════════════════════════════════════════════════════════════════════
    // FORM LOGIC
    // ══════════════════════════════════════════════════════════════════════
    private void bukaForm(int id) {
        idEdit = id;
        muatSupplierForm(); // BARU — selalu refresh daftar supplier tiap buka form
        // di dalam bukaForm(int id), method yang sama seperti sebelumnya
        if (id == 0) {
            lblFormJudul.setText("Tambah Barang");
            fKode.setText(generateKode());
            fNama.setText(""); fHargaBeli.setText(""); fHargaJual.setText("");
            fStokMin.setText(String.valueOf(Pengaturan.stokMinimumDefault)); // ← UBAH dari "10"
            cmbKategoriForm.setSelectedIndex(0);
            cmbSupplierForm.setSelectedIndex(0);
            tbl.clearSelection();
        }
        formScroll.setVisible(true);
        mainPanel.revalidate(); mainPanel.repaint();
    }

    private void tutupForm() {
        formScroll.setVisible(false);
        mainPanel.revalidate(); mainPanel.repaint();
        idEdit = 0; tbl.clearSelection();
    }

    private void simpan() {
        String kode = fKode.getText().trim();
        String nm   = Theme.capitalize(fNama.getText().trim());
        String kat  = (String) cmbKategoriForm.getSelectedItem();
        String hb   = fHargaBeli.getText().trim().replace(",","").replace(".","");
        String hj   = fHargaJual.getText().trim().replace(",","").replace(".","");
        String sm   = fStokMin.getText().trim();

        // Validasi Supplier — BARU, wajib dipilih
        String selSupplier = (String) cmbSupplierForm.getSelectedItem();
        if (selSupplier == null || selSupplier.startsWith("--")) {
            JOptionPane.showMessageDialog(app,"Supplier pemasok wajib dipilih!\nBarang hanya boleh dipesan dari supplier yang benar.","Validasi",JOptionPane.WARNING_MESSAGE); return;
        }
        Integer idSupplier = mapSupplierForm.get(selSupplier);

        if (nm.isEmpty()) {
            JOptionPane.showMessageDialog(app,"Nama barang wajib diisi!","Validasi",JOptionPane.WARNING_MESSAGE); return;
        }
        if (hb.isEmpty() || hj.isEmpty()) {
            JOptionPane.showMessageDialog(app,"Harga beli dan harga jual wajib diisi!","Validasi",JOptionPane.WARNING_MESSAGE); return;
        }
        double hargaBeli, hargaJual; int stokMin;
        try {
            hargaBeli = Double.parseDouble(hb);
            hargaJual = Double.parseDouble(hj);
            stokMin   = sm.isEmpty() ? 10 : Integer.parseInt(sm);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(app,"Harga dan stok minimum harus berupa angka!","Validasi",JOptionPane.WARNING_MESSAGE); return;
        }
        if (hargaJual < hargaBeli) {
            JOptionPane.showMessageDialog(app,"Harga jual harus ≥ harga beli!","Validasi",JOptionPane.WARNING_MESSAGE); return;
        }

        try (Connection con = KoneksiDB.get()) {
            if (idEdit == 0) {
                if (kode.isEmpty()) kode = generateKode();
                PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO tb_barang(kode_barang,nama_barang,kategori,id_supplier,harga_beli,harga_jual,stok_minimum) " +
                    "VALUES(?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS);
                ps.setString(1,kode); ps.setString(2,nm); ps.setString(3,kat);
                ps.setInt(4,idSupplier);
                ps.setDouble(5,hargaBeli); ps.setDouble(6,hargaJual); ps.setInt(7,stokMin);
                ps.executeUpdate();
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    PreparedStatement psStok = con.prepareStatement(
                        "INSERT INTO tb_stok(id_barang,jumlah_stok,tgl_update) VALUES(?,0,NOW())");
                    psStok.setInt(1, keys.getInt(1)); psStok.executeUpdate();
                }
                JOptionPane.showMessageDialog(app,"Barang berhasil ditambahkan! Kode: "+kode);
            } else {
                PreparedStatement ps = con.prepareStatement(
                    "UPDATE tb_barang SET nama_barang=?,kategori=?,id_supplier=?,harga_beli=?,harga_jual=?,stok_minimum=? WHERE id=?");
                ps.setString(1,nm); ps.setString(2,kat);
                ps.setInt(3,idSupplier);
                ps.setDouble(4,hargaBeli); ps.setDouble(5,hargaJual); ps.setInt(6,stokMin);
                ps.setInt(7,idEdit);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(app,"Barang berhasil diperbarui!");
            }
            muatData(); tutupForm();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(app,"Gagal menyimpan: "+e.getMessage());
        }
    }

    private void editBarang(int row) {
        if (row < 0 || row >= model.getRowCount()) return;
        int id = (int) model.getValueAt(row, COL_ID);
        bukaForm(id);
        lblFormJudul.setText("Edit Barang");
        try (Connection con = KoneksiDB.get();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT kode_barang,nama_barang,kategori,harga_beli,harga_jual,stok_minimum,id_supplier " +
                 "FROM tb_barang WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                fKode.setText(rs.getString(1));
                fNama.setText(rs.getString(2));
                cmbKategoriForm.setSelectedItem(rs.getString(3));
                fHargaBeli.setText(String.format("%.0f", rs.getDouble(4)));
                fHargaJual.setText(String.format("%.0f", rs.getDouble(5)));
                fStokMin.setText(String.valueOf(rs.getInt(6)));

                // Set pilihan supplier sesuai data — BARU
                int idSup = rs.getInt(7);
                if (!rs.wasNull()) {
                    for (Map.Entry<String,Integer> en : mapSupplierForm.entrySet()) {
                        if (en.getValue() == idSup) { cmbSupplierForm.setSelectedItem(en.getKey()); break; }
                    }
                } else {
                    cmbSupplierForm.setSelectedIndex(0);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void hapusBarang(int row) {
        if (row < 0 || row >= model.getRowCount()) return;
        int    id = (int)    model.getValueAt(row, COL_ID);
        String nm = (String) model.getValueAt(row, 2);
        int ok = JOptionPane.showConfirmDialog(app,
            "Hapus barang \"" + nm + "\"?", "Konfirmasi",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;
        try (Connection con = KoneksiDB.get()) {
            ResultSet rs = con.createStatement().executeQuery(
                "SELECT COUNT(*) FROM tb_detail_penjualan WHERE id_barang=" + id +
                " UNION ALL SELECT COUNT(*) FROM tb_detail_pembelian WHERE id_barang=" + id);
            int total = 0;
            while (rs.next()) total += rs.getInt(1);
            if (total > 0) {
                JOptionPane.showMessageDialog(app,
                    "Barang sudah memiliki riwayat transaksi!\nTidak dapat dihapus.",
                    "Tidak Dapat Dihapus", JOptionPane.WARNING_MESSAGE);
                return;
            }
            con.createStatement().executeUpdate("DELETE FROM tb_stok WHERE id_barang=" + id);
            con.createStatement().executeUpdate("DELETE FROM tb_barang WHERE id=" + id);
            muatData();
            if (idEdit == id) tutupForm();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(app,"Gagal menghapus: "+e.getMessage());
        }
    }

    private String generateKode() {
        try (Connection con = KoneksiDB.get();
             ResultSet rs = con.createStatement().executeQuery("SELECT COUNT(*)+1 AS n FROM tb_barang")) {
            if (rs.next()) return String.format("BRG-%03d", rs.getInt("n"));
        } catch (Exception e) { e.printStackTrace(); }
        return "BRG-001";
    }

    public void refresh() { muatData(); }

    private void muatData() {
        model.setRowCount(0);
        String kw  = txtCari == null ? "" : txtCari.getText().trim();
        String kat = cmbKategori == null ? "Semua Kategori" : (String) cmbKategori.getSelectedItem();
        StringBuilder sql = new StringBuilder(
            "SELECT b.id, b.kode_barang, b.nama_barang, b.kategori, b.harga_beli, b.harga_jual, " +
            "IFNULL(s.nama,'') AS nama_supplier " +
            "FROM tb_barang b LEFT JOIN tb_supplier s ON b.id_supplier = s.id " +
            "WHERE (b.nama_barang LIKE ? OR b.kode_barang LIKE ?) ");
        if (kat != null && !"Semua Kategori".equals(kat))
            sql.append("AND b.kategori='").append(kat.replace("'","''")).append("' ");
        sql.append("ORDER BY b.kode_barang DESC");
        int no = 1;
        try (Connection con = KoneksiDB.get(); PreparedStatement ps = con.prepareStatement(sql.toString())) {
            ps.setString(1,"%" + kw + "%"); ps.setString(2,"%" + kw + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    no++, rs.getString(2), rs.getString(3), rs.getString(4),
                    rs.getString(7), // nama_supplier
                    "Rp "+String.format("%,.0f",rs.getDouble(5)),
                    "Rp "+String.format("%,.0f",rs.getDouble(6)),
                    "", rs.getInt(1)
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}