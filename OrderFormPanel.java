package com.rasimin.sepatu.ui.order;

import com.rasimin.sepatu.model.Order;
import com.rasimin.sepatu.model.OrderItem;
import com.rasimin.sepatu.model.Product;
import com.rasimin.sepatu.service.OrderService;
import com.rasimin.sepatu.service.ProductService;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrderFormPanel extends JPanel {

    private final JComboBox<Product> cbProduk = new JComboBox<>();
    private final JTextField tfHarga = new JTextField();
    private final JTextField tfQty   = new JTextField("1");
    private final JTextField tfTotal = new JTextField();
    private final JComboBox<String> cbPengirim = new JComboBox<>(new String[]{"Reguler","Kilat","Same Day"});
    private final JTextArea taAlamat = new JTextArea(3, 20);
    private final JTextField tfTanggal = new JTextField();

    private final JTextField tfNama  = new JTextField();
    private final JTextField tfEmail = new JTextField();

    private final JButton btnPesan   = new JButton("Pesan");
    private final JButton btnBatal   = new JButton("Batal");
    private final JButton btnBantuan = new JButton("BANTUAN");

    private final ProductService productService = new ProductService();
    private final OrderService orderService     = new OrderService();

    private final NumberFormat idr = NumberFormat.getCurrencyInstance(new Locale("id","ID"));
    private final DateTimeFormatter ISO = DateTimeFormatter.ISO_DATE;

    public OrderFormPanel() {
        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildForm(),   BorderLayout.CENTER);
        add(buildActions(),BorderLayout.SOUTH);

        loadProducts();
        bindEvents();
        initDefaults();
    }

    private JComponent buildHeader() {
        JLabel title = new JLabel("Form Pemesanan Produk");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(title);
        return p;
    }

    private JComponent buildForm() {
        JPanel grid = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        int y=0;

        // Data pembeli
        JPanel pembeli = new JPanel(new GridBagLayout());
        pembeli.setBorder(new TitledBorder("Data Pemesan"));
        GridBagConstraints c2 = new GridBagConstraints();
        c2.insets = new Insets(4,4,4,4);
        c2.fill = GridBagConstraints.HORIZONTAL;
        c2.weightx = 1;

        c2.gridx=0; c2.gridy=0; pembeli.add(new JLabel("Nama"), c2);
        c2.gridx=1; pembeli.add(tfNama, c2);
        c2.gridx=0; c2.gridy=1; pembeli.add(new JLabel("Email"), c2);
        c2.gridx=1; pembeli.add(tfEmail, c2);

        c.gridx=0; c.gridy=y++; c.gridwidth=2; grid.add(pembeli, c); c.gridwidth=1;

        // Produk
        c.gridx=0; c.gridy=y; grid.add(new JLabel("Produk"), c);
        c.gridx=1; grid.add(cbProduk, c); y++;

        c.gridx=0; c.gridy=y; grid.add(new JLabel("Harga"), c);
        tfHarga.setEditable(false);
        c.gridx=1; grid.add(tfHarga, c); y++;

        c.gridx=0; c.gridy=y; grid.add(new JLabel("Jumlah"), c);
        c.gridx=1; grid.add(tfQty, c); y++;

        c.gridx=0; c.gridy=y; grid.add(new JLabel("Total Harga"), c);
        tfTotal.setEditable(false);
        c.gridx=1; grid.add(tfTotal, c); y++;

        c.gridx=0; c.gridy=y; grid.add(new JLabel("Jenis Pengirim"), c);
        c.gridx=1; grid.add(cbPengirim, c); y++;

        c.gridx=0; c.gridy=y; grid.add(new JLabel("Alamat Pengiriman"), c);
        JScrollPane sp = new JScrollPane(taAlamat);
        c.gridx=1; grid.add(sp, c); y++;

        c.gridx=0; c.gridy=y; grid.add(new JLabel("Tanggal Order"), c);
        c.gridx=1; grid.add(tfTanggal, c); y++;

        return grid;
    }

    private JComponent buildActions() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));
        btnPesan.setMnemonic('P');
        btnBatal.setMnemonic('B');
        btnBantuan.setMnemonic('A');
        p.add(btnPesan);
        p.add(btnBatal);
        p.add(btnBantuan);
        return p;
    }

    private void bindEvents() {
        // tampilkan nama produk + merek di dropdown
        cbProduk.setRenderer(new DefaultListCellRenderer(){
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Product p) setText(p.getNama()+" • "+p.getMerek()+" • "+idr.format(p.getHarga()));
                return this;
            }
        });

        cbProduk.addActionListener(e -> syncHargaDanTotal());
        tfQty.getDocument().addDocumentListener(new SimpleDocListener(this::syncHargaDanTotal));

        btnBantuan.addActionListener(e -> showHelp());
        btnBatal.addActionListener(e -> clearForm());
        btnPesan.addActionListener(e -> doPlaceOrder());
    }

    private void initDefaults() {
        tfTanggal.setText(LocalDate.now().format(ISO));
        tfQty.setText("1");
        syncHargaDanTotal();
    }

    private void loadProducts() {
        try {
            cbProduk.removeAllItems();
            for (Product p : productService.search("")) cbProduk.addItem(p);
            if (cbProduk.getItemCount() > 0) cbProduk.setSelectedIndex(0);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal memuat produk.");
        }
    }

    private Product getSelectedProduct() { return (Product) cbProduk.getSelectedItem(); }

    private int getQty() {
        try {
            String t = tfQty.getText().trim();
            if (t.isEmpty()) return 0;
            int q = Integer.parseInt(t);
            return Math.max(q, 0);
        } catch (Exception e) { return 0; }
    }

    private void syncHargaDanTotal() {
        Product p = getSelectedProduct();
        int qty = getQty();
        if (p == null || qty <= 0) {
            tfHarga.setText("");
            tfTotal.setText("");
            return;
        }
        double harga = p.getHarga();
        double total = harga * qty;
        tfHarga.setText(idr.format(harga));
        tfTotal.setText(idr.format(total));
    }

    private void clearForm() {
        tfNama.setText("");
        tfEmail.setText("");
        taAlamat.setText("");
        tfQty.setText("1");
        tfTanggal.setText(LocalDate.now().format(ISO));
        cbPengirim.setSelectedIndex(0);
        if (cbProduk.getItemCount() > 0) cbProduk.setSelectedIndex(0);
        syncHargaDanTotal();
    }

    private void showHelp() {
        JOptionPane.showMessageDialog(this,
            """
            Cara Pemesanan:
            1) Pilih produk, isi jumlah (Qty).
            2) Isi Nama, Email, dan Alamat pengiriman.
            3) Klik 'Pesan' untuk menyimpan order.

            Catatan:
            - 'Jenis Pengirim' hanya informasi (belum disimpan ke DB).
            - Email disarankan format valid (contoh: nama@mail.com).
            """,
            "Bantuan Pemesanan", JOptionPane.INFORMATION_MESSAGE
        );
    }

    private boolean isEmailValid(String email){
        return email != null && email.matches("^[\\w._%+-]+@[\\w.-]+\\.[A-Za-z]{2,}$");
    }

    private void doPlaceOrder() {
        Product p = getSelectedProduct();
        if (p == null) { JOptionPane.showMessageDialog(this, "Pilih produk."); return; }
        int qty = getQty();
        if (qty <= 0) { JOptionPane.showMessageDialog(this, "Jumlah minimal 1."); return; }
        if (tfNama.getText().isBlank() || tfEmail.getText().isBlank() || taAlamat.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Nama, Email, dan Alamat wajib diisi."); return;
        }
        if (!isEmailValid(tfEmail.getText().trim())) {
            JOptionPane.showMessageDialog(this, "Format email tidak valid."); return;
        }

        try {
            Order order = new Order();
            order.setCustomerName(tfNama.getText().trim());
            order.setEmail(tfEmail.getText().trim());
            order.setAlamat(taAlamat.getText().trim());
            order.setTanggal(LocalDate.parse(tfTanggal.getText().trim(), ISO));

            List<OrderItem> items = new ArrayList<>();
            OrderItem it = new OrderItem();
            it.setKodeProduk(p.getKode());
            it.setQty(qty);
            it.setHarga(p.getHarga());
            items.add(it);

            Long orderId = orderService.placeOrder(order, items);
            JOptionPane.showMessageDialog(this, "Order tersimpan. ID = " + orderId);
            
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal menyimpan order: " + ex.getMessage());
        }
    }

    // listener kecil untuk textfield
    private static class SimpleDocListener implements DocumentListener {
        private final Runnable r;
        SimpleDocListener(Runnable r){ this.r = r; }
        public void insertUpdate(DocumentEvent e){ r.run(); }
        public void removeUpdate(DocumentEvent e){ r.run(); }
        @Override
        public void changedUpdate(DocumentEvent e){ r.run(); }
    }
}
