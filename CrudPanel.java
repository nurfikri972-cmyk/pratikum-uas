import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class CrudPanel extends JPanel {

    private final String dataKey;
    private final String[] columns;

    private final Component[] inputComponents;
    private final JTextField searchField;

    private final JTable table;
    private final DefaultTableModel model;
    private List<DataStore.RowData> currentRows = new ArrayList<>();

    public CrudPanel(String dataKey, String[] columns) {
        this.dataKey = dataKey;
        this.columns = columns;

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 247, 250));

        // PANEL FORM
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder(
                "Form Data " + dataKey
        ));
        formPanel.setBackground(Color.WHITE);

        inputComponents = new Component[columns.length];

        for (int i = 0; i < columns.length; i++) {
            JLabel label = new JLabel(columns[i] + " :");
            Component input = createInputComponent(i);
            inputComponents[i] = input;

            formPanel.add(label);
            formPanel.add(input);
        }

        // PANEL TOMBOL
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton tambahButton = new JButton("Tambah");
        JButton ubahButton = new JButton("Ubah");
        JButton hapusButton = new JButton("Hapus");
        JButton bersihButton = new JButton("Bersihkan");

        tambahButton.addActionListener(e -> tambahData());
        ubahButton.addActionListener(e -> ubahData());
        hapusButton.addActionListener(e -> hapusData());
        bersihButton.addActionListener(e -> bersihkanForm());

        buttonPanel.add(tambahButton);
        buttonPanel.add(ubahButton);
        buttonPanel.add(hapusButton);
        buttonPanel.add(bersihButton);

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        // TABEL DATA
        String[] tableColumns = new String[columns.length + 1];
        tableColumns[0] = "No";
        for (int i = 0; i < columns.length; i++) {
            tableColumns[i + 1] = columns[i];
        }

        model = new DefaultTableModel(tableColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                "Daftar Data " + dataKey
        ));

        // PENCARIAN
        JPanel searchPanel = new JPanel(new BorderLayout(10, 5));
        searchPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        searchPanel.add(new JLabel("Cari Data : "), BorderLayout.WEST);

        searchField = new JTextField();
        searchPanel.add(searchField, BorderLayout.CENTER);

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            private void filter() {
                String keyword = searchField.getText();
                if (keyword.trim().isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(
                            RowFilter.regexFilter("(?i)" + Pattern.quote(keyword))
                    );
                }
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                filter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filter();
            }
        });

        // PILIH DATA PADA TABEL
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow != -1) {
                    int row = table.convertRowIndexToModel(selectedRow);
                    populateFormFromRow(currentRows.get(row));
                }
            }
        });

        add(topPanel, BorderLayout.NORTH);
        add(searchPanel, BorderLayout.CENTER);
        add(scrollPane, BorderLayout.SOUTH);

        refreshAll(false);
    }

    private Component createInputComponent(int colIndex) {
        if ("Timeline".equals(dataKey) && colIndex == 2) {
            return new JComboBox<DataStore.ComboItem>();
        }
        if ("Relasi".equals(dataKey) && (colIndex == 0 || colIndex == 1)) {
            return new JComboBox<DataStore.ComboItem>();
        }
        return new JTextField();
    }

    @SuppressWarnings("unchecked")
    private void populateFormFromRow(DataStore.RowData rowData) {
        int fkIndex = 0;
        for (int i = 0; i < columns.length; i++) {
            Component comp = inputComponents[i];
            if (comp instanceof JTextField) {
                ((JTextField) comp).setText(rowData.displayValues.get(i));
            } else if (comp instanceof JComboBox) {
                JComboBox<DataStore.ComboItem> combo = (JComboBox<DataStore.ComboItem>) comp;
                int targetId = rowData.foreignKeys.get(fkIndex++);
                selectComboById(combo, targetId);
            }
        }
    }

    private void selectComboById(JComboBox<DataStore.ComboItem> combo, int targetId) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            DataStore.ComboItem item = combo.getItemAt(i);
            if (item.id == targetId) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        if (combo.getItemCount() > 0) {
            combo.setSelectedIndex(0);
        }
    }

    public void refreshAll() {
        refreshAll(true);
    }

    private void refreshAll(boolean showErrorDialog) {
        try {
            refreshComboBoxes();
            refreshTable();
        } catch (SQLException e) {
            if (showErrorDialog) {
                showDbError("Gagal memuat data dari MySQL", e);
            } else {
                System.err.println("Koneksi database gagal saat inisialisasi (" + dataKey + "): " + e.getMessage());
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void refreshComboBoxes() throws SQLException {
        if ("Timeline".equals(dataKey)) {
            JComboBox<DataStore.ComboItem> lokasiCombo =
                    (JComboBox<DataStore.ComboItem>) inputComponents[2];
            reloadCombo(lokasiCombo, DataStore.getComboItems("Lokasi", true));
        } else if ("Relasi".equals(dataKey)) {
            List<DataStore.ComboItem> karakters = DataStore.getComboItems("Karakter", false);
            reloadCombo((JComboBox<DataStore.ComboItem>) inputComponents[0], karakters);
            reloadCombo((JComboBox<DataStore.ComboItem>) inputComponents[1], karakters);
        }
    }

    private void reloadCombo(JComboBox<DataStore.ComboItem> combo, List<DataStore.ComboItem> items) {
        DataStore.ComboItem selected = (DataStore.ComboItem) combo.getSelectedItem();
        int prevId = selected != null ? selected.id : -1;

        combo.removeAllItems();
        for (DataStore.ComboItem item : items) {
            combo.addItem(item);
        }
        if (prevId != -1) {
            selectComboById(combo, prevId);
        }
    }

    // CREATE
    private void tambahData() {
        List<String> values = new ArrayList<>();
        List<Integer> fkIds = new ArrayList<>();
        if (!collectAndValidate(values, fkIds)) {
            return;
        }

        try {
            DataStore.insertRow(dataKey, values, fkIds);
            refreshTable();
            bersihkanForm();
            JOptionPane.showMessageDialog(this, "Data berhasil ditambahkan ke MySQL!");
        } catch (SQLException e) {
            showDbError("Gagal menambahkan data", e);
        }
    }

    // UPDATE
    private void ubahData() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang ingin diubah!");
            return;
        }

        List<String> values = new ArrayList<>();
        List<Integer> fkIds = new ArrayList<>();
        if (!collectAndValidate(values, fkIds)) {
            return;
        }

        int row = table.convertRowIndexToModel(selectedRow);
        int id = currentRows.get(row).id;

        try {
            DataStore.updateRow(dataKey, id, values, fkIds);
            refreshTable();
            bersihkanForm();
            JOptionPane.showMessageDialog(this, "Data berhasil diubah di MySQL!");
        } catch (SQLException e) {
            showDbError("Gagal mengubah data", e);
        }
    }

    // DELETE
    private void hapusData() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang ingin dihapus!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin menghapus data ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            int row = table.convertRowIndexToModel(selectedRow);
            int id = currentRows.get(row).id;

            try {
                DataStore.deleteRow(dataKey, id);
                refreshTable();
                bersihkanForm();
                JOptionPane.showMessageDialog(this, "Data berhasil dihapus dari MySQL!");
            } catch (SQLException e) {
                showDbError("Gagal menghapus data", e);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private boolean collectAndValidate(List<String> values, List<Integer> fkIds) {
        for (int i = 0; i < columns.length; i++) {
            Component comp = inputComponents[i];
            if (comp instanceof JTextField) {
                JTextField tf = (JTextField) comp;
                String text = tf.getText().trim();
                if (text.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Kolom '" + columns[i] + "' wajib diisi!");
                    tf.requestFocus();
                    return false;
                }
                if ("Karakter".equals(dataKey) && i == 1) {
                    try {
                        Integer.parseInt(text);
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "Kolom 'Umur' harus berupa angka!");
                        tf.requestFocus();
                        return false;
                    }
                }
                values.add(text);
            } else if (comp instanceof JComboBox) {
                JComboBox<DataStore.ComboItem> combo = (JComboBox<DataStore.ComboItem>) comp;
                DataStore.ComboItem selected = (DataStore.ComboItem) combo.getSelectedItem();
                if (selected == null) {
                    JOptionPane.showMessageDialog(this, "Pilihan '" + columns[i] + "' masih kosong!");
                    return false;
                }
                if ("Relasi".equals(dataKey) && selected.id <= 0) {
                    JOptionPane.showMessageDialog(this, "Silakan pilih '" + columns[i] + "'!");
                    return false;
                }
                fkIds.add(selected.id);
            }
        }
        return true;
    }

    // CLEAR FORM
    @SuppressWarnings("unchecked")
    private void bersihkanForm() {
        for (Component comp : inputComponents) {
            if (comp instanceof JTextField) {
                ((JTextField) comp).setText("");
            } else if (comp instanceof JComboBox) {
                JComboBox<DataStore.ComboItem> combo = (JComboBox<DataStore.ComboItem>) comp;
                if (combo.getItemCount() > 0) {
                    combo.setSelectedIndex(0);
                }
            }
        }
        table.clearSelection();
        searchField.setText("");
    }

    // REFRESH TABEL
    private void refreshTable() throws SQLException {
        model.setRowCount(0);
        currentRows = DataStore.getRows(dataKey);

        int nomor = 1;
        for (DataStore.RowData row : currentRows) {
            Object[] tableData = new Object[columns.length + 1];
            tableData[0] = nomor++;
            for (int i = 0; i < columns.length; i++) {
                tableData[i + 1] = row.displayValues.get(i);
            }
            model.addRow(tableData);
        }
    }

    private void showDbError(String title, SQLException e) {
        JOptionPane.showMessageDialog(
                this,
                title + ":\n" + e.getMessage() +
                "\n\nPastikan MySQL Server berjalan, database 'worldbuilding_db' sudah dibuat, " +
                "dan DB_USER/DB_PASSWORD di DataStore.java sudah benar.",
                "Error Database",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
