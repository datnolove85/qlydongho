/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAOImpl;

import DAO.SanPhamChiTietDAO;
import DAO.SanPhamDAO;
import DAO.SeriDAO;
import Entity.HoaDonChiTiet;
import Entity.Hoadon;
import Entity.SanPham;
import Entity.SanPhamChiTiet;
import Entity.Seri;
import Entity.SeriView;
import Entity.ThanhToan;
import Util.XJdbc;
import Util.XQuery;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.sql.rowset.JdbcRowSet;

/**
 *
 * @author MSI
 */
public class HoaDonChiTietDAOImpl {

    public List<HoaDonChiTiet> getAllHDCT() {
        String sql = "select*from CHITIETHOADON";
        return XQuery.getBeanList(HoaDonChiTiet.class, sql);
    }

    public List<HoaDonChiTiet> finbymahd(String mahd) {
        String sql = "select*from CHITIETHOADON where MAHD like?";
        Object[] value = {
            "%" + mahd + "%"
        };
        return XQuery.getBeanList(HoaDonChiTiet.class, sql, value);
    }

    public List<HoaDonChiTiet> findByTenSanPham(String MASP) {
        String sql = "SELECT * FROM CHITIETHOADON WHERE MASP LIKE ?";
        Object[] value = {"%" + MASP + "%"};
        return XQuery.getBeanList(HoaDonChiTiet.class, sql, value);
    }

    // Phiên bản mới nhận Connection
    public String createAndGetId(HoaDonChiTiet ct, Connection con) throws SQLException {
        String sql = """
        INSERT INTO CHITIETHOADON(MAHD, MACT, SOLUONG, GIABAN, THANHTIEN)
        VALUES (?, ?, ?, ?, ?);
        SELECT MACTHD FROM CHITIETHOADON WHERE ID= SCOPE_IDENTITY();
    """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ct.getMahd());
            ps.setString(2, ct.getMact());
            ps.setInt(3, ct.getSoluong());
            ps.setDouble(4, ct.getGiaban());
            ps.setDouble(5, ct.getThanhtien());

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("MACTHD");
            }
            return null;
        }
    }

    public List<ThanhToan> thanhtoanTheoSeri(List<String> dsMaSeri) {
        if (dsMaSeri == null || dsMaSeri.isEmpty()) {
            return new ArrayList<>();
        }

        // Tạo chuỗi dấu ? tương ứng số lượng mã seri
        String placeholders = String.join(",", Collections.nCopies(dsMaSeri.size(), "?"));

        String sql = "SELECT \n"
                + "    ctsp.MACT,\n"
                + "    hd.MaHD,\n"
                + "    nv.TenNV,\n"
                + "    hd.Sdt,\n"
                + "    hd.NgayTao,        -- có giờ phút giây\n"
                + "    cthd.GiaBan,\n"
                + "    hd.NgayThanhToan,  -- có giờ phút giây\n"
                + "    km.GiaTriGiam,\n"
                + "    sdb.MaSeri,\n"
                + "    sp.TenSP,\n"
                + "    kh.TenKH\n"
                + "FROM SERIDABAN sdb\n"
                + "JOIN CHITIETHOADON cthd ON sdb.MaCTHD = cthd.MaCTHD\n"
                + "JOIN HOADON hd ON cthd.MaHD = hd.MaHD\n"
                + "JOIN NHANVIEN nv ON hd.MaNV = nv.MaNV\n"
                + "JOIN CHITIETSANPHAM ctsp ON cthd.MACT = ctsp.MACT\n"
                + "JOIN SANPHAM sp ON ctsp.MaSP = sp.MaSP\n"
                + "LEFT JOIN KHUYENMAI km ON hd.MaKM = km.MaKM\n"
                + "LEFT JOIN KHACHHANG kh ON hd.MaKH = kh.MaKH\n"
                + "WHERE sdb.MaSeri IN (" + placeholders + ")";

        return XQuery.getBeanList(ThanhToan.class, sql, dsMaSeri.toArray());
    }

    public void delete(String mahd) {
        String sql = "Delete from CHITIETHOADON where MACTHD=?";
        XJdbc.executeUpdate(sql, mahd);
    }
}
