package com.rasimin.sepatu.ui;

import com.rasimin.sepatu.service.AuthService;

import javax.swing.*;
import java.awt.*;

public class RegisterDialog extends JDialog {

    private final JTextField tfName = new JTextField();
    private final JTextField tfEmail = new JTextField();
    private final JPasswordField pfPass = new JPasswordField();
    private final JButton btnDaftar = new JButton("Daftar");
    private final JButton btnBatal = new JButton("Batal");

    private final AuthService auth = new AuthService();

    public RegisterDialog(Window owner) {
        super(owner, "Daftar Akun", ModalityType.APPLICATION_MODAL);
        setSize(460, 280);
        setLocationRelativeTo(owner);
        buildUI();
        bindEvents();
    }

    private void buildUI() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8,8,8,8);
        c.fill = GridBagConstraints.HORIZONTAL;

        int y=0;
        c.gridx=0; c.gridy=y; p.add(new JLabel("Nama"), c);
        c.gridx=1; c.gridy=y++; p.add(tfName, c);

        c.gridx=0; c.gridy=y; p.add(new JLabel("Email"), c);
        c.gridx=1; c.gridy=y++; p.add(tfEmail, c);

        c.gridx=0; c.gridy=y; p.add(new JLabel("Password"), c);
        c.gridx=1; c.gridy=y++; p.add(pfPass, c);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.add(btnDaftar);
        actions.add(btnBatal);

        c.gridx=0; c.gridy=y++; c.gridwidth=2;
        p.add(actions, c);

        setContentPane(p);
    }

    private void bindEvents() {
        btnBatal.addActionListener(e -> dispose());
        btnDaftar.addActionListener(e -> doRegister());
        pfPass.addActionListener(e -> doRegister());
    }

    private void doRegister() {
        String nama = tfName.getText().trim();
        String email= tfEmail.getText().trim();
        String pass = new String(pfPass.getPassword()).trim();

        if (nama.isBlank() || email.isBlank() || pass.isBlank()) {
            JOptionPane.showMessageDialog(this, "Semua field wajib diisi!");
            return;
        }

        boolean ok = auth.register(nama, email, pass);
        JOptionPane.showMessageDialog(this, ok ? "Pendaftaran berhasil." : "Email sudah terdaftar.");
        if (ok) dispose();
    }
}
