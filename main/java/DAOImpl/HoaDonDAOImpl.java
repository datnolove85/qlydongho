/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAOImpl;

import Entity.HoaDonChiTiet;
import Entity.Hoadon;
import Util.XDialog;
import Util.XJdbc;
import Util.XQuery;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;

/**
 *
 * @author MSI
 */
public class HoaDonDAOImpl {

    public List<Hoadon> getAllHD() {
        String sql = "SELECT hd.MAHD, hd.MANV, hd.SDT, hd.MAKH, hd.MAKM, hd.NGAYTAO, hd.NGAYTHANHTOAN, "
                + "hd.TIENPHAITRA, hd.TRANGTHAI, ISNULL(km.GIATRIGIAM,0) AS GIATRIGIAM "
                + "FROM HOADON hd LEFT JOIN KHUYENMAI km ON hd.MAKM = km.MAKM where hd.trangthai=0";
        return XQuery.getBeanList(Hoadon.class, sql);
    }

    public List<Hoadon> finbymahd(String mahd) {
        String sql = "select*from HoaDon where MAHD like?";
        Object[] value = {
            "%" + mahd + "%"
        };
        return XQuery.getBeanList(Hoadon.class, sql, value);
    }

    public List<Hoadon> finbymakh(String makh) {
        String sql = "select*from HOADON where MAKH like?";
        Object[] value = {
            "%" + makh + "%"
        };
        return XQuery.getBeanList(Hoadon.class, sql, value);
    }

    public List<Hoadon> finbyngto(String ngtao) {
        String sql = "select*from HOADON where NGAYTAO like?";
        Object[] value = {
            "%" + ngtao + "%"
        };
        return XQuery.getBeanList(Hoadon.class, sql, value);
    }

    public List<Hoadon> finbyngthang(Date ngaytao, Date ngaythanhtoan) {
        String sql = "select*from HOADON where NGAYTAO >=? and NGAYTHANHTOAN<=?";
        java.sql.Date startDate = new java.sql.Date(ngaytao.getTime());
        java.sql.Date endDate = new java.sql.Date(ngaythanhtoan.getTime());
        Object[] values = {startDate, endDate};
        return XQuery.getBeanList(Hoadon.class, sql, values);
    }

    // Phiên bản mới nhận Connection, dùng trong transaction
    public String createAndGetId(Hoadon hd, Connection con) throws SQLException {
        String sql = """
        INSERT INTO HOADON(SDT, NGAYTAO, NGAYTHANHTOAN, TIENPHAITRA, TRANGTHAI, MAKH, MANV, MAKM)
        VALUES (?, GETDATE(), NULL, ?, ?, ?, ?, ?);
        SELECT MAHD FROM HOADON WHERE ID = SCOPE_IDENTITY();
    """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, hd.getSDT());
            ps.setDouble(2, 0);
            ps.setBoolean(3, true);
            ps.setString(4, hd.getMAKH());
            ps.setString(5, hd.getMANV());
            ps.setString(6, hd.getMAKM());

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("MAHD");
            }
            return null;
        }
    }

// Phiên bản mới nhận Connection
    public void capNhatTienPhaiTra(String mahd, Connection con) throws SQLException {
        String sql = """
        UPDATE HOADON
        SET TIENPHAITRA = (
            SELECT SUM(ct.THANHTIEN) * (1 - ISNULL(MAX(km.GIATRIGIAM), 0) / 100.0)
            FROM CHITIETHOADON ct
            JOIN HOADON hd ON hd.MAHD = ct.MAHD
            LEFT JOIN KHUYENMAI km ON km.MAKM = hd.MAKM
            WHERE ct.MAHD = ?
        )
        WHERE MAHD = ?;
    """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, mahd);
            ps.setString(2, mahd);
            ps.executeUpdate();
        }
    }

    public boolean exists(String field, String value, String excluded) {
        String sql;
        Object[] args;
        if (excluded == null) {
            sql = "Select 1 from KhachHang where " + field + "=?";
            args = new Object[]{
                value
            };
        } else {
            sql = "Select 1 from KhachHang where " + field + "=? and makh <>?";
            args = new Object[]{
                value, excluded
            };
        }
        return XJdbc.getValue(sql, args) != null;
    }

    public void delete(String mahd) {
        String sql = "Delete from HOADON where MAHD=?";
        XJdbc.executeUpdate(sql, mahd);
    }

    public boolean huyHoaDon(String mahd) {
        System.out.println("hủy đi nào!");
        Connection con = null;
        try {
            con = XJdbc.openConnection();
            System.out.println("Mở kết nối thành công");
            con.setAutoCommit(false);
            System.out.println("Đã set AutoCommit = false");

            // --- các câu lệnh xóa và update như trước ---
            // Lấy danh sách MaSeri
            List<String> listMaSeri = new ArrayList<>();
            System.out.println("Bắt đầu lấy danh sách MaSeri");
            String sqlGetSeri = "SELECT MASERI FROM SERIDABAN WHERE MACTHD IN (SELECT MACTHD FROM CHITIETHOADON WHERE MAHD = ?)";
            try (PreparedStatement ps = con.prepareStatement(sqlGetSeri)) {
                ps.setString(1, mahd);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    String seri = rs.getString("MaSeri");
                    listMaSeri.add(seri);
                    System.out.println("Lấy được MaSeri: " + seri);
                }
            }
            System.out.println("Hoàn thành lấy danh sách MaSeri, tổng số: " + listMaSeri.size());

            // Xóa SeriDaBan
            System.out.println("Bắt đầu xóa dữ liệu trong SERIDABAN");
            String sqlDeleteSeriDaBan = "DELETE FROM SERIDABAN WHERE MACTHD IN (SELECT MACTHD FROM CHITIETHOADON WHERE MAHD = ?)";
            try (PreparedStatement ps = con.prepareStatement(sqlDeleteSeriDaBan)) {
                ps.setString(1, mahd);
                int rowsDeleted = ps.executeUpdate();
                System.out.println("Đã xóa " + rowsDeleted + " bản ghi trong SERIDABAN");
            }

            // Cập nhật Seri
            System.out.println("Bắt đầu cập nhật trạng thái Seri");
            String sqlUpdateSeri = "UPDATE Seri SET TrangThai = 1 WHERE MaSeri = ?";
            try (PreparedStatement ps = con.prepareStatement(sqlUpdateSeri)) {
                for (String maSeri : listMaSeri) {
                    ps.setString(1, maSeri);
                    int rowsUpdated = ps.executeUpdate();
                    System.out.println("Cập nhật Seri " + maSeri + ": " + rowsUpdated + " bản ghi");
                }
            }
            System.out.println("Hoàn thành cập nhật trạng thái Seri");

            // Xóa ChiTietHoaDon
            System.out.println("Bắt đầu xóa chi tiết hóa đơn");
            String sqlDeleteCTHD = "DELETE FROM CHITIETHOADON WHERE MAHD = ?";
            try (PreparedStatement ps = con.prepareStatement(sqlDeleteCTHD)) {
                ps.setString(1, mahd);
                int rowsDeleted = ps.executeUpdate();
                System.out.println("Đã xóa " + rowsDeleted + " bản ghi chi tiết hóa đơn");
            }

            // Xóa HoaDon
            System.out.println("Bắt đầu xóa hóa đơn");
            String sqlDeleteHD = "DELETE FROM HOADON WHERE MAHD = ?";
            try (PreparedStatement ps = con.prepareStatement(sqlDeleteHD)) {
                ps.setString(1, mahd);
                int rowsDeleted = ps.executeUpdate();
                System.out.println("Đã xóa " + rowsDeleted + " bản ghi hóa đơn");
            }

            con.commit();
            System.out.println("Commit thành công");
            return true;

        } catch (Exception e) {
            System.err.println("Lỗi xảy ra trong quá trình hủy hóa đơn:");
            e.printStackTrace();
            if (con != null) {
                try {
                    con.rollback();
                    System.err.println("Đã rollback transaction");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                    System.out.println("Đóng kết nối thành công");
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public boolean thanhToanHoaDon(String maHD) throws SQLException {
        String sqlHoaDon = "UPDATE HOADON SET TrangThai = 0, NgayThanhToan = GETDATE() WHERE MaHD = ?";
        Connection con = null;
        PreparedStatement psHoaDon = null;
        PreparedStatement psChiTiet = null;

        try {
            con = XJdbc.openConnection();
            con.setAutoCommit(false);

            psHoaDon = con.prepareStatement(sqlHoaDon);
            psHoaDon.setString(1, maHD);
            psHoaDon.executeUpdate();

            con.commit();
            return true;

        } catch (SQLException e) {
            if (con != null) {
                con.rollback();
            }
            e.printStackTrace();
            return false;
        } finally {
            if (psChiTiet != null) {
                psChiTiet.close();
            }
            if (psHoaDon != null) {
                psHoaDon.close();
            }
            if (con != null) {
                con.close();
            }
        }
    }

}
