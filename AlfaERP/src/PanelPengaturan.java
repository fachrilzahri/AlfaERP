import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLIntegrityConstraintViolationException;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

public class PanelPengaturan extends JPanel {

    private final AppFrame app;
    private JButton    menuAktif = null;
    private CardLayout cardSub;
    private JPanel     panelSub;

    // Manajemen User
    private DefaultTableModel modelUser;
    private JTable            tblUser;

    // Profil field
    private JTextField fNamaToko, fAlamat, fTelepon, fEmail, fKotaProvinsi;

    // Pengaturan Umum
    private JToggleButton togStokAlert;
    private JTextField    fStokMinDefault, fPpnPersen;

    public PanelPengaturan(AppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(Theme.PAGE_BG);
        build();
    }

    private void build() {
        JPanel hdr = Theme.pageHeader("Pengaturan Aplikasi", "Pengaturan / AlfaERP");
        add(hdr, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(180);
        split.setDividerSize(1);
        split.setBorder(null);
        split.setLeftComponent(buatSidebar());

        cardSub  = new CardLayout();
        panelSub = new JPanel(cardSub);
        panelSub.add(buatPanelProfil(),  "profil");
        panelSub.add(buatPanelUser(),    "user");
        panelSub.add(buatPanelUmum(),    "umum");
        panelSub.add(buatPanelTentang(), "tentang");

        JScrollPane scrollSub = new JScrollPane(panelSub);
        scrollSub.setBorder(null);
        split.setRightComponent(scrollSub);
        add(split, BorderLayout.CENTER);

        muatProfil();
        muatUmum();
    }

    // ══════════════════════════════════════════════════════════════════════
    // SIDEBAR
    // ══════════════════════════════════════════════════════════════════════
    private JPanel buatSidebar() {
        JPanel sb = new JPanel();
        sb.setLayout(new BoxLayout(sb, BoxLayout.Y_AXIS));
        sb.setBackground(new Color(0xF0F4F8));
        sb.setBorder(new EmptyBorder(10, 0, 10, 0));

        String[][] items = {
            {"profil",  "🏪  Profil Toko"},
            {"user",    "👥  Manajemen User"},
            {"umum",    "⚙  Pengaturan Umum"},
            {"tentang", "ℹ  Tentang Aplikasi"},
        };

        for (String[] item : items) {
            JButton btn = new JButton(item[1]);
            btn.setFont(Theme.F_NODY);
            btn.setForeground(Theme.TEXT_PRI);
            btn.setBackground(new Color(0xF0F4F8));
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setContentAreaFilled(true);
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setBorder(new EmptyBorder(10, 18, 7, 18));

            final String key = item[0];
            btn.addActionListener(e -> {
                if (menuAktif != null) {
                    menuAktif.setFont(Theme.F_NODY);
                    menuAktif.setBackground(new Color(0xF0F4F8));
                    menuAktif.setBorder(new EmptyBorder(10, 18, 7, 18));
                }
                btn.setFont(Theme.F_NODY.deriveFont(Font.BOLD));
                btn.setBackground(new Color(0xE4EBF5));
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 4, 0, 0, Theme.NAVY),
                    new EmptyBorder(10, 18, 7, 18)
                ));
                menuAktif = btn;
                cardSub.show(panelSub, key);
                if ("user".equals(key))   muatUser();
                if ("profil".equals(key)) muatProfil();
                if ("umum".equals(key))   muatUmum();
            });

            sb.add(btn);
            sb.add(Box.createVerticalStrut(3));
        }

        SwingUtilities.invokeLater(() -> ((JButton) sb.getComponent(0)).doClick());
        return sb;
    }

    // ══════════════════════════════════════════════════════════════════════
    // PANEL PROFIL TOKO
    // ══════════════════════════════════════════════════════════════════════
    private JPanel buatPanelProfil() {
        JPanel p = panelKonten();
        Dimension d = new Dimension(Integer.MAX_VALUE, 36);

        JLabel judul = new JLabel("Profil Toko Alfateka");
        judul.setFont(Theme.F_HEAD); judul.setForeground(Theme.NAVY);
        judul.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subJudul = new JLabel("Informasi toko yang akan tampil pada struk & laporan.");
        subJudul.setFont(Theme.F_SMALL); subJudul.setForeground(Theme.TEXT_SEC);
        subJudul.setAlignmentX(LEFT_ALIGNMENT);

        fNamaToko    = Theme.inputField(); fNamaToko.setMaximumSize(d);    fNamaToko.setAlignmentX(LEFT_ALIGNMENT);
        fAlamat      = Theme.inputField(); fAlamat.setMaximumSize(d);      fAlamat.setAlignmentX(LEFT_ALIGNMENT);
        fTelepon     = Theme.inputField(); fTelepon.setMaximumSize(d);     fTelepon.setAlignmentX(LEFT_ALIGNMENT);
        fEmail       = Theme.inputField(); fEmail.setMaximumSize(d);       fEmail.setAlignmentX(LEFT_ALIGNMENT);
        fKotaProvinsi= Theme.inputField(); fKotaProvinsi.setMaximumSize(d);fKotaProvinsi.setAlignmentX(LEFT_ALIGNMENT);

        fNamaToko.setText("Alfateka Cabang Palopo");
        fAlamat.setText("Jl. Andi Djemma No. 1, Palopo");
        fTelepon.setText("0471-123456");
        fEmail.setText("palopo@alfateka.co.id");
        fKotaProvinsi.setText("Palopo, Sulawesi Selatan");

        JButton btnSimpan = Theme.btnPrimer("Simpan Profil");
        btnSimpan.setMaximumSize(new Dimension(200, 38));
        btnSimpan.setAlignmentX(LEFT_ALIGNMENT);
        btnSimpan.addActionListener(e -> simpanProfil());

        p.add(judul);     p.add(Box.createVerticalStrut(4));
        p.add(subJudul);  p.add(Box.createVerticalStrut(20));
        tambahField(p, "Nama Toko *",       fNamaToko);
        tambahField(p, "Alamat Lengkap",    fAlamat);
        tambahField(p, "No. Telepon",       fTelepon);
        tambahField(p, "Email",             fEmail);
        tambahField(p, "Kota / Provinsi",   fKotaProvinsi);
        p.add(Box.createVerticalStrut(20));
        p.add(btnSimpan);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private void muatProfil() {
        if (fNamaToko == null) return;
        String sql = "SELECT nama_toko, alamat, telepon, email, kota_provinsi FROM tb_pengaturan WHERE id=1";
        try (Connection con = KoneksiDB.get();
             ResultSet rs = con.createStatement().executeQuery(sql)) {
            if (rs.next()) {
                fNamaToko.setText(rs.getString(1));
                fAlamat.setText(nullToKosong(rs.getString(2)));
                fTelepon.setText(nullToKosong(rs.getString(3)));
                fEmail.setText(nullToKosong(rs.getString(4)));
                fKotaProvinsi.setText(nullToKosong(rs.getString(5)));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void simpanProfil() {
        String nm  = fNamaToko.getText().trim();
        String al  = fAlamat.getText().trim();
        String tlp = fTelepon.getText().trim();
        String em  = fEmail.getText().trim();
        String kp  = fKotaProvinsi.getText().trim();

        if (nm.isEmpty()) {
            JOptionPane.showMessageDialog(app, "Nama toko wajib diisi!");
            return;
        }

        try (Connection con = KoneksiDB.get()) {
            PreparedStatement psUpdate = con.prepareStatement(
                "UPDATE tb_pengaturan SET nama_toko=?, alamat=?, telepon=?, email=?, kota_provinsi=? WHERE id=1");
            psUpdate.setString(1, nm);
            psUpdate.setString(2, al);
            psUpdate.setString(3, tlp);
            psUpdate.setString(4, em);
            psUpdate.setString(5, kp);
            int baris = psUpdate.executeUpdate();

            if (baris == 0) {
                PreparedStatement psInsert = con.prepareStatement(
                    "INSERT INTO tb_pengaturan(id, nama_toko, alamat, telepon, email, kota_provinsi) " +
                    "VALUES(1, ?, ?, ?, ?, ?)");
                psInsert.setString(1, nm);
                psInsert.setString(2, al);
                psInsert.setString(3, tlp);
                psInsert.setString(4, em);
                psInsert.setString(5, kp);
                psInsert.executeUpdate();
            }
            JOptionPane.showMessageDialog(app, "Profil toko berhasil disimpan!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(app, "Gagal menyimpan profil: " + ex.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // PANEL MANAJEMEN USER
    // ══════════════════════════════════════════════════════════════════════
    private JPanel buatPanelUser() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(Theme.WHITE);
        p.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Theme.WHITE);
        JLabel judul = new JLabel("Manajemen Akun Pengguna");
        judul.setFont(Theme.F_HEAD); judul.setForeground(Theme.NAVY);
        JButton btnAdd = Theme.btnPrimer("+ Tambah User");
        btnAdd.addActionListener(e -> dialogTambahUser());
        top.add(judul,  BorderLayout.WEST);
        top.add(btnAdd, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        String[] col = {"ID", "Nama Lengkap", "Username", "Peran", "Status"};
        modelUser = new DefaultTableModel(col, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblUser = new JTable(modelUser);
        Theme.styleTable(tblUser);
        Theme.hideCol(tblUser, 0);
        tblUser.getColumnModel().getColumn(1).setPreferredWidth(180);
        tblUser.getColumnModel().getColumn(2).setPreferredWidth(130);
        tblUser.getColumnModel().getColumn(3).setPreferredWidth(120);
        tblUser.getColumnModel().getColumn(4).setPreferredWidth(90);

        tblUser.getColumnModel().getColumn(3).setCellRenderer((t, v, s, f, r, c) -> {
            JLabel lb = Theme.badge(v == null ? "" : v.toString());
            if (s) { lb.setBackground(Theme.ROW_SELECT); lb.setForeground(Theme.TEXT_PRI); }
            return lb;
        });
        tblUser.getColumnModel().getColumn(4).setCellRenderer((t, v, s, f, r, c) -> {
            JLabel lb = Theme.badge(v == null ? "" : v.toString());
            if (s) { lb.setBackground(Theme.ROW_SELECT); lb.setForeground(Theme.TEXT_PRI); }
            return lb;
        });

        p.add(Theme.scroll(tblUser), BorderLayout.CENTER);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        aksi.setBackground(Theme.WHITE);
        JButton btnEdit  = Theme.btnSekunder("✏ Edit");
        JButton btnHapus = Theme.btnBahaya("🗑 Hapus");
        JButton btnReset = Theme.btnSekunder("🔑 Reset Password");
        btnEdit.addActionListener(e  -> editUser());
        btnHapus.addActionListener(e -> hapusUser());
        btnReset.addActionListener(e -> resetPassword());
        aksi.add(btnEdit); aksi.add(btnHapus); aksi.add(btnReset);
        p.add(aksi, BorderLayout.SOUTH);
        return p;
    }

    private void muatUser() {
        if (modelUser == null) return;
        modelUser.setRowCount(0);
        try (Connection con = KoneksiDB.get();
             ResultSet rs = con.createStatement().executeQuery(
                 "SELECT id, nama_lengkap, username, peran, status FROM tb_pengguna ORDER BY id")) {
            while (rs.next()) {
                String peranRaw = rs.getString("peran");
                String peranLabel = switch (peranRaw) {
                    case "admin"       -> "Admin";
                    case "kasir"       -> "Kasir";
                    case "gudang"      -> "Gudang";
                    case "pembelian"   -> "Pembelian";
                    case "kepala_toko" -> "Kepala Toko";
                    default            -> peranRaw;
                };
                modelUser.addRow(new Object[]{
                    rs.getInt(1), rs.getString(2), rs.getString(3), peranLabel, rs.getString(5)
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void dialogTambahUser() {
        JTextField fNama = new JTextField(20);
        JTextField fUser = new JTextField(20);
        JPasswordField fPass = new JPasswordField(20);
        JComboBox<String> fPeran = new JComboBox<>(new String[]{
            "Admin", "Kasir", "Gudang", "Pembelian", "Kepala Toko"
        });

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBorder(new EmptyBorder(8, 8, 8, 8));
        form.add(new JLabel("Nama Lengkap *:")); form.add(fNama);
        form.add(new JLabel("Username *:"));      form.add(fUser);
        form.add(new JLabel("Password *:"));      form.add(fPass);
        form.add(new JLabel("Peran:"));           form.add(fPeran);

        int ok = JOptionPane.showConfirmDialog(app, form, "Tambah User Baru",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;

        String nm   = fNama.getText().trim();
        String us   = fUser.getText().trim();
        String pw   = new String(fPass.getPassword()).trim();
        String pr   = peranDariLabel((String) fPeran.getSelectedItem());

        if (nm.isEmpty() || us.isEmpty() || pw.isEmpty()) {
            JOptionPane.showMessageDialog(app, "Semua field wajib diisi!"); return;
        }
        try (Connection con = KoneksiDB.get();
             PreparedStatement ps = con.prepareStatement(
                 "INSERT INTO tb_pengguna(nama_lengkap,username,password,peran,status) VALUES(?,?,MD5(?),?,'aktif')")) {
            ps.setString(1, nm); ps.setString(2, us);
            ps.setString(3, pw); ps.setString(4, pr);
            ps.executeUpdate();
            muatUser();
            JOptionPane.showMessageDialog(app, "User berhasil ditambahkan!");
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(app, "Username sudah digunakan!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(app, "Gagal: " + ex.getMessage());
        }
    }

    private void editUser() {
        int row = tblUser.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(app, "Pilih user terlebih dahulu!"); return; }
        int id = (int) modelUser.getValueAt(row, 0);

        JTextField fNama = new JTextField((String) modelUser.getValueAt(row, 1), 20);
        JComboBox<String> fPeran = new JComboBox<>(new String[]{
            "Admin", "Kasir", "Gudang", "Pembelian", "Kepala Toko"
        });
        fPeran.setSelectedItem(modelUser.getValueAt(row, 3));
        JComboBox<String> fStatus = new JComboBox<>(new String[]{"aktif", "nonaktif"});
        fStatus.setSelectedItem(modelUser.getValueAt(row, 4));

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.setBorder(new EmptyBorder(8, 8, 8, 8));
        form.add(new JLabel("Nama Lengkap *:")); form.add(fNama);
        form.add(new JLabel("Peran:"));           form.add(fPeran);
        form.add(new JLabel("Status:"));          form.add(fStatus);

        int ok = JOptionPane.showConfirmDialog(app, form, "Edit User",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;

        String nm = fNama.getText().trim();
        if (nm.isEmpty()) { JOptionPane.showMessageDialog(app, "Nama wajib diisi!"); return; }

        try (Connection con = KoneksiDB.get();
             PreparedStatement ps = con.prepareStatement(
                 "UPDATE tb_pengguna SET nama_lengkap=?, peran=?, status=? WHERE id=?")) {
            ps.setString(1, nm);
            ps.setString(2, peranDariLabel((String) fPeran.getSelectedItem()));
            ps.setString(3, (String) fStatus.getSelectedItem());
            ps.setInt(4, id);
            ps.executeUpdate();
            muatUser();
            JOptionPane.showMessageDialog(app, "User berhasil diperbarui!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(app, "Gagal: " + ex.getMessage());
        }
    }

    private void hapusUser() {
        int row = tblUser.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(app, "Pilih user terlebih dahulu!"); return; }
        int id = (int) modelUser.getValueAt(row, 0);
        if (id == app.getIdPengguna()) {
            JOptionPane.showMessageDialog(app, "Tidak bisa menghapus akun yang sedang login!"); return;
        }
        int ok = JOptionPane.showConfirmDialog(app,
            "Hapus user \"" + modelUser.getValueAt(row, 1) + "\"?",
            "Konfirmasi", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;
        try (Connection con = KoneksiDB.get()) {
            con.createStatement().executeUpdate("DELETE FROM tb_pengguna WHERE id=" + id);
            muatUser();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(app, "Gagal: " + ex.getMessage());
        }
    }

    private void resetPassword() {
        int row = tblUser.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(app, "Pilih user terlebih dahulu!"); return; }
        int id = (int) modelUser.getValueAt(row, 0);
        JPasswordField fPass = new JPasswordField(20);
        int ok = JOptionPane.showConfirmDialog(app, fPass, "Masukkan Password Baru:",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;
        String pw = new String(fPass.getPassword()).trim();
        if (pw.isEmpty()) { JOptionPane.showMessageDialog(app, "Password tidak boleh kosong!"); return; }
        try (Connection con = KoneksiDB.get();
             PreparedStatement ps = con.prepareStatement(
                 "UPDATE tb_pengguna SET password=MD5(?) WHERE id=?")) {
            ps.setString(1, pw); ps.setInt(2, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(app, "Password berhasil direset!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(app, "Gagal: " + ex.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // PANEL PENGATURAN UMUM — sekarang benar-benar dipakai oleh panel lain
    // ══════════════════════════════════════════════════════════════════════
    private JPanel buatPanelUmum() {
        JPanel p = panelKonten();

        JLabel judul = new JLabel("Pengaturan Umum");
        judul.setFont(Theme.F_HEAD); judul.setForeground(Theme.NAVY);
        judul.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subJudul = new JLabel("Pengaturan ini langsung dipakai oleh modul Barang, Kasir, Stok & Dashboard.");
        subJudul.setFont(Theme.F_SMALL); subJudul.setForeground(Theme.TEXT_SEC);
        subJudul.setAlignmentX(LEFT_ALIGNMENT);

        togStokAlert = buatToggle(true);

        Dimension d = new Dimension(220, 36);
        fStokMinDefault = Theme.inputField();
        fStokMinDefault.setMaximumSize(d); fStokMinDefault.setAlignmentX(LEFT_ALIGNMENT);
        fStokMinDefault.setText("10");

        fPpnPersen = Theme.inputField();
        fPpnPersen.setMaximumSize(d); fPpnPersen.setAlignmentX(LEFT_ALIGNMENT);
        fPpnPersen.setText("0");

        p.add(judul);    p.add(Box.createVerticalStrut(4));
        p.add(subJudul); p.add(Box.createVerticalStrut(20));

        p.add(togRow(
            "Notifikasi stok kritis",
            "Tampilkan highlight merah & peringatan jika stok di bawah minimum (Dashboard & Monitoring Stok).",
            togStokAlert));
        p.add(Box.createVerticalStrut(18));

        JLabel lStokMin = Theme.formLabel("Stok Minimum Default (untuk barang baru)");
        lStokMin.setAlignmentX(LEFT_ALIGNMENT);
        p.add(lStokMin); p.add(Box.createVerticalStrut(4));
        p.add(fStokMinDefault); p.add(Box.createVerticalStrut(16));

        JLabel lPpn = Theme.formLabel("PPN Kasir (%)");
        lPpn.setAlignmentX(LEFT_ALIGNMENT);
        p.add(lPpn); p.add(Box.createVerticalStrut(4));
        p.add(fPpnPersen); p.add(Box.createVerticalStrut(24));

        JButton btnSimpan = Theme.btnPrimer("Simpan Pengaturan");
        btnSimpan.setMaximumSize(new Dimension(200, 38));
        btnSimpan.setAlignmentX(LEFT_ALIGNMENT);
        btnSimpan.addActionListener(e -> simpanUmum());
        p.add(btnSimpan);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private void muatUmum() {
        if (togStokAlert == null) return;
        String sql = "SELECT notif_stok_kritis, stok_minimum_default, ppn_persen FROM tb_pengaturan WHERE id=1";
        try (Connection con = KoneksiDB.get();
             ResultSet rs = con.createStatement().executeQuery(sql)) {
            if (rs.next()) {
                setToggle(togStokAlert, rs.getBoolean(1));
                fStokMinDefault.setText(String.valueOf(rs.getInt(2)));
                fPpnPersen.setText(formatAngka(rs.getDouble(3)));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void simpanUmum() {
        int stokMin;
        double ppn;
        try {
            stokMin = Integer.parseInt(fStokMinDefault.getText().trim());
            if (stokMin < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(app, "Stok minimum default harus berupa angka bulat ≥ 0!");
            return;
        }
        try {
            ppn = Double.parseDouble(fPpnPersen.getText().trim().replace(",", "."));
            if (ppn < 0 || ppn > 100) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(app, "PPN harus berupa angka 0-100!");
            return;
        }

        boolean stokAlert = togStokAlert.isSelected();

        try (Connection con = KoneksiDB.get()) {
            PreparedStatement psUpdate = con.prepareStatement(
                "UPDATE tb_pengaturan SET notif_stok_kritis=?, stok_minimum_default=?, ppn_persen=? WHERE id=1");
            psUpdate.setBoolean(1, stokAlert);
            psUpdate.setInt(2, stokMin);
            psUpdate.setDouble(3, ppn);
            int baris = psUpdate.executeUpdate();

            if (baris == 0) {
                PreparedStatement psInsert = con.prepareStatement(
                    "INSERT INTO tb_pengaturan(id, nama_toko, notif_stok_kritis, stok_minimum_default, ppn_persen) " +
                    "VALUES(1, 'Alfamart', ?, ?, ?)");
                psInsert.setBoolean(1, stokAlert);
                psInsert.setInt(2, stokMin);
                psInsert.setDouble(3, ppn);
                psInsert.executeUpdate();
            }

            Pengaturan.muat(); // segarkan cache supaya langsung berlaku tanpa perlu logout
            JOptionPane.showMessageDialog(app, "Pengaturan berhasil disimpan!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(app, "Gagal menyimpan pengaturan: " + ex.getMessage());
        }
    }

    private JToggleButton buatToggle(boolean on) {
        JToggleButton t = new JToggleButton(on ? "ON" : "OFF", on);
        t.setFont(new Font("Arial", Font.BOLD, 10));
        t.setPreferredSize(new Dimension(56, 26));
        t.setBackground(on ? Theme.GREEN : new Color(0xAAAAAA));
        t.setForeground(Color.WHITE);
        t.setFocusPainted(false);
        t.setBorderPainted(false);
        t.addActionListener(e -> {
            t.setText(t.isSelected() ? "ON" : "OFF");
            t.setBackground(t.isSelected() ? Theme.GREEN : new Color(0xAAAAAA));
        });
        return t;
    }

    private void setToggle(JToggleButton t, boolean on) {
        t.setSelected(on);
        t.setText(on ? "ON" : "OFF");
        t.setBackground(on ? Theme.GREEN : new Color(0xAAAAAA));
    }

    private JPanel togRow(String label, String desc, JToggleButton tog) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setBackground(Theme.WHITE);
        row.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
            new EmptyBorder(10, 0, 10, 0)));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        row.setAlignmentX(LEFT_ALIGNMENT);

        JPanel txt = new JPanel();
        txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
        txt.setBackground(Theme.WHITE);
        JLabel lbl = new JLabel(label); lbl.setFont(new Font("Arial", Font.BOLD, 12));
        JLabel dsc = new JLabel(desc);  dsc.setFont(Theme.F_SMALL); dsc.setForeground(Theme.TEXT_SEC);
        txt.add(lbl); txt.add(dsc);

        row.add(txt, BorderLayout.CENTER);
        row.add(tog, BorderLayout.EAST);
        return row;
    }

    // ══════════════════════════════════════════════════════════════════════
    // PANEL TENTANG APLIKASI
    // ══════════════════════════════════════════════════════════════════════
    private JPanel buatPanelTentang() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.WHITE);

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(Theme.WHITE);

        JLabel lLogo = new JLabel("\uD83D\uDED2 AlfaERP", SwingConstants.CENTER);
        lLogo.setFont(new Font("Segoe UI Emoji", Font.BOLD, 28));
        lLogo.setForeground(Theme.NAVY);
        lLogo.setAlignmentX(CENTER_ALIGNMENT);

        JLabel lVer = new JLabel("Versi 1.0.0", SwingConstants.CENTER);
        lVer.setFont(Theme.F_BODY); lVer.setForeground(Theme.TEXT_SEC);
        lVer.setAlignmentX(CENTER_ALIGNMENT);

        inner.add(lLogo); inner.add(Box.createVerticalStrut(4)); inner.add(lVer);
        inner.add(Box.createVerticalStrut(16));
        inner.add(new JSeparator());
        inner.add(Box.createVerticalStrut(16));

        String[][] info = {
            {"Sistem Informasi Manajemen", "PT Sumber Alfateka Trijaya Tbk (Alfateka)"},
            {"Mata Kuliah", "Enterprise Resource Planning"},
            {"Dosen", "Risna Sari, S.Kom., M.Kom."},
            {"Kelompok", "4 — 4 GAB 3 RPL"},
            {"Universitas", "Cokroaminoto Palopo"},
            {"Tahun", "2026"},
        };

        for (String[] row : info) {
            JPanel rowPanel = new JPanel(new GridLayout(1, 2, 10, 0));
            rowPanel.setBackground(Theme.WHITE);
            rowPanel.setMaximumSize(new Dimension(460, 28));
            rowPanel.setAlignmentX(CENTER_ALIGNMENT);
            JLabel lKey = new JLabel(row[0]);
            lKey.setFont(new Font("Arial", Font.BOLD, 12)); lKey.setForeground(Theme.TEXT_SEC);
            JLabel lVal = new JLabel(row[1]);
            lVal.setFont(Theme.F_BODY); lVal.setForeground(Theme.TEXT_PRI);
            rowPanel.add(lKey); rowPanel.add(lVal);
            inner.add(rowPanel);
            inner.add(Box.createVerticalStrut(6));
        }

        inner.add(Box.createVerticalStrut(16));
        JLabel lCopy = new JLabel("\u00A9 2026 — AlfaERP, All Rights Reserved", SwingConstants.CENTER);
        lCopy.setFont(Theme.F_SMALL); lCopy.setForeground(Theme.TEXT_HINT);
        lCopy.setAlignmentX(CENTER_ALIGNMENT);
        inner.add(lCopy);

        p.add(inner);
        return p;
    }

    // ══════════════════════════════════════════════════════════════════════
    // HELPERS
    // ══════════════════════════════════════════════════════════════════════
    private JPanel panelKonten() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Theme.WHITE);
        p.setBorder(new EmptyBorder(20, 24, 20, 24));
        return p;
    }

    private void tambahField(JPanel p, String label, JTextField field) {
        JLabel l = Theme.formLabel(label); l.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l);
        p.add(Box.createVerticalStrut(4));
        p.add(field);
        p.add(Box.createVerticalStrut(12));
    }

    private String peranDariLabel(String label) {
        return switch (label) {
            case "Admin"       -> "admin";
            case "Kasir"       -> "kasir";
            case "Gudang"      -> "gudang";
            case "Pembelian"   -> "pembelian";
            case "Kepala Toko" -> "kepala_toko";
            default            -> label.toLowerCase();
        };
    }

    private String nullToKosong(String s) {
        return s == null ? "" : s;
    }

    private String formatAngka(double v) {
        if (v == Math.floor(v)) return String.format("%.0f", v);
        return String.valueOf(v);
    }

    public void refresh() {
        muatProfil();
        muatUmum();
    }
}