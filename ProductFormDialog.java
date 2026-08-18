package com.rasimin.sepatu.ui.product;

import com.rasimin.sepatu.model.Product;

import javax.swing.*;
import java.awt.*;

public class ProductFormDialog extends JDialog {

    private final JTextField tfKode     = new JTextField();
    private final JTextField tfNama     = new JTextField();
    private final JTextField tfKategori = new JTextField();
    private final JTextField tfMerek    = new JTextField();
    private final JTextField tfWarna    = new JTextField();
    private final JSpinner   spUkuran   = new JSpinner(new SpinnerNumberModel(42, 20, 55, 1));
    private final JSpinner   spStok     = new JSpinner(new SpinnerNumberModel(0, 0, 9999, 1));
    private final JTextField tfHarga    = new JTextField();

    private Product result; // di-set saat klik Simpan

    public ProductFormDialog(Window owner, Product existing) {
        super(owner, "Form Produk", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        buildUI();
        if (existing != null) fill(existing);
        pack();
        setLocationRelativeTo(owner);
        setMinimumSize(new Dimension(460, getHeight()));
    }

    private void buildUI() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0;

        addRow(form, c, "Kode", tfKode);
        addRow(form, c, "Nama", tfNama);
        addRow(form, c, "Kategori", tfKategori);
        addRow(form, c, "Merek", tfMerek);
        addRow(form, c, "Warna", tfWarna);
        addRow(form, c, "Ukuran (EU)", spUkuran);
        addRow(form, c, "Harga (Rp)", tfHarga);
        addRow(form, c, "Stok", spStok);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSimpan = new JButton("Simpan");
        JButton btnBatal  = new JButton("Batal");
        buttons.add(btnSimpan);
        buttons.add(btnBatal);

        btnSimpan.addActionListener(e -> onSimpan());
        btnBatal.addActionListener(e -> { result = null; dispose(); });

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);
    }

    private void addRow(JPanel p, GridBagConstraints c, String label, JComponent comp) {
        c.gridx = 0; c.weightx = 0; p.add(new JLabel(label), c);
        c.gridx = 1; c.weightx = 1; p.add(comp, c);
        c.gridy++;
    }

    private void fill(Product p) {
        tfKode.setText(p.getKode());
        tfKode.setEditable(false); // kunci saat edit
        tfNama.setText(p.getNama());
        tfKategori.setText(p.getKategori());
        tfMerek.setText(p.getMerek());
        tfWarna.setText(p.getWarna());
        spUkuran.setValue(p.getUkuran());
        tfHarga.setText(String.valueOf(p.getHarga()));
        spStok.setValue(p.getStok());
    }

    private void onSimpan() {
        // Validasi sederhana
        if (tfKode.getText().isBlank() || tfNama.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Kode dan Nama wajib diisi!");
            return;
        }
        double harga;
        try {
            harga = Double.parseDouble(tfHarga.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Harga tidak valid!");
            return;
        }

        Product p = new Product(
                tfKode.getText().trim(),
                tfNama.getText().trim(),
                tfKategori.getText().trim(),
                tfMerek.getText().trim(),
                tfWarna.getText().trim(),
                (Integer) spUkuran.getValue(),
                harga,
                (Integer) spStok.getValue()
        );
        this.result = p;
        dispose();
    }

    /** Ambil hasil setelah dialog ditutup. null jika batal. */
    public Product getProduct() {
        return result;
    }
}
