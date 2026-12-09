package org.example.dao;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import org.example.Main;
import org.example.model.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.*;
import java.util.ArrayList;

public class NghiepVuDAO {

    // =========================================================================
    // PHAN 1: DUC ANH (3 HAM XAC THUC PHU)
    // =========================================================================

    public static String maHoaMatKhau(String matKhau) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(matKhau.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean kiemTraMatKhau(String matKhauNhap, String matKhauDB) {
        if (matKhauNhap == null || matKhauDB == null) return false;
        return maHoaMatKhau(matKhauNhap).equals(matKhauDB) || matKhauNhap.equals(matKhauDB);
    }

    public static TaiKhoan dangNhap(String tenDangNhap, String matKhau) {
        String sql = "SELECT TenDangNhap, MatKhau, HoTen, VaiTro, MaPhong, MaKhach, TrangThai FROM TaiKhoan WHERE TenDangNhap = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String matKhauDB = rs.getString("MatKhau");
                    if (kiemTraMatKhau(matKhau, matKhauDB)) {
                        return new TaiKhoan(
                                rs.getString("TenDangNhap"), matKhauDB, rs.getString("HoTen"),
                                rs.getString("VaiTro"), rs.getString("MaPhong"),
                                rs.getString("MaKhach"), rs.getString("TrangThai")
                        );
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // =========================================================================
    // PHAN 2: THUAN (13 HAM: HOP DONG, KHACH THUE, TAI KHOAN & SP XOA)
    // =========================================================================

    public static ArrayList<HopDong> layDanhSachHopDong() {
        ArrayList<HopDong> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM HopDong")) {
            while (rs.next()) {
                list.add(new HopDong(
                        rs.getString("MaHopDong"), rs.getString("MaPhong"), rs.getString("MaKhach"),
                        rs.getDate("NgayBatDau"), rs.getDate("NgayKetThuc"),
                        rs.getDouble("TienCoc"), rs.getString("TrangThai")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean lapHopDongMoi(KhachThue kt, HopDong hd) {
        String sqlCheck = "SELECT TrangThai FROM KyTucXa WHERE MaPhong = ?";
        String sqlKhach = "IF NOT EXISTS (SELECT 1 FROM KhachThue WHERE MaKhach = ?) INSERT INTO KhachThue VALUES (?, ?, ?, ?, ?)";
        String sqlHD = "INSERT INTO HopDong VALUES (?, ?, ?, ?, ?, ?, N'Hiệu lực')";
        String sqlUpdatePhong = "UPDATE KyTucXa SET TrangThai = N'Đang thuê' WHERE MaPhong = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psCheck = conn.prepareStatement(sqlCheck)) {
                psCheck.setString(1, hd.getMaPhong());
                ResultSet rs = psCheck.executeQuery();
                if (!rs.next() || !rs.getString("TrangThai").equals("Trống")) return false;
            }

            try (PreparedStatement psK = conn.prepareStatement(sqlKhach);
                 PreparedStatement psH = conn.prepareStatement(sqlHD);
                 PreparedStatement psP = conn.prepareStatement(sqlUpdatePhong)) {

                psK.setString(1, kt.getMaKhach());
                psK.setString(2, kt.getMaKhach());
                psK.setString(3, kt.getHoTen());
                psK.setString(4, kt.getSoCCCD());
                psK.setString(5, kt.getSoDienThoai());
                psK.setString(6, kt.getQueQuan());
                psK.executeUpdate();

                psH.setString(1, hd.getMaHopDong());
                psH.setString(2, hd.getMaPhong());
                psH.setString(3, hd.getMaKhach());
                psH.setDate(4, hd.getNgayBatDau());
                psH.setDate(5, hd.getNgayKetThuc());
                psH.setDouble(6, hd.getTienCoc());
                psH.executeUpdate();

                psP.setString(1, hd.getMaPhong());
                psP.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                ex.printStackTrace();
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean suaHopDong(String maHD, Date ngayBD, Date ngayKT, double tienCoc, String trangThai) {
        String sql = "UPDATE HopDong SET NgayBatDau = ?, NgayKetThuc = ?, TienCoc = ?, TrangThai = ? WHERE MaHopDong = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, ngayBD);
            ps.setDate(2, ngayKT);
            ps.setDouble(3, tienCoc);
            ps.setString(4, trangThai);
            ps.setString(5, maHD);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean thanhLyHopDong(String maHD, String maPhong) {
        String sql1 = "UPDATE HopDong SET TrangThai = N'Đã hủy' WHERE MaHopDong = ?";
        String sql2 = "UPDATE KyTucXa SET TrangThai = N'Trống' WHERE MaPhong = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(sql1);
                 PreparedStatement ps2 = conn.prepareStatement(sql2)) {
                ps1.setString(1, maHD);
                ps1.executeUpdate();
                ps2.setString(1, maPhong);
                ps2.executeUpdate();
                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                return false;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public static String layTenKhachTheoMa(String maKhach) {
        String sql = "SELECT HoTen FROM KhachThue WHERE MaKhach = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKhach);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("HoTen");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return maKhach;
    }

    public static Object[] layChiTietKhachTheoMa(String maKhach) {
        String sql = "SELECT MaKhach, HoTen, SoCCCD, SoDienThoai, QueQuan FROM KhachThue WHERE MaKhach = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKhach);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[]{
                            rs.getString("MaKhach"), rs.getString("HoTen"),
                            rs.getString("SoCCCD"), rs.getString("SoDienThoai"), rs.getString("QueQuan")
                    };
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean kiemTraTonTaiTenDangNhap(String tenDangNhap) {
        String sql = "SELECT COUNT(1) FROM TaiKhoan WHERE TenDangNhap = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean khachDaCoTaiKhoan(String maKhach) {
        String sql = "SELECT COUNT(1) FROM TaiKhoan WHERE MaKhach = ? AND TrangThai = N'Hoạt động'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKhach);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean capTaiKhoanKhachThue(String tenDangNhap, String matKhauGoc, String hoTen, String maKhach, String maPhong) {
        String sql = "INSERT INTO TaiKhoan (TenDangNhap, MatKhau, HoTen, VaiTro, MaKhach, MaPhong, TrangThai) VALUES (?, ?, ?, N'KhachThue', ?, ?, N'Hoạt động')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);
            ps.setString(2, Main.maHoaCaesar(matKhauGoc));
            ps.setString(3, hoTen);
            ps.setString(4, maKhach);
            ps.setString(5, maPhong);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean khoaTaiKhoanTheoKhach(String maKhach) {
        String sql = "UPDATE TaiKhoan SET TrangThai = N'Đã khóa' WHERE MaKhach = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKhach);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static String layTenDangNhapTheoKhach(String maKhach) {
        String sql = "SELECT TOP 1 TenDangNhap FROM TaiKhoan WHERE MaKhach = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKhach);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("TenDangNhap");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean capLaiMatKhauKhach(String maKhach, String matKhauMoi) {
        String sql = "UPDATE TaiKhoan SET MatKhau = ?, TrangThai = N'Hoạt động' WHERE MaKhach = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Main.maHoaCaesar(matKhauMoi));
            ps.setString(2, maKhach);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void xoaDuLieuCoDieuKien(String tenProcedure, String maCanXoa) throws SQLException {
        String sql = "{call " + tenProcedure + "(?)}";
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, maCanXoa);
            cs.execute();
        }
    }

    // =========================================================================
    // PHAN 3: VIET (10 HAM: DIEN NUOC, HOA DON, THANH TOAN & DOI MAT KHAU)
    // =========================================================================

    public static ArrayList<ChiSoDienNuoc> layDanhSachChiSo() {
        ArrayList<ChiSoDienNuoc> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM ChiSoDienNuoc")) {
            while (rs.next()) {
                list.add(new ChiSoDienNuoc(
                        rs.getString("MaChiSo"), rs.getString("MaPhong"), rs.getString("ThangNam"),
                        rs.getDouble("ChiSoDienCu"), rs.getDouble("ChiSoDienMoi"),
                        rs.getDouble("ChiSoNuocCu"), rs.getDouble("ChiSoNuocMoi"), rs.getDate("NgayGhi")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean daCoChiSoThang(String maPhong, String thangNam) {
        String sql = "SELECT COUNT(1) FROM ChiSoDienNuoc WHERE MaPhong = ? AND ThangNam = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhong);
            ps.setString(2, thangNam);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean luuChiSoDienNuoc(ChiSoDienNuoc cs) {
        if (daCoChiSoThang(cs.getMaPhong(), cs.getThangNam())) {
            return false;
        }
        String sql = "INSERT INTO ChiSoDienNuoc VALUES (?, ?, ?, ?, ?, ?, ?, GETDATE())";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cs.getMaChiSo());
            ps.setString(2, cs.getMaPhong());
            ps.setString(3, cs.getThangNam());
            ps.setDouble(4, cs.getChiSoDienCu());
            ps.setDouble(5, cs.getChiSoDienMoi());
            ps.setDouble(6, cs.getChiSoNuocCu());
            ps.setDouble(7, cs.getChiSoNuocMoi());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public static ArrayList<HoaDon> layDanhSachHoaDon() {
        ArrayList<HoaDon> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM HoaDon")) {
            while (rs.next()) {
                list.add(new HoaDon(
                        rs.getString("MaHoaDon"), rs.getString("MaPhong"), rs.getString("ThangNam"),
                        rs.getDouble("TienPhong"), rs.getDouble("TienDien"), rs.getDouble("TienNuoc"),
                        rs.getDouble("PhiDichVu"), rs.getDouble("TongTien"),
                        rs.getDouble("DaThanhToan"), rs.getString("TrangThaiThanhToan")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static String tuDongLapHoaDon(String maHD, String maPhong, String thangNam, double donGiaDien, double donGiaNuoc, double phiDichVu) {
        String sqlPhong = "SELECT GiaThueCoBan, TrangThai FROM KyTucXa WHERE MaPhong = ?";
        String sqlCheckHD = "SELECT 1 FROM HoaDon WHERE MaPhong = ? AND ThangNam = ?";
        String sqlCS = "SELECT * FROM ChiSoDienNuoc WHERE MaPhong = ? AND ThangNam = ?";
        String sqlInsert = "INSERT INTO HoaDon VALUES (?, ?, ?, ?, ?, ?, ?, ?, 0, N'Chưa thanh toán')";

        try (Connection conn = DatabaseConnection.getConnection()) {
            double giaPhong;
            try (PreparedStatement psP = conn.prepareStatement(sqlPhong)) {
                psP.setString(1, maPhong);
                ResultSet rsP = psP.executeQuery();
                if (!rsP.next()) return "Không tìm thấy phòng!";
                if (!rsP.getString("TrangThai").equals("Đang thuê")) return "Phòng hiện chưa có khách thuê!";
                giaPhong = rsP.getDouble("GiaThueCoBan");
            }

            try (PreparedStatement psCheck = conn.prepareStatement(sqlCheckHD)) {
                psCheck.setString(1, maPhong);
                psCheck.setString(2, thangNam);
                if (psCheck.executeQuery().next()) return "Phòng " + maPhong + " đã có hóa đơn tháng " + thangNam + "!";
            }

            double dienTieuThu, nuocTieuThu;
            try (PreparedStatement psC = conn.prepareStatement(sqlCS)) {
                psC.setString(1, maPhong);
                psC.setString(2, thangNam);
                ResultSet rsC = psC.executeQuery();
                if (!rsC.next()) return "Thiếu chỉ số điện/nước tháng " + thangNam + " của phòng này!";
                dienTieuThu = rsC.getDouble("ChiSoDienMoi") - rsC.getDouble("ChiSoDienCu");
                nuocTieuThu = rsC.getDouble("ChiSoNuocMoi") - rsC.getDouble("ChiSoNuocCu");
            }

            double tienDien = dienTieuThu * donGiaDien;
            double tienNuoc = nuocTieuThu * donGiaNuoc;
            double tongTien = giaPhong + tienDien + tienNuoc + phiDichVu;

            try (PreparedStatement psI = conn.prepareStatement(sqlInsert)) {
                psI.setString(1, maHD);
                psI.setString(2, maPhong);
                psI.setString(3, thangNam);
                psI.setDouble(4, giaPhong);
                psI.setDouble(5, tienDien);
                psI.setDouble(6, tienNuoc);
                psI.setDouble(7, phiDichVu);
                psI.setDouble(8, tongTien);
                psI.executeUpdate();
                return "OK";
            }
        } catch (SQLException e) {
            return "Lỗi SQL (Có thể trùng mã hóa đơn): " + e.getMessage();
        }
    }

    public static boolean guiYeuCauThanhToan(String maGD, String maHoaDon, double soTienGui, String hinhThuc) {
        String sqlGD = "INSERT INTO GiaoDichThanhToan (MaGiaoDich, MaHoaDon, NgayThanhToan, SoTienTra, HinhThuc, TrangThai) VALUES (?, ?, GETDATE(), ?, ?, N'Chờ xác nhận')";
        String sqlHD = "UPDATE HoaDon SET TrangThaiThanhToan = N'Chờ xác nhận' WHERE MaHoaDon = ?";
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps1 = c.prepareStatement(sqlGD);
                 PreparedStatement ps2 = c.prepareStatement(sqlHD)) {
                ps1.setString(1, maGD);
                ps1.setString(2, maHoaDon);
                ps1.setDouble(3, soTienGui);
                ps1.setNString(4, hinhThuc);
                ps1.executeUpdate();

                ps2.setString(1, maHoaDon);
                ps2.executeUpdate();

                c.commit();
                return true;
            } catch (Exception ex) {
                c.rollback();
                ex.printStackTrace();
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static double[] layThongTinKiemTraThanhToan(String maHoaDon) throws SQLException {
        String sql = "SELECT hd.TongTien, ISNULL(hd.DaThanhToan, 0) AS DaTra, " +
                "ISNULL((SELECT SUM(SoTienTra) FROM GiaoDichThanhToan WHERE MaHoaDon = ? AND (TrangThai = N'Chờ xác nhận' OR HinhThuc LIKE N'%(Chờ duyệt)%')), 0) AS ChoDuyet " +
                "FROM HoaDon hd WHERE hd.MaHoaDon = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHoaDon);
            ps.setString(2, maHoaDon);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new double[]{rs.getDouble("TongTien"), rs.getDouble("DaTra"), rs.getDouble("ChoDuyet")};
                }
            }
        }
        return null;
    }

    public static void adminXacNhanThanhToan(String maHoaDon) throws SQLException {
        String sqlLayTien = "SELECT ISNULL(SUM(SoTienTra), 0) FROM GiaoDichThanhToan WHERE MaHoaDon = ? AND (TrangThai = N'Chờ xác nhận' OR HinhThuc LIKE N'%(Chờ duyệt)%')";
        String sqlDuyetGD = "UPDATE GiaoDichThanhToan SET TrangThai = N'Đã xác nhận', HinhThuc = REPLACE(HinhThuc, N' (Chờ duyệt)', N'') WHERE MaHoaDon = ? AND (TrangThai = N'Chờ xác nhận' OR HinhThuc LIKE N'%(Chờ duyệt)%')";
        String sqlCapNhatHD = "UPDATE HoaDon SET DaThanhToan = ISNULL(DaThanhToan, 0) + ? WHERE MaHoaDon = ?";
        String sqlTrangThaiHD = "UPDATE HoaDon SET TrangThaiThanhToan = CASE WHEN DaThanhToan >= TongTien THEN N'Đã thanh toán' WHEN DaThanhToan > 0 THEN N'Thanh toán một phần' ELSE N'Chưa thanh toán' END WHERE MaHoaDon = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                double tienVuaChuyen = 0;
                try (PreparedStatement ps0 = conn.prepareStatement(sqlLayTien)) {
                    ps0.setString(1, maHoaDon);
                    try (ResultSet rs = ps0.executeQuery()) {
                        if (rs.next()) tienVuaChuyen = rs.getDouble(1);
                    }
                }
                try (PreparedStatement ps1 = conn.prepareStatement(sqlDuyetGD)) {
                    ps1.setString(1, maHoaDon);
                    ps1.executeUpdate();
                }
                try (PreparedStatement ps2 = conn.prepareStatement(sqlCapNhatHD)) {
                    ps2.setDouble(1, tienVuaChuyen);
                    ps2.setString(2, maHoaDon);
                    ps2.executeUpdate();
                }
                try (PreparedStatement ps3 = conn.prepareStatement(sqlTrangThaiHD)) {
                    ps3.setString(1, maHoaDon);
                    ps3.executeUpdate();
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    public static boolean chuTroXacNhanThanhToan(String maHoaDon) {
        try {
            adminXacNhanThanhToan(maHoaDon);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean ghiNhanThanhToan(String maGD, String maHoaDon, double soTienTra, String hinhThuc) {
        String sqlGet = "SELECT TongTien, DaThanhToan FROM HoaDon WHERE MaHoaDon = ?";
        String sqlUpd = "UPDATE HoaDon SET DaThanhToan = ?, TrangThaiThanhToan = ? WHERE MaHoaDon = ?";
        String sqlGD = "INSERT INTO GiaoDichThanhToan (MaGiaoDich, MaHoaDon, NgayThanhToan, SoTienTra, HinhThuc, TrangThai) VALUES (?, ?, GETDATE(), ?, ?, N'Đã xác nhận')";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            double tongTien, daTra;
            try (PreparedStatement psG = conn.prepareStatement(sqlGet)) {
                psG.setString(1, maHoaDon);
                ResultSet rs = psG.executeQuery();
                if (!rs.next()) return false;
                tongTien = rs.getDouble("TongTien");
                daTra = rs.getDouble("DaThanhToan");
            }

            double tongDaTraMoi = daTra + soTienTra;
            String trangThaiMoi = (tongDaTraMoi >= tongTien) ? "Đã thanh toán" : "Thanh toán một phần";

            try (PreparedStatement psU = conn.prepareStatement(sqlUpd);
                 PreparedStatement psLog = conn.prepareStatement(sqlGD)) {
                psU.setDouble(1, tongDaTraMoi);
                psU.setString(2, trangThaiMoi);
                psU.setString(3, maHoaDon);
                psU.executeUpdate();

                psLog.setString(1, maGD);
                psLog.setString(2, maHoaDon);
                psLog.setDouble(3, soTienTra);
                psLog.setNString(4, hinhThuc);
                psLog.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                return false;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public static String doiMatKhauTaiKhoan(String tenDangNhap, String matKhauCu, String matKhauMoi) {
        String sqlCheck = "SELECT MatKhau FROM TaiKhoan WHERE TenDangNhap = ?";
        String sqlUpdate = "UPDATE TaiKhoan SET MatKhau = ? WHERE TenDangNhap = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            String matKhauDB;
            try (PreparedStatement ps1 = conn.prepareStatement(sqlCheck)) {
                ps1.setString(1, tenDangNhap);
                try (ResultSet rs = ps1.executeQuery()) {
                    if (!rs.next()) return "Không tìm thấy tài khoản trong hệ thống!";
                    matKhauDB = rs.getString("MatKhau");
                }
            }

            if (!Main.maHoaCaesar(matKhauCu).equals(matKhauDB) && !kiemTraMatKhau(matKhauCu, matKhauDB)) {
                return "Mật khẩu hiện tại không chính xác!";
            }

            try (PreparedStatement ps2 = conn.prepareStatement(sqlUpdate)) {
                ps2.setString(1, Main.maHoaCaesar(matKhauMoi));
                ps2.setString(2, tenDangNhap);
                if (ps2.executeUpdate() > 0) return "OK";
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Lỗi SQL: " + e.getMessage();
        }
        return "Cập nhật mật khẩu thất bại!";
    }
    public static String kiemTraThangTrongHopDong(String maPhong, String thangNam) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM/yyyy");
        YearMonth ymNhap;
        try {
            ymNhap = YearMonth.parse(thangNam, fmt);
        } catch (DateTimeParseException e) {
            return "Tháng/Năm phải đúng định dạng MM/yyyy (ví dụ: 07/2027)!";
        }

        String sql = "SELECT TOP 1 NgayBatDau, NgayKetThuc FROM HopDong WHERE MaPhong = ? AND TrangThai = N'Hiệu lực'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhong);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return "Phòng " + maPhong + " hiện chưa có hợp đồng đang hiệu lực!";
                }
                YearMonth ymBD = YearMonth.from(rs.getDate("NgayBatDau").toLocalDate());
                YearMonth ymKT = YearMonth.from(rs.getDate("NgayKetThuc").toLocalDate());
                if (ymNhap.isBefore(ymBD) || ymNhap.isAfter(ymKT)) {
                    return "Tháng " + thangNam + " nằm ngoài thời hạn hợp đồng (" + ymBD.format(fmt) + " - " + ymKT.format(fmt) + ")!";
                }
                return "OK";
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Lỗi kiểm tra thời hạn hợp đồng!";
        }
    }
}