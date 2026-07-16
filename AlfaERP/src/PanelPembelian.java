import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

public class PanelPembelian extends JPanel {

    private final AppFrame app;

    // Form kiri — buat PO baru
    private JLabel lblNoPesanan;
    private JComboBox<String> cmbSupplier;
    private JComboBox<String> cmbBarang;
    private JTextField fJumlah;
    private DefaultTableModel modelKeranjang;
    private JTable tblKeranjang;

    private Map<String, Integer> mapSupplier = new LinkedHashMap<>();
    private Map<String, Integer> mapBarang    = new LinkedHashMap<>();
    private int idSupplierDipilih = 0; // BARU — supplier yang sedang aktif di form PO

    // Tabel kanan — daftar PO
    private DefaultTableModel model;
    private JTable tbl;

    private static final int COL_AKSI = 4;
    private static final int BTN_W    = 90;
    private static final int BTN_H    = 26;
    private static final int MARGIN_X = 8;

    public PanelPembelian(AppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(Theme.PAGE_BG);
        build();
    }

    private void build() {
        JPanel hdr = Theme.pageHeader("Pembelian (PO)", "Pembelian / Buat & Pantau PO");
        add(hdr, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buatFormPO(), buatDaftarPO());
        split.setDividerLocation(480);
        split.setDividerSize(1);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);
    }

    // ── Kiri: form buat PO ──────────────────────────────────────────────
    private JPanel buatFormPO() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(Color.WHITE);
        outer.setBorder(new EmptyBorder(18, 18, 18, 10));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(Color.WHITE);

        JLabel lJudul = new JLabel("Buat Pesanan Pembelian (PO)");
        lJudul.setFont(Theme.F_HEAD);
        lJudul.setForeground(Theme.NAVY);
        lJudul.setAlignmentX(LEFT_ALIGNMENT);

        Dimension d = new Dimension(Integer.MAX_VALUE, 36);

        JLabel lNo = Theme.formLabel("No. Pesanan (otomatis)");
        lNo.setAlignmentX(LEFT_ALIGNMENT);
        lblNoPesanan = new JLabel("—");
        lblNoPesanan.setFont(new Font("Courier New", Font.BOLD, 13));
        lblNoPesanan.setForeground(Theme.NAVY);
        lblNoPesanan.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lSup = Theme.formLabel("Supplier *");
        lSup.setAlignmentX(LEFT_ALIGNMENT);
        cmbSupplier = Theme.comboBox();
        cmbSupplier.setMaximumSize(d);
        cmbSupplier.setAlignmentX(LEFT_ALIGNMENT);
        // BARU — saat supplier diganti, kombobox Barang otomatis difilter ulang
        cmbSupplier.addActionListener(e -> onSupplierBerubah());

        JLabel lBrg = Theme.formLabel("Pilih Barang (hanya milik supplier terpilih)");
        lBrg.setAlignmentX(LEFT_ALIGNMENT);
        cmbBarang = Theme.comboBox();
        cmbBarang.setMaximumSize(d);
        cmbBarang.setAlignmentX(LEFT_ALIGNMENT);
        cmbBarang.setEnabled(false); // BARU — nonaktif sampai supplier dipilih

        JPanel rowJumlah = new JPanel(new BorderLayout(8, 0));
        rowJumlah.setBackground(Color.WHITE);
        rowJumlah.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        rowJumlah.setAlignmentX(LEFT_ALIGNMENT);
        fJumlah = Theme.inputField();
        fJumlah.putClientProperty("JTextField.placeholderText", "Jumlah pesan");
        JButton btnTambahItem = Theme.btnSekunder("+ Tambah ke PO");
        btnTambahItem.addActionListener(e -> tambahKeKeranjang());
        rowJumlah.add(fJumlah, BorderLayout.CENTER);
        rowJumlah.add(btnTambahItem, BorderLayout.EAST);

        String[] kolomKr = {"Barang", "Jumlah", "Harga Beli", "Subtotal"};
        modelKeranjang = new DefaultTableModel(kolomKr, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblKeranjang = new JTable(modelKeranjang);
        Theme.styleTable(tblKeranjang);
        tblKeranjang.setRowHeight(28);
        JScrollPane scrollKr = Theme.scroll(tblKeranjang);
        scrollKr.setAlignmentX(LEFT_ALIGNMENT);
        scrollKr.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        scrollKr.setPreferredSize(new Dimension(0, 160));

        JButton btnSimpanPO = Theme.btnPrimer("Simpan PO");
        btnSimpanPO.setAlignmentX(LEFT_ALIGNMENT);
        btnSimpanPO.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnSimpanPO.addActionListener(e -> simpanPO());

        // Info box — BARU, jelaskan aturan relasi supplier-barang
        JPanel infoBox = new JPanel(new BorderLayout(8, 0));
        infoBox.setBackground(Theme.LIGHT_BLUE);
        infoBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xBBCCDD), 1),
            new EmptyBorder(10, 12, 10, 12)));
        infoBox.setAlignmentX(LEFT_ALIGNMENT);
        infoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        JLabel txtInfo = new JLabel(
            "<html><b>Catatan</b><br>Barang yang muncul otomatis terfilter " +
            "sesuai supplier pemasoknya. Satu PO hanya untuk satu supplier.</html>");
        txtInfo.setFont(Theme.F_SMALL); txtInfo.setForeground(Theme.NAVY);
        infoBox.add(txtInfo, BorderLayout.CENTER);

        top.add(lJudul);       top.add(Box.createVerticalStrut(14));
        top.add(lNo);          top.add(Box.createVerticalStrut(4));
        top.add(lblNoPesanan); top.add(Box.createVerticalStrut(14));
        top.add(lSup);         top.add(Box.createVerticalStrut(4));
        top.add(cmbSupplier);  top.add(Box.createVerticalStrut(14));
        top.add(lBrg);         top.add(Box.createVerticalStrut(4));
        top.add(cmbBarang);    top.add(Box.createVerticalStrut(4));
        top.add(rowJumlah);    top.add(Box.createVerticalStrut(14));
        top.add(scrollKr);     top.add(Box.createVerticalStrut(12));
        top.add(infoBox);      top.add(Box.createVerticalStrut(14));
        top.add(btnSimpanPO);

        outer.add(top, BorderLayout.NORTH);
        return outer;
    }

    // ── Kanan: daftar PO ────────────────────────────────────────────────
    private JPanel buatDaftarPO() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(Theme.PAGE_BG);
        p.setBorder(new EmptyBorder(14, 8, 14, 18));

        JLabel lbl = new JLabel("Daftar Pesanan Pembelian");
        lbl.setFont(Theme.F_HEAD);
        lbl.setForeground(Theme.NAVY);

        String[] kolom = {"No. Pesanan", "Supplier", "Status", "Tgl Pesan", "Aksi", "ID"};
        model = new DefaultTableModel(kolom, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tbl = new JTable(model);
        Theme.styleTable(tbl);
        tbl.setRowHeight(38);
        Theme.hideCol(tbl, 5);
        tbl.getColumnModel().getColumn(0).setPreferredWidth(100);
        tbl.getColumnModel().getColumn(1).setPreferredWidth(180);
        tbl.getColumnModel().getColumn(2).setPreferredWidth(90);
        tbl.getColumnModel().getColumn(3).setPreferredWidth(120);
        tbl.getColumnModel().getColumn(4).setPreferredWidth(110);

        tbl.getColumnModel().getColumn(2).setCellRenderer((t, v, s, f, row, c) -> {
            JLabel lb = Theme.badge(v == null ? "" : v.toString());
            if (s) { lb.setBackground(Theme.ROW_SELECT); lb.setForeground(Theme.TEXT_PRI); }
            return lb;
        });

        tbl.getColumnModel().getColumn(COL_AKSI).setCellRenderer((t, v, s, f, row, c) -> {
    String status = (String) model.getValueAt(row, 2);
    Color rowBg = s ? Theme.ROW_SELECT : (row % 2 == 0 ? Color.WHITE : new Color(0xF7FAFD));

    // Wrapper luar: BorderLayout agar CENTER benar-benar tengah vertikal
    JPanel outer = new JPanel(new GridBagLayout());
    outer.setOpaque(true);
    outer.setBackground(rowBg);

    if ("diajukan".equalsIgnoreCase(status)) {
        outer.add(buatBtnAksi("Kirim", Theme.BLUE));

    } else if ("dikirim".equalsIgnoreCase(status)) {
        JLabel lb = new JLabel("Lihat Gudang");
        lb.setFont(Theme.F_SMALL);
        lb.setForeground(Theme.TEXT_SEC);
        outer.add(lb);

    } else {
        JLabel lb = new JLabel(" Selesai");
        lb.setFont(new Font("Arial", Font.BOLD, 11));
        lb.setForeground(Theme.GREEN);
        outer.add(lb);
    }
    return outer;
});

        tbl.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int row = tbl.rowAtPoint(e.getPoint());
                int col = tbl.columnAtPoint(e.getPoint());
                if (row < 0 || col != COL_AKSI) return;
                String status = (String) model.getValueAt(row, 2);
                if ("diajukan".equalsIgnoreCase(status)) {
                    kirimPO(row);
                }
            }
        });

        p.add(lbl, BorderLayout.NORTH);
        p.add(Theme.scroll(tbl), BorderLayout.CENTER);
        return p;
    }

    private JButton buatBtnAksi(String teks, Color fg) {
        JButton b = new JButton(teks);
        b.setFont(new Font("Arial", Font.PLAIN, 11));
        b.setForeground(fg);
        b.setBackground(Color.WHITE);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(fg, 1), new EmptyBorder(3, 10, 3, 10)));
        return b;
    }

    public void refresh() {
        muatKomboSupplier();
        muatData();
        lblNoPesanan.setText(generateNoPesanan());
        resetFormPO();
    }

    // Muat daftar supplier saja (barang dimuat belakangan per supplier) — DIUBAH
    private void muatKomboSupplier() {
        mapSupplier.clear();
        cmbSupplier.removeAllItems();
        cmbSupplier.addItem("-- Pilih Supplier --");
        try (Connection con = KoneksiDB.get();
             ResultSet rs = con.createStatement().executeQuery(
                 "SELECT id, nama FROM tb_supplier WHERE status='aktif' ORDER BY nama")) {
            while (rs.next()) {
                mapSupplier.put(rs.getString("nama"), rs.getInt("id"));
                cmbSupplier.addItem(rs.getString("nama"));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // BARU — dipanggil setiap kali pilihan supplier berubah
    private void onSupplierBerubah() {
        String sel = (String) cmbSupplier.getSelectedItem();

        // Kalau keranjang sudah ada isinya dan supplier diganti, minta konfirmasi
        // karena satu PO hanya boleh untuk satu supplier.
        if (!keranjangData.isEmpty()) {
            int ok = JOptionPane.showConfirmDialog(app,
                "Anda mengganti supplier. Daftar barang di PO saat ini akan dikosongkan\n" +
                "karena satu PO hanya berlaku untuk satu supplier. Lanjutkan?",
                "Ganti Supplier", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok != JOptionPane.YES_OPTION) {
                // batalkan perubahan, kembalikan ke supplier sebelumnya
                for (Map.Entry<String,Integer> en : mapSupplier.entrySet()) {
                    if (en.getValue() == idSupplierDipilih) { cmbSupplier.setSelectedItem(en.getKey()); return; }
                }
                cmbSupplier.setSelectedIndex(0);
                return;
            }
            keranjangData.clear();
            modelKeranjang.setRowCount(0);
        }

        if (sel == null || sel.startsWith("--")) {
            idSupplierDipilih = 0;
            cmbBarang.removeAllItems();
            cmbBarang.setEnabled(false);
            return;
        }

        idSupplierDipilih = mapSupplier.get(sel);
        muatBarangBySupplier(idSupplierDipilih);
        cmbBarang.setEnabled(true);
    }

    // BARU — hanya tampilkan barang yang id_supplier-nya cocok dengan supplier terpilih
    private void muatBarangBySupplier(int idSupplier) {
        mapBarang.clear();
        cmbBarang.removeAllItems();
        cmbBarang.addItem("-- Pilih Barang --");
        try (Connection con = KoneksiDB.get();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT id, nama_barang FROM tb_barang " +
                 "WHERE status='aktif' AND id_supplier=? ORDER BY nama_barang")) {
            ps.setInt(1, idSupplier);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                mapBarang.put(rs.getString("nama_barang"), rs.getInt("id"));
                cmbBarang.addItem(rs.getString("nama_barang"));
            }
        } catch (Exception e) { e.printStackTrace(); }

        if (mapBarang.isEmpty()) {
            JOptionPane.showMessageDialog(app,
                "Supplier ini belum memiliki barang yang terdaftar.\n" +
                "Silakan atur Supplier Pemasok pada Data Barang terlebih dahulu.",
                "Tidak Ada Barang", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void muatData() {
        model.setRowCount(0);
        String sql = "SELECT p.id, p.no_pesanan, s.nama, p.status, p.tgl_pesan " +
                     "FROM tb_pembelian p JOIN tb_supplier s ON p.id_supplier = s.id " +
                     "ORDER BY p.id DESC";
        try (Connection con = KoneksiDB.get(); ResultSet rs = con.createStatement().executeQuery(sql)) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString(2), rs.getString(3), rs.getString(4),
                    sdf.format(rs.getTimestamp(5)), "", rs.getInt(1)
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private String generateNoPesanan() {
        try (Connection con = KoneksiDB.get();
             ResultSet rs = con.createStatement().executeQuery("SELECT COUNT(*)+1 AS n FROM tb_pembelian")) {
            if (rs.next()) return String.format("PO-%04d", rs.getInt("n"));
        } catch (Exception e) { e.printStackTrace(); }
        return "PO-0001";
    }

    // Simpan sementara item keranjang sebagai array internal
    private java.util.List<Object[]> keranjangData = new java.util.ArrayList<>();

    private void tambahKeKeranjang() {
        // BARU — pastikan supplier sudah dipilih dulu
        if (idSupplierDipilih == 0) {
            JOptionPane.showMessageDialog(app, "Pilih supplier terlebih dahulu!");
            return;
        }
        String selBrg = (String) cmbBarang.getSelectedItem();
        if (selBrg == null || selBrg.startsWith("--")) {
            JOptionPane.showMessageDialog(app, "Pilih barang terlebih dahulu!");
            return;
        }
        String jmlStr = fJumlah.getText().trim();
        double jumlah;
        try { jumlah = Double.parseDouble(jmlStr); if (jumlah <= 0) throw new Exception(); }
        catch (Exception ex) {
            JOptionPane.showMessageDialog(app, "Jumlah harus berupa angka lebih dari 0!");
            return;
        }
        int idBarang = mapBarang.get(selBrg);

        // BARU — validasi ganda di sisi server/DB: pastikan barang ini memang
        // milik supplier yang dipilih (jaga-jaga kalau data berubah di tengah proses)
        double hargaBeli = 0;
        boolean valid = false;
        try (Connection con = KoneksiDB.get();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT harga_beli FROM tb_barang WHERE id=? AND id_supplier=?")) {
            ps.setInt(1, idBarang);
            ps.setInt(2, idSupplierDipilih);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) { hargaBeli = rs.getDouble(1); valid = true; }
        } catch (Exception e) { e.printStackTrace(); }

        if (!valid) {
            JOptionPane.showMessageDialog(app,
                "Barang ini tidak terdaftar sebagai pasokan dari supplier yang dipilih!",
                "Validasi Gagal", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double subtotal = jumlah * hargaBeli;
        keranjangData.add(new Object[]{idBarang, selBrg, jumlah, hargaBeli, subtotal});
        modelKeranjang.addRow(new Object[]{
            selBrg, jumlah, "Rp " + String.format("%,.0f", hargaBeli), "Rp " + String.format("%,.0f", subtotal)
        });
        fJumlah.setText("");
        cmbBarang.setSelectedIndex(0);
    }

    private void simpanPO() {
        String selSup = (String) cmbSupplier.getSelectedItem();
        if (selSup == null || selSup.startsWith("--")) {
            JOptionPane.showMessageDialog(app, "Pilih supplier terlebih dahulu!");
            return;
        }
        if (keranjangData.isEmpty()) {
            JOptionPane.showMessageDialog(app, "Minimal 1 barang wajib dipilih!");
            return;
        }
        int idSupplier = mapSupplier.get(selSup);
        String noPesanan = lblNoPesanan.getText();

        try (Connection con = KoneksiDB.get()) {
            PreparedStatement psPO = con.prepareStatement(
                "INSERT INTO tb_pembelian(no_pesanan, id_supplier, id_pengguna, status, tgl_pesan) " +
                "VALUES(?,?,?,'diajukan',NOW())", Statement.RETURN_GENERATED_KEYS);
            psPO.setString(1, noPesanan);
            psPO.setInt(2, idSupplier);
            psPO.setInt(3, app.getIdPengguna());
            psPO.executeUpdate();

            ResultSet keys = psPO.getGeneratedKeys();
            int idPembelian = 0;
            if (keys.next()) idPembelian = keys.getInt(1);

            PreparedStatement psDetail = con.prepareStatement(
                "INSERT INTO tb_detail_pembelian(id_pembelian, id_barang, jumlah_pesan, jumlah_terima, harga_beli) " +
                "VALUES(?,?,?,0,?)");
            for (Object[] item : keranjangData) {
                psDetail.setInt(1, idPembelian);
                psDetail.setInt(2, (int) item[0]);
                psDetail.setDouble(3, (double) item[2]);
                psDetail.setDouble(4, (double) item[3]);
                psDetail.executeUpdate();
            }

            JOptionPane.showMessageDialog(app, "PO " + noPesanan + " berhasil disimpan!\nStatus: Diajukan");
            resetFormPO();
            lblNoPesanan.setText(generateNoPesanan());
            muatData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(app, "Gagal menyimpan PO: " + e.getMessage());
        }
    }

    // BARU — reset form PO ke kondisi awal (dipanggil dari refresh() & setelah simpan)
    private void resetFormPO() {
        keranjangData.clear();
        modelKeranjang.setRowCount(0);
        idSupplierDipilih = 0;
        cmbSupplier.setSelectedIndex(0);
        cmbBarang.removeAllItems();
        cmbBarang.setEnabled(false);
        fJumlah.setText("");
    }

    private void kirimPO(int row) {
        if (row < 0 || row >= model.getRowCount()) return;
        int id = (int) model.getValueAt(row, 5);
        String no = (String) model.getValueAt(row, 0);
        int ok = JOptionPane.showConfirmDialog(app,
            "Kirim PO " + no + " ke supplier?\nStatus akan berubah menjadi \"Dikirim\".",
            "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try (Connection con = KoneksiDB.get();
             PreparedStatement ps = con.prepareStatement("UPDATE tb_pembelian SET status='dikirim' WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            muatData();
            JOptionPane.showMessageDialog(app, "PO " + no + " telah dikirim ke supplier.\nMenunggu konfirmasi penerimaan di Gudang.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(app, "Gagal: " + e.getMessage());
        }
    }
}
