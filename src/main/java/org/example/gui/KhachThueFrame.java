package org.example.gui;

import org.example.dao.DatabaseConnection;
import org.example.dao.NghiepVuDAO;
import org.example.dao.PhongTroDAO;
import org.example.model.HoaDon;
import org.example.model.PhongTro;
import org.example.model.TaiKhoan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.DecimalFormat;
import java.util.ArrayList;

public class KhachThueFrame extends JFrame {
    private TaiKhoan taiKhoan;
    private DecimalFormat df = new DecimalFormat("#,### VNĐ");
    private JLabel lblPhongCuaBan;
    private JLabel lblThongTinHopDong;
    private DefaultTableModel modelHoaDon;
    private JTable tblHoaDon;
    private ArrayList<HoaDon> dsHoaDonPhong = new ArrayList<>();

    public KhachThueFrame(TaiKhoan tk) {
        this.taiKhoan = tk;
        setTitle("Cổng Thông Tin Khách Thuê Ký Túc Xá - " + tk.getHoTen());
        setSize(980, 540);
        setMinimumSize(new Dimension(850, 460));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel pnlTop = new JPanel(new GridLayout(2, 1, 5, 5));
        pnlTop.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        pnlTop.setBackground(new Color(240, 244, 248));

        JPanel row1 = new JPanel(new BorderLayout(10, 0));
        row1.setOpaque(false);

        JPanel pnlSelectRoom = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        pnlSelectRoom.setOpaque(false);

        JLabel lblTieuDePhong = new JLabel("Phòng KTX của bạn:");
        lblTieuDePhong.setFont(new Font("Arial", Font.BOLD, 14));

        lblPhongCuaBan = new JLabel();
        lblPhongCuaBan.setFont(new Font("Arial", Font.BOLD, 14));
        lblPhongCuaBan.setForeground(new Color(0, 102, 204));

        pnlSelectRoom.add(lblTieuDePhong);
        pnlSelectRoom.add(lblPhongCuaBan);

        JPanel pnlTopRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlTopRight.setOpaque(false);

        JButton btnSuaMatKhau = new JButton("Sửa mật khẩu");
        btnSuaMatKhau.addActionListener(e -> xuLyDoiMatKhau());

        JButton btnDangXuat = new JButton("Đăng xuất");
        btnDangXuat.addActionListener(e -> {
            dispose();
            new DangNhapFrame().setVisible(true);
        });

        pnlTopRight.add(btnSuaMatKhau);
        pnlTopRight.add(btnDangXuat);

        row1.add(pnlSelectRoom, BorderLayout.WEST);
        row1.add(pnlTopRight, BorderLayout.EAST);

        lblThongTinHopDong = new JLabel("Hợp đồng: Đang tải thông tin...");
        lblThongTinHopDong.setFont(new Font("Arial", Font.BOLD, 13));
        lblThongTinHopDong.setForeground(new Color(0, 102, 204));

        pnlTop.add(row1);
        pnlTop.add(lblThongTinHopDong);
        add(pnlTop, BorderLayout.NORTH);

        String[] cols = {"Mã HĐơn", "Tháng/Năm", "Tiền Phòng", "Tiền Điện", "Tiền Nước", "Dịch Vụ", "Tổng Tiền", "Đã Trả", "Còn Nợ", "Trạng Thái"};
        modelHoaDon = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblHoaDon = new JTable(modelHoaDon);
        tblHoaDon.setRowHeight(26);
        add(new JScrollPane(tblHoaDon), BorderLayout.CENTER);

        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        pnlBottom.setOpaque(true);
        pnlBottom.setBackground(new Color(240, 244, 248));
        pnlBottom.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));

        JButton btnChiTiet = new JButton("Xem Chi Tiết Hóa Đơn");
        JButton btnThanhToan = new JButton("Thanh Toán Hóa Đơn Đang Chọn");
        JButton btnTaiLai = new JButton("Làm Mới Dữ Liệu");

        pnlBottom.add(btnChiTiet);
        pnlBottom.add(btnThanhToan);
        pnlBottom.add(btnTaiLai);
        add(pnlBottom, BorderLayout.SOUTH);

        hienThiThongTinPhong();

        btnTaiLai.addActionListener(e -> hienThiThongTinPhong());
        btnChiTiet.addActionListener(e -> xemChiTietHoaDon());
        btnThanhToan.addActionListener(e -> xuLyKhachThanhToan());
    }

    private void xuLyDoiMatKhau() {
        JPasswordField txtMatKhauCu = new JPasswordField();
        JPasswordField txtMatKhauMoi = new JPasswordField();
        JPasswordField txtXacNhanMK = new JPasswordField();

        Object[] fields = {
                "Tài khoản: " + taiKhoan.getTenDangNhap(),
                "Mật khẩu hiện tại:", txtMatKhauCu,
                "Mật khẩu mới:", txtMatKhauMoi,
                "Nhập lại mật khẩu mới:", txtXacNhanMK
        };

        int opt = JOptionPane.showConfirmDialog(this, fields, "Đổi Mật Khẩu Tài Khoản", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            String mkCu = new String(txtMatKhauCu.getPassword()).trim();
            String mkMoi = new String(txtMatKhauMoi.getPassword()).trim();
            String mkXacNhan = new String(txtXacNhanMK.getPassword()).trim();

            if (mkCu.isEmpty() || mkMoi.isEmpty() || mkXacNhan.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ các trường mật khẩu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!mkMoi.equals(mkXacNhan)) {
                JOptionPane.showMessageDialog(this, "Mật khẩu mới và xác nhận mật khẩu không khớp!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (mkMoi.equals(mkCu)) {
                JOptionPane.showMessageDialog(this, "Mật khẩu mới phải khác mật khẩu hiện tại!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String ketQua = NghiepVuDAO.doiMatKhauTaiKhoan(taiKhoan.getTenDangNhap(), mkCu, mkMoi);
            if ("OK".equals(ketQua)) {
                JOptionPane.showMessageDialog(this, "Đổi mật khẩu thành công! Vui lòng sử dụng mật khẩu mới cho lần đăng nhập sau.");
            } else {
                JOptionPane.showMessageDialog(this, ketQua, "Đổi mật khẩu thất bại", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void hienThiThongTinPhong() {
        String maPhongCuaKhach = taiKhoan.getMaPhong();
        if (maPhongCuaKhach == null || maPhongCuaKhach.trim().isEmpty()) {
            lblPhongCuaBan.setText("Chưa được xếp phòng");
            lblThongTinHopDong.setText("Tài khoản của bạn hiện chưa được gắn với phòng KTX nào.");
            return;
        }

        String maCanTim = maPhongCuaKhach.trim();
        String tenHienThi = maCanTim;
        for (PhongTro p : PhongTroDAO.layDanhSachPhong()) {
            if (p.getMaPhong().equalsIgnoreCase(maCanTim)) {
                tenHienThi = p.getMaPhong() + " - " + p.getTenPhong();
                break;
            }
        }
        lblPhongCuaBan.setText(tenHienThi);
        taiDuLieuTheoPhong();
    }

    private void taiDuLieuTheoPhong() {
        if (taiKhoan.getMaPhong() == null || taiKhoan.getMaPhong().trim().isEmpty()) return;
        String maPhong = taiKhoan.getMaPhong().trim();

        String sqlHD = "SELECT hd.MaHopDong, kt.HoTen, hd.NgayBatDau, hd.NgayKetThuc, hd.TienCoc, hd.TrangThai " +
                "FROM HopDong hd JOIN KhachThue kt ON hd.MaKhach = kt.MaKhach " +
                "WHERE hd.MaPhong = ? ORDER BY hd.NgayBatDau DESC";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sqlHD)) {
            ps.setString(1, maPhong);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                lblThongTinHopDong.setText(String.format(
                        "Hợp đồng: %s | Khách thuê: %s | Thời hạn: %s đến %s | Tiền cọc: %s (%s)",
                        rs.getString("MaHopDong"),
                        rs.getString("HoTen"),
                        rs.getDate("NgayBatDau"),
                        rs.getDate("NgayKetThuc"),
                        df.format(rs.getDouble("TienCoc")),
                        rs.getString("TrangThai")
                ));
            } else {
                lblThongTinHopDong.setText("Phòng " + maPhong + " hiện chưa có hợp đồng thuê.");
            }
        } catch (Exception ex) {
            lblThongTinHopDong.setText("Lỗi tải thông tin hợp đồng: " + ex.getMessage());
        }

        modelHoaDon.setRowCount(0);
        dsHoaDonPhong.clear();
        for (HoaDon hd : NghiepVuDAO.layDanhSachHoaDon()) {
            if (hd.getMaPhong().equalsIgnoreCase(maPhong)) {
                dsHoaDonPhong.add(hd);
                double conNo = hd.getTongTien() - hd.getDaThanhToan();
                String trangThaiHienThi = "Chờ xác nhận".equalsIgnoreCase(hd.getTrangThaiThanhToan())
                        ? "Chờ quản lý xác nhận"
                        : hd.getTrangThaiThanhToan();

                modelHoaDon.addRow(new Object[]{
                        hd.getMaHoaDon(),
                        hd.getThangNam(),
                        df.format(hd.getTienPhong()),
                        df.format(hd.getTienDien()),
                        df.format(hd.getTienNuoc()),
                        df.format(hd.getPhiDichVu()),
                        df.format(hd.getTongTien()),
                        df.format(hd.getDaThanhToan()),
                        df.format(Math.max(0, conNo)),
                        trangThaiHienThi
                });
            }
        }
    }

    private void xemChiTietHoaDon() {
        int row = tblHoaDon.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một hóa đơn trên bảng để xem chi tiết!");
            return;
        }

        HoaDon hd = dsHoaDonPhong.get(row);
        double conNo = Math.max(0, hd.getTongTien() - hd.getDaThanhToan());
        String trangThaiHienThi = "Chờ xác nhận".equalsIgnoreCase(hd.getTrangThaiThanhToan())
                ? "Chờ quản lý xác nhận"
                : hd.getTrangThaiThanhToan();

        String thongTinDienNuoc = "   (Chưa có dữ liệu chốt chỉ số công tơ chi tiết)";
        String sqlCS = "SELECT ChiSoDienCu, ChiSoDienMoi, ChiSoNuocCu, ChiSoNuocMoi, NgayGhi " +
                "FROM ChiSoDienNuoc WHERE MaPhong = ? AND ThangNam = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sqlCS)) {
            ps.setString(1, hd.getMaPhong());
            ps.setString(2, hd.getThangNam());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                double dCu = rs.getDouble("ChiSoDienCu");
                double dMoi = rs.getDouble("ChiSoDienMoi");
                double nCu = rs.getDouble("ChiSoNuocCu");
                double nMoi = rs.getDouble("ChiSoNuocMoi");
                double soDien = dMoi - dCu;
                double soNuoc = nMoi - nCu;
                double donGiaDien = (soDien > 0) ? (hd.getTienDien() / soDien) : 0;
                double donGiaNuoc = (soNuoc > 0) ? (hd.getTienNuoc() / soNuoc) : 0;

                thongTinDienNuoc = String.format(
                        "   • Điện tiêu thụ: %.0f kWh (Chỉ số cũ: %.0f → Mới: %.0f | Đơn giá: %s/kWh)\n" +
                                "   • Nước tiêu thụ: %.0f m³ (Chỉ số cũ: %.0f → Mới: %.0f | Đơn giá: %s/m³)\n" +
                                "   • Ngày chốt số: %s",
                        soDien, dCu, dMoi, df.format(donGiaDien),
                        soNuoc, nCu, nMoi, df.format(donGiaNuoc),
                        rs.getDate("NgayGhi") != null ? rs.getDate("NgayGhi").toString() : "Cuối kỳ"
                );
            }
        } catch (Exception ignored) {
        }

        StringBuilder lichSuGD = new StringBuilder();
        String sqlGD = "SELECT MaGiaoDich, NgayThanhToan, SoTienTra, HinhThuc FROM GiaoDichThanhToan WHERE MaHoaDon = ? ORDER BY NgayThanhToan DESC";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sqlGD)) {
            ps.setString(1, hd.getMaHoaDon());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lichSuGD.append(String.format("   - [%s] %s | Số tiền: %s | Hình thức: %s\n",
                        rs.getString("MaGiaoDich"),
                        rs.getTimestamp("NgayThanhToan"),
                        df.format(rs.getDouble("SoTienTra")),
                        rs.getString("HinhThuc")));
            }
        } catch (Exception ignored) {
        }
        if (lichSuGD.length() == 0) {
            lichSuGD.append("   (Chưa phát sinh giao dịch thanh toán nào)\n");
        }

        String noiDung = String.format(
                "==================== PHIẾU CHI TIẾT HÓA ĐƠN KÝ TÚC XÁ ====================\n" +
                        "Mã hóa đơn : %-16s | Phòng KTX : %s\n" +
                        "Kỳ hóa đơn : Tháng %-10s | Trạng thái: %s\n" +
                        "-----------------------------------------------------------------------------\n" +
                        "1. CHI TIẾT CHỈ SỐ ĐIỆN & NƯỚC:\n%s\n\n" +
                        "2. BẢNG KÊ CÁC KHOẢN PHÍ PHẢI ĐÓNG:\n" +
                        "   • Tiền thuê phòng KTX cố định       : %s\n" +
                        "   • Tiền điện sinh hoạt               : %s\n" +
                        "   • Tiền nước sinh hoạt               : %s\n" +
                        "   • Phí dịch vụ (Wifi, rác, vệ sinh)  : %s\n" +
                        "   --------------------------------------------------------------------------\n" +
                        "   => TỔNG CỘNG PHẢI THANH TOÁN        : %s\n" +
                        "   => ĐÃ THANH TOÁN (ĐÃ DUYỆT)         : %s\n" +
                        "   => SỐ TIỀN CÒN NỢ                   : %s\n" +
                        "-----------------------------------------------------------------------------\n" +
                        "3. LỊCH SỬ GIAO DỊCH THANH TOÁN:\n%s" +
                        "=============================================================================",
                hd.getMaHoaDon(), hd.getMaPhong(),
                hd.getThangNam(), trangThaiHienThi,
                thongTinDienNuoc,
                df.format(hd.getTienPhong()),
                df.format(hd.getTienDien()),
                df.format(hd.getTienNuoc()),
                df.format(hd.getPhiDichVu()),
                df.format(hd.getTongTien()),
                df.format(hd.getDaThanhToan()),
                df.format(conNo),
                lichSuGD.toString()
        );

        JTextArea txtChiTiet = new JTextArea(noiDung);
        txtChiTiet.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtChiTiet.setEditable(false);
        txtChiTiet.setBackground(new Color(250, 250, 250));
        txtChiTiet.setMargin(new Insets(10, 12, 10, 12));

        JScrollPane scroll = new JScrollPane(txtChiTiet);
        scroll.setPreferredSize(new Dimension(640, 420));

        JOptionPane.showMessageDialog(this, scroll, "Chi Tiết Hóa Đơn " + hd.getMaHoaDon(), JOptionPane.INFORMATION_MESSAGE);
    }

    private void xuLyKhachThanhToan() {
        int row = tblHoaDon.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một hóa đơn trên bảng để thanh toán!");
            return;
        }

        HoaDon hd = dsHoaDonPhong.get(row);
        if ("Đã thanh toán".equalsIgnoreCase(hd.getTrangThaiThanhToan())) {
            JOptionPane.showMessageDialog(this, "Hóa đơn " + hd.getMaHoaDon() + " đã được thanh toán đủ trước đó!");
            return;
        }
        if ("Chờ xác nhận".equalsIgnoreCase(hd.getTrangThaiThanhToan())) {
            JOptionPane.showMessageDialog(this, "Hóa đơn " + hd.getMaHoaDon() + " đang chờ quản lý KTX xác nhận thanh toán!");
            return;
        }

        double conNo = hd.getTongTien() - hd.getDaThanhToan();
        JTextField txtSoTien = new JTextField(String.valueOf((long) conNo));
        JComboBox<String> cbHinhThuc = new JComboBox<>(new String[]{"VietQR", "Chuyển khoản", "Tiền mặt"});

        Object[] fields = {
                "Mã hóa đơn: " + hd.getMaHoaDon() + " (Phòng " + hd.getMaPhong() + " - Tháng " + hd.getThangNam() + ")",
                "Số tiền còn nợ: " + df.format(conNo),
                "Nhập số tiền muốn thanh toán (VNĐ):", txtSoTien,
                "Chọn hình thức thanh toán:", cbHinhThuc
        };

        int opt = JOptionPane.showConfirmDialog(this, fields, "Thanh Toán Phí Ký Túc Xá Online", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            try {
                double tienTra = Double.parseDouble(txtSoTien.getText().trim());
                if (tienTra <= 0) {
                    JOptionPane.showMessageDialog(this, "Số tiền thanh toán phải lớn hơn 0!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (tienTra > conNo) {
                    JOptionPane.showMessageDialog(this, "Số tiền nhập vượt quá số nợ hiện tại (" + df.format(conNo) + ")!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String maGD = "GD" + (System.currentTimeMillis() % 100000);
                String hinhThuc = cbHinhThuc.getSelectedItem().toString();

                if (NghiepVuDAO.guiYeuCauThanhToan(maGD, hd.getMaHoaDon(), tienTra, hinhThuc)) {
                    JOptionPane.showMessageDialog(this,
                            "Đã gửi xác nhận thanh toán " + df.format(tienTra) + " qua " + hinhThuc + "!\n" +
                                    "Mã giao dịch: " + maGD + "\nTrạng thái hóa đơn đã chuyển sang: Chờ quản lý xác nhận.");
                    taiDuLieuTheoPhong();
                } else {
                    JOptionPane.showMessageDialog(this, "Giao dịch thất bại, vui lòng thử lại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập số tiền hợp lệ (chỉ nhập số)!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}