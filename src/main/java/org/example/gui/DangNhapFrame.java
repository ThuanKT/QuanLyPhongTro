package org.example.gui;

import org.example.Main;
import org.example.dao.PhongTroDAO;
import org.example.model.TaiKhoan;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class DangNhapFrame extends JFrame {
    public DangNhapFrame() {
        setTitle("Đăng nhập - Quản lý Ký túc xá");
        setSize(430, 320);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(18, 26, 20, 26));

        JLabel lblTitle = new JLabel("HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitle.setForeground(new Color(20, 24, 31));
        root.add(lblTitle, BorderLayout.NORTH);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);

        JLabel lblTaiKhoan = new JLabel("Tên đăng nhập");
        lblTaiKhoan.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTaiKhoan.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField txtTaiKhoan = new JTextField();
        txtTaiKhoan.setFont(new Font("SansSerif", Font.PLAIN, 14));
        txtTaiKhoan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        txtTaiKhoan.setPreferredSize(new Dimension(0, 34));
        txtTaiKhoan.setBorder(BorderFactory.createLineBorder(new Color(180, 185, 192)));
        txtTaiKhoan.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblMatKhau = new JLabel("Mật khẩu");
        lblMatKhau.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblMatKhau.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPasswordField txtMatKhau = new JPasswordField();
        txtMatKhau.setFont(new Font("SansSerif", Font.PLAIN, 14));
        txtMatKhau.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        txtMatKhau.setPreferredSize(new Dimension(0, 34));
        txtMatKhau.setBorder(BorderFactory.createLineBorder(new Color(180, 185, 192)));
        txtMatKhau.setAlignmentX(Component.LEFT_ALIGNMENT);

        char defaultEchoChar = txtMatKhau.getEchoChar();
        JCheckBox chkHienMatKhau = new JCheckBox("Hiện mật khẩu");
        chkHienMatKhau.setFont(new Font("SansSerif", Font.PLAIN, 13));
        chkHienMatKhau.setBackground(Color.WHITE);
        chkHienMatKhau.setForeground(new Color(90, 96, 106));
        chkHienMatKhau.setFocusPainted(false);
        chkHienMatKhau.setAlignmentX(Component.LEFT_ALIGNMENT);
        chkHienMatKhau.addActionListener(e ->
                txtMatKhau.setEchoChar(chkHienMatKhau.isSelected() ? (char) 0 : defaultEchoChar)
        );

        formPanel.add(lblTaiKhoan);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(txtTaiKhoan);
        formPanel.add(Box.createVerticalStrut(12));
        formPanel.add(lblMatKhau);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(txtMatKhau);
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(chkHienMatKhau);

        root.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setPreferredSize(new Dimension(0, 38));

        JButton btnDangNhap = new JButton("Đăng nhập");
        btnDangNhap.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnDangNhap.setFocusPainted(false);

        JButton btnThoat = new JButton("Thoát");
        btnThoat.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnThoat.setFocusPainted(false);

        buttonPanel.add(btnDangNhap);
        buttonPanel.add(btnThoat);
        root.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(btnDangNhap);

        btnDangNhap.addActionListener(e -> {
            String u = txtTaiKhoan.getText().trim();
            String p = new String(txtMatKhau.getPassword()).trim();

            if (u.isEmpty() || p.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ Tên đăng nhập và Mật khẩu!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String pMaHoa = Main.maHoaCaesar(p);
            TaiKhoan tk = PhongTroDAO.kiemTraDangNhap(u, pMaHoa);

            if (tk == null) {
                JOptionPane.showMessageDialog(this, "Sai tài khoản hoặc mật khẩu!", "Lỗi đăng nhập", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if ("Đã khóa".equalsIgnoreCase(tk.getTrangThai())) {
                JOptionPane.showMessageDialog(this, "Tài khoản này đã bị khóa do khách đã trả phòng. Vui lòng liên hệ Ban quản lý KTX!", "Từ chối truy cập", JOptionPane.ERROR_MESSAGE);
                return;
            }

            dispose();
            if ("KhachThue".equalsIgnoreCase(tk.getVaiTro())) {
                new KhachThueFrame(tk).setVisible(true);
            } else {
                new TrangChuFrame(tk).setVisible(true);
            }
        });

        btnThoat.addActionListener(e -> System.exit(0));
    }
}