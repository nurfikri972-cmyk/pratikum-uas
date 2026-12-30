import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

public class WorldbuildingFrame extends JFrame {

    public WorldbuildingFrame() {

        setTitle("Worldbuilding Management System");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(35, 45, 65));
        header.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("WORLDBUILDING MANAGEMENT SYSTEM");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 23));

        JLabel subtitle = new JLabel("Aplikasi Manajemen Semesta Fiksi");
        subtitle.setForeground(new Color(200, 210, 225));
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setOpaque(false);
        titlePanel.add(title);
        titlePanel.add(subtitle);

        header.add(titlePanel, BorderLayout.WEST);

        // MENU TAB
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));

        // MENU KARAKTER
        String[] karakterColumns = {
            "Nama Karakter",
            "Umur",
            "Jenis Kelamin",
            "Peran",
            "Deskripsi"
        };
        CrudPanel karakterPanel = new CrudPanel("Karakter", karakterColumns);

        // MENU LOKASI
        String[] lokasiColumns = {
            "Nama Lokasi",
            "Jenis Lokasi",
            "Wilayah",
            "Deskripsi"
        };
        CrudPanel lokasiPanel = new CrudPanel("Lokasi", lokasiColumns);

        // MENU TIMELINE
        String[] timelineColumns = {
            "Judul Peristiwa",
            "Tanggal",
            "Lokasi",
            "Keterangan"
        };
        CrudPanel timelinePanel = new CrudPanel("Timeline", timelineColumns);

        // MENU RELASI
        String[] relasiColumns = {
            "Karakter Pertama",
            "Karakter Kedua",
            "Jenis Relasi",
            "Keterangan"
        };
        CrudPanel relasiPanel = new CrudPanel("Relasi", relasiColumns);

        // MASUKKAN MENU KE TAB
        tabbedPane.addTab("Data Karakter", karakterPanel);
        tabbedPane.addTab("Data Lokasi", lokasiPanel);
        tabbedPane.addTab("Timeline Cerita", timelinePanel);
        tabbedPane.addTab("Relasi Karakter", relasiPanel);

        // Refresh data & dropdown saat berpindah tab
        tabbedPane.addChangeListener(e -> {
            Component selected = tabbedPane.getSelectedComponent();
            if (selected instanceof CrudPanel) {
                ((CrudPanel) selected).refreshAll();
            }
        });

        // FOOTER
        JLabel footer = new JLabel("Worldbuilding Management System | Java Swing + MySQL");
        footer.setHorizontalAlignment(SwingConstants.CENTER);
        footer.setBorder(BorderFactory.createEmptyBorder(12, 5, 12, 5));
        footer.setFont(new Font("Arial", Font.PLAIN, 12));
        footer.setForeground(Color.DARK_GRAY);

        // TAMPILAN FRAME
        add(header, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        cekKoneksiAwal();
    }

    private void cekKoneksiAwal() {
        try (var conn = DataStore.getConnection()) {
            conn.isValid(2);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Belum bisa terhubung ke MySQL:\n" + e.getMessage() +
                    "\n\nPastikan:\n" +
                    "1. MySQL Server sudah berjalan (port 3306)\n" +
                    "2. Database worldbuilding_db sudah dibuat di MySQL Workbench\n" +
                    "3. DB_USER & DB_PASSWORD di DataStore.java sudah sesuai",
                    "Peringatan Koneksi MySQL",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }
}
