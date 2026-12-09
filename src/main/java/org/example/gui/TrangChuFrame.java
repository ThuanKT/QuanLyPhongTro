package org.example.gui;

import org.example.dao.NghiepVuDAO;
import org.example.dao.PhongTroDAO;
import org.example.exception.NgoaiLeNhapLieu;
import org.example.model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Random;

public class TrangChuFrame extends JFrame {

    // ==================== KHAI BÁO BIẾN: ĐỨC ANH ====================
    private TaiKhoan taiKhoanHienTai;
    private DecimalFormat df = new DecimalFormat("#,### VNĐ");
    private DefaultTableModel modelPhong;
    private JTable tblPhong;
    private ArrayList<PhongTro> dsPhong = new ArrayList<>();
    private JLabel lblTongPhong, lblPhongTrong, lblTyLeLapDay, lblDoanhThu, lblCongNo;

    // ==================== KHAI BÁO BIẾN: THUẬN ====================
    private DefaultTableModel modelHopDong;
    private JTable tblHopDong;
    private ArrayList<HopDong> dsHopDong = new ArrayList<>();

    // ==================== KHAI BÁO BIẾN: VIỆT ====================
    private DefaultTableModel modelDienNuoc, modelHoaDon;
    private JTable tblDienNuoc, tblHoaDon;
    private ArrayList<ChiSoDienNuoc> dsDienNuoc = new ArrayList<>();
    private ArrayList<HoaDon> dsHoaDon = new ArrayList<>();
    private JButton btnXacNhanKhachTT;

    // =========================================================================
    // PHẦN 1: ĐỨC ANH - KHUNG CHÍNH, TAB 1 (PHÒNG KTX) & TAB 5 (THỐNG KÊ)
    // =========================================================================

    public TrangChuFrame(TaiKhoan tk) {
        this.taiKhoanHienTai = tk;
        setTitle("HỆ THỐNG QUẢN LÝ KÝ TÚC XÁ");
        setSize(1050, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("1. Quản Lý Phòng KTX", taoTabPhongTro());
        tabbedPane.addTab("2. Khách Thuê & Hợp Đồng", taoTabHopDong());
        tabbedPane.addTab("3. Điện Nước & IoT", taoTabDienNuoc());
        tabbedPane.addTab("4. Hóa Đơn & Thanh Toán", taoTabHoaDon());
        tabbedPane.addTab("5. Báo Cáo & Thống Kê", taoTabThongKe());

        tabbedPane.addChangeListener(e -> taiToanBoDuLieu());

        add(tabbedPane, BorderLayout.CENTER);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        topBar.add(new JLabel("Xin chào Ban quản lý KTX: " + tk.getHoTen()), BorderLayout.WEST);
        JButton btnDangXuat = new JButton("Đăng xuất");
        btnDangXuat.addActionListener(e -> {
            dispose();
            new DangNhapFrame().setVisible(true);
        });
        topBar.add(btnDangXuat, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        taiToanBoDuLieu();
    }

    private JPanel taoTabPhongTro() {
        JPanel panel = new JPanel(new BorderLayout());
        modelPhong = new DefaultTableModel(new String[]{"Mã Phòng", "Tên Phòng", "Loại Phòng", "Giá Thuê Cơ Bản", "Trạng Thái"}, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblPhong = new JTable(modelPhong);
        panel.add(new JScrollPane(tblPhong), BorderLayout.CENTER);

        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton btnThem = new JButton("Thêm Phòng");
        JButton btnSua = new JButton("Sửa Phòng");
        JButton btnXoa = new JButton("Xóa Phòng");
        JButton btnTim = new JButton("Tìm Kiếm");
        JButton btnTaiLai = new JButton("Cập Nhật");

        pnlBtn.add(btnThem);
        pnlBtn.add(btnSua);
        pnlBtn.add(btnXoa);
        pnlBtn.add(btnTim);
        pnlBtn.add(btnTaiLai);
        panel.add(pnlBtn, BorderLayout.SOUTH);

        btnThem.addActionListener(e -> new FormPhongDialog(this, "Thêm Phòng Mới", null).setVisible(true));
        btnSua.addActionListener(e -> {
            int row = tblPhong.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Chọn phòng cần sửa!");
                return;
            }
            String maCanSua = modelPhong.getValueAt(row, 0).toString();
            PhongTro phongChon = null;
            for (PhongTro p : dsPhong) {
                if (p.getMaPhong().equalsIgnoreCase(maCanSua)) {
                    phongChon = p;
                    break;
                }
            }
            if (phongChon != null) {
                new FormPhongDialog(this, "Sửa Thông Tin Phòng", phongChon).setVisible(true);
            }
        });
        btnXoa.addActionListener(e -> {
            int row = tblPhong.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Chọn phòng cần xóa!");
                return;
            }
            String ma = modelPhong.getValueAt(row, 0).toString();
            if (JOptionPane.showConfirmDialog(this, "Xóa phòng " + ma + " và toàn bộ dữ liệu liên quan?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try {
                    NghiepVuDAO.xoaDuLieuCoDieuKien("sp_XoaPhong", ma);
                    JOptionPane.showMessageDialog(this, "Đã xóa phòng " + ma + " và toàn bộ dữ liệu liên quan!");
                    taiToanBoDuLieu();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể xóa phòng", JOptionPane.WARNING_MESSAGE);
                }
            }
        });
        btnTim.addActionListener(e -> {
            String kw = JOptionPane.showInputDialog(this, "Nhập mã, tên, loại phòng hoặc trạng thái cần tìm:");
            if (kw == null) return;

            String tuKhoa = kw.trim().toLowerCase();
            if (tuKhoa.isEmpty()) {
                taiToanBoDuLieu();
                return;
            }

            modelPhong.setRowCount(0);
            int soKetQua = 0;
            for (PhongTro p : dsPhong) {
                boolean khopMa = p.getMaPhong() != null && p.getMaPhong().toLowerCase().contains(tuKhoa);
                boolean khopTen = p.getTenPhong() != null && p.getTenPhong().toLowerCase().contains(tuKhoa);
                boolean khopLoai = p.getLoaiPhong() != null && p.getLoaiPhong().toLowerCase().contains(tuKhoa);
                boolean khopTrangThai = p.getTrangThai() != null && p.getTrangThai().toLowerCase().contains(tuKhoa);

                if (khopMa || khopTen || khopLoai || khopTrangThai) {
                    modelPhong.addRow(new Object[]{
                            p.getMaPhong(),
                            p.getTenPhong(),
                            p.getLoaiPhong(),
                            df.format(p.getGiaThueCoBan()),
                            p.getTrangThai()
                    });
                    soKetQua++;
                }
            }

            if (soKetQua == 0) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy phòng phù hợp! Bấm 'Cập Nhật' để quay lại danh sách ban đầu.");
            }
        });
        btnTaiLai.addActionListener(e -> taiToanBoDuLieu());
        return panel;
    }

    private JPanel taoTabThongKe() {
        JPanel panel = new JPanel(new GridLayout(6, 1, 15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        Font fTitle = new Font("Arial", Font.BOLD, 20);
        Font fStat = new Font("Arial", Font.PLAIN, 16);

        JLabel lblHeader = new JLabel("BÁO CÁO TỔNG QUAN HOẠT ĐỘNG KTX", SwingConstants.CENTER);
        lblHeader.setFont(fTitle);
        lblHeader.setForeground(new Color(0, 102, 204));

        lblTongPhong = new JLabel();
        lblTongPhong.setFont(fStat);
        lblPhongTrong = new JLabel();
        lblPhongTrong.setFont(fStat);
        lblTyLeLapDay = new JLabel();
        lblTyLeLapDay.setFont(fStat);
        lblDoanhThu = new JLabel();
        lblDoanhThu.setFont(fStat);
        lblDoanhThu.setForeground(new Color(0, 153, 51));
        lblCongNo = new JLabel();
        lblCongNo.setFont(fStat);
        lblCongNo.setForeground(Color.RED);

        panel.add(lblHeader);
        panel.add(lblTongPhong);
        panel.add(lblPhongTrong);
        panel.add(lblTyLeLapDay);
        panel.add(lblDoanhThu);
        panel.add(lblCongNo);

        return panel;
    }

    // =========================================================================
    // PHẦN 2: THUẬN - TAB 2 (KHÁCH THUÊ & HỢP ĐỒNG)
    // =========================================================================

    private JPanel taoTabHopDong() {
        JPanel panel = new JPanel(new BorderLayout());
        modelHopDong = new DefaultTableModel(new String[]{"Mã HĐ", "Mã Phòng", "Mã Khách", "Ngày Bắt Đầu", "Ngày Kết Thúc", "Tiền Cọc", "Trạng Thái"}, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblHopDong = new JTable(modelHopDong);
        panel.add(new JScrollPane(tblHopDong), BorderLayout.CENTER);

        DefaultTableModel modelThongTinKhach = new DefaultTableModel(
                new String[]{"Mã Khách", "Họ Tên Khách Thuê", "Số CCCD", "Số Điện Thoại", "Quê Quán"}, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable tblThongTinKhach = new JTable(modelThongTinKhach);
        tblThongTinKhach.setRowHeight(26);

        JScrollPane scrollThongTinKhach = new JScrollPane(tblThongTinKhach);
        scrollThongTinKhach.setPreferredSize(new Dimension(0, 78));
        scrollThongTinKhach.setBorder(BorderFactory.createTitledBorder("Thông tin khách thuê"));
        scrollThongTinKhach.setVisible(false);

        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton btnLapHD = new JButton("Lập Hợp Đồng Thuê Mới");
        JButton btnCapTaiKhoan = new JButton("Cấp Tài Khoản Khách");
        JButton btnSuaHD = new JButton("Sửa / Gia Hạn HĐ");
        JButton btnThanhLy = new JButton("Thanh Lý / Trả Phòng");
        JButton btnXoaHD = new JButton("Xóa HĐ & Khách");
        JButton btnCanhBao = new JButton("Kiểm Tra HĐ Sắp Hết Hạn");

        pnlBtn.add(btnLapHD);
        pnlBtn.add(btnCapTaiKhoan);
        pnlBtn.add(btnSuaHD);
        pnlBtn.add(btnThanhLy);
        pnlBtn.add(btnXoaHD);
        pnlBtn.add(btnCanhBao);

        JPanel pnlBottom = new JPanel(new BorderLayout());
        pnlBottom.add(scrollThongTinKhach, BorderLayout.CENTER);
        pnlBottom.add(pnlBtn, BorderLayout.SOUTH);
        panel.add(pnlBottom, BorderLayout.SOUTH);

        tblHopDong.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tblHopDong.getSelectedRow();
                if (row != -1 && row < dsHopDong.size()) {
                    HopDong hd = dsHopDong.get(row);
                    Object[] infoKhach = NghiepVuDAO.layChiTietKhachTheoMa(hd.getMaKhach());
                    modelThongTinKhach.setRowCount(0);
                    if (infoKhach != null) {
                        modelThongTinKhach.addRow(infoKhach);
                    }
                    scrollThongTinKhach.setVisible(true);

                    String tenDangNhap = NghiepVuDAO.layTenDangNhapTheoKhach(hd.getMaKhach());
                    if (tenDangNhap != null) {
                        btnCapTaiKhoan.setText("Cấp Lại Mật Khẩu");
                    } else {
                        btnCapTaiKhoan.setText("Cấp Tài Khoản Khách");
                    }
                } else {
                    modelThongTinKhach.setRowCount(0);
                    scrollThongTinKhach.setVisible(false);
                    btnCapTaiKhoan.setText("Cấp Tài Khoản Khách");
                }
                panel.revalidate();
                panel.repaint();
            }
        });

        btnLapHD.addActionListener(e -> {
            JTextField txtMaHD = new JTextField("HD0" + (dsHopDong.size() + 1));
            JTextField txtMaPhong = new JTextField("");
            JTextField txtMaKhach = new JTextField("KT0" + (dsHopDong.size() + 1));
            JTextField txtHoTen = new JTextField();
            JTextField txtCCCD = new JTextField();
            JTextField txtSDT = new JTextField();
            JTextField txtQue = new JTextField("");
            JTextField txtNgayBD = new JTextField("2026-11-25");
            JTextField txtNgayKT = new JTextField("2027-05-25");
            JTextField txtTienCoc = new JTextField("2000000");

            Object[] fields = {
                    "Mã Hợp Đồng:", txtMaHD, "Mã Phòng (Phải đang Trống):", txtMaPhong,
                    "Mã Khách Thuê:", txtMaKhach, "Họ Tên Khách:", txtHoTen,
                    "Số CCCD:", txtCCCD, "Số Điện Thoại:", txtSDT,
                    "Quê Quán:", txtQue, "Ngày Bắt Đầu (yyyy-MM-dd):", txtNgayBD,
                    "Ngày Kết Thúc (yyyy-MM-dd):", txtNgayKT, "Tiền Cọc:", txtTienCoc
            };

            if (JOptionPane.showConfirmDialog(this, fields, "Lập Hợp Đồng Thuê Phòng", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    String maHD = txtMaHD.getText().trim();
                    String maPhong = txtMaPhong.getText().trim();
                    String maKhach = txtMaKhach.getText().trim();
                    String hoTen = txtHoTen.getText().trim();
                    String cccd = txtCCCD.getText().trim();
                    String sdt = txtSDT.getText().trim();
                    String que = txtQue.getText().trim();

                    if (maHD.isEmpty() || maPhong.isEmpty() || maKhach.isEmpty() || hoTen.isEmpty() || cccd.isEmpty()) {
                        throw new NgoaiLeNhapLieu("Vui lòng nhập đầy đủ mã hợp đồng, mã phòng và thông tin khách thuê!");
                    }

                    Date ngayBD = Date.valueOf(txtNgayBD.getText().trim());
                    Date ngayKT = Date.valueOf(txtNgayKT.getText().trim());
                    if (!ngayKT.after(ngayBD)) {
                        throw new NgoaiLeNhapLieu("Ngày kết thúc hợp đồng phải sau ngày bắt đầu!");
                    }

                    double tienCoc = Double.parseDouble(txtTienCoc.getText().trim());
                    if (tienCoc < 0) {
                        throw new NgoaiLeNhapLieu("Tiền cọc không được âm!");
                    }

                    KhachThue kt = new KhachThue(maKhach, hoTen, cccd, sdt, que);
                    HopDong hd = new HopDong(maHD, maPhong, kt.getMaKhach(), ngayBD, ngayKT, tienCoc, "Hiệu lực");
                    if (NghiepVuDAO.lapHopDongMoi(kt, hd)) {
                        taiToanBoDuLieu();
                        int chon = JOptionPane.showConfirmDialog(
                                this,
                                "Lập hợp đồng thành công! Phòng " + maPhong + " đã chuyển sang 'Đang thuê'.\nBạn có muốn cấp tài khoản đăng nhập (tên đăng nhập & mật khẩu) cho khách " + hoTen + " ngay không?",
                                "Cấp Tài Khoản Khách Thuê",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.QUESTION_MESSAGE
                        );
                        if (chon == JOptionPane.YES_OPTION) {
                            new CapTaiKhoanDialog(this, maKhach, hoTen, maPhong).setVisible(true);
                        }
                    } else {
                        JOptionPane.showMessageDialog(this, "Thất bại! Phòng không tồn tại hoặc không ở trạng thái 'Trống'.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NgoaiLeNhapLieu ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Dữ liệu ngày tháng (yyyy-MM-dd) hoặc tiền cọc không hợp lệ!", "Lỗi định dạng", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnCapTaiKhoan.addActionListener(e -> {
            int row = tblHopDong.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một hợp đồng của khách thuê trên bảng!");
                return;
            }
            HopDong hd = dsHopDong.get(row);
            String tenKhach = NghiepVuDAO.layTenKhachTheoMa(hd.getMaKhach());
            String tenDangNhap = NghiepVuDAO.layTenDangNhapTheoKhach(hd.getMaKhach());

            if (tenDangNhap != null) {
                JTextField txtMatKhauMoi = new JTextField("123456");
                Object[] fields = {
                        "Khách thuê: " + tenKhach + " (" + hd.getMaKhach() + ")",
                        "Tên đăng nhập: " + tenDangNhap,
                        "Nhập mật khẩu mới cấp lại cho khách:", txtMatKhauMoi
                };
                if (JOptionPane.showConfirmDialog(this, fields, "Cấp Lại Mật Khẩu Khách Thuê", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                    String matKhauMoi = txtMatKhauMoi.getText().trim();
                    if (matKhauMoi.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Mật khẩu mới không được để trống!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    if (NghiepVuDAO.capLaiMatKhauKhach(hd.getMaKhach(), matKhauMoi)) {
                        JOptionPane.showMessageDialog(this,
                                "Đã cấp lại mật khẩu thành công!\n- Tên đăng nhập: " + tenDangNhap + "\n- Mật khẩu mới: " + matKhauMoi);
                    } else {
                        JOptionPane.showMessageDialog(this, "Cấp lại mật khẩu thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                if (!"Hiệu lực".equals(hd.getTrangThai())) {
                    JOptionPane.showMessageDialog(this, "Chỉ cấp tài khoản cho hợp đồng đang 'Hiệu lực'!");
                    return;
                }
                CapTaiKhoanDialog dialog = new CapTaiKhoanDialog(this, hd.getMaKhach(), tenKhach, hd.getMaPhong());
                dialog.setVisible(true);
                if (NghiepVuDAO.layTenDangNhapTheoKhach(hd.getMaKhach()) != null) {
                    btnCapTaiKhoan.setText("Cấp Lại Mật Khẩu");
                }
            }
        });

        btnSuaHD.addActionListener(e -> {
            int row = tblHopDong.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn hợp đồng trên bảng để sửa!");
                return;
            }
            HopDong hd = dsHopDong.get(row);
            JTextField txtNgayBD = new JTextField(hd.getNgayBatDau().toString());
            JTextField txtNgayKT = new JTextField(hd.getNgayKetThuc().toString());
            JTextField txtTienCoc = new JTextField(String.valueOf(hd.getTienCoc()));
            JComboBox<String> cbTrangThai = new JComboBox<>(new String[]{"Hiệu lực", "Hết hạn", "Đã hủy"});
            cbTrangThai.setSelectedItem(hd.getTrangThai());

            Object[] fields = {
                    "Mã Hợp Đồng: " + hd.getMaHopDong() + " (Phòng " + hd.getMaPhong() + ")",
                    "Ngày Bắt Đầu (yyyy-MM-dd):", txtNgayBD,
                    "Ngày Kết Thúc / Gia Hạn (yyyy-MM-dd):", txtNgayKT,
                    "Tiền Cọc:", txtTienCoc,
                    "Trạng Thái Hợp Đồng:", cbTrangThai
            };

            if (JOptionPane.showConfirmDialog(this, fields, "Sửa / Gia Hạn Hợp Đồng", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    Date ngayBD = Date.valueOf(txtNgayBD.getText().trim());
                    Date ngayKT = Date.valueOf(txtNgayKT.getText().trim());
                    if (!ngayKT.after(ngayBD)) {
                        throw new NgoaiLeNhapLieu("Ngày kết thúc phải sau ngày bắt đầu!");
                    }
                    double tienCoc = Double.parseDouble(txtTienCoc.getText().trim());
                    if (tienCoc < 0) {
                        throw new NgoaiLeNhapLieu("Tiền cọc không được âm!");
                    }

                    boolean ok = NghiepVuDAO.suaHopDong(
                            hd.getMaHopDong(),
                            ngayBD,
                            ngayKT,
                            tienCoc,
                            (String) cbTrangThai.getSelectedItem()
                    );
                    if (ok) {
                        JOptionPane.showMessageDialog(this, "Cập nhật / Gia hạn hợp đồng thành công!");
                        taiToanBoDuLieu();
                    }
                } catch (NgoaiLeNhapLieu ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Dữ liệu ngày tháng (yyyy-MM-dd) hoặc tiền cọc không hợp lệ!");
                }
            }
        });

        btnThanhLy.addActionListener(e -> {
            int row = tblHopDong.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Chọn hợp đồng cần thanh lý!");
                return;
            }
            HopDong hd = dsHopDong.get(row);
            if (!"Hiệu lực".equals(hd.getTrangThai())) {
                JOptionPane.showMessageDialog(this, "Hợp đồng này đã kết thúc trước đó!");
                return;
            }
            if (JOptionPane.showConfirmDialog(this, "Thanh lý hợp đồng " + hd.getMaHopDong() + " và trả phòng " + hd.getMaPhong() + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                if (NghiepVuDAO.thanhLyHopDong(hd.getMaHopDong(), hd.getMaPhong())) {
                    NghiepVuDAO.khoaTaiKhoanTheoKhach(hd.getMaKhach());
                    JOptionPane.showMessageDialog(this, "Đã thanh lý hợp đồng! Phòng " + hd.getMaPhong() + " đã trở lại trạng thái 'Trống' và khóa tài khoản khách thuê.");
                    taiToanBoDuLieu();
                }
            }
        });

        btnXoaHD.addActionListener(e -> {
            int row = tblHopDong.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn hợp đồng / khách thuê trên bảng để xóa!");
                return;
            }
            HopDong hd = dsHopDong.get(row);
            if (JOptionPane.showConfirmDialog(this,
                    "Xóa hợp đồng " + hd.getMaHopDong() + ", khách thuê " + hd.getMaKhach() + ", tài khoản, chỉ số điện nước và hóa đơn liên quan?",
                    "Xác nhận xóa", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try {
                    if (hd.getMaKhach() != null && !hd.getMaKhach().trim().isEmpty()) {
                        NghiepVuDAO.xoaDuLieuCoDieuKien("sp_XoaKhachThue", hd.getMaKhach());
                    } else {
                        NghiepVuDAO.xoaDuLieuCoDieuKien("sp_XoaHopDong", hd.getMaHopDong());
                    }
                    JOptionPane.showMessageDialog(this, "Đã xóa khách thuê, hợp đồng và toàn bộ dữ liệu liên quan!");
                    taiToanBoDuLieu();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể xóa", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        btnCanhBao.addActionListener(e -> {
            StringBuilder sb = new StringBuilder("Danh sách hợp đồng đang hiệu lực:\n");
            long now = System.currentTimeMillis();
            for (HopDong hd : dsHopDong) {
                if ("Hiệu lực".equals(hd.getTrangThai())) {
                    long daysLeft = (hd.getNgayKetThuc().getTime() - now) / (1000L * 60 * 60 * 24);
                    sb.append("- ").append(hd.getMaHopDong()).append(" (Phòng ").append(hd.getMaPhong()).append("): Còn ").append(daysLeft).append(" ngày hết hạn");
                    if (daysLeft <= 30) sb.append(" [CẢNH BÁO SẮP HẾT HẠN!]");
                    sb.append("\n");
                }
            }
            JOptionPane.showMessageDialog(this, sb.toString(), "Cảnh báo Hợp đồng", JOptionPane.INFORMATION_MESSAGE);
        });

        return panel;
    }

    // =========================================================================
    // PHẦN 3: VIỆT - TAB 3 (ĐIỆN NƯỚC & IoT) & TAB 4 (HÓA ĐƠN & THANH TOÁN)
    // =========================================================================

    private JPanel taoTabDienNuoc() {
        JPanel panel = new JPanel(new BorderLayout());
        modelDienNuoc = new DefaultTableModel(new String[]{"Mã CS", "Mã Phòng", "Tháng/Năm", "Điện Cũ", "Điện Mới", "Tiêu Thụ Điện", "Nước Cũ", "Nước Mới", "Tiêu Thụ Nước"}, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblDienNuoc = new JTable(modelDienNuoc);
        panel.add(new JScrollPane(tblDienNuoc), BorderLayout.CENTER);

        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton btnNhapTay = new JButton("Nhập Chỉ Số Thủ Công");
        JButton btnThuThapIoT = new JButton("Đồng Bộ Tự Động Từ Thiết Bị IoT");

        pnlBtn.add(btnNhapTay);
        pnlBtn.add(btnThuThapIoT);
        panel.add(pnlBtn, BorderLayout.SOUTH);

        btnNhapTay.addActionListener(e -> {
            JTextField txtMaCS = new JTextField("CS0" + (dsDienNuoc.size() + 1));
            JTextField txtPhong = new JTextField("");
            JTextField txtThang = new JTextField("");
            JTextField txtDienCu = new JTextField("");
            JTextField txtDienMoi = new JTextField("");
            JTextField txtNuocCu = new JTextField("");
            JTextField txtNuocMoi = new JTextField("");

            Object[] fields = {
                    "Mã Chỉ Số:", txtMaCS, "Mã Phòng:", txtPhong, "Tháng/Năm (MM/yyyy):", txtThang,
                    "Chỉ Số Điện Cũ:", txtDienCu, "Chỉ Số Điện Mới:", txtDienMoi,
                    "Chỉ Số Nước Cũ:", txtNuocCu, "Chỉ Số Nước Mới:", txtNuocMoi
            };

            if (JOptionPane.showConfirmDialog(this, fields, "Ghi Chỉ Số Điện Nước", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    String maCS = txtMaCS.getText().trim();
                    String maPhong = txtPhong.getText().trim().toUpperCase();
                    String thang = txtThang.getText().trim();

                    if (maCS.isEmpty() || maPhong.isEmpty() || thang.isEmpty()) {
                        throw new NgoaiLeNhapLieu("Vui lòng nhập đầy đủ Mã chỉ số, Mã phòng và Tháng/Năm!");
                    }

                    String kqThoiHan = NghiepVuDAO.kiemTraThangTrongHopDong(maPhong, thang);
                    if (!"OK".equals(kqThoiHan)) {
                        throw new NgoaiLeNhapLieu(kqThoiHan);
                    }

                    if (NghiepVuDAO.daCoChiSoThang(maPhong, thang)) {
                        throw new NgoaiLeNhapLieu("Phòng " + maPhong + " đã có chỉ số điện nước kỳ " + thang + ", không thể nhập thêm!");
                    }

                    double dCu = Double.parseDouble(txtDienCu.getText().trim());
                    double dMoi = Double.parseDouble(txtDienMoi.getText().trim());
                    double nCu = Double.parseDouble(txtNuocCu.getText().trim());
                    double nMoi = Double.parseDouble(txtNuocMoi.getText().trim());

                    if (dCu < 0 || nCu < 0 || dMoi < dCu || nMoi < nCu) {
                        throw new NgoaiLeNhapLieu("Chỉ số mới phải lớn hơn hoặc bằng chỉ số cũ và không âm!");
                    }

                    ChiSoDienNuoc cs = new ChiSoDienNuoc(maCS, maPhong, thang, dCu, dMoi, nCu, nMoi, null);
                    if (NghiepVuDAO.luuChiSoDienNuoc(cs)) {
                        JOptionPane.showMessageDialog(this, "Ghi nhận chỉ số thành công!");
                        taiToanBoDuLieu();
                    } else {
                        JOptionPane.showMessageDialog(this, "Lưu thất bại (Kiểm tra mã phòng hoặc trùng mã chỉ số)!");
                    }
                } catch (NgoaiLeNhapLieu ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Vui lòng nhập số hợp lệ!");
                }
            }
        });

        btnThuThapIoT.addActionListener(e -> {
            String maPhongInput = JOptionPane.showInputDialog(this, "Nhập Mã Phòng cần đọc công tơ điện/nước IoT:");
            if (maPhongInput == null || maPhongInput.trim().isEmpty()) return;

            String maPhong = maPhongInput.trim().toUpperCase();
            boolean tonTaiPhong = false;
            for (PhongTro p : dsPhong) {
                if (p.getMaPhong().equalsIgnoreCase(maPhong)) {
                    tonTaiPhong = true;
                    break;
                }
            }

            if (!tonTaiPhong) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy phòng " + maPhong + " trong hệ thống!", "Lỗi thiết bị IoT", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String thangInput = JOptionPane.showInputDialog(this, "Nhập kỳ tháng/năm (MM/yyyy):");
            if (thangInput == null || thangInput.trim().isEmpty()) return;
            String thang = thangInput.trim();

            String kqThoiHan = NghiepVuDAO.kiemTraThangTrongHopDong(maPhong, thang);
            if (!"OK".equals(kqThoiHan)) {
                JOptionPane.showMessageDialog(this, kqThoiHan, "Tháng không hợp lệ", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (NghiepVuDAO.daCoChiSoThang(maPhong, thang)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Phòng " + maPhong + " đã có chỉ số điện nước kỳ " + thang + " (đã nhập tay hoặc đồng bộ IoT)!\nKhông thể đồng bộ IoT lại.",
                        "Đã tồn tại chỉ số",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            Random rand = new Random();
            double dienCu = 1320, nuocCu = 52;
            boolean coDuLieuCu = false;
            for (ChiSoDienNuoc c : dsDienNuoc) {
                if (c.getMaPhong().equalsIgnoreCase(maPhong)) {
                    if (!coDuLieuCu) {
                        dienCu = c.getChiSoDienMoi();
                        nuocCu = c.getChiSoNuocMoi();
                        coDuLieuCu = true;
                    } else {
                        if (c.getChiSoDienMoi() > dienCu) dienCu = c.getChiSoDienMoi();
                        if (c.getChiSoNuocMoi() > nuocCu) nuocCu = c.getChiSoNuocMoi();
                    }
                }
            }

            double dienMoi = dienCu + 80 + rand.nextInt(70);
            double nuocMoi = nuocCu + 5 + rand.nextInt(8);
            ChiSoDienNuoc csIoT = new ChiSoDienNuoc("IOT" + System.currentTimeMillis() % 10000, maPhong, thang, dienCu, dienMoi, nuocCu, nuocMoi, null);
            if (NghiepVuDAO.luuChiSoDienNuoc(csIoT)) {
                JOptionPane.showMessageDialog(this, "HTTP 200 OK / ACK!\nĐã nhận dữ liệu từ công tơ IoT phòng " + maPhong + ":\n- Điện mới: " + dienMoi + " kWh\n- Nước mới: " + nuocMoi + " m3");
                taiToanBoDuLieu();
            } else {
                JOptionPane.showMessageDialog(this, "Lưu dữ liệu chỉ số IoT thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    private JPanel taoTabHoaDon() {
        JPanel panel = new JPanel(new BorderLayout());
        modelHoaDon = new DefaultTableModel(new String[]{"Mã HĐơn", "Phòng", "Tháng", "Tiền Phòng", "Tiền Điện", "Tiền Nước", "Dịch Vụ", "Tổng Tiền", "Đã Trả", "Trạng Thái"}, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblHoaDon = new JTable(modelHoaDon);
        panel.add(new JScrollPane(tblHoaDon), BorderLayout.CENTER);

        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        JButton btnLapHoaDon = new JButton("Tự Động Tính & Lập Hóa Đơn");

        btnXacNhanKhachTT = new JButton("Kiểm Tra Thanh Toán");
        btnXacNhanKhachTT.setBackground(new Color(230, 126, 34));
        btnXacNhanKhachTT.setForeground(Color.WHITE);
        btnXacNhanKhachTT.setFont(new Font("Arial", Font.BOLD, 12));
        btnXacNhanKhachTT.setVisible(false);

        JButton btnXoaHoaDon = new JButton("Xóa Hóa Đơn");
        JButton btnTaiLai = new JButton("Cập Nhật");

        pnlBtn.add(btnLapHoaDon);
        pnlBtn.add(btnXacNhanKhachTT);
        pnlBtn.add(btnXoaHoaDon);
        pnlBtn.add(btnTaiLai);
        panel.add(pnlBtn, BorderLayout.SOUTH);

        tblHoaDon.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tblHoaDon.getSelectedRow();
                if (row != -1 && row < dsHoaDon.size()) {
                    HoaDon hd = dsHoaDon.get(row);
                    btnXacNhanKhachTT.setVisible("Chờ xác nhận".equalsIgnoreCase(hd.getTrangThaiThanhToan()));
                } else {
                    btnXacNhanKhachTT.setVisible(false);
                }
            }
        });

        btnLapHoaDon.addActionListener(e -> {
            JTextField txtMaHD = new JTextField("INV" + (dsHoaDon.size() + 1));
            JTextField txtPhong = new JTextField("");
            JTextField txtThang = new JTextField("");
            JTextField txtGiaDien = new JTextField("3500");
            JTextField txtGiaNuoc = new JTextField("15000");
            JTextField txtDichVu = new JTextField("100000");

            Object[] fields = {
                    "Mã Hóa Đơn:", txtMaHD, "Mã Phòng:", txtPhong, "Tháng/Năm:", txtThang,
                    "Đơn Giá Điện (VNĐ/kWh):", txtGiaDien, "Đơn Giá Nước (VNĐ/m3):", txtGiaNuoc,
                    "Phí Dịch Vụ (Wifi, Rác, Xe):", txtDichVu
            };

            if (JOptionPane.showConfirmDialog(this, fields, "Tự Động Tính Hóa Đơn Hàng Tháng", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    String maHD = txtMaHD.getText().trim();
                    String maPhong = txtPhong.getText().trim();
                    String thang = txtThang.getText().trim();

                    if (maHD.isEmpty() || maPhong.isEmpty() || thang.isEmpty()) {
                        throw new NgoaiLeNhapLieu("Vui lòng nhập đầy đủ Mã hóa đơn, Mã phòng và Tháng/Năm!");
                    }

                    double giaDien = Double.parseDouble(txtGiaDien.getText().trim());
                    double giaNuoc = Double.parseDouble(txtGiaNuoc.getText().trim());
                    double dichVu = Double.parseDouble(txtDichVu.getText().trim());

                    if (giaDien < 0 || giaNuoc < 0 || dichVu < 0) {
                        throw new NgoaiLeNhapLieu("Đơn giá điện, nước và phí dịch vụ không được âm!");
                    }

                    String res = NghiepVuDAO.tuDongLapHoaDon(maHD, maPhong, thang, giaDien, giaNuoc, dichVu);
                    if ("OK".equals(res)) {
                        JOptionPane.showMessageDialog(this, "Tự động tính và lập hóa đơn thành công!");
                        taiToanBoDuLieu();
                    } else {
                        JOptionPane.showMessageDialog(this, res, "Không thể lập hóa đơn", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NgoaiLeNhapLieu ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Đơn giá nhập không hợp lệ!");
                }
            }
        });

        btnXacNhanKhachTT.addActionListener(e -> {
            int row = tblHoaDon.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn có trạng thái 'Chờ xác nhận' trên bảng!");
                return;
            }
            HoaDon hd = dsHoaDon.get(row);
            if (!"Chờ xác nhận".equalsIgnoreCase(hd.getTrangThaiThanhToan())) {
                JOptionPane.showMessageDialog(this, "Hóa đơn " + hd.getMaHoaDon() + " không ở trạng thái Chờ xác nhận!");
                return;
            }

            try {
                double[] info = NghiepVuDAO.layThongTinKiemTraThanhToan(hd.getMaHoaDon());
                if (info == null || info[2] <= 0) {
                    JOptionPane.showMessageDialog(this, "Không tìm thấy giao dịch chờ xác nhận cho hóa đơn này!");
                    return;
                }

                String noiDung = String.format(
                        "Mã hóa đơn: %s (Phòng %s)\n" +
                                "Khách đã chuyển: %s / Tổng hóa đơn: %s\n" +
                                "Đã thanh toán (đã duyệt trước đó): %s\n\n" +
                                "Bấm 'Xác nhận' nếu bạn đã kiểm tra và nhận được tiền:",
                        hd.getMaHoaDon(), hd.getMaPhong(),
                        df.format(info[2]), df.format(info[0]),
                        df.format(info[1])
                );

                Object[] options = {"Xác nhận", "Đóng"};
                int chon = JOptionPane.showOptionDialog(
                        this,
                        noiDung,
                        "Kiểm Tra Thanh Toán",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.INFORMATION_MESSAGE,
                        null,
                        options,
                        options[0]
                );

                if (chon == JOptionPane.YES_OPTION) {
                    NghiepVuDAO.adminXacNhanThanhToan(hd.getMaHoaDon());
                    JOptionPane.showMessageDialog(this, "Đã xác nhận thanh toán thành công cho hóa đơn " + hd.getMaHoaDon() + "!");
                    taiToanBoDuLieu();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi kiểm tra thanh toán: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnXoaHoaDon.addActionListener(e -> {
            int row = tblHoaDon.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn cần xóa!");
                return;
            }
            HoaDon hd = dsHoaDon.get(row);
            if (JOptionPane.showConfirmDialog(this, "Xóa hóa đơn " + hd.getMaHoaDon() + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try {
                    NghiepVuDAO.xoaDuLieuCoDieuKien("sp_XoaHoaDon", hd.getMaHoaDon());
                    JOptionPane.showMessageDialog(this, "Đã xóa hóa đơn " + hd.getMaHoaDon() + "!");
                    taiToanBoDuLieu();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể xóa hóa đơn", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        btnTaiLai.addActionListener(e -> taiToanBoDuLieu());
        return panel;
    }

    // =========================================================================
    // PHẦN CHUNG: TẢI DỮ LIỆU LÊN CÁC BẢNG & CẬP NHẬT THỐNG KÊ
    // =========================================================================

    public void taiToanBoDuLieu() {
        dsPhong = PhongTroDAO.layDanhSachPhong();
        dsHopDong = NghiepVuDAO.layDanhSachHopDong();
        dsDienNuoc = NghiepVuDAO.layDanhSachChiSo();
        dsHoaDon = NghiepVuDAO.layDanhSachHoaDon();

        // --- ĐỨC ANH (Bảng Phòng) ---
        modelPhong.setRowCount(0);
        int soPhongTrong = 0, soPhongThue = 0;
        for (PhongTro p : dsPhong) {
            modelPhong.addRow(new Object[]{p.getMaPhong(), p.getTenPhong(), p.getLoaiPhong(), df.format(p.getGiaThueCoBan()), p.getTrangThai()});
            if ("Trống".equals(p.getTrangThai())) soPhongTrong++;
            if ("Đang thuê".equals(p.getTrangThai())) soPhongThue++;
        }

        // --- THUẬN (Bảng Hợp Đồng) ---
        modelHopDong.setRowCount(0);
        for (HopDong h : dsHopDong) {
            modelHopDong.addRow(new Object[]{h.getMaHopDong(), h.getMaPhong(), h.getMaKhach(), h.getNgayBatDau(), h.getNgayKetThuc(), df.format(h.getTienCoc()), h.getTrangThai()});
        }

        // --- VIỆT (Bảng Điện Nước & Bảng Hóa Đơn) ---
        modelDienNuoc.setRowCount(0);
        for (ChiSoDienNuoc c : dsDienNuoc) {
            modelDienNuoc.addRow(new Object[]{c.getMaChiSo(), c.getMaPhong(), c.getThangNam(), c.getChiSoDienCu(), c.getChiSoDienMoi(), c.tinhLuongDienTieuThu() + " kWh", c.getChiSoNuocCu(), c.getChiSoNuocMoi(), c.tinhLuongNuocTieuThu() + " m3"});
        }

        modelHoaDon.setRowCount(0);
        double tongDoanhThu = 0, tongCongNo = 0;
        for (HoaDon hd : dsHoaDon) {
            modelHoaDon.addRow(new Object[]{
                    hd.getMaHoaDon(), hd.getMaPhong(), hd.getThangNam(),
                    df.format(hd.getTienPhong()), df.format(hd.getTienDien()), df.format(hd.getTienNuoc()),
                    df.format(hd.getPhiDichVu()), df.format(hd.getTongTien()), df.format(hd.getDaThanhToan()),
                    hd.getTrangThaiThanhToan()
            });
            tongDoanhThu += hd.getDaThanhToan();
            tongCongNo += (hd.getTongTien() - hd.getDaThanhToan());
        }

        if (btnXacNhanKhachTT != null) {
            btnXacNhanKhachTT.setVisible(false);
        }

        // --- ĐỨC ANH (Hiển thị Thống Kê Tab 5) ---
        int tong = dsPhong.size();
        double tyLe = (tong == 0) ? 0 : ((double) soPhongThue / tong) * 100;
        lblTongPhong.setText("• Tổng số phòng trong ký túc xá: " + tong + " phòng");
        lblPhongTrong.setText("• Số phòng đang trống sẵn sàng cho thuê: " + soPhongTrong + " phòng");
        lblTyLeLapDay.setText(String.format("• Tỷ lệ lấp đầy phòng hiện tại: %.1f%% (%d/%d phòng đang thuê)", tyLe, soPhongThue, tong));
        lblDoanhThu.setText("• Tổng doanh thu thực tế đã thu được: " + df.format(tongDoanhThu));
        lblCongNo.setText("• Tổng công nợ chưa thanh toán: " + df.format(tongCongNo));
    }
}