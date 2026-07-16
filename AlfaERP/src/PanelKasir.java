import java.awt.*;
import java.awt.event.*;
import java.awt.print.*;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.print.attribute.*;
import javax.print.attribute.standard.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class PanelKasir extends JPanel {

    private final AppFrame app;

    private JLabel lblNoTransaksi;

    // BARU — kotak pencarian cepat menggantikan cmbBarang (JComboBox lama).
    // Kasir ketik ANGKA (kode SKU) lalu Enter -> langsung masuk keranjang.
    // Kasir ketik HURUF (nama barang) -> muncul maksimal 5 saran di bawah
    // kotak, tinggal panah+Enter atau klik untuk memilih.
    private JTextField fCariBarang;
    private JLabel      lblInfoPencarian;
    private JWindow     popupSaran;
    private JList<BarangHasil> listSaran;
    private DefaultListModel<BarangHasil> modelSaran;

    private JTextField fJumlah;
    private DefaultTableModel modelKeranjang;
    private JTable tblKeranjang;

    // BARU — barang yang sedang "dipilih" (belum masuk keranjang sampai
    // kasir mengisi Jumlah lalu klik Tambah / tekan Enter di kotak Jumlah)
    private BarangHasil barangTerpilih = null;
    // BARU — penanda supaya DocumentListener tidak menganggap perubahan teks
    // programatik (saat kita isi otomatis nama barang terpilih) sebagai
    // ketikan baru dari kasir yang perlu memicu pencarian ulang
    private boolean sedangMengisiOtomatis = false;

    private JLabel lblSubtotal, lblPpnInfo, lblPpnNilai, lblTotal;

    private JComboBox<String> cmbMetode;
    private JTextField fBayar;
    private JLabel lblKembalian;
    private JButton btnBayar;

    private List<Object[]> keranjangData = new ArrayList<>();

    private double totalHarga = 0;
    private double grandTotal = 0;

    // Data struk terakhir — diisi setelah simpan berhasil
    private String lastNoTransaksi = "";
    private String lastMetode      = "";
    private double lastBayar       = 0;
    private double lastKembalian   = 0;
    private List<Object[]> lastKeranjang = new ArrayList<>();

    // BARU — struktur ringan untuk hasil pencarian barang (kode, nama, harga, stok)
    private static class BarangHasil {
        final int id; final String kode; final String nama; final double harga; final double stok;
        BarangHasil(int id, String kode, String nama, double harga, double stok) {
            this.id = id; this.kode = kode; this.nama = nama; this.harga = harga; this.stok = stok;
        }
    }

    public PanelKasir(AppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(Theme.PAGE_BG);
        build();
    }

    private void build() {
        JPanel hdr = Theme.pageHeader("Penjualan (Kasir)", "Penjualan / Transaksi Baru");
        add(hdr, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
            buatPanelKiri(), buatPanelKanan());
        split.setDividerLocation(560);
        split.setDividerSize(1);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);
    }

    // ══════════════════════════════════════════════════════════════════════
    // PANEL KIRI — pencarian cepat + keranjang
    // ══════════════════════════════════════════════════════════════════════
    private JPanel buatPanelKiri() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(18, 18, 18, 10));

        JLabel lJudul = new JLabel("Input Cepat Kasir");
        lJudul.setFont(Theme.F_HEAD); lJudul.setForeground(Theme.NAVY);
        lJudul.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lNo = Theme.formLabel("No. Transaksi (otomatis)");
        lNo.setAlignmentX(LEFT_ALIGNMENT);
        lblNoTransaksi = new JLabel("—");
        lblNoTransaksi.setFont(new Font("Courier New", Font.BOLD, 13));
        lblNoTransaksi.setForeground(Theme.NAVY);
        lblNoTransaksi.setAlignmentX(LEFT_ALIGNMENT);

        Dimension d = new Dimension(Integer.MAX_VALUE, 36);

        // ── Kotak pencarian cepat ──
        JLabel lBrg = Theme.formLabel("Cari Barang (kode/nama), pilih, lalu isi Jumlah *");
        lBrg.setAlignmentX(LEFT_ALIGNMENT);

        fCariBarang = Theme.inputField();
        fCariBarang.putClientProperty("JTextField.placeholderText", "Contoh: 001  atau  Minyak...");
        fCariBarang.setMaximumSize(d); fCariBarang.setAlignmentX(LEFT_ALIGNMENT);

        lblInfoPencarian = new JLabel(" ");
        lblInfoPencarian.setFont(Theme.F_SMALL);
        lblInfoPencarian.setAlignmentX(LEFT_ALIGNMENT);
        lblInfoPencarian.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

        fCariBarang.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { if (!sedangMengisiOtomatis) { barangTerpilih = null; prosesInputPencarian(); } }
            public void removeUpdate(DocumentEvent e)  { if (!sedangMengisiOtomatis) { barangTerpilih = null; prosesInputPencarian(); } }
            public void changedUpdate(DocumentEvent e) {}
        });
        fCariBarang.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (popupSaran != null && popupSaran.isVisible()) {
                    if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                        int i = Math.min(listSaran.getSelectedIndex() + 1, modelSaran.size() - 1);
                        listSaran.setSelectedIndex(i); listSaran.ensureIndexIsVisible(i);
                        e.consume(); return;
                    } else if (e.getKeyCode() == KeyEvent.VK_UP) {
                        int i = Math.max(listSaran.getSelectedIndex() - 1, 0);
                        listSaran.setSelectedIndex(i); listSaran.ensureIndexIsVisible(i);
                        e.consume(); return;
                    } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                        sembunyikanSaran(); e.consume(); return;
                    }
                }
                if (e.getKeyCode() == KeyEvent.VK_ENTER) { onEnterCari(); e.consume(); }
            }
        });
        fCariBarang.addFocusListener(new FocusAdapter() {
            @Override public void focusLost(FocusEvent e) {
                // Popup tidak merebut fokus (setFocusableWindowState(false)), jadi
                // klik pada popup TIDAK memicu focusLost ini. Delay kecil hanya
                // untuk jaga-jaga di beberapa Look & Feel.
                Timer t = new Timer(150, ev -> sembunyikanSaran());
                t.setRepeats(false); t.start();
            }
        });

        JPanel rowJumlah = new JPanel(new BorderLayout(8, 0));
        rowJumlah.setBackground(Color.WHITE);
        rowJumlah.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        rowJumlah.setAlignmentX(LEFT_ALIGNMENT);
        fJumlah = Theme.inputField();
        fJumlah.putClientProperty("JTextField.placeholderText", "Jumlah");
        // Enter di kotak Jumlah = sama seperti klik tombol Tambah (mempercepat alur)
        fJumlah.addActionListener(e -> tambahBarangTerpilihKeKeranjang());
        JButton btnTambah = Theme.btnSekunder("+ Tambah");
        btnTambah.addActionListener(e -> tambahBarangTerpilihKeKeranjang());
        rowJumlah.add(fJumlah, BorderLayout.CENTER);
        rowJumlah.add(btnTambah, BorderLayout.EAST);

        String[] kolomKr = {"Barang", "Jml", "Harga", "Subtotal"};
        modelKeranjang = new DefaultTableModel(kolomKr, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblKeranjang = new JTable(modelKeranjang);
        Theme.styleTable(tblKeranjang);
        tblKeranjang.setRowHeight(30);
        JScrollPane scrollKr = Theme.scroll(tblKeranjang);
        scrollKr.setAlignmentX(LEFT_ALIGNMENT);
        scrollKr.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        scrollKr.setPreferredSize(new Dimension(0, 240));

        JButton btnHapus = Theme.btnBahaya("Hapus Item Terpilih");
        btnHapus.setAlignmentX(LEFT_ALIGNMENT);
        btnHapus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btnHapus.addActionListener(e -> hapusItemKeranjang());

        // Total box
        JPanel totalBox = new JPanel();
        totalBox.setLayout(new BoxLayout(totalBox, BoxLayout.Y_AXIS));
        totalBox.setBackground(Theme.LIGHT_BLUE);
        totalBox.setBorder(new EmptyBorder(12, 14, 12, 14));
        totalBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        totalBox.setAlignmentX(LEFT_ALIGNMENT);

        JPanel rowSub   = buatTotalRow(false); lblSubtotal = (JLabel) rowSub.getComponent(1);
        JPanel rowPpn   = buatTotalRow(false); lblPpnInfo  = (JLabel) rowPpn.getComponent(0); lblPpnNilai = (JLabel) rowPpn.getComponent(1);
        JPanel rowTotal = buatTotalRow(true);  lblTotal    = (JLabel) rowTotal.getComponent(1);
        ((JLabel) rowSub.getComponent(0)).setText("Subtotal");
        lblPpnInfo.setText("PPN (0%)");
        ((JLabel) rowTotal.getComponent(0)).setText("TOTAL BAYAR");
        lblSubtotal.setText("Rp 0"); lblPpnNilai.setText("Rp 0"); lblTotal.setText("Rp 0");

        totalBox.add(rowSub);
        totalBox.add(Box.createVerticalStrut(4));
        totalBox.add(rowPpn);
        totalBox.add(Box.createVerticalStrut(6));
        totalBox.add(new JSeparator());
        totalBox.add(Box.createVerticalStrut(6));
        totalBox.add(rowTotal);

        p.add(lJudul);            p.add(Box.createVerticalStrut(14));
        p.add(lNo);               p.add(Box.createVerticalStrut(4));
        p.add(lblNoTransaksi);    p.add(Box.createVerticalStrut(14));
        p.add(lBrg);              p.add(Box.createVerticalStrut(4));
        p.add(fCariBarang);       p.add(Box.createVerticalStrut(2));
        p.add(lblInfoPencarian);  p.add(Box.createVerticalStrut(6));
        p.add(rowJumlah);         p.add(Box.createVerticalStrut(12));
        p.add(scrollKr);          p.add(Box.createVerticalStrut(8));
        p.add(btnHapus);          p.add(Box.createVerticalStrut(14));
        p.add(totalBox);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JPanel buatTotalRow(boolean bold) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(Theme.LIGHT_BLUE);
        JLabel lKey = new JLabel("");
        JLabel lVal = new JLabel("Rp 0");
        Font f = bold
            ? new Font("Arial", Font.BOLD, 12)
            : new Font("Arial", Font.PLAIN, 11);
        Font fv = bold
            ? new Font("Arial", Font.BOLD, 20)
            : new Font("Arial", Font.PLAIN, 11);
        lKey.setFont(f); lKey.setForeground(bold ? Theme.NAVY : Theme.TEXT_SEC);
        lVal.setFont(fv); lVal.setForeground(bold ? Theme.NAVY : Theme.TEXT_SEC);
        row.add(lKey, BorderLayout.WEST);
        row.add(lVal, BorderLayout.EAST);
        return row;
    }

    // ══════════════════════════════════════════════════════════════════════
    // PANEL KANAN — pembayaran
    // ══════════════════════════════════════════════════════════════════════
    private JPanel buatPanelKanan() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 1, 0, 0, Theme.BORDER),
            new EmptyBorder(20, 20, 20, 20)));

        JLabel lJudul = new JLabel("Pembayaran");
        lJudul.setFont(Theme.F_HEAD); lJudul.setForeground(Theme.NAVY);
        lJudul.setAlignmentX(LEFT_ALIGNMENT);

        Dimension d = new Dimension(Integer.MAX_VALUE, 36);

        JLabel lMetode = Theme.formLabel("Metode Pembayaran"); lMetode.setAlignmentX(LEFT_ALIGNMENT);
        cmbMetode = Theme.comboBox();
        cmbMetode.addItem("Tunai"); cmbMetode.addItem("Transfer");
        cmbMetode.setMaximumSize(d); cmbMetode.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lBayar = Theme.formLabel("Nominal Bayar (Rp) *"); lBayar.setAlignmentX(LEFT_ALIGNMENT);
        fBayar = Theme.inputField();
        fBayar.setMaximumSize(d); fBayar.setAlignmentX(LEFT_ALIGNMENT);
        fBayar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { hitungKembalian(); }
            public void removeUpdate(DocumentEvent e)  { hitungKembalian(); }
            public void changedUpdate(DocumentEvent e) {}
        });

        JLabel lKemb = Theme.formLabel("Kembalian"); lKemb.setAlignmentX(LEFT_ALIGNMENT);
        lblKembalian = new JLabel("Rp 0");
        lblKembalian.setFont(new Font("Arial", Font.BOLD, 18));
        lblKembalian.setForeground(Theme.GREEN); lblKembalian.setOpaque(true);
        lblKembalian.setBackground(Theme.GREEN_BG);
        lblKembalian.setBorder(new EmptyBorder(8, 12, 8, 12));
        lblKembalian.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        lblKembalian.setAlignmentX(LEFT_ALIGNMENT);

        btnBayar = Theme.btnPrimer("Simpan & Cetak Struk");
        btnBayar.setBackground(Theme.GREEN);
        btnBayar.setAlignmentX(LEFT_ALIGNMENT);
        btnBayar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnBayar.addActionListener(e -> simpanTransaksi());

        JButton btnReset = Theme.btnSekunder("Batal Transaksi");
        btnReset.setAlignmentX(LEFT_ALIGNMENT);
        btnReset.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btnReset.addActionListener(e -> resetTransaksi());

        p.add(lJudul);   p.add(Box.createVerticalStrut(16));
        p.add(lMetode);  p.add(Box.createVerticalStrut(4));  p.add(cmbMetode);    p.add(Box.createVerticalStrut(14));
        p.add(lBayar);   p.add(Box.createVerticalStrut(4));  p.add(fBayar);       p.add(Box.createVerticalStrut(14));
        p.add(lKemb);    p.add(Box.createVerticalStrut(4));  p.add(lblKembalian); p.add(Box.createVerticalStrut(20));
        p.add(btnBayar); p.add(Box.createVerticalStrut(8));
        p.add(btnReset);
        p.add(Box.createVerticalGlue());
        return p;
    }

    // ══════════════════════════════════════════════════════════════════════
    // BARU — PENCARIAN CEPAT: kode angka ATAU nama barang
    // ══════════════════════════════════════════════════════════════════════

    /** Dipanggil setiap kali teks di kotak pencarian berubah (live, oleh ketikan kasir). */
    private void prosesInputPencarian() {
        String teks = fCariBarang.getText().trim();
        if (teks.isEmpty()) {
            sembunyikanSaran();
            lblInfoPencarian.setText(" ");
            return;
        }

        if (teks.matches("\\d+")) {
            // Input angka murni -> mode KODE SKU, tampilkan preview live
            sembunyikanSaran();
            BarangHasil h = cariBarangByKodeAngka(teks);
            if (h != null) {
                lblInfoPencarian.setForeground(Theme.GREEN);
                lblInfoPencarian.setText("→ " + h.nama + "  •  Rp " + String.format("%,.0f", h.harga)
                    + "  •  Stok: " + String.format("%.0f", h.stok) + "  (Enter untuk pilih)");
            } else {
                lblInfoPencarian.setForeground(Theme.RED);
                lblInfoPencarian.setText("Kode \"" + teks + "\" tidak ditemukan.");
            }
            return;
        }

        // Input huruf -> mode NAMA BARANG, tampilkan hingga 5 saran
        lblInfoPencarian.setText(" ");
        List<BarangHasil> hasil = cariBarangByNama(teks, 5);
        if (hasil.isEmpty()) {
            sembunyikanSaran();
            lblInfoPencarian.setForeground(Theme.RED);
            lblInfoPencarian.setText("Barang \"" + teks + "\" tidak ditemukan.");
        } else {
            tampilkanSaran(hasil);
        }
    }

    /** Dipanggil saat Enter ditekan di kotak pencarian. HANYA MEMILIH barang, belum menambah ke keranjang. */
    private void onEnterCari() {
        String teks = fCariBarang.getText().trim();
        if (teks.isEmpty()) return;

        // Kalau daftar saran nama sedang tampil, Enter = pilih yang ter-highlight
        if (popupSaran != null && popupSaran.isVisible() && modelSaran.size() > 0) {
            int idx = listSaran.getSelectedIndex();
            if (idx < 0) idx = 0;
            pilihBarangDariSaran(idx);
            return;
        }

        if (teks.matches("\\d+")) {
            BarangHasil hasil = cariBarangByKodeAngka(teks);
            if (hasil != null) {
                pilihBarang(hasil);
            } else {
                lblInfoPencarian.setForeground(Theme.RED);
                lblInfoPencarian.setText("Kode \"" + teks + "\" tidak ditemukan. Perbaiki lalu Enter lagi.");
            }
            return;
        }

        // Input nama tapi popup belum sempat tampil (mis. Enter ditekan sangat cepat) -> cari ulang
        List<BarangHasil> hasil = cariBarangByNama(teks, 5);
        if (hasil.size() == 1) {
            pilihBarang(hasil.get(0));
        } else if (hasil.isEmpty()) {
            lblInfoPencarian.setForeground(Theme.RED);
            lblInfoPencarian.setText("Barang \"" + teks + "\" tidak ditemukan.");
        } else {
            tampilkanSaran(hasil);
        }
    }

    /** Cari barang berdasarkan angka kode SKU (mencocokkan bagian angka pada kode_barang, mis. "BRG-011" cocok dengan input "11"). */
    private BarangHasil cariBarangByKodeAngka(String angka) {
        String sql = "SELECT b.id, b.kode_barang, b.nama_barang, b.harga_jual, s.jumlah_stok " +
                     "FROM tb_barang b JOIN tb_stok s ON b.id = s.id_barang " +
                     "WHERE b.kode_barang = ? " +
                     "   OR CAST(SUBSTRING_INDEX(b.kode_barang,'-',-1) AS UNSIGNED) = ? " +
                     "LIMIT 1";
        try (Connection con = KoneksiDB.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, angka);
            ps.setInt(2, Integer.parseInt(angka));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new BarangHasil(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getDouble(4), rs.getDouble(5));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    /** Cari barang berdasarkan nama/kode (LIKE), maksimal `limit` hasil, prioritas nama yang diawali kata kunci. */
    private List<BarangHasil> cariBarangByNama(String kw, int limit) {
        List<BarangHasil> out = new ArrayList<>();
        String sql = "SELECT b.id, b.kode_barang, b.nama_barang, b.harga_jual, s.jumlah_stok " +
                     "FROM tb_barang b JOIN tb_stok s ON b.id = s.id_barang " +
                     "WHERE b.nama_barang LIKE ? OR b.kode_barang LIKE ? " +
                     "ORDER BY (b.nama_barang LIKE ?) DESC, b.nama_barang ASC " +
                     "LIMIT ?";
        try (Connection con = KoneksiDB.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + kw + "%");
            ps.setString(2, "%" + kw + "%");
            ps.setString(3, kw + "%"); // barang yang namanya DIAWALI kata kunci naik ke atas
            ps.setInt(4, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                out.add(new BarangHasil(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getDouble(4), rs.getDouble(5)));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return out;
    }

    /** Bangun jendela popup saran (dibuat sekali, dipakai berulang). */
    private void buatPopupSaran() {
        modelSaran = new DefaultListModel<>();
        listSaran = new JList<>(modelSaran);
        listSaran.setFont(Theme.F_BODY);
        listSaran.setFixedCellHeight(36);
        listSaran.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listSaran.setCellRenderer((list, val, idx, isSel, hasFocus) -> {
            BarangHasil b = (BarangHasil) val;
            JLabel lb = new JLabel(
                "<html><b>" + b.nama + "</b> &nbsp;&nbsp;"
                + "<font color='#1D6B3E'>Rp " + String.format("%,.0f", b.harga) + "</font> &nbsp;&nbsp;"
                + "<font color='#666666'>Stok: " + String.format("%.0f", b.stok) + "</font></html>");
            lb.setOpaque(true);
            lb.setBorder(new EmptyBorder(4, 10, 4, 10));
            lb.setBackground(isSel ? Theme.ROW_SELECT : Color.WHITE);
            return lb;
        });
        listSaran.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int idx = listSaran.locationToIndex(e.getPoint());
                if (idx >= 0) pilihBarangDariSaran(idx);
            }
        });

        popupSaran = new JWindow(SwingUtilities.getWindowAncestor(this));
        popupSaran.setFocusableWindowState(false); // JANGAN rebut fokus dari fCariBarang
        JScrollPane sp = new JScrollPane(listSaran,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        popupSaran.getContentPane().add(sp);
    }

    /** Tampilkan/posisikan popup saran tepat di bawah kotak pencarian. */
    private void tampilkanSaran(List<BarangHasil> daftar) {
        if (popupSaran == null) buatPopupSaran();

        modelSaran.clear();
        for (BarangHasil b : daftar) modelSaran.addElement(b);
        listSaran.setSelectedIndex(0);

        int tinggi = Math.min(daftar.size(), 5) * 36 + 4;
        try {
            Point loc = fCariBarang.getLocationOnScreen();
            popupSaran.setLocation(loc.x, loc.y + fCariBarang.getHeight());
            popupSaran.setSize(fCariBarang.getWidth(), tinggi);
            if (!popupSaran.isVisible()) popupSaran.setVisible(true);
        } catch (IllegalComponentStateException ignore) {
            // panel belum sepenuhnya tampil di layar — abaikan, coba lagi di ketikan berikutnya
        }
    }

    private void sembunyikanSaran() {
        if (popupSaran != null) popupSaran.setVisible(false);
    }

    /** Barang pada indeks tertentu di daftar saran DIPILIH (klik atau Enter) — belum masuk keranjang. */
    private void pilihBarangDariSaran(int idx) {
        if (modelSaran == null || idx < 0 || idx >= modelSaran.size()) return;
        pilihBarang(modelSaran.get(idx));
    }

    /**
     * BARU — Tetapkan barang sebagai "terpilih": isi kotak pencarian dengan
     * nama barangnya (bukan dikosongkan), pindahkan fokus ke kotak Jumlah
     * supaya kasir tinggal mengetik jumlah lalu klik Tambah / tekan Enter.
     * Barang BELUM masuk ke keranjang pada tahap ini.
     */
    private void pilihBarang(BarangHasil b) {
        barangTerpilih = b;
        sedangMengisiOtomatis = true;
        fCariBarang.setText(b.nama);
        sedangMengisiOtomatis = false;
        sembunyikanSaran();

        lblInfoPencarian.setForeground(Theme.GREEN);
        lblInfoPencarian.setText("Dipilih  •  Rp " + String.format("%,.0f", b.harga)
            + "  •  Stok: " + String.format("%.0f", b.stok) + "  — isi Jumlah lalu klik Tambah");

        fJumlah.setText("");
        fJumlah.selectAll();
        fJumlah.requestFocusInWindow();
    }

    /**
     * Dipanggil saat tombol "+ Tambah" diklik ATAU Enter ditekan di kotak
     * Jumlah. Memasukkan barangTerpilih ke keranjang sesuai jumlah yang
     * diisi, lalu membersihkan pencarian untuk barang berikutnya.
     */
    private void tambahBarangTerpilihKeKeranjang() {
        if (barangTerpilih == null) {
            JOptionPane.showMessageDialog(app,
                "Pilih barang terlebih dahulu!\nKetik kode/nama pada kotak pencarian, lalu pilih.");
            fCariBarang.requestFocusInWindow();
            return;
        }
        boolean berhasil = tambahBarangKeKeranjang(barangTerpilih);
        if (!berhasil) return; // gagal (mis. stok tidak cukup) -> tetap terpilih agar kasir bisa perbaiki jumlah

        barangTerpilih = null;
        sedangMengisiOtomatis = true;
        fCariBarang.setText("");
        sedangMengisiOtomatis = false;
        lblInfoPencarian.setText(" ");
        fJumlah.setText("");
        fCariBarang.requestFocusInWindow();
    }

    /**
     * Tambahkan barang terpilih ke keranjang. Jika barang yang sama sudah ada
     * di keranjang, jumlahnya DIGABUNG (bukan baris baru) — meniru perilaku
     * scanner POS sungguhan saat barang yang sama di-scan berkali-kali.
     * Mengembalikan true jika berhasil ditambahkan, false jika gagal
     * (jumlah tidak valid atau stok tidak mencukupi).
     */
    private boolean tambahBarangKeKeranjang(BarangHasil b) {
        double jumlah;
        try {
            String teksJml = fJumlah.getText().trim();
            jumlah = teksJml.isEmpty() ? 1 : Double.parseDouble(teksJml);
            if (jumlah <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(app, "Jumlah harus berupa angka lebih dari 0!");
            return false;
        }

        for (int i = 0; i < keranjangData.size(); i++) {
            Object[] item = keranjangData.get(i);
            if ((int) item[0] == b.id) {
                double qtyBaru = (double) item[2] + jumlah;
                if (qtyBaru > b.stok) {
                    JOptionPane.showMessageDialog(app,
                        "Stok tidak mencukupi!\nStok tersedia: " + String.format("%.0f", b.stok) +
                        ", sudah di keranjang: " + String.format("%.0f", (double) item[2]),
                        "Validasi Stok", JOptionPane.WARNING_MESSAGE);
                    return false;
                }
                double subBaru = qtyBaru * b.harga;
                keranjangData.set(i, new Object[]{b.id, b.nama, qtyBaru, b.harga, subBaru});
                modelKeranjang.setValueAt(String.format("%.0f", qtyBaru), i, 1);
                modelKeranjang.setValueAt("Rp " + String.format("%,.0f", subBaru), i, 3);
                hitungTotal();
                fJumlah.setText("1");
                fCariBarang.requestFocusInWindow();
                return true;
            }
        }

        if (jumlah > b.stok) {
            JOptionPane.showMessageDialog(app,
                "Stok tidak mencukupi!\nStok tersedia: " + String.format("%.0f", b.stok),
                "Validasi Stok", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        double subtotal = jumlah * b.harga;
        keranjangData.add(new Object[]{b.id, b.nama, jumlah, b.harga, subtotal});
        modelKeranjang.addRow(new Object[]{
            b.nama, String.format("%.0f", jumlah),
            "Rp " + String.format("%,.0f", b.harga),
            "Rp " + String.format("%,.0f", subtotal)
        });
        hitungTotal();
        fJumlah.setText("1");
        fCariBarang.requestFocusInWindow();
        return true;
    }

    // ══════════════════════════════════════════════════════════════════════
    // LOGIKA KASIR LAINNYA
    // ══════════════════════════════════════════════════════════════════════
    public void refresh() { resetTransaksi(); }

    private String generateNoTransaksi() {
        try (Connection con = KoneksiDB.get();
             ResultSet rs = con.createStatement().executeQuery("SELECT COUNT(*)+1 AS n FROM tb_penjualan")) {
            if (rs.next()) return String.format("TR-%05d", rs.getInt("n"));
        } catch (Exception e) { e.printStackTrace(); }
        return "TR-00001";
    }

    private void hapusItemKeranjang() {
        int row = tblKeranjang.getSelectedRow();
        if (row<0) { JOptionPane.showMessageDialog(app,"Pilih item di keranjang!"); return; }
        keranjangData.remove(row); modelKeranjang.removeRow(row);
        hitungTotal();
    }

    private void hitungTotal() {
        double sub = keranjangData.stream().mapToDouble(i -> (double)i[4]).sum();
        totalHarga = sub;
        double ppn = sub * getPPN() / 100.0;
        grandTotal = sub + ppn;
        lblSubtotal.setText("Rp "+String.format("%,.0f",sub));
        lblPpnInfo.setText("PPN ("+formatPPN()+"%)");
        lblPpnNilai.setText("Rp "+String.format("%,.0f",ppn));
        lblTotal.setText("Rp "+String.format("%,.0f",grandTotal));
        hitungKembalian();
    }

    private void hitungKembalian() {
        try {
            double bayar = Double.parseDouble(fBayar.getText().trim().replace(",",""));
            double kemb  = bayar - grandTotal;
            if (kemb>=0) {
                lblKembalian.setText("Rp "+String.format("%,.0f",kemb));
                lblKembalian.setForeground(Theme.GREEN); lblKembalian.setBackground(Theme.GREEN_BG);
            } else {
                lblKembalian.setText("Kurang Rp "+String.format("%,.0f",Math.abs(kemb)));
                lblKembalian.setForeground(Theme.RED); lblKembalian.setBackground(Theme.RED_BG);
            }
        } catch (NumberFormatException e) {
            lblKembalian.setText("Rp 0");
            lblKembalian.setForeground(Theme.GREEN); lblKembalian.setBackground(Theme.GREEN_BG);
        }
    }

    private double getPPN()    { try { return Pengaturan.ppnPersen; } catch (Exception e) { return 0; } }
    private String formatPPN() { double p=getPPN(); return p==Math.floor(p)?String.format("%.0f",p):String.format("%.2f",p); }

    // ══════════════════════════════════════════════════════════════════════
    // SIMPAN TRANSAKSI
    // ══════════════════════════════════════════════════════════════════════
    private void simpanTransaksi() {
        if (keranjangData.isEmpty()) { JOptionPane.showMessageDialog(app,"Keranjang masih kosong!"); return; }
        double bayar;
        try { bayar = Double.parseDouble(fBayar.getText().trim().replace(",","")); }
        catch (Exception ex) { JOptionPane.showMessageDialog(app,"Masukkan nominal bayar yang valid!"); return; }
        if (bayar < grandTotal) {
            JOptionPane.showMessageDialog(app,"Nominal bayar kurang dari total!","Validasi",JOptionPane.WARNING_MESSAGE); return;
        }
        double kembalian   = bayar - grandTotal;
        double nilaiPPN    = grandTotal - totalHarga;
        String metode      = ((String)cmbMetode.getSelectedItem()).toLowerCase();
        String noTransaksi = lblNoTransaksi.getText();

        int ok = JOptionPane.showConfirmDialog(app,
            "Konfirmasi Transaksi:\n" +
            "No. Transaksi : " + noTransaksi + "\n" +
            "Subtotal      : Rp " + String.format("%,.0f",totalHarga) + "\n" +
            "PPN ("+formatPPN()+"%)    : Rp " + String.format("%,.0f",nilaiPPN) + "\n" +
            "Total Bayar   : Rp " + String.format("%,.0f",grandTotal) + "\n" +
            "Bayar         : Rp " + String.format("%,.0f",bayar) + "\n" +
            "Kembalian     : Rp " + String.format("%,.0f",kembalian) + "\n" +
            "Metode        : " + Theme.capitalize(metode),
            "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        try (Connection con = KoneksiDB.get()) {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO tb_penjualan(no_transaksi,id_kasir,total_harga,metode_bayar,nominal_bayar,kembalian,tgl_jual) " +
                "VALUES(?,?,?,?,?,?,NOW())", Statement.RETURN_GENERATED_KEYS);
            ps.setString(1,noTransaksi); ps.setInt(2,app.getIdPengguna());
            ps.setDouble(3,grandTotal); ps.setString(4,metode);
            ps.setDouble(5,bayar); ps.setDouble(6,kembalian);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            int idJual = 0; if (keys.next()) idJual = keys.getInt(1);

            PreparedStatement psD = con.prepareStatement(
                "INSERT INTO tb_detail_penjualan(id_penjualan,id_barang,jumlah,harga_jual,subtotal) VALUES(?,?,?,?,?)");
            PreparedStatement psS = con.prepareStatement(
                "UPDATE tb_stok SET jumlah_stok=jumlah_stok-?,tgl_update=NOW() WHERE id_barang=?");
            for (Object[] item : keranjangData) {
                psD.setInt(1,idJual); psD.setInt(2,(int)item[0]);
                psD.setDouble(3,(double)item[2]); psD.setDouble(4,(double)item[3]); psD.setDouble(5,(double)item[4]);
                psD.executeUpdate();
                psS.setDouble(1,(double)item[2]); psS.setInt(2,(int)item[0]);
                psS.executeUpdate();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(app,"Gagal menyimpan: "+e.getMessage()); return;
        }

        // Simpan data struk untuk preview/export
        lastNoTransaksi = noTransaksi;
        lastMetode      = metode;
        lastBayar       = bayar;
        lastKembalian   = kembalian;
        lastKeranjang   = new ArrayList<>(keranjangData);

        // Tampilkan dialog preview/export
        tampilDialogStruk(noTransaksi, metode, bayar, kembalian, new ArrayList<>(keranjangData));
        resetTransaksi();
    }

    // ══════════════════════════════════════════════════════════════════════
    // DIALOG STRUK — Preview + Cetak + Export PDF
    // ══════════════════════════════════════════════════════════════════════
    private void tampilDialogStruk(String noTrx, String metode, double bayar,
                                   double kembalian, List<Object[]> items) {
        JDialog dlg = new JDialog((Frame)SwingUtilities.getWindowAncestor(this),
            "Struk Transaksi — " + noTrx, true);
        dlg.setSize(420, 600);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        // ── Panel preview struk ──
        StrukPanel struk = new StrukPanel(noTrx, metode, bayar, kembalian, items);
        JScrollPane scroll = new JScrollPane(struk);
        scroll.setBorder(null);
        dlg.add(scroll, BorderLayout.CENTER);

        // ── Tombol bawah ──
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        footer.setBackground(new Color(0xF5F7FA));
        footer.setBorder(BorderFactory.createMatteBorder(1,0,0,0,Theme.BORDER));

        JButton btnCetak  = Theme.btnSekunder("🖨  Cetak ke Printer");
        JButton btnPDF    = Theme.btnSekunder("📄  Export PDF");
        JButton btnTutup  = Theme.btnBahaya("Tutup");

        btnCetak.addActionListener(e -> {
            cetakKePrinter(struk);
        });
        btnPDF.addActionListener(e -> {
            exportPDF(noTrx, metode, bayar, kembalian, items, dlg);
        });
        btnTutup.addActionListener(e -> dlg.dispose());

        footer.add(btnCetak); footer.add(btnPDF); footer.add(btnTutup);
        dlg.add(footer, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ══════════════════════════════════════════════════════════════════════
    // PANEL PREVIEW STRUK (JPanel yang bisa di-print)
    // ══════════════════════════════════════════════════════════════════════
    private class StrukPanel extends JPanel implements Printable {

        private final String   noTrx;
        private final String   metode;
        private final double   bayar;
        private final double   kembalian;
        private final List<Object[]> items;
        private final String   tgl;

        StrukPanel(String noTrx, String metode, double bayar,
                   double kembalian, List<Object[]> items) {
            this.noTrx     = noTrx;
            this.metode    = metode;
            this.bayar     = bayar;
            this.kembalian = kembalian;
            this.items     = items;
            this.tgl       = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(380, 60 + items.size()*22 + 260));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            gambarStruk((Graphics2D) g, getWidth(), 1.0);
        }

        /** Printable — dipanggil saat cetak ke printer */
        @Override
        public int print(Graphics graphics, PageFormat pf, int pageIndex) {
            if (pageIndex > 0) return NO_SUCH_PAGE;
            Graphics2D g2 = (Graphics2D) graphics;
            g2.translate(pf.getImageableX(), pf.getImageableY());
            double scaleW = pf.getImageableWidth()  / 380.0;
            double scaleH = pf.getImageableHeight() / getPreferredSize().height;
            double scale  = Math.min(scaleW, scaleH);
            g2.scale(scale, scale);
            gambarStruk(g2, 380, scale);
            return PAGE_EXISTS;
        }

        /** Satu method menggambar struk — dipakai untuk preview, print, dan PDF */
        void gambarStruk(Graphics2D g2, int pageW, double scale) {
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int cx = pageW / 2;
            int y  = 24;
            int lx = 20, rx = pageW - 20;

            // ── Header ──
            g2.setFont(new Font("Arial", Font.BOLD, 14));
            g2.setColor(Theme.NAVY);
            drawCenter(g2, "ALFATEKA", cx, y); y += 20;
            g2.setFont(new Font("Arial", Font.PLAIN, 10));
            g2.setColor(Color.GRAY);
            drawCenter(g2, "PT Sumber Alfateka Trijaya Tbk", cx, y); y += 14;
            drawCenter(g2, "Palopo, Sulawesi Selatan", cx, y); y += 18;

            // Garis
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(lx, y, rx, y); y += 10;

            // ── Info transaksi ──
            g2.setFont(new Font("Courier New", Font.PLAIN, 10));
            g2.setColor(Color.DARK_GRAY);
            g2.drawString("No. Transaksi : " + noTrx, lx, y); y += 14;
            g2.drawString("Tanggal       : " + tgl, lx, y); y += 14;
            g2.drawString("Kasir         : " + app.getNamaUser(), lx, y); y += 14;
            g2.drawString("Metode        : " + Theme.capitalize(metode), lx, y); y += 14;

            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(lx, y, rx, y); y += 10;

            // ── Header tabel ──
            g2.setFont(new Font("Arial", Font.BOLD, 10));
            g2.setColor(Theme.NAVY);
            g2.drawString("Barang", lx, y);
            g2.drawString("Qty", lx + 160, y);
            g2.drawString("Harga", lx + 200, y);
            g2.drawString("Subtotal", lx + 265, y);
            y += 4;
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(lx, y, rx, y); y += 10;

            // ── Baris barang ──
            g2.setFont(new Font("Courier New", Font.PLAIN, 10));
            g2.setColor(Color.BLACK);
            for (Object[] item : items) {
                String nm   = item[1].toString();
                double jml  = (double) item[2];
                double hrg  = (double) item[3];
                double sub  = (double) item[4];
                // Potong nama jika terlalu panjang
                if (nm.length() > 22) nm = nm.substring(0, 21) + "…";
                g2.drawString(nm, lx, y);
                g2.drawString(String.format("%.0f",jml), lx+160, y);
                g2.drawString(String.format("%,.0f",hrg), lx+190, y);
                drawRight(g2, "Rp "+String.format("%,.0f",sub), rx, y);
                y += 16;
            }

            y += 4;
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(lx, y, rx, y); y += 10;

            // ── Ringkasan ──
            double sub     = items.stream().mapToDouble(i -> (double)i[4]).sum();
            double ppnPct  = getPPN();
            double nilaiPPN= sub * ppnPct / 100.0;
            double total   = sub + nilaiPPN;

            g2.setFont(new Font("Courier New", Font.PLAIN, 10));
            g2.setColor(Color.DARK_GRAY);
            drawLabelValue(g2, "Subtotal", "Rp "+String.format("%,.0f",sub), lx, rx, y); y += 14;
            drawLabelValue(g2, "PPN ("+formatPPN()+"%)", "Rp "+String.format("%,.0f",nilaiPPN), lx, rx, y); y += 14;

            y += 2;
            g2.setColor(Theme.NAVY);
            g2.setFont(new Font("Arial", Font.BOLD, 11));
            drawLabelValue(g2, "TOTAL", "Rp "+String.format("%,.0f",total), lx, rx, y); y += 16;
            g2.setFont(new Font("Courier New", Font.PLAIN, 10));
            g2.setColor(Color.DARK_GRAY);
            drawLabelValue(g2, "Bayar", "Rp "+String.format("%,.0f",bayar), lx, rx, y); y += 14;
            g2.setColor(Theme.GREEN);
            g2.setFont(new Font("Arial", Font.BOLD, 11));
            drawLabelValue(g2, "KEMBALIAN", "Rp "+String.format("%,.0f",kembalian), lx, rx, y); y += 18;

            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(lx, y, rx, y); y += 14;

            // ── Footer ──
            g2.setFont(new Font("Arial", Font.PLAIN, 9));
            g2.setColor(Color.GRAY);
            drawCenter(g2, "Terima kasih telah berbelanja di Alfateka!", cx, y); y += 13;
            drawCenter(g2, "Barang yang sudah dibeli tidak dapat dikembalikan", cx, y); y += 13;
            drawCenter(g2, "www.alfateka.co.id", cx, y);
        }

        private void drawCenter(Graphics2D g, String txt, int cx, int y) {
            FontMetrics fm = g.getFontMetrics();
            int x = cx - fm.stringWidth(txt)/2;
            g.drawString(txt, x, y);
        }

        private void drawRight(Graphics2D g, String txt, int rx, int y) {
            FontMetrics fm = g.getFontMetrics();
            g.drawString(txt, rx - fm.stringWidth(txt), y);
        }

        private void drawLabelValue(Graphics2D g, String label, String val, int lx, int rx, int y) {
            g.drawString(label, lx, y);
            drawRight(g, val, rx, y);
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // CETAK KE PRINTER
    // ══════════════════════════════════════════════════════════════════════
    private void cetakKePrinter(StrukPanel struk) {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Struk Alfateka");

        PageFormat pf = job.defaultPage();
        Paper paper   = new Paper();
        // Ukuran struk thermal: 80mm lebar
        double w = 80  / 25.4 * 72;
        double h = 200 / 25.4 * 72;
        paper.setSize(w, h);
        paper.setImageableArea(4, 4, w - 8, h - 8);
        pf.setPaper(paper);
        pf.setOrientation(PageFormat.PORTRAIT);

        job.setPrintable(struk, pf);
        if (job.printDialog()) {
            try { job.print(); }
            catch (PrinterException ex) {
                JOptionPane.showMessageDialog(app, "Gagal mencetak: " + ex.getMessage());
            }
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // EXPORT PDF — menggunakan Graphics2D ke PDFGraphics via PrinterJob
    // (Java built-in, tanpa library eksternal)
    // ══════════════════════════════════════════════════════════════════════
    private void exportPDF(String noTrx, String metode, double bayar,
                           double kembalian, List<Object[]> items, JDialog parent) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Simpan Struk sebagai PDF");
        fc.setSelectedFile(new File("struk_" + noTrx.replace("-","_") + ".pdf"));
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PDF Files (*.pdf)","pdf"));

        if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;

        File file = fc.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf"))
            file = new File(file.getAbsolutePath() + ".pdf");

        final File finalFile = file;

        // Buat PDF menggunakan Java2D → PrinterJob dengan PDFFileOutput
        // Cara: render Graphics2D ke image lalu buat PDF manual dengan format minimal
        try {
            // Render struk ke BufferedImage
            StrukPanel struks = new StrukPanel(noTrx, metode, bayar, kembalian, items);
            int sw = struks.getPreferredSize().width;
            int sh = struks.getPreferredSize().height;

            java.awt.image.BufferedImage img =
                new java.awt.image.BufferedImage(sw*2, sh*2, java.awt.image.BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = img.createGraphics();
            g2.setColor(Color.WHITE);
            g2.fillRect(0,0,sw*2,sh*2);
            g2.scale(2.0, 2.0); // 2x resolusi
            struks.gambarStruk(g2, sw, 1.0);
            g2.dispose();

            // Tulis ke PDF minimal (PDF 1.4 dengan satu halaman gambar)
            tulisImageKePDF(finalFile, img);

            JOptionPane.showMessageDialog(parent,
                "PDF berhasil disimpan!\n" + finalFile.getAbsolutePath(),
                "Export Berhasil", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent,
                "Gagal export PDF: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Membuat PDF minimal (PDF 1.4) dari BufferedImage.
     * Tidak memerlukan library eksternal — murni Java SE.
     */
    private void tulisImageKePDF(File file, java.awt.image.BufferedImage img) throws Exception {
        // Encode image ke JPEG bytes
        java.io.ByteArrayOutputStream jpgOut = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(img, "jpeg", jpgOut);
        byte[] jpgBytes = jpgOut.toByteArray();

        int imgW = img.getWidth();
        int imgH = img.getHeight();

        // Ukuran halaman (pt) — 80mm x tinggi proporsional
        double pageW = 226.77; // 80mm dalam pt (1mm = 2.8346pt)
        double pageH = pageW * imgH / imgW;

        java.io.ByteArrayOutputStream buf = new java.io.ByteArrayOutputStream();
        java.io.PrintStream out = new java.io.PrintStream(buf, false, "ISO-8859-1");

        // Catat offset setiap objek untuk xref
        int[] offsets = new int[6];
        int objNum = 1;

        // ── %PDF header ──
        out.print("%PDF-1.4\n");

        // ── Objek 1: Catalog ──
        offsets[0] = buf.size();
        out.print("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        // ── Objek 2: Pages ──
        offsets[1] = buf.size();
        out.print("2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");

        // ── Objek 3: Page ──
        offsets[2] = buf.size();
        out.printf("3 0 obj\n<< /Type /Page /Parent 2 0 R\n" +
            "/MediaBox [0 0 %.2f %.2f]\n" +
            "/Contents 4 0 R\n" +
            "/Resources << /XObject << /Im1 5 0 R >> >> >>\nendobj\n",
            pageW, pageH);

        // ── Objek 4: Content stream (gambar) ──
        String content = String.format("q %.2f 0 0 %.2f 0 0 cm /Im1 Do Q\n", pageW, pageH);
        offsets[3] = buf.size();
        out.printf("4 0 obj\n<< /Length %d >>\nstream\n%sendstream\nendobj\n",
            content.length(), content);

        // ── Objek 5: Image XObject ──
        offsets[4] = buf.size();
        out.printf("5 0 obj\n<< /Type /XObject /Subtype /Image\n" +
            "/Width %d /Height %d\n" +
            "/ColorSpace /DeviceRGB /BitsPerComponent 8\n" +
            "/Filter /DCTDecode /Length %d >>\nstream\n",
            imgW, imgH, jpgBytes.length);
        out.flush();
        buf.write(jpgBytes);
        out = new java.io.PrintStream(buf, false, "ISO-8859-1");
        out.print("\nendstream\nendobj\n");

        // ── xref ──
        int xrefOffset = buf.size();
        out.printf("xref\n0 6\n0000000000 65535 f \n");
        for (int i=0; i<5; i++) out.printf("%010d 00000 n \n", offsets[i]);
        out.printf("trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n%d\n%%%%EOF\n", xrefOffset);
        out.flush();

        // Tulis ke file
        try (java.io.FileOutputStream fos = new java.io.FileOutputStream(file)) {
            buf.writeTo(fos);
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // RESET
    // ══════════════════════════════════════════════════════════════════════
    private void resetTransaksi() {
        keranjangData.clear(); modelKeranjang.setRowCount(0);
        totalHarga = 0; grandTotal = 0;
        lblSubtotal.setText("Rp 0");
        lblPpnInfo.setText("PPN ("+formatPPN()+"%)");
        lblPpnNilai.setText("Rp 0");
        lblTotal.setText("Rp 0");
        fBayar.setText("");
        lblKembalian.setText("Rp 0");
        lblKembalian.setForeground(Theme.GREEN); lblKembalian.setBackground(Theme.GREEN_BG);
        fCariBarang.setText("");
        lblInfoPencarian.setText(" ");
        sembunyikanSaran();
        fJumlah.setText("");
        lblNoTransaksi.setText(generateNoTransaksi());
        // BARU — fokus otomatis ke kotak pencarian supaya kasir langsung bisa
        // ketik/scan tanpa perlu klik dulu setiap kali transaksi baru dimulai.
        SwingUtilities.invokeLater(() -> fCariBarang.requestFocusInWindow());
    }
}