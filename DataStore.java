import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.DriverPropertyInfo;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.logging.Logger;

public class DataStore {

    // Sesuaikan URL, USER, dan PASSWORD dengan konfigurasi MySQL Workbench Anda
    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/worldbuilding_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    private static boolean driverLoaded = false;

    public static synchronized Connection getConnection() throws SQLException {
        if (!driverLoaded) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                driverLoaded = true;
            } catch (ClassNotFoundException e) {
                loadDriverFromLib();
            }
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    private static void loadDriverFromLib() throws SQLException {
        File jarFile = findConnectorJar();
        if (jarFile == null) {
            throw new SQLException(
                    "Driver MySQL (mysql-connector-j) tidak ditemukan di classpath maupun folder lib/."
            );
        }
        try {
            URLClassLoader loader = new URLClassLoader(
                    new URL[] { jarFile.toURI().toURL() },
                    DataStore.class.getClassLoader()
            );
            Driver driver = (Driver) Class.forName("com.mysql.cj.jdbc.Driver", true, loader)
                    .getDeclaredConstructor()
                    .newInstance();
            DriverManager.registerDriver(new DriverShim(driver));
            driverLoaded = true;
        } catch (Exception ex) {
            throw new SQLException(
                    "Gagal memuat driver MySQL dari " + jarFile.getPath() + ": " + ex.getMessage(),
                    ex
            );
        }
    }

    private static File findConnectorJar() {
        File[] searchDirs = { new File("lib"), new File(".") };
        for (File dir : searchDirs) {
            File[] files = dir.listFiles((d, name) ->
                    name.toLowerCase().contains("mysql-connector") && name.toLowerCase().endsWith(".jar"));
            if (files != null && files.length > 0) {
                return files[0];
            }
        }
        return null;
    }

    private static class DriverShim implements Driver {
        private final Driver driver;

        DriverShim(Driver driver) {
            this.driver = driver;
        }

        @Override
        public boolean acceptsURL(String url) throws SQLException {
            return driver.acceptsURL(url);
        }

        @Override
        public Connection connect(String url, Properties info) throws SQLException {
            return driver.connect(url, info);
        }

        @Override
        public int getMajorVersion() {
            return driver.getMajorVersion();
        }

        @Override
        public int getMinorVersion() {
            return driver.getMinorVersion();
        }

        @Override
        public DriverPropertyInfo[] getPropertyInfo(String url, Properties info) throws SQLException {
            return driver.getPropertyInfo(url, info);
        }

        @Override
        public boolean jdbcCompliant() {
            return driver.jdbcCompliant();
        }

        @Override
        public Logger getParentLogger() throws SQLFeatureNotSupportedException {
            return driver.getParentLogger();
        }
    }

    public static class RowData {
        public final int id;
        public final List<String> displayValues;
        public final List<Integer> foreignKeys;

        public RowData(int id, List<String> displayValues, List<Integer> foreignKeys) {
            this.id = id;
            this.displayValues = displayValues;
            this.foreignKeys = foreignKeys;
        }
    }

    public static class ComboItem {
        public final int id;
        public final String label;

        public ComboItem(int id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public static List<RowData> getRows(String key) throws SQLException {
        List<RowData> rows = new ArrayList<>();
        String sql = buildSelectQuery(key);

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                rows.add(mapRow(key, rs));
            }
        }
        return rows;
    }

    public static List<ComboItem> getComboItems(String table, boolean allowNull) throws SQLException {
        List<ComboItem> items = new ArrayList<>();
        if (allowNull) {
            items.add(new ComboItem(0, "(Tidak ada)"));
        }

        String sql;
        switch (table) {
            case "Lokasi":
                sql = "SELECT id_lokasi AS id, nama_lokasi AS label FROM lokasi ORDER BY nama_lokasi";
                break;
            case "Karakter":
                sql = "SELECT id_karakter AS id, nama_karakter AS label FROM karakter ORDER BY nama_karakter";
                break;
            default:
                return items;
        }

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                items.add(new ComboItem(rs.getInt("id"), rs.getString("label")));
            }
        }
        return items;
    }

    public static void insertRow(String key, List<String> values, List<Integer> fkIds) throws SQLException {
        try (Connection conn = getConnection()) {
            switch (key) {
                case "Karakter": {
                    String sql = "INSERT INTO karakter (nama_karakter, umur, jenis_kelamin, peran, deskripsi) VALUES (?, ?, ?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, values.get(0));
                        ps.setInt(2, Integer.parseInt(values.get(1)));
                        ps.setString(3, values.get(2));
                        ps.setString(4, values.get(3));
                        ps.setString(5, values.get(4));
                        ps.executeUpdate();
                    }
                    break;
                }
                case "Lokasi": {
                    String sql = "INSERT INTO lokasi (nama_lokasi, jenis_lokasi, wilayah, deskripsi) VALUES (?, ?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, values.get(0));
                        ps.setString(2, values.get(1));
                        ps.setString(3, values.get(2));
                        ps.setString(4, values.get(3));
                        ps.executeUpdate();
                    }
                    break;
                }
                case "Timeline": {
                    String sql = "INSERT INTO timeline (judul_peristiwa, tanggal, id_lokasi, keterangan) VALUES (?, ?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, values.get(0));
                        ps.setString(2, values.get(1));
                        setNullableInt(ps, 3, fkIds.get(0));
                        ps.setString(4, values.get(2));
                        ps.executeUpdate();
                    }
                    break;
                }
                case "Relasi": {
                    String sql = "INSERT INTO relasi (id_karakter_1, id_karakter_2, jenis_relasi, keterangan) VALUES (?, ?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setInt(1, fkIds.get(0));
                        ps.setInt(2, fkIds.get(1));
                        ps.setString(3, values.get(0));
                        ps.setString(4, values.get(1));
                        ps.executeUpdate();
                    }
                    break;
                }
                default:
                    throw new IllegalArgumentException("Tabel tidak dikenal: " + key);
            }
        }
    }

    public static void updateRow(String key, int id, List<String> values, List<Integer> fkIds) throws SQLException {
        try (Connection conn = getConnection()) {
            switch (key) {
                case "Karakter": {
                    String sql = "UPDATE karakter SET nama_karakter=?, umur=?, jenis_kelamin=?, peran=?, deskripsi=? WHERE id_karakter=?";
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, values.get(0));
                        ps.setInt(2, Integer.parseInt(values.get(1)));
                        ps.setString(3, values.get(2));
                        ps.setString(4, values.get(3));
                        ps.setString(5, values.get(4));
                        ps.setInt(6, id);
                        ps.executeUpdate();
                    }
                    break;
                }
                case "Lokasi": {
                    String sql = "UPDATE lokasi SET nama_lokasi=?, jenis_lokasi=?, wilayah=?, deskripsi=? WHERE id_lokasi=?";
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, values.get(0));
                        ps.setString(2, values.get(1));
                        ps.setString(3, values.get(2));
                        ps.setString(4, values.get(3));
                        ps.setInt(5, id);
                        ps.executeUpdate();
                    }
                    break;
                }
                case "Timeline": {
                    String sql = "UPDATE timeline SET judul_peristiwa=?, tanggal=?, id_lokasi=?, keterangan=? WHERE id_timeline=?";
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, values.get(0));
                        ps.setString(2, values.get(1));
                        setNullableInt(ps, 3, fkIds.get(0));
                        ps.setString(4, values.get(2));
                        ps.setInt(5, id);
                        ps.executeUpdate();
                    }
                    break;
                }
                case "Relasi": {
                    String sql = "UPDATE relasi SET id_karakter_1=?, id_karakter_2=?, jenis_relasi=?, keterangan=? WHERE id_relasi=?";
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setInt(1, fkIds.get(0));
                        ps.setInt(2, fkIds.get(1));
                        ps.setString(3, values.get(0));
                        ps.setString(4, values.get(1));
                        ps.setInt(5, id);
                        ps.executeUpdate();
                    }
                    break;
                }
                default:
                    throw new IllegalArgumentException("Tabel tidak dikenal: " + key);
            }
        }
    }

    public static void deleteRow(String key, int id) throws SQLException {
        String sql;
        switch (key) {
            case "Karakter":
                sql = "DELETE FROM karakter WHERE id_karakter=?";
                break;
            case "Lokasi":
                sql = "DELETE FROM lokasi WHERE id_lokasi=?";
                break;
            case "Timeline":
                sql = "DELETE FROM timeline WHERE id_timeline=?";
                break;
            case "Relasi":
                sql = "DELETE FROM relasi WHERE id_relasi=?";
                break;
            default:
                throw new IllegalArgumentException("Tabel tidak dikenal: " + key);
        }

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private static String buildSelectQuery(String key) {
        switch (key) {
            case "Karakter":
                return "SELECT id_karakter, nama_karakter, umur, jenis_kelamin, peran, deskripsi FROM karakter ORDER BY id_karakter";
            case "Lokasi":
                return "SELECT id_lokasi, nama_lokasi, jenis_lokasi, wilayah, deskripsi FROM lokasi ORDER BY id_lokasi";
            case "Timeline":
                return "SELECT t.id_timeline, t.judul_peristiwa, t.tanggal, t.id_lokasi, COALESCE(l.nama_lokasi, '-') AS nama_lokasi, t.keterangan " +
                       "FROM timeline t LEFT JOIN lokasi l ON t.id_lokasi = l.id_lokasi ORDER BY t.id_timeline";
            case "Relasi":
                return "SELECT r.id_relasi, r.id_karakter_1, k1.nama_karakter AS nama_1, r.id_karakter_2, k2.nama_karakter AS nama_2, r.jenis_relasi, r.keterangan " +
                       "FROM relasi r " +
                       "JOIN karakter k1 ON r.id_karakter_1 = k1.id_karakter " +
                       "JOIN karakter k2 ON r.id_karakter_2 = k2.id_karakter " +
                       "ORDER BY r.id_relasi";
            default:
                throw new IllegalArgumentException("Tabel tidak dikenal: " + key);
        }
    }

    private static RowData mapRow(String key, ResultSet rs) throws SQLException {
        List<String> display = new ArrayList<>();
        List<Integer> fks = new ArrayList<>();

        switch (key) {
            case "Karakter":
                display.add(safeStr(rs.getString("nama_karakter")));
                display.add(String.valueOf(rs.getInt("umur")));
                display.add(safeStr(rs.getString("jenis_kelamin")));
                display.add(safeStr(rs.getString("peran")));
                display.add(safeStr(rs.getString("deskripsi")));
                return new RowData(rs.getInt("id_karakter"), display, fks);

            case "Lokasi":
                display.add(safeStr(rs.getString("nama_lokasi")));
                display.add(safeStr(rs.getString("jenis_lokasi")));
                display.add(safeStr(rs.getString("wilayah")));
                display.add(safeStr(rs.getString("deskripsi")));
                return new RowData(rs.getInt("id_lokasi"), display, fks);

            case "Timeline":
                display.add(safeStr(rs.getString("judul_peristiwa")));
                display.add(safeStr(rs.getString("tanggal")));
                display.add(safeStr(rs.getString("nama_lokasi")));
                display.add(safeStr(rs.getString("keterangan")));
                int idLokasi = rs.getInt("id_lokasi");
                if (rs.wasNull()) {
                    idLokasi = 0;
                }
                fks.add(idLokasi);
                return new RowData(rs.getInt("id_timeline"), display, fks);

            case "Relasi":
                display.add(safeStr(rs.getString("nama_1")));
                display.add(safeStr(rs.getString("nama_2")));
                display.add(safeStr(rs.getString("jenis_relasi")));
                display.add(safeStr(rs.getString("keterangan")));
                fks.add(rs.getInt("id_karakter_1"));
                fks.add(rs.getInt("id_karakter_2"));
                return new RowData(rs.getInt("id_relasi"), display, fks);

            default:
                throw new IllegalArgumentException("Tabel tidak dikenal: " + key);
        }
    }

    private static void setNullableInt(PreparedStatement ps, int index, int value) throws SQLException {
        if (value <= 0) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, value);
        }
    }

    private static String safeStr(String s) {
        return s == null ? "" : s;
    }
}
