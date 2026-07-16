import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

/**
 * Theme — Semua warna, font, dan helper UI terpusat di sini.
 * Palet warna disesuaikan agar identik dengan identitas visual Alfateka
 * (merah - biru - kuning), namun merahnya sengaja dibuat lebih kalem
 * (bordeaux/maroon) supaya terasa elegan untuk aplikasi bisnis, bukan
 * merah vivid/cerah ala logo cetak.
 */
public class Theme {

    // ── Warna Resmi Alfateka (referensi, versi kalem) ──────────────────────────
    public static final Color ALFA_RED    = new Color(0x8C2A35); // merah bordeaux/maroon
    public static final Color ALFA_BLUE   = new Color(0x003DA5); // biru tulisan "Alfa"
    public static final Color ALFA_YELLOW = new Color(0xFFD100); // kuning garis aksen

    // ── Warna Aplikasi ───────────────────────────────────────────────────────
    // NAVY tetap dipakai sebagai warna primer (navbar, tombol utama, judul),
    // namun nilainya sekarang mengikuti merah bordeaux Alfateka.
    public static final Color NAVY       = ALFA_RED;
    // BLUE dipakai untuk aksen sekunder (badge, ikon edit) → biru Alfateka.
    public static final Color BLUE       = ALFA_BLUE;
    // LIGHT_BLUE dipakai untuk background kotak info/total → kuning muda Alfateka.
    public static final Color LIGHT_BLUE = new Color(0xFFF6D2);

    public static final Color PAGE_BG    = new Color(0xF7F7F5);
    public static final Color WHITE      = Color.WHITE;
    public static final Color BORDER     = new Color(0xDDDDDD);
    public static final Color TEXT_PRI   = new Color(0x1A1A1A);
    public static final Color TEXT_SEC   = new Color(0x666666);
    public static final Color TEXT_HINT  = new Color(0xAAAAAA);

    // Warna semantik (sukses / gagal / peringatan) sengaja TIDAK diikat ke
    // warna brand, supaya makna "berhasil" / "gagal" tetap jelas dan tidak
    // membingungkan dengan warna identitas Alfateka.
    public static final Color GREEN      = new Color(0x1D6B3E);
    public static final Color GREEN_BG   = new Color(0xEAF3DE);
    public static final Color ORANGE     = new Color(0xC55A11);
    public static final Color ORANGE_BG  = new Color(0xFCE4D6);
    public static final Color RED        = new Color(0xA32D2D);
    public static final Color RED_BG     = new Color(0xFCEBEB);
    public static final Color TEAL       = new Color(0x005A5B);

    public static final Color ROW_EVEN   = new Color(0xFFFBF0);
    // Highlight baris terpilih di tabel → kuning pucat khas Alfateka.
    public static final Color ROW_SELECT = new Color(0xFFE9A8);

    // ── Font ─────────────────────────────────────────────────────────────────
    public static final Font F_TITLE  = new Font("Arial", Font.BOLD,  15);
    public static final Font F_HEAD   = new Font("Arial", Font.BOLD,  13);
    public static final Font F_BODY   = new Font("Arial", Font.PLAIN, 12);
    public static final Font F_SMALL  = new Font("Arial", Font.PLAIN, 11);
    public static final Font F_LABEL  = new Font("Arial", Font.PLAIN, 11);
    public static final Font F_NODY   = new Font("Segoe UI Emoji", Font.PLAIN, 12);

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** Tombol primer (merah bordeaux Alfateka) */
    public static JButton btnPrimer(String teks) {
        JButton b = new JButton(teks);
        b.setBackground(NAVY); b.setForeground(WHITE);
        b.setFont(new Font("Arial", Font.BOLD, 12));
        b.setFocusPainted(false); b.setOpaque(true); b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { b.setBackground(new Color(0x701F28)); }
            public void mouseExited(java.awt.event.MouseEvent e)  { b.setBackground(NAVY); }
        });
        return b;
    }

    /** Tombol sekunder (outline) */
    public static JButton btnSekunder(String teks) {
        JButton b = new JButton(teks);
        b.setBackground(WHITE); b.setForeground(new Color(0x1F3A5F));
        b.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        b.setFocusPainted(false); b.setOpaque(true);
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xBBCCDD), 1),
            new EmptyBorder(10, 14, 7, 14)
        ));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { b.setBackground(new Color(0xF7EFF0)); }
            public void mouseExited(java.awt.event.MouseEvent e)  { b.setBackground(WHITE); }
        });
        return b;
    }

    /** Tombol bahaya (merah outline, dibedakan dari merah brand) */
    public static JButton btnBahaya(String teks) {
        JButton b = new JButton(teks);
        b.setBackground(WHITE); b.setForeground(RED);
        b.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        b.setFocusPainted(false); b.setOpaque(true);
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xDDA0A0), 1),
            new EmptyBorder(10, 14, 7, 14)
        ));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { b.setBackground(RED_BG); }
            public void mouseExited(java.awt.event.MouseEvent e)  { b.setBackground(WHITE); }
        });
        return b;
    }

    /** Input field standar dengan focus highlight (biru Alfateka) */
    public static JTextField inputField() {
        JTextField f = new JTextField();
        f.setFont(F_BODY);
        Border bNormal = BorderFactory.createLineBorder(BORDER, 1);
        Border bFokus  = BorderFactory.createLineBorder(ALFA_BLUE, 2);
        f.setBorder(BorderFactory.createCompoundBorder(bNormal, new EmptyBorder(6, 10, 6, 10)));
        f.setPreferredSize(new Dimension(0, 36));
        f.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(bFokus, new EmptyBorder(5, 9, 5, 9)));
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(bNormal, new EmptyBorder(6, 10, 6, 10)));
            }
        });
        return f;
    }

    /** Password field standar */
    public static JPasswordField passField() {
    JPasswordField f = new JPasswordField();
    f.setFont(F_BODY);
    Border normal = BorderFactory.createLineBorder(BORDER,1);
    Border fokus  = BorderFactory.createLineBorder(ALFA_BLUE,2);
    f.setBorder(BorderFactory.createCompoundBorder(
            normal,
            new EmptyBorder(6,10,6,10)
    ));
    f.setPreferredSize(new Dimension(0,36));
    f.addFocusListener(new java.awt.event.FocusAdapter(){

        @Override
        public void focusGained(java.awt.event.FocusEvent e){

            f.setBorder(BorderFactory.createCompoundBorder(
                    fokus,
                    new EmptyBorder(5,9,5,9)
            ));
        }

        @Override
        public void focusLost(java.awt.event.FocusEvent e){

            f.setBorder(BorderFactory.createCompoundBorder(
                    normal,
                    new EmptyBorder(6,10,6,10)
            ));
        }
    });

    return f;
}

    /** Label form (kiri, abu) */
    public static JLabel formLabel(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(F_LABEL); l.setForeground(TEXT_SEC);
        return l;
    }

    /** Page header (judul + breadcrumb) */
    public static JPanel pageHeader(String judul, String breadcrumb) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(PAGE_BG);
        p.setBorder(new EmptyBorder(16, 18, 10, 18));
        JLabel lJudul = new JLabel(judul);
        lJudul.setFont(new Font("Arial", Font.BOLD, 17)); lJudul.setForeground(NAVY);
        JLabel lBread = new JLabel(breadcrumb);
        lBread.setFont(F_SMALL); lBread.setForeground(ALFA_BLUE);
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBackground(PAGE_BG);
        left.add(lJudul);
        left.add(Box.createVerticalStrut(2));
        left.add(lBread);
        p.add(left, BorderLayout.WEST);
        return p;
    }

    /** Panel konten dengan padding standar */
    public static JPanel contentPanel() {
        JPanel p = new JPanel();
        p.setBackground(PAGE_BG);
        p.setBorder(new EmptyBorder(14, 18, 14, 18));
        return p;
    }

    /** Stat card (dashboard) */
    public static JPanel statCard(String label, String nilai, Color warnaAngka) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            new EmptyBorder(14, 16, 14, 16)
        ));
        JLabel lLabel = new JLabel(label);
        lLabel.setFont(F_SMALL); lLabel.setForeground(TEXT_SEC);
        JLabel lNilai = new JLabel(nilai, SwingConstants.LEFT);
        lNilai.setFont(new Font("Arial", Font.BOLD, 22));
        lNilai.setForeground(warnaAngka);
        card.add(lLabel, BorderLayout.NORTH);
        card.add(lNilai, BorderLayout.CENTER);
        return card;
    }

    /** JTable dengan zebra stripe dan header merah bordeaux Alfateka */
    public static void styleTable(JTable t) {
        t.setFont(F_BODY);
        t.setRowHeight(32);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setSelectionBackground(ROW_SELECT);
        t.setSelectionForeground(TEXT_PRI);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader h = t.getTableHeader();
        h.setFont(new Font("Arial", Font.BOLD, 12));
        h.setBackground(NAVY); h.setForeground(WHITE);
        h.setPreferredSize(new Dimension(0, 36));
        h.setReorderingAllowed(false);

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(tbl, val, sel, focus, row, col);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (sel) { setBackground(ROW_SELECT); setForeground(TEXT_PRI); }
                else { setBackground(row % 2 == 0 ? WHITE : ROW_EVEN); setForeground(TEXT_PRI); }
                return this;
            }
        });
    }

    /** Sembunyikan kolom (biasanya kolom ID) */
    public static void hideCol(JTable t, int col) {
        t.getColumnModel().getColumn(col).setMaxWidth(0);
        t.getColumnModel().getColumn(col).setMinWidth(0);
        t.getColumnModel().getColumn(col).setPreferredWidth(0);
    }

    /** JComboBox standar */
    public static <T> JComboBox<T> comboBox() {
        JComboBox<T> c = new JComboBox<>();
        c.setFont(F_BODY);
        c.setBackground(WHITE);
        c.setPreferredSize(new Dimension(0, 36));
        return c;
    }

    /** Wrapper JScrollPane tanpa border tebal */
    public static JScrollPane scroll(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        sp.getViewport().setBackground(WHITE);
        return sp;
    }

    public static String capitalize(String s) {
    if (s == null || s.isEmpty()) return s;
    String[] kata = s.trim().split("\\s+");
    StringBuilder sb = new StringBuilder();
    for (String k : kata) {
        if (k.isEmpty()) continue;
        sb.append(Character.toUpperCase(k.charAt(0)))
          .append(k.substring(1).toLowerCase())
          .append(" ");
    }
    return sb.toString().trim();
}

    /** Badge status berwarna — dipakai untuk status PO, transaksi, dll */
    public static JLabel badge(String status) {
        JLabel l = new JLabel(capitalize(status), SwingConstants.CENTER);
        l.setFont(new Font("Arial", Font.BOLD, 10));
        l.setOpaque(true); l.setBorder(new EmptyBorder(3, 10, 3, 10));
        String s = status == null ? "" : status.toLowerCase();
        switch (s) {
            case "diajukan"  -> { l.setBackground(new Color(0xFFF3D6)); l.setForeground(new Color(0x8A6D00)); }
            case "dikirim"   -> { l.setBackground(new Color(0xE4EBFB)); l.setForeground(ALFA_BLUE);           }
            case "diterima"  -> { l.setBackground(GREEN_BG);            l.setForeground(GREEN);               }
            case "aktif"     -> { l.setBackground(GREEN_BG);            l.setForeground(GREEN);               }
            case "nonaktif"  -> { l.setBackground(RED_BG);              l.setForeground(RED);                 }
            case "tunai"     -> { l.setBackground(GREEN_BG);            l.setForeground(GREEN);               }
            case "transfer"  -> { l.setBackground(new Color(0xE4EBFB)); l.setForeground(ALFA_BLUE);           }
            default          -> { l.setBackground(new Color(0xEEEEEE)); l.setForeground(TEXT_SEC);            }
        }
        return l;
    }

    /** Separator tipis */
    public static JSeparator sep() {
        JSeparator s = new JSeparator();
        s.setForeground(BORDER);
        return s;
    }
}