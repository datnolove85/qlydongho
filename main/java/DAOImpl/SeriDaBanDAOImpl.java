/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAOImpl;

import Entity.HoaDonChiTiet;
import Entity.SeriDaBan;
import Util.XJdbc;
import Util.XQuery;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author MSI
 */
public class SeriDaBanDAOImpl {

    public List<SeriDaBan> finbyseri(String machtd) {
        String sql = "SELECT*FROM SERIDABAN WHERE MACTHD LIKE?";
        Object[] value = {
            "%" + machtd + "%"
        };
        return XQuery.getBeanList(SeriDaBan.class, sql, value);
    }

    // Phiên bản mới nhận Connection
// Phiên bản cũ giữ nguyên
// Phiên bản mới nhận Connection
    public SeriDaBan create(SeriDaBan srdb, Connection con) throws SQLException {
        String sql = "INSERT INTO SeriDaBan(MaSeri, MACTHD, Ngayban) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, srdb.getMaseri());
            ps.setString(2, srdb.getMacthd());
            ps.setString(3, srdb.getNgayban());
            ps.executeUpdate();
            return srdb;
        }
    }



    public void delete2(String ma) {
        String sql = "Delete from SeriDaBan where macthd=?";
        XJdbc.executeUpdate(sql, ma);
    }
}
