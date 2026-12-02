package org.example.gui;

import org.example.dao.NghiepVuDAO;

import javax.swing.*;
import java.awt.*;

public class CapTaiKhoanDialog extends JDialog {
    private JTextField txtMaKhach;
    private JTextField txtHoTen;
    private JTextField txtMaPhong;
    private JTextField txtTenDangNhap;
    private JPasswordField txtMatKhau;
    private JPasswordField txtXacNhanMatKhau;
    private JCheckBox chkHienMatKhau;
    private JButton btnLuu;
    private JButton btnHuy;

    private final String maKhach;
    private final String hoTen;
    private final String maPhong;

    public CapTaiKhoanDialog(Frame parent, String maKhach, String hoTen, String maPhong) {
        super(parent, "Cấp tài khoản đăng nhập cho khách thuê", true);
        this.maKhach = maKhach;
        this.hoTen = hoTen;
        this.maPhong = maPhong;
        khoiTaoGiaoDien();
    }

    private void khoiTaoGiaoDien() {
        setSize(450, 390);
        setLocationRelativeTo(getParent());
        setResizable(false);
        setLayout(new BorderLayout(10, 10));

        JLabel lblTitle = new JLabel("CẤP TÀI KHOẢN KHÁCH THUÊ", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(24, 90, 189));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));
        add(lblTitle, BorderLayout.NORTH);

        JPanel pnlForm = new JPanel(new GridLayout(7, 2, 10, 10));
        pnlForm.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));

        txtMaKhach = new JTextField(maKhach);
        txtMaKhach.setEditable(false);

        txtHoTen = new JTextField(hoTen);
        txtHoTen.setEditable(false);

        txtMaPhong = new JTextField(maPhong);
        txtMaPhong.setEditable(false);

        txtTenDangNhap = new JTextField(maKhach.toLowerCase());
        txtMatKhau = new JPasswordField();
        txtXacNhanMatKhau = new JPasswordField();

        chkHienMatKhau = new JCheckBox("Hiện mật khẩu");
        chkHienMatKhau.addActionListener(e -> {
            char echo = chkHienMatKhau.isSelected() ? (char) 0 : '•';
            txtMatKhau.setEchoChar(echo);
            txtXacNhanMatKhau.setEchoChar(echo);
        });

        pnlForm.add(new JLabel("Mã khách thuê:"));
        pnlForm.add(txtMaKhach);
        pnlForm.add(new JLabel("Họ và tên:"));
        pnlForm.add(txtHoTen);
        pnlForm.add(new JLabel("Phòng lưu trú:"));
        pnlForm.add(txtMaPhong);
        pnlForm.add(new JLabel("Tên đăng nhập (*):"));
        pnlForm.add(txtTenDangNhap);
        pnlForm.add(new JLabel("Mật khẩu (*):"));
        pnlForm.add(txtMatKhau);
        pnlForm.add(new JLabel("Nhập lại mật khẩu (*):"));
        pnlForm.add(txtXacNhanMatKhau);
        pnlForm.add(new JLabel(""));
        pnlForm.add(chkHienMatKhau);

        add(pnlForm, BorderLayout.CENTER);

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 12));
        btnLuu = new JButton("Cấp tài khoản");
        btnLuu.setBackground(new Color(24, 119, 242));
        btnLuu.setForeground(Color.WHITE);
        btnLuu.setFocusPainted(false);
        btnLuu.setPreferredSize(new Dimension(130, 34));

        btnHuy = new JButton("Bỏ qua");
        btnHuy.setPreferredSize(new Dimension(100, 34));

        btnLuu.addActionListener(e -> xuLyCapTaiKhoan());
        btnHuy.addActionListener(e -> dispose());

        pnlButtons.add(btnLuu);
        pnlButtons.add(btnHuy);
        add(pnlButtons, BorderLayout.SOUTH);
    }

    private void xuLyCapTaiKhoan() {
        String tenDN = txtTenDangNhap.getText().trim();
        String matKhau = new String(txtMatKhau.getPassword()).trim();
        String xacNhan = new String(txtXacNhanMatKhau.getPassword()).trim();

        if (tenDN.isEmpty() || matKhau.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ Tên đăng nhập và Mật khẩu!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (matKhau.length() < 6) {
            JOptionPane.showMessageDialog(this, "Mật khẩu phải có ít nhất 6 ký tự!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!matKhau.equals(xacNhan)) {
            JOptionPane.showMessageDialog(this, "Mật khẩu nhập lại không khớp!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (NghiepVuDAO.khachDaCoTaiKhoan(maKhach)) {
            JOptionPane.showMessageDialog(this, "Khách thuê này đã được cấp tài khoản đang hoạt động!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (NghiepVuDAO.kiemTraTonTaiTenDangNhap(tenDN)) {
            JOptionPane.showMessageDialog(this, "Tên đăng nhập '" + tenDN + "' đã tồn tại, vui lòng chọn tên khác!", "Trùng tên đăng nhập", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (NghiepVuDAO.capTaiKhoanKhachThue(tenDN, matKhau, hoTen, maKhach, maPhong)) {
            JOptionPane.showMessageDialog(this, "Cấp tài khoản thành công!\n- Tên đăng nhập: " + tenDN + "\n- Phòng: " + maPhong, "Hoàn tất", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Lỗi khi lưu tài khoản vào cơ sở dữ liệu!", "Lỗi hệ thống", JOptionPane.ERROR_MESSAGE);
        }
    }
}