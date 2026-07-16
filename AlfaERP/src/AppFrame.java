import java.awt.*;
import java.awt.event.*;
import java.security.MessageDigest;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.image.BufferedImage;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;

public class AppFrame extends JFrame {

    // ── Sesi ──────────────────────────────────────────────────────────────
    private int    idPengguna;
    private String namaUser, peran;

    // ── Layout ────────────────────────────────────────────────────────────
    private CardLayout rootCard;
    private JPanel     rootPanel;
    private CardLayout pageCard;
    private JPanel     pagePanel;
    private JPanel     navLeftPanel;
    private JButton    activeNavBtn;

    // ── Panel ──────────────────────────────────────────────────────────────
    private PanelDashboard   panDashboard;
    private PanelSupplier    panSupplier;
    private PanelBarang      panBarang;
    private PanelPembelian   panPembelian;
    private PanelGudang      panGudang;
    private PanelStok        panStok;
    private PanelKasir       panKasir;
    private PanelLaporan     panLaporan;
    private PanelPengaturan  panPengaturan;

    public AppFrame() {
        setTitle("AlfaERP — PT Sumber Alfateka  Trijaya");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 680));
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        rootCard  = new CardLayout();
        rootPanel = new JPanel(rootCard);
        rootPanel.add(buatPanelLogin(), "login");
        setContentPane(rootPanel);
    }
    
    private ImageIcon tintIcon(String path, Color color) {

    ImageIcon icon = new ImageIcon(getClass().getResource(path));

    Image img = icon.getImage();

    BufferedImage buffer = new BufferedImage(
            icon.getIconWidth(),
            icon.getIconHeight(),
            BufferedImage.TYPE_INT_ARGB);

    Graphics2D g = buffer.createGraphics();
    g.drawImage(img, 0, 0, null);

    g.setComposite(AlphaComposite.SrcAtop);
    g.setColor(color);
    g.fillRect(0, 0, buffer.getWidth(), buffer.getHeight());

    g.dispose();

    return new ImageIcon(buffer);
}

    // ══════════════════════════════════════════════════════════════════════
    // PANEL LOGIN
    // ══════════════════════════════════════════════════════════════════════
    private JPanel buatPanelLogin() {
        JPanel bg = new JPanel(new GridBagLayout());
        bg.setBackground(Color.WHITE);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xCFCFCF),1,true),
            new EmptyBorder(25, 30, 25, 30)
        ));
        card.setPreferredSize(new Dimension(400, 460));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.fill = GridBagConstraints.HORIZONTAL; gc.weightx = 1.0;

        // Logo
        JLabel lIkon = new JLabel("🛒", SwingConstants.CENTER);
        lIkon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        lIkon.setForeground(Theme.NAVY);

        JLabel lNama = new JLabel("AlfaERP", SwingConstants.CENTER);
        lNama.setFont(new Font("Arial", Font.BOLD, 24));
        lNama.setForeground(Theme.NAVY);

        JLabel lSub = new JLabel("Sistem Informasi Manajemen Alfateka", SwingConstants.CENTER);
        lSub.setFont(new Font("Arial", Font.PLAIN, 11));
        lSub.setForeground(new Color(0x003DA5));

        // Field
        JLabel lUser = new JLabel("Username");
        lUser.setFont(new Font("Arial", Font.BOLD, 11));
        lUser.setForeground(Theme.NAVY);

        JTextField txtUser = Theme.inputField();
        txtUser.putClientProperty("JTextField.placeholderText", "Masukkan username");
        txtUser.setPreferredSize(new Dimension(0, 38));

        JLabel lPass = new JLabel("Password");
        lPass.setFont(new Font("Arial", Font.BOLD, 11));
        lPass.setForeground(Theme.NAVY);

        JPasswordField txtPass = new JPasswordField();
        txtPass.setFont(Theme.F_BODY);
        txtPass.putClientProperty("JTextField.placeholderText", "Masukkan password");
        txtPass.setEchoChar('\u2022');

        // Hapus border bawaan password field
        txtPass.setBorder(BorderFactory.createEmptyBorder(0,10,0,0));
        txtPass.setOpaque(false);

        boolean[] showPassword = {false};

        ImageIcon eyeOpen = tintIcon("/icon/eye_open.png", new Color(150,150,150));
        ImageIcon eyeClosed = tintIcon("/icon/eye_closed.png", new Color(150,150,150));

        JButton btnShow = new JButton(eyeClosed);
        btnShow.setFocusable(false);
        btnShow.setBorder(BorderFactory.createEmptyBorder());
        btnShow.setBorderPainted(false);
        btnShow.setContentAreaFilled(false);
        btnShow.setFocusPainted(false);
        btnShow.setOpaque(false);
        btnShow.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnShow.setMargin(new Insets(0,0,0,8));
        btnShow.setPreferredSize(new Dimension(32,32));

        JPanel passPanel = new JPanel(new BorderLayout());
        passPanel.setBackground(Color.WHITE);

        // SATU-SATUNYA border ada di sini
        passPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                new EmptyBorder(2,0,2,4)
        ));

        passPanel.setOpaque(true);
        passPanel.setPreferredSize(new Dimension(0,38));

        passPanel.add(txtPass, BorderLayout.CENTER);
        passPanel.add(btnShow, BorderLayout.EAST);

        Border normalBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder((Theme.BORDER),1),
                new EmptyBorder(2,0,2,4)
        );

        Border focusBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder((Theme.ALFA_BLUE),2),
                new EmptyBorder(1,0,1,3)
        );

        passPanel.setBorder(normalBorder);

        txtPass.addFocusListener(new FocusAdapter() {

            @Override
            public void focusGained(FocusEvent e) {
                passPanel.setBorder(focusBorder);
            }

            @Override
            public void focusLost(FocusEvent e) {
                passPanel.setBorder(normalBorder);
            }

        });

        btnShow.addActionListener(e -> {

            showPassword[0] = !showPassword[0];

            if (showPassword[0]) {

                txtPass.setEchoChar((char)0);
                btnShow.setIcon(eyeOpen);

            } else {

                txtPass.setEchoChar('\u2022');
                btnShow.setIcon(eyeClosed);

            }

        });

        JLabel lRole = new JLabel("Role");
        lRole.setFont(new Font("Arial", Font.BOLD, 11));
        lRole.setForeground(Theme.NAVY);

        JComboBox<String> cmbRole = new JComboBox<>(new String[]{
            "Admin",
            "Kepala Toko",
            "Kasir",
            "Gudang",
            "Pembelian"
        });

        cmbRole.setFont(Theme.F_BODY);
        cmbRole.setBackground(Color.WHITE);
        cmbRole.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        cmbRole.setPreferredSize(new Dimension(0, 38));

        JLabel lblErr = new JLabel(" ");
        lblErr.setFont(Theme.F_SMALL);
        lblErr.setForeground(Theme.RED);

        JButton btnMasuk = Theme.btnPrimer("LOGIN");
        btnMasuk.setPreferredSize(new Dimension(0,40));
        btnMasuk.setFont(new Font("Arial", Font.BOLD, 13));

        JLabel footer = new JLabel("AlfaERP © 2026", SwingConstants.CENTER);
        footer.setFont(new Font("Arial", Font.PLAIN, 10));
        footer.setForeground(Theme.TEXT_HINT);

        Runnable aksiLogin = () -> {
            String u = txtUser.getText().trim();
            String p = new String(txtPass.getPassword());
            if (u.isEmpty() || p.isEmpty()) { lblErr.setText("Username dan password wajib diisi."); return; }
            String hash = md5(p);
            try (Connection con = KoneksiDB.get();
                 PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM tb_pengguna WHERE username=? AND password=? AND peran=? AND status='aktif'")) {
                String role = cmbRole.getSelectedItem().toString()
                        .toLowerCase()
                        .replace(" ", "_");

                ps.setString(1, u);
                ps.setString(2, hash);
                ps.setString(3, role);

                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    idPengguna = rs.getInt("id");
                    namaUser   = rs.getString("nama_lengkap");
                    peran      = rs.getString("peran");
                    lblErr.setText(" ");
                    txtUser.setText(""); txtPass.setText("");
                    Pengaturan.muat();
                    masukAplikasi();
                } else {
                    lblErr.setText("Username atau password salah.");
                    txtPass.setText("");
                }
            } catch (Exception ex) { lblErr.setText("Koneksi gagal: " + ex.getMessage()); }
        };

        btnMasuk.addActionListener(e -> aksiLogin.run());
        txtPass.addActionListener(e  -> aksiLogin.run());

        // Logo
        gc.gridy = 0;
        gc.insets = new Insets(0,0,8,0);
        card.add(lIkon, gc);

        // AlfaERP
        gc.gridy = 1;
        gc.insets = new Insets(0,0,2,0);
        card.add(lNama, gc);

        // Subtitle
        gc.gridy = 2;
        gc.insets = new Insets(0,0,24,0);
        card.add(lSub, gc);

        // Username
        gc.gridy = 3;
        gc.insets = new Insets(0,0,4,0);
        card.add(lUser, gc);

        gc.gridy = 4;
        gc.insets = new Insets(0,0,10,0);
        card.add(txtUser, gc);

        // Password
        gc.gridy = 5;
        gc.insets = new Insets(0,0,4,0);
        card.add(lPass, gc);

        gc.gridy = 6;
        gc.insets = new Insets(0,0,10,0);
        card.add(passPanel, gc);

        // Role
        gc.gridy = 7;
        gc.insets = new Insets(0,0,4,0);
        card.add(lRole, gc);

        gc.gridy = 8;
        gc.insets = new Insets(0,0,12,0);
        card.add(cmbRole, gc);

        // Error
        gc.gridy = 9;
        gc.insets = new Insets(0,0,8,0);
        card.add(lblErr, gc);

        // Tombol Login
        gc.gridy = 10;
        gc.insets = new Insets(0,0,18,0);
        card.add(btnMasuk, gc);

        // Footer
        gc.gridy = 11;
        gc.insets = new Insets(0,0,0,0);
        card.add(footer, gc);

        bg.add(card);
        return bg;
    }

    // ══════════════════════════════════════════════════════════════════════
    // APLIKASI UTAMA
    // ══════════════════════════════════════════════════════════════════════
    private void masukAplikasi() {

    // Hapus panel aplikasi lama agar navbar dibuat ulang
    if (rootPanel.getComponentCount() > 1) {
        rootPanel.remove(1);
    }

    JPanel app = buatPanelApp();
    rootPanel.add(app, "app");

    rootPanel.revalidate();
    rootPanel.repaint();

    rootCard.show(rootPanel,"app");
    SwingUtilities.invokeLater(() -> tampilHalaman("Dashboard"));

}

    private JPanel buatPanelApp() {
        JPanel app = new JPanel(new BorderLayout());
        app.add(buatNavbar(), BorderLayout.NORTH);

        pageCard  = new CardLayout();
        pagePanel = new JPanel(pageCard);
        pagePanel.setBackground(Theme.PAGE_BG);

        panDashboard = new PanelDashboard(this);
        panSupplier  = new PanelSupplier(this);
        panBarang    = new PanelBarang(this);
        panPembelian = new PanelPembelian(this);
        panGudang    = new PanelGudang(this);
        panStok      = new PanelStok(this);
        panKasir     = new PanelKasir(this);
        panLaporan   = new PanelLaporan(this);
        panPengaturan = new PanelPengaturan(this);

        pagePanel.add(panDashboard, "Dashboard");
        pagePanel.add(panSupplier,  "Supplier");
        pagePanel.add(panBarang,    "Barang");
        pagePanel.add(panPembelian, "Pembelian");
        pagePanel.add(panGudang,    "Gudang");
        pagePanel.add(panStok,      "Stok");
        pagePanel.add(panKasir,     "Kasir");
        pagePanel.add(panLaporan,   "Laporan");
        pagePanel.add(panPengaturan, "Pengaturan");

        app.add(pagePanel, BorderLayout.CENTER);
        return app;
    }

    // ══════════════════════════════════════════════════════════════════════
    // NAVBAR
    // ══════════════════════════════════════════════════════════════════════
    private JPanel buatNavbar() {
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(Theme.NAVY);
        nav.setPreferredSize(new Dimension(0, 46));

        navLeftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        navLeftPanel.setBackground(Theme.NAVY);
        navLeftPanel.setBorder(new EmptyBorder(0, 12, 0, 0));

        JLabel logo = new JLabel("🛒 AlfaERP");
        logo.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        logo.setForeground(Color.WHITE);
        logo.setBorder(new EmptyBorder(0, 0, 0, 20));
        navLeftPanel.add(logo);

        // Menu berdasarkan peran
        String[] menuAdmin   = {"Dashboard","Supplier","Barang","Pembelian","Gudang","Stok","Kasir","Laporan","Pengaturan"};
        String[] menuKasir   = {"Stok","Kasir"};
        String[] menuGudang  = {"Stok","Gudang"};
        String[] menuKepToko = {"Dashboard","Supplier","Barang","Pembelian","Stok","Laporan"};
        String[] menuPembelian = {"Supplier","Barang","Pembelian","Stok"};

        String[] menus;
        switch (peran) {
            case "kasir"     -> menus = menuKasir;
            case "gudang"    -> menus = menuGudang;
            case "kepala_toko" -> menus = menuKepToko;
            case "pembelian" -> menus = menuPembelian;
            default          -> menus = menuAdmin;
        }
        for (String m : menus) navLeftPanel.add(buatNavBtn(m));
        nav.add(navLeftPanel, BorderLayout.CENTER);

        // Kanan: info user + logout
        String roleText = switch (peran) {
            case "admin" -> "Admin";
            case "kasir" -> "Kasir";
            case "gudang" -> "Gudang";
            case "pembelian" -> "Pembelian";
            case "kepala_toko" -> "Kepala Toko";
            default -> peran;
        };

        JLabel lUser = new JLabel("👤 " + namaUser + " (" + roleText + ")");
        lUser.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 11));
        lUser.setForeground(new Color(0xCCDDEE));
        lUser.setVerticalAlignment(SwingConstants.CENTER);
        lUser.setPreferredSize(new Dimension(
                lUser.getPreferredSize().width,
                30
        ));

        JButton btnOut = new JButton("Logout");
        btnOut.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 11));
        btnOut.setForeground(new Color(0xFF9999));
        btnOut.setBackground(Theme.NAVY);
        btnOut.setBorder(BorderFactory.createEmptyBorder());
        btnOut.setContentAreaFilled(false);
        btnOut.setFocusPainted(false);
        btnOut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnOut.setPreferredSize(new Dimension(70, 30));

        btnOut.addActionListener(e -> {

            int ok = JOptionPane.showConfirmDialog(
                    this,
                    "Yakin ingin logout?",
                    "Logout",
                    JOptionPane.YES_NO_OPTION);

            if (ok == JOptionPane.YES_OPTION) {

                idPengguna = 0;
                namaUser = "";
                peran = "";
                activeNavBtn = null;

                if (rootPanel.getComponentCount() > 1) {
                    rootPanel.remove(1);
                }

                rootPanel.revalidate();
                rootPanel.repaint();

                rootCard.show(rootPanel, "login");
            }
        });

        // Panel kanan
        JPanel right = new JPanel();
        right.setBackground(Theme.NAVY);
        right.setBorder(new EmptyBorder(0,0,0,12));
        right.setLayout(new BoxLayout(right, BoxLayout.X_AXIS));

        right.add(lUser);
        right.add(Box.createHorizontalStrut(15));
        right.add(btnOut);

        nav.add(right, BorderLayout.EAST);

        return nav;
        }

    private JButton buatNavBtn(String label) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("Arial", Font.PLAIN, 12));
        btn.setForeground(new Color(0xBBCCDD));
        btn.setBackground(Theme.NAVY);
        btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(0, 10, 0, 10));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 8, 46));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { if (btn != activeNavBtn) btn.setForeground(Color.WHITE); }
            public void mouseExited(java.awt.event.MouseEvent e)  { if (btn != activeNavBtn) btn.setForeground(new Color(0xBBCCDD)); }
        });
        btn.addActionListener(e -> tampilHalaman(label));
        return btn;
    }

    // ══════════════════════════════════════════════════════════════════════
    // NAVIGASI
    // ══════════════════════════════════════════════════════════════════════
    public void tampilHalaman(String nama) {
        pageCard.show(pagePanel, nama);
        if (activeNavBtn != null) {
            activeNavBtn.setForeground(new Color(0xBBCCDD));
            activeNavBtn.setBackground(Theme.NAVY);
            activeNavBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        }
        for (Component c : navLeftPanel.getComponents()) {
            if (c instanceof JButton btn && btn.getText().equals(nama)) {
                btn.setForeground(Color.WHITE);
                btn.setBackground(new Color(0x2E5580));
                btn.setFont(new Font("Arial", Font.BOLD, 12));
                activeNavBtn = btn; break;
            }
        }
        switch (nama) {
            case "Dashboard" -> panDashboard.refresh();
            case "Supplier"  -> panSupplier.refresh();
            case "Barang"    -> panBarang.refresh();
            case "Pembelian" -> panPembelian.refresh();
            case "Gudang"    -> panGudang.refresh();
            case "Stok"      -> panStok.refresh();
            case "Kasir"     -> panKasir.refresh();
            case "Laporan"   -> panLaporan.refresh();
            case "Pengaturan" -> panPengaturan.refresh();
        }
    }

    // ── Getter ────────────────────────────────────────────────────────────
    public int    getIdPengguna() { return idPengguna; }
    public String getNamaUser()   { return namaUser; }
    public String getPeran()      { return peran; }

    private String md5(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] b = md.digest(s.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte x : b) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) { return ""; }
    }
}
