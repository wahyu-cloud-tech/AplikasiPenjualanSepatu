package com.rasimin.sepatu.ui.product;

import com.rasimin.sepatu.model.Product;
import com.rasimin.sepatu.service.ProductService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class ProductListPanel extends JPanel {

    private final ProductService service = new ProductService();

    private final JTextField tfSearch = new JTextField();
    private final JButton btnCari   = new JButton("Cari");
    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnEdit   = new JButton("Edit");
    private final JButton btnHapus  = new JButton("Hapus");
    private final JButton btnRefresh= new JButton("Refresh");

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Kode","Nama","Kategori","Merek","Warna","Uk","Harga","Stok"}, 0
    ) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    private Consumer<String> statusSink; // opsional: update status bar di Dashboard

    /** Konstruktor default (tanpa status consumer) */
    public ProductListPanel() {
        this(null);
    }

    /** Konstruktor dengan status consumer (untuk DashboardFrame this::setStatus) */
    public ProductListPanel(Consumer<String> statusSink) {
        this.statusSink = statusSink;
        buildUI();
        load(""); // pertama kali: muat semua data
    }

    private void buildUI() {
        setLayout(new BorderLayout(8,8));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        // Header (judul + bar alat)
        JLabel title = new JLabel("Manajemen Produk");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        add(title, BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new BorderLayout(8,8));
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JPanel right= new JPanel(new FlowLayout(FlowLayout.RIGHT,6,0));

        tfSearch.setColumns(24);
        left.add(new JLabel("Cari:"));
        left.add(tfSearch);
        left.add(btnCari);

        right.add(btnTambah);
        right.add(btnEdit);
        right.add(btnHapus);
        right.add(btnRefresh);

        toolbar.add(left, BorderLayout.WEST);
        toolbar.add(right, BorderLayout.EAST);

        add(toolbar, BorderLayout.BEFORE_FIRST_LINE);

        // Tabel
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Events
        btnCari.addActionListener(e -> load(tfSearch.getText().trim()));
        btnRefresh.addActionListener(e -> { tfSearch.setText(""); load(""); });

        btnTambah.addActionListener(e -> onTambah());
        btnEdit.addActionListener(e -> onEdit());
        btnHapus.addActionListener(e -> onHapus());

        // double click edit
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() != -1) onEdit();
            }
        });
    }

    private void setStatus(String msg) {
        if (statusSink != null) statusSink.accept(msg);
    }

    private void load(String q) {
        model.setRowCount(0);
        List<Product> list = service.search(Objects.requireNonNullElse(q, ""));
        for (Product p : list) {
            model.addRow(new Object[]{
                    p.getKode(), p.getNama(), p.getKategori(), p.getMerek(),
                    p.getWarna(), p.getUkuran(), p.getHarga(), p.getStok()
            });
        }
        setStatus("Memuat " + list.size() + " produk" + (q == null || q.isBlank() ? "" : " (filter: "+q+")"));
    }

    private Product getSelected() {
        int r = table.getSelectedRow();
        if (r == -1) return null;
        String kode = model.getValueAt(r, 0).toString();
        return service.findByKode(kode);
    }

    private void onTambah() {
        Window w = SwingUtilities.getWindowAncestor(this);
        ProductFormDialog d = new ProductFormDialog(w, null);
        d.setVisible(true);
        Product result = d.getProduct();
        if (result != null) {
            service.save(result);
            load(tfSearch.getText().trim());
            setStatus("Produk " + result.getKode() + " disimpan.");
        }
    }

    private void onEdit() {
        Product selected = getSelected();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih baris dahulu.");
            return;
        }
        Window w = SwingUtilities.getWindowAncestor(this);
        ProductFormDialog d = new ProductFormDialog(w, selected);
        d.setVisible(true);
        Product result = d.getProduct();
        if (result != null) {
            service.save(result);
            load(tfSearch.getText().trim());
            setStatus("Produk " + result.getKode() + " diperbarui.");
        }
    }

    private void onHapus() {
        Product selected = getSelected();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih baris dahulu.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "Hapus produk: " + selected.getKode() + " ?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            service.delete(selected.getKode());
            load(tfSearch.getText().trim());
            setStatus("Produk " + selected.getKode() + " dihapus.");
        }
    }
}
