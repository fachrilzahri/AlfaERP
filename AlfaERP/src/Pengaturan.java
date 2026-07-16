import java.sql.Connection;
import java.sql.ResultSet;

/**
 * Pengaturan — cache nilai pengaturan umum aplikasi di memori.
 * Dimuat sekali saat login (lihat AppFrame) dan disegarkan lagi setiap kali
 * PanelPengaturan berhasil menyimpan perubahan, supaya seluruh panel lain
 * (PanelBarang, PanelKasir, PanelStok, PanelDashboard) langsung memakai
 * nilai terbaru tanpa perlu query ulang ke database setiap saat.
 */
public class Pengaturan {

    /** Tampilkan highlight merah & peringatan stok kritis di Dashboard & Monitoring Stok */
    public static boolean notifStokKritis    = true;

    /** Nilai default stok minimum saat membuat barang baru di PanelBarang */
    public static int     stokMinimumDefault = 10;

    /** Persentase PPN yang dikenakan pada transaksi kasir */
    public static double  ppnPersen          = 0.0;

    /** Muat ulang nilai dari tabel tb_pengaturan (baris id=1) */
    public static void muat() {
        String sql = "SELECT notif_stok_kritis, stok_minimum_default, ppn_persen " +
                     "FROM tb_pengaturan WHERE id=1";
        try (Connection con = KoneksiDB.get();
             ResultSet rs = con.createStatement().executeQuery(sql)) {
            if (rs.next()) {
                notifStokKritis    = rs.getBoolean(1);
                stokMinimumDefault = rs.getInt(2);
                ppnPersen          = rs.getDouble(3);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}