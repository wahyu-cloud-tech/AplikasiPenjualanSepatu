package com.rasimin.sepatu.ui;

import com.rasimin.sepatu.model.Order;
import com.rasimin.sepatu.model.OrderItem;
import com.rasimin.sepatu.service.OrderService;
import com.rasimin.sepatu.ui.order.OrderFormPanel;
import com.rasimin.sepatu.ui.order.OrderReportPanel;
import com.rasimin.sepatu.ui.product.ProductListPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

public class DashboardFrame extends JFrame {

    private static final String CARD_HOME    = "home";
    private static final String CARD_PRODUCT = "product";
    private static final String CARD_ORDER   = "order";
    private static final String CARD_REPORT  = "report";

    private final JPanel centerPanel = new JPanel(new CardLayout());
    private final JLabel statusLabel = new JLabel("Siap.");

    private final OrderService orderService = new OrderService();

    private ChartPanel qtyChartPanel;
    private ChartPanel revenueChartPanel;

    public DashboardFrame() {
        setTitle("PENJUALAN SEPATU - Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 650);
        setLocationRelativeTo(null);

        setJMenuBar(buildMenuBar());
        add(buildSidebar(), BorderLayout.WEST);
        add(buildCenterCards(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        loadDashboardData();
    }

    /* ================= MENU ================= */

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu mAkun = new JMenu("Akun");
        JMenuItem miLogout = new JMenuItem(new AbstractAction("Logout") {
            @Override public void actionPerformed(ActionEvent e) {
                int ok = JOptionPane.showConfirmDialog(
                        DashboardFrame.this,
                        "Yakin logout?",
                        "Konfirmasi",
                        JOptionPane.YES_NO_OPTION
                );
                if (ok == JOptionPane.YES_OPTION) {
                    dispose();
                }
            }
        });
        mAkun.add(miLogout);

        JMenu mHelp = new JMenu("Info");
        JMenuItem miAbout = new JMenuItem(new AbstractAction("Tentang Aplikasi") {
            @Override public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(
                        DashboardFrame.this,
                        "Aplikasi Penjualan Sepatu\n© Rasimin",
                        "Tentang",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        });
        mHelp.add(miAbout);

        bar.add(mAkun);
        bar.add(mHelp);
        return bar;
    }

    /* =============== SIDEBAR =============== */

    private JComponent buildSidebar() {
        JPanel side = new JPanel(new GridBagLayout());
        side.setPreferredSize(new Dimension(190, 0));
        side.setBackground(new Color(230, 57, 70));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = GridBagConstraints.RELATIVE;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(10, 12, 0, 12);

        JLabel title = new JLabel("<html><b>PENJUALAN<br>SEPATU</b></html>", SwingConstants.CENTER);
        title.setForeground(Color.YELLOW);
        side.add(title, c);

        c.insets = new Insets(14, 12, 0, 12);
        side.add(navButton("Dashboard", () -> showCard(CARD_HOME)), c);
        side.add(navButton("Produk",    () -> showCard(CARD_PRODUCT)), c);
        side.add(navButton("Pesanan",   () -> showCard(CARD_ORDER)), c);
        side.add(navButton("Laporan",   () -> showCard(CARD_REPORT)), c);

        c.weighty = 1;
        side.add(Box.createVerticalGlue(), c);

        return side;
    }

    private JButton navButton(String text, Runnable action) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setBackground(new Color(33, 158, 188));
        b.setForeground(Color.WHITE);
        b.addActionListener(e -> action.run());
        return b;
    }

    /* =============== CENTER / CARD =============== */

    private JComponent buildCenterCards() {
        // DASHBOARD
        JPanel home = new JPanel(new BorderLayout());
        home.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel judul = new JLabel("Dashboard");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 22f));
        home.add(judul, BorderLayout.NORTH);

        JPanel charts = new JPanel(new GridLayout(1, 2, 16, 16));

        qtyChartPanel = new ChartPanel("Grafik Qty Penjualan Bulan Ini", "Qty");
        revenueChartPanel = new ChartPanel("Grafik Pendapatan Bulan Ini", "Rp");

        charts.add(qtyChartPanel);
        charts.add(revenueChartPanel);

        home.add(charts, BorderLayout.CENTER);

        // PRODUCT
        JPanel product = new JPanel(new BorderLayout());
        product.add(new ProductListPanel(), BorderLayout.CENTER);

        // ORDER
        JPanel order = new JPanel(new BorderLayout());

        // REPORT
        Consumer<String> statusConsumer = this::setStatus;
        JPanel report = new OrderReportPanel(statusConsumer, () -> showCard(CARD_HOME));

        centerPanel.add(home,   CARD_HOME);
        centerPanel.add(product, CARD_PRODUCT);
        centerPanel.add(order,   CARD_ORDER);
        centerPanel.add(report,  CARD_REPORT);

        showCard(CARD_HOME);
        return centerPanel;
    }

    /* =============== LOAD DATA GRAFIK =============== */

    private void loadDashboardData() {
        List<Order> orders = orderService.getAll();
        LocalDate now = LocalDate.now();
        int days = now.lengthOfMonth();

        double[] qty = new double[days];
        double[] rev = new double[days];

        for (Order o : orders) {
            if (o.getTanggal() == null) continue;
            if (o.getTanggal().getMonthValue() != now.getMonthValue()) continue;

            int idx = o.getTanggal().getDayOfMonth() - 1;

            if (o.getItems() == null) continue;
            for (OrderItem i : o.getItems()) {
                qty[idx] += i.getQty();
                rev[idx] += (i.getQty() * i.getHarga());
            }
        }

        qtyChartPanel.setData(qty);
        revenueChartPanel.setData(rev);
    }

    /* =============== STATUS =============== */

    private JComponent buildStatusBar() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        p.add(statusLabel, BorderLayout.WEST);
        return p;
    }

    private void setStatus(String text) {
        statusLabel.setText(text);
    }

    private void showCard(String name) {
        CardLayout cl = (CardLayout) centerPanel.getLayout();
        
        if (CARD_ORDER.equals(name)) {

            JPanel orderCard = (JPanel) centerPanel.getComponent(2);
            orderCard.removeAll(); 
            orderCard.add(new OrderFormPanel(), BorderLayout.CENTER);
            orderCard.revalidate();
            orderCard.repaint();
        }
        cl.show(centerPanel, name);
        
        if (CARD_HOME.equals(name)) {
            loadDashboardData();
            setStatus("Dashboard dibuka.");
        }
    }

    /* =============== CHART PANEL (FULL) =============== */

    private static class ChartPanel extends JPanel {
        private final String title;
        private final String yLabel;
        private double[] data = new double[0];

        ChartPanel(String title, String yLabel) {
            this.title = title;
            this.yLabel = yLabel;
            setBackground(new Color(250, 240, 225));
            setBorder(BorderFactory.createLineBorder(Color.GRAY));
        }

        void setData(double[] values) {
            this.data = values;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;

            int w = getWidth();
            int h = getHeight();

            int left = 55, right = 20, top = 30, bottom = 50;
            int cw = w - left - right;
            int ch = h - top - bottom;

            g2.setFont(getFont().deriveFont(Font.BOLD, 13f));
            g2.drawString(title, left, 20);

            if (data.length == 0) return;

            double max = 0;
            for (double v : data) if (v > max) max = v;
            if (max == 0) max = 1;

            // Grid + Y scale
            for (int i = 0; i <= 5; i++) {
                int y = top + i * ch / 5;
                g2.setColor(Color.LIGHT_GRAY);
                g2.drawLine(left, y, left + cw, y);

                double val = max - (max * i / 5);
                g2.setColor(Color.GRAY);
                g2.drawString(String.format("%.0f", val), 5, y + 4);
            }

            // Y label
            g2.setColor(Color.BLACK);
            g2.rotate(-Math.PI/2);
            g2.drawString(yLabel, -h/2, 15);
            g2.rotate(Math.PI/2);

            // Bars + X scale
            int n = data.length;
            int gap = 4;
            int bw = Math.max(2, (cw - (n + 1) * gap) / n);

            g2.setColor(new Color(255, 179, 0));
            for (int i = 0; i < n; i++) {
                int bh = (int) (data[i] / max * ch);
                int x = left + gap + i * (bw + gap);
                int y = top + ch - bh;
                g2.fillRect(x, y, bw, bh);

                if (i % 2 == 0) {
                    g2.setColor(Color.GRAY);
                    g2.drawString(String.valueOf(i + 1), x, top + ch + 15);
                    g2.setColor(new Color(255, 179, 0));
                }
            }

            // X label
            String xl = "Tanggal";
            int tw = g2.getFontMetrics().stringWidth(xl);
            g2.setColor(Color.BLACK);
            g2.drawString(xl, left + (cw - tw) / 2, h - 5);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DashboardFrame().setVisible(true));
    }
}
