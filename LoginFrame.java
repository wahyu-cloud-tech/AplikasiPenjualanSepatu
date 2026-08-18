package com.rasimin.sepatu.ui;

import com.rasimin.sepatu.model.User;
import com.rasimin.sepatu.service.AuthService;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final JTextField tfEmail = new JTextField();
    private final JPasswordField pfPassword = new JPasswordField();
    private final JButton btnLogin = new JButton("Masuk");
    private final JButton btnDaftar = new JButton("Daftar");
    private final JButton btnLupa = new JButton("Lupa password?");

    private final AuthService auth = new AuthService();

    public LoginFrame() {
        setTitle("Login Akun - Penjualan Sepatu");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(480, 300);
        setLocationRelativeTo(null);
        buildUI();
        bindEvents();
    }

    private void buildUI() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8,8,8,8);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Login Akun", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; p.add(title, c);

        c.gridwidth = 1;

        c.gridx = 0; c.gridy = 1; p.add(new JLabel("Email"), c);
        c.gridx = 1; p.add(tfEmail, c);

        c.gridx = 0; c.gridy = 2; p.add(new JLabel("Password"), c);
        c.gridx = 1; p.add(pfPassword, c);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.add(btnLogin);
        actions.add(btnDaftar);
        actions.add(btnLupa);

        c.gridx = 0; c.gridy = 3; c.gridwidth = 2;
        p.add(actions, c);

        setContentPane(p);
    }

    private void bindEvents() {
        btnLogin.addActionListener(e -> doLogin());
        pfPassword.addActionListener(e -> doLogin());

        btnDaftar.addActionListener(e -> {
            RegisterDialog d = new RegisterDialog(this);
            d.setVisible(true);
        });

        btnLupa.addActionListener(e -> {
            String email = JOptionPane.showInputDialog(this, "Masukkan email terdaftar:");
            if (email == null || email.isBlank()) return;
            String newPass = JOptionPane.showInputDialog(this, "Password baru:");
            if (newPass == null || newPass.isBlank()) return;

            boolean ok = auth.resetPassword(email.trim(), newPass.trim());
            JOptionPane.showMessageDialog(this, ok ? "Password direset." : "Email tidak ditemukan.");
        });
    }

    private void doLogin() {
        String email = tfEmail.getText().trim();
        String pass  = new String(pfPassword.getPassword()).trim();

        if (email.isBlank() || pass.isBlank()) {
            JOptionPane.showMessageDialog(this, "Email dan password wajib diisi!");
            return;
        }

        User u = auth.login(email, pass);
        if (u == null) {
            JOptionPane.showMessageDialog(this, "Email / password salah.");
            return;
        }

        // Sukses → buka Dashboard
        SwingUtilities.invokeLater(() -> {
            dispose();
            // Buka dashboard aplikasi kamu
            new DashboardFrame().setVisible(true);
        });
    }

    /** Buka dari mana pun ketika logout. */
    public static void open() {
        SessionUi.clear();
        new LoginFrame().setVisible(true);
    }
}
