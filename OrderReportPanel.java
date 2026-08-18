package com.rasimin.sepatu.ui.order;

import com.rasimin.sepatu.model.Order;
import com.rasimin.sepatu.model.OrderItem;
import com.rasimin.sepatu.service.OrderService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

// ====== import untuk iText & IO ======
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class OrderReportPanel extends JPanel {

    private final OrderService orderService = new OrderService();
    private final Consumer<String> statusConsumer;
    private final Runnable openDashboardCallback;   // <- callback untuk buka dashboard

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;
    private JLabel footer;

    // Constructor lama (kalau belum pakai tombol dashboard dari sini)
    public OrderReportPanel(Consumer<String> statusConsumer) {
        this(statusConsumer, null);
    }

    // Constructor baru: kirim juga callback buka dashboard
    // Dipanggil dari DashboardFrame: new OrderReportPanel(this::setStatus, this::showDashboardPanel)
    public OrderReportPanel(Consumer<String> statusConsumer, Runnable openDashboardCallback) {
        this.statusConsumer = statusConsumer;
        this.openDashboardCallback = openDashboardCallback;

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTableArea(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        initEvents();
        refreshTable();

        setStatus("Laporan.");
    }

    // =================== UI =====================

    private JComponent buildHeader() {
        JPanel p = new JPanel(new BorderLayout());

        JLabel title = new JLabel("Laporan Pesanan");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnEdit = new JButton("Edit");
        JButton btnHapus = new JButton("Hapus");
        JButton btnRefresh = new JButton("Refresh");
        JButton btnExport = new JButton("Export ke PDF");

        left.add(title);
        left.add(btnEdit);
        left.add(btnHapus);
        left.add(btnRefresh);
        left.add(btnExport);

        btnHapus.addActionListener(e -> onDelete());
        btnRefresh.addActionListener(e -> onRefresh());
        btnExport.addActionListener(e -> onExportPdf());

        txtSearch = new JTextField(25);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.add(txtSearch);

        p.add(left, BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);

        return p;
    }

    private JComponent buildTableArea() {
        model = new DefaultTableModel(new Object[]{
                "No", "Nama Produk", "Pembeli", "Jumlah", "Harga", "Tanggal", "Status"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(22);

        return new JScrollPane(table);
    }

    private JComponent buildFooter() {
        // panel utama bawah
        JPanel root = new JPanel(new BorderLayout());

        // Label total di kiri bawah
        footer = new JLabel("Total Jumlah: 0 | Total Harga: Rp0");
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        footerPanel.add(footer);

        // Tombol Dashboard di kanan bawah
        JButton btnDashboard = new JButton("Dashboard");
        btnDashboard.setBackground(Color.YELLOW);
        btnDashboard.setOpaque(true);
        btnDashboard.setBorder(BorderFactory.createLineBorder(Color.BLACK));

        btnDashboard.addActionListener(e -> {
            if (openDashboardCallback != null) {
                openDashboardCallback.run();          // panggil DashboardFrame untuk buka panel dashboard
                setStatus("Kembali ke dashboard.");
            } else {
                // kalau callback belum di-set, kasih info saja
                JOptionPane.showMessageDialog(
                        this,
                        "Fungsi buka Dashboard belum dihubungkan.",
                        "Info",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(btnDashboard);

        root.add(footerPanel, BorderLayout.WEST);
        root.add(btnPanel, BorderLayout.EAST);

        return root;
    }

    private void initEvents() {
        txtSearch.getDocument().addDocumentListener(new SimpleDocumentListener() {
            @Override
            public void update() {
                refreshTable();
            }
        });
    }

    // =================== LOGIC =====================

    private void refreshTable() {
        List<Order> orders = orderService.getAll();
        model.setRowCount(0);

        String keyword = txtSearch.getText() == null ? "" : txtSearch.getText().toLowerCase();

        int totalQty = 0;
        double totalHarga = 0.0;

        for (Order o : orders) {
            String buyer = safeLower(o.getCustomerName());
            String noOrder = o.getId() == null ? "" : o.getId().toString();

            if (o.getItems() == null) continue;

            for (OrderItem item : o.getItems()) {
                String kodeProduk = item.getKodeProduk() == null ? "" : item.getKodeProduk();
                String produkLower = kodeProduk.toLowerCase();

                boolean match = keyword.isEmpty()
                        || noOrder.toLowerCase().contains(keyword)
                        || buyer.contains(keyword)
                        || produkLower.contains(keyword);

                if (!match) continue;

                int qty = item.getQty();
                double harga = item.getHarga();
                double subtotal = qty * harga;   // TOTAL PER TRANSAKSI (qty x harga)

                totalQty += qty;
                totalHarga += subtotal;

                model.addRow(new Object[]{
                        noOrder,
                        kodeProduk,
                        o.getCustomerName(),
                        qty,
                        subtotal,
                        o.getTanggal(),
                        "Selesai"
                });
            }
        }

        footer.setText("Total Jumlah: " + totalQty +
                " | Total Harga: Rp" + String.format("%,.0f", totalHarga));
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris yang akan dihapus.", "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String idStr = String.valueOf(model.getValueAt(row, 0));
        Long orderId = Long.valueOf(idStr);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Yakin hapus pesanan dengan No: " + orderId + " ?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            orderService.deleteById(orderId);
            refreshTable();
            JOptionPane.showMessageDialog(this, "Pesanan berhasil dihapus.");
            setStatus("Pesanan " + orderId + " dihapus.");
        }
    }

    private void onRefresh() {
        refreshTable();
        setStatus("Laporan di-refresh.");
    }

    // =================== EXPORT PDF =====================

    private void onExportPdf() {
        if (table.getRowCount() == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Tidak ada data untuk di-export.",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Laporan Pesanan (PDF)");
        chooser.setSelectedFile(new File("laporan_pesanan.pdf"));

        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        Document document = new Document(PageSize.A4.rotate());
        try {
            PdfWriter.getInstance(document, new FileOutputStream(file));
            document.open();

            Paragraph title = new Paragraph("LAPORAN PESANAN");
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            document.add(new Paragraph(" "));

            int columnCount = table.getColumnCount();
            PdfPTable pdfTable = new PdfPTable(columnCount);
            pdfTable.setWidthPercentage(100);

            for (int col = 0; col < columnCount; col++) {
                PdfPCell headerCell = new PdfPCell(new Phrase(table.getColumnName(col)));
                headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                pdfTable.addCell(headerCell);
            }

            for (int row = 0; row < table.getRowCount(); row++) {
                for (int col = 0; col < columnCount; col++) {
                    Object value = table.getValueAt(row, col);
                    String text = value == null ? "" : value.toString();

                    PdfPCell cell = new PdfPCell(new Phrase(text));
                    cell.setHorizontalAlignment(Element.ALIGN_LEFT);
                    pdfTable.addCell(cell);
                }
            }

            document.add(pdfTable);

            document.add(new Paragraph(" "));

            if (footer != null) {
                Paragraph foot = new Paragraph(footer.getText());
                foot.setAlignment(Element.ALIGN_RIGHT);
                document.add(foot);
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Laporan berhasil disimpan ke:\n" + file.getAbsolutePath(),
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE
            );
            setStatus("Export PDF ke: " + file.getName());

            document.close();

        } catch (DocumentException | IOException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal export PDF: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            setStatus("Gagal export PDF.");
        }
    }

    // =================== UTIL =====================

    private void setStatus(String text) {
        if (statusConsumer != null) {
            statusConsumer.accept(text);
        }
    }

    private String safeLower(String s) {
        return s == null ? "" : s.toLowerCase();
    }

    // ====== helper DocumentListener ringkas ======
    private abstract static class SimpleDocumentListener implements javax.swing.event.DocumentListener {
        public abstract void update();

        @Override
        public void insertUpdate(javax.swing.event.DocumentEvent e) {
            update();
        }

        @Override
        public void removeUpdate(javax.swing.event.DocumentEvent e) {
            update();
        }

        @Override
        public void changedUpdate(javax.swing.event.DocumentEvent e) {
            update();
        }
    }
}
