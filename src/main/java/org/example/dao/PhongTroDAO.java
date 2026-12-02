package org.example.dao;

import org.example.model.PhongTro;
import org.example.model.TaiKhoan;
import java.sql.*;
import java.util.ArrayList;

public class PhongTroDAO {
    public static TaiKhoan kiemTraDangNhap(String tenDangNhap, String matKhauMaHoa) {
        String sql = "SELECT TenDangNhap, MatKhau, HoTen, VaiTro, MaPhong, MaKhach, TrangThai FROM TaiKhoan WHERE TenDangNhap = ? AND MatKhau = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);
            ps.setString(2, matKhauMaHoa);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new TaiKhoan(
                            rs.getString("TenDangNhap"),
                            rs.getString("MatKhau"),
                            rs.getString("HoTen"),
                            rs.getString("VaiTro"),
                            rs.getString("MaPhong"),
                            rs.getString("MaKhach"),
                            rs.getString("TrangThai")
                    );
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static ArrayList<PhongTro> layDanhSachPhong() {
        ArrayList<PhongTro> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM KyTucXa")) {
            while (rs.next()) {
                list.add(new PhongTro(
                        rs.getString("MaPhong"),
                        rs.getString("TenPhong"),
                        rs.getString("LoaiPhong"),
                        rs.getDouble("GiaThueCoBan"),
                        rs.getString("TrangThai")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean themPhong(PhongTro pt) {
        String sql = "INSERT INTO KyTucXa VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pt.getMaPhong());
            ps.setString(2, pt.getTenPhong());
            ps.setString(3, pt.getLoaiPhong());
            ps.setDouble(4, pt.getGiaThueCoBan());
            ps.setString(5, pt.getTrangThai());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public static boolean suaPhong(PhongTro pt) {
        String sql = "UPDATE KyTucXa SET TenPhong=?, LoaiPhong=?, GiaThueCoBan=?, TrangThai=? WHERE MaPhong=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pt.getTenPhong());
            ps.setString(2, pt.getLoaiPhong());
            ps.setDouble(3, pt.getGiaThueCoBan());
            ps.setString(4, pt.getTrangThai());
            ps.setString(5, pt.getMaPhong());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public static boolean xoaPhong(String maPhong) {
        String sqlCheckTrangThai = "SELECT TrangThai FROM KyTucXa WHERE MaPhong = ?";
        String sqlCheckHDEffect = "SELECT COUNT(1) FROM HopDong WHERE MaPhong = ? AND TrangThai = N'Hiệu lực'";
        String sqlCheckNo = "SELECT COUNT(1) FROM HoaDon WHERE MaPhong = ? AND TrangThaiThanhToan <> N'Đã thanh toán'";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlCheckTrangThai)) {
                    ps.setString(1, maPhong);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next() || !"Trống".equalsIgnoreCase(rs.getString("TrangThai"))) {
                            conn.rollback();
                            return false;
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlCheckHDEffect)) {
                    ps.setString(1, maPhong);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            conn.rollback();
                            return false;
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlCheckNo)) {
                    ps.setString(1, maPhong);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            conn.rollback();
                            return false;
                        }
                    }
                }

                String[] lenhDonDuLieu = {
                        "UPDATE TaiKhoan SET MaPhong = NULL WHERE MaPhong = ?",
                        "DELETE FROM GiaoDichThanhToan WHERE MaHoaDon IN (SELECT MaHoaDon FROM HoaDon WHERE MaPhong = ?)",
                        "DELETE FROM HoaDon WHERE MaPhong = ?",
                        "DELETE FROM ChiSoDienNuoc WHERE MaPhong = ?",
                        "DELETE FROM HopDong WHERE MaPhong = ?",
                        "DELETE FROM KyTucXa WHERE MaPhong = ?"
                };

                for (String sql : lenhDonDuLieu) {
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, maPhong);
                        ps.executeUpdate();
                    }
                }

                conn.commit();
                return true;
            } catch (Exception ex) {
                conn.rollback();
                ex.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}