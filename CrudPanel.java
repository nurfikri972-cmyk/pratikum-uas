
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.regex.Pattern;

import javax.swing.BorderFactory;
import javax.swing.JButton;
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

    private String dataKey;
    private String[] columns;

    private JTextField[] fields;
    private JTextField searchField;

    private JTable table;
    private DefaultTableModel model;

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

        fields = new JTextField[columns.length];

        for (int i = 0; i < columns.length; i++) {

            JLabel label = new JLabel(columns[i] + " :");

            fields[i] = new JTextField();

            formPanel.add(label);
            formPanel.add(fields[i]);
        }

        // PANEL TOMBOL
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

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
        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        table.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setBorder(BorderFactory.createTitledBorder(
                "Daftar Data " + dataKey
        ));

        // PENCARIAN
        JPanel searchPanel = new JPanel(new BorderLayout(10, 5));

        searchPanel.setBorder(BorderFactory.createEmptyBorder(
                5, 5, 5, 5
        ));

        searchPanel.add(
                new JLabel("Cari Data : "),
                BorderLayout.WEST
        );

        searchField = new JTextField();

        searchPanel.add(searchField, BorderLayout.CENTER);

        TableRowSorter<DefaultTableModel> sorter =
                new TableRowSorter<>(model);

        table.setRowSorter(sorter);

        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

            private void filter() {

                String keyword = searchField.getText();

                if (keyword.trim().isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(
                            RowFilter.regexFilter(
                                    "(?i)" + Pattern.quote(keyword)
                            )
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

                    for (int i = 0; i < columns.length; i++) {

                        fields[i].setText(
                                model.getValueAt(row, i + 1).toString()
                        );
                    }
                }
            }
        });

        add(topPanel, BorderLayout.NORTH);
        add(searchPanel, BorderLayout.CENTER);
        add(scrollPane, BorderLayout.SOUTH);

        refreshTable();
    }

    // CREATE
    private void tambahData() {

        if (!validasi()) {
            return;
        }

        ArrayList<String> row = new ArrayList<>();

        for (JTextField field : fields) {
            row.add(field.getText().trim());
        }

        DataStore.getRows(dataKey).add(row);

        DataStore.save();

        refreshTable();
        bersihkanForm();

        JOptionPane.showMessageDialog(
                this,
                "Data berhasil ditambahkan!"
        );
    }

    // UPDATE
    private void ubahData() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pilih data yang ingin diubah!"
            );

            return;
        }

        if (!validasi()) {
            return;
        }

        int row = table.convertRowIndexToModel(selectedRow);

        ArrayList<String> newData = new ArrayList<>();

        for (JTextField field : fields) {
            newData.add(field.getText().trim());
        }

        DataStore.getRows(dataKey).set(row, newData);

        DataStore.save();

        refreshTable();
        bersihkanForm();

        JOptionPane.showMessageDialog(
                this,
                "Data berhasil diubah!"
        );
    }

    // DELETE
    private void hapusData() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pilih data yang ingin dihapus!"
            );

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

            DataStore.getRows(dataKey).remove(row);

            DataStore.save();

            refreshTable();
            bersihkanForm();

            JOptionPane.showMessageDialog(
                    this,
                    "Data berhasil dihapus!"
            );
        }
    }

    // VALIDASI FORM
    private boolean validasi() {

        for (JTextField field : fields) {

            if (field.getText().trim().isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Semua kolom wajib diisi!"
                );

                field.requestFocus();

                return false;
            }
        }

        return true;
    }

    // CLEAR FORM
    private void bersihkanForm() {

        for (JTextField field : fields) {
            field.setText("");
        }

        table.clearSelection();
        searchField.setText("");
    }

    // REFRESH TABEL
    private void refreshTable() {

        model.setRowCount(0);

        ArrayList<ArrayList<String>> rows =
                DataStore.getRows(dataKey);

        int nomor = 1;

        for (ArrayList<String> row : rows) {

            Object[] tableData = new Object[columns.length + 1];

            tableData[0] = nomor++;

            for (int i = 0; i < columns.length; i++) {
                tableData[i + 1] = row.get(i);
            }

            model.addRow(tableData);
        }
    }
}
