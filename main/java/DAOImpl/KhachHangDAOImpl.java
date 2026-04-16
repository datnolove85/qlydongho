/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAOImpl;

import DAO.KhachHangDAO;
import Entity.Hoadon;
import UI.KhachHangUI;
import Entity.KhachHang;
import Util.XJdbc;
import Util.XQuery;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.List;

/**
 *
 * @author MSI
 */
public class KhachHangDAOImpl implements KhachHangDAO {

    public List<KhachHang> findAll() {
        String sql = "select*from KHACHHANG";
        return XQuery.getBeanList(KhachHang.class, sql);
    }

    public KhachHang create(KhachHang entity) {
        String sql = "insert into KHACHHANG (MAKH,TENKH,EMAIL,SDT,DIACHI,GIOITINH,TRANGTHAI) values(?,?,?,?,?,?,?)";
        Object[] values = {
            entity.getMakh(),
            entity.getTenkh(),
            entity.getEmail(),
            entity.getSdt(),
            entity.getDiachi(),
            entity.isGioitinh(),
            entity.getTrangthai()
        };
        XJdbc.executeUpdate(sql, values);
        return entity;
    }

    public String create1(KhachHang kh) {
        String sql = """
        INSERT INTO KHACHHANG(TENKH, EMAIL, SDT, DIACHI, GIOITINH,TRANGTHAI)
        VALUES (?, ?, ?, ?, ?,?);
        SELECT MAKH FROM KHACHHANG WHERE ID= SCOPE_IDENTITY();        
    """;

        try (Connection con = XJdbc.openConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            // 1. TENKH
            ps.setString(1, kh.getTenkh());

            // 2. EMAIL (cho phép null)
            if (kh.getEmail() == null) {
                ps.setNull(2, Types.VARCHAR);
            } else {
                ps.setString(2, kh.getEmail());
            }

            // 3. SDT
            ps.setString(3, kh.getSdt());

            // 4. DIACHI
            ps.setString(4, kh.getDiachi());

            // 5. GIOITINH (ví dụ luôn true)
            ps.setBoolean(5, true);
            ps.setInt(6, 1);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
               return rs.getString("MAKH");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void update(KhachHang entity) {
        String sql = "update KHACHHANG set TENKH=?,EMAIL=?,SDT=?,DIACHI=?,GIOITINH=?,TRANGTHAI=? where MAKH=?";
        Object[] values = {
            entity.getTenkh(),
            entity.getEmail(),
            entity.getSdt(),
            entity.getDiachi(),
            entity.isGioitinh(),
            entity.getTrangthai(),
            entity.getMakh(),};
        XJdbc.executeUpdate(sql, values);

    }

    public void deleteById(String makh) {
        String sql = "update khachhang set trangthai=0 where makh=?";
        XJdbc.executeUpdate(sql, makh);
    }
    public void deleteBySDT(String sdt){
        String sql = "delete from KHACHHANG where sdt=?";
        XJdbc.executeUpdate(sql, sdt);
    }

    public KhachHang findById(String id) {
        String sql = "Select * from KHACHHANG where Sdt=?";
        return XQuery.getSingleBean(KhachHang.class, sql, id);

    }

    @Override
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
}
