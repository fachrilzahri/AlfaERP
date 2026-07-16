import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

public class PanelGudang extends JPanel {

    private final AppFrame app;
    private DefaultTableModel modelPO;
    private JTable tblPO;

    private JLabel lblNoPO, lblSupplier, lblTglPesan;
    private DefaultTableModel modelDetail;
    private JTable tblDetail;
    private JButton btnKonfirmasi;
    private int idPembelianDipilih = 0;

    public PanelGudang(AppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(Theme.PAGE_BG);
        build();
    }

    private void build() {
        JPanel hdr = Theme.pageHeader("Penerimaan Gudang", "Gudang / Konfirmasi Penerimaan Barang");
        add(hdr, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buatDaftarPO(), buatDetailPanel());
        split.setDividerLocation(420);
        split.setDividerSize(1);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);
    }

    private JPanel buatDaftarPO() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(Theme.PAGE_BG);
        p.setBorder(new EmptyBorder(14, 18, 14, 8));

        JLabel lbl = new JLabel("PO Menunggu Penerimaan (Status: Dikirim)");
        lbl.setFont(Theme.F_HEAD);
        lbl.setForeground(Theme.NAVY);

        String[] kolom = {"No. Pesanan", "Supplier", "Tgl Pesan", "ID"};
        modelPO = new DefaultTableModel(kolom, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPO = new JTable(modelPO);
        Theme.styleTable(tblPO);
        Theme.hideCol(tblPO, 3);
        tblPO.getColumnModel().getColumn(0).setPreferredWidth(100);
        tblPO.getColumnModel().getColumn(1).setPreferredWidth(160);
        tblPO.getColumnModel().getColumn(2).setPreferredWidth(120);
        tblPO.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblPO.getSelectedRow() >= 0)
                isiDetail((int) modelPO.getValueAt(tblPO.getSelectedRow(), 3));
        });

        p.add(lbl, BorderLayout.NORTH);
        p.add(Theme.scroll(tblPO), BorderLayout.CENTER);
        return p;
    }

    private JPanel buatDetailPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 1, 0, 0, Theme.BORDER),
            new EmptyBorder(18, 18, 18, 18)));

        JLabel lJudul = new JLabel("Detail & Konfirmasi Penerimaan");
        lJudul.setFont(Theme.F_HEAD);
        lJudul.setForeground(Theme.NAVY);
        lJudul.setAlignmentX(LEFT_ALIGNMENT);

        lblNoPO = infoLabel("—");
        lblSupplier = infoLabel("—");
        lblTglPesan = infoLabel("—");

        JPanel grid = new JPanel(new GridLayout(1, 3, 12, 0));
        grid.setBackground(Color.WHITE);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        grid.setAlignmentX(LEFT_ALIGNMENT);
        grid.add(pair("No. PO", lblNoPO));
        grid.add(pair("Supplier", lblSupplier));
        grid.add(pair("Tgl Pesan", lblTglPesan));

        String[] kolom = {"Barang", "Jml Pesan", "Jml Diterima"};
        modelDetail = new DefaultTableModel(kolom, 0) {
            public boolean isCellEditable(int r, int c) { return c == 2; }
        };
        tblDetail = new JTable(modelDetail);
        Theme.styleTable(tblDetail);
        tblDetail.setRowHeight(34);
        JScrollPane scrollDetail = Theme.scroll(tblDetail);
        scrollDetail.setAlignmentX(LEFT_ALIGNMENT);
        scrollDetail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        scrollDetail.setPreferredSize(new Dimension(0, 220));

        JLabel infoEdit = new JLabel("Klik kolom \"Jml Diterima\" untuk mengubah jumlah aktual yang diterima.");
        infoEdit.setFont(Theme.F_SMALL);
        infoEdit.setForeground(Theme.TEXT_SEC);
        infoEdit.setAlignmentX(LEFT_ALIGNMENT);

        btnKonfirmasi = Theme.btnPrimer("Konfirmasi Penerimaan");
        btnKonfirmasi.setBackground(Theme.GREEN);
        btnKonfirmasi.setAlignmentX(LEFT_ALIGNMENT);
        btnKonfirmasi.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnKonfirmasi.setEnabled(false);
        btnKonfirmasi.addActionListener(e -> konfirmasiPenerimaan());

        p.add(lJudul);        p.add(Box.createVerticalStrut(14));
        p.add(grid);          p.add(Box.createVerticalStrut(14));
        p.add(scrollDetail);  p.add(Box.createVerticalStrut(6));
        p.add(infoEdit);      p.add(Box.createVerticalStrut(16));
        p.add(btnKonfirmasi);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JLabel infoLabel(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Arial", Font.BOLD, 12));
        return l;
    }
    private JPanel pair(String label, JLabel nilai) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        JLabel l = Theme.formLabel(label);
        l.setAlignmentX(LEFT_ALIGNMENT);
        nilai.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l); p.add(Box.createVerticalStrut(2)); p.add(nilai);
        return p;
    }

    public void refresh() {
        muatDaftarPO();
        bersihkanDetail();
    }

    private void muatDaftarPO() {
        modelPO.setRowCount(0);
        String sql = "SELECT p.id, p.no_pesanan, s.nama, p.tgl_pesan " +
                     "FROM tb_pembelian p JOIN tb_supplier s ON p.id_supplier = s.id " +
                     "WHERE p.status='dikirim' ORDER BY p.id DESC";
        try (Connection con = KoneksiDB.get(); ResultSet rs = con.createStatement().executeQuery(sql)) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            while (rs.next()) {
                modelPO.addRow(new Object[]{
                    rs.getString(2), rs.getString(3), sdf.format(rs.getTimestamp(4)), rs.getInt(1)
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void isiDetail(int idPembelian) {
        idPembelianDipilih = idPembelian;
        try (Connection con = KoneksiDB.get();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT p.no_pesanan, s.nama, p.tgl_pesan FROM tb_pembelian p " +
                 "JOIN tb_supplier s ON p.id_supplier = s.id WHERE p.id=?")) {
            ps.setInt(1, idPembelian);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                lblNoPO.setText(rs.getString(1));
                lblSupplier.setText(rs.getString(2));
                lblTglPesan.setText(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(rs.getTimestamp(3)));
            }
        } catch (Exception e) { e.printStackTrace(); }

        modelDetail.setRowCount(0);
        String sql = "SELECT d.id, b.nama_barang, d.jumlah_pesan FROM tb_detail_pembelian d " +
                     "JOIN tb_barang b ON d.id_barang = b.id WHERE d.id_pembelian=?";
        try (Connection con = KoneksiDB.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPembelian);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelDetail.addRow(new Object[]{
                    rs.getString(2), rs.getDouble(3), rs.getDouble(3)
                });
            }
        } catch (Exception e) { e.printStackTrace(); }

        btnKonfirmasi.setEnabled(true);
    }

    private void bersihkanDetail() {
        idPembelianDipilih = 0;
        lblNoPO.setText("—"); lblSupplier.setText("—"); lblTglPesan.setText("—");
        modelDetail.setRowCount(0);
        btnKonfirmasi.setEnabled(false);
        tblPO.clearSelection();
    }

    private void konfirmasiPenerimaan() {
        if (idPembelianDipilih == 0) return;
        int ok = JOptionPane.showConfirmDialog(app,
            "Konfirmasi penerimaan barang untuk PO " + lblNoPO.getText() + "?\n" +
            "Stok akan diperbarui secara otomatis.",
            "Konfirmasi Penerimaan", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        try (Connection con = KoneksiDB.get()) {
            String sqlDetail = "SELECT d.id, d.id_barang FROM tb_detail_pembelian d WHERE d.id_pembelian=?";
            PreparedStatement psDetail = con.prepareStatement(sqlDetail);
            psDetail.setInt(1, idPembelianDipilih);
            ResultSet rs = psDetail.executeQuery();

            int idx = 0;
            while (rs.next()) {
                int idDetail = rs.getInt(1);
                int idBarang = rs.getInt(2);
                double jmlDiterima = (double) modelDetail.getValueAt(idx, 2);

                PreparedStatement psUpdDetail = con.prepareStatement(
                    "UPDATE tb_detail_pembelian SET jumlah_terima=? WHERE id=?");
                psUpdDetail.setDouble(1, jmlDiterima);
                psUpdDetail.setInt(2, idDetail);
                psUpdDetail.executeUpdate();

                PreparedStatement psUpdStok = con.prepareStatement(
                    "UPDATE tb_stok SET jumlah_stok = jumlah_stok + ? WHERE id_barang=?");
                psUpdStok.setDouble(1, jmlDiterima);
                psUpdStok.setInt(2, idBarang);
                psUpdStok.executeUpdate();

                idx++;
            }

            PreparedStatement psStatus = con.prepareStatement(
                "UPDATE tb_pembelian SET status='diterima', tgl_terima=NOW() WHERE id=?");
            psStatus.setInt(1, idPembelianDipilih);
            psStatus.executeUpdate();

            JOptionPane.showMessageDialog(app, "Penerimaan berhasil dikonfirmasi!\nStok telah diperbarui.");
            refresh();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(app, "Gagal: " + e.getMessage());
        }
    }
}
