/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAOImpl;

import Entity.KhuyenMai;
import Util.XJdbc;
import Util.XQuery;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 *
 * @author MSI
 */
public class KhuyenMaiDAOImpl {

    public List<KhuyenMai> getAllkm() {
        String sql = "select*from KHUYENMAI";
        return XQuery.getBeanList(KhuyenMai.class, sql);
    }

    public int create(KhuyenMai entity) {
        String sql = "insert into KHUYENMAI (MAKM,TENKM,DIEUKIEN,GIATRIGIAM,NGAYBATDAU,NGAYKETTHUC,TRANGTHAI) values(?,?,?,?,?,?,?)";
        Object[] value = {
            entity.getMakm(),
            entity.getTenkm(),
            entity.getDieukien(),
            entity.getGiatrigiam(),
            entity.getNgaybatdau(),
            entity.getNgayketthuc(),
            entity.getTRANGTHAI()
        };
        return XJdbc.executeUpdate(sql, value);
    }

    public int update(KhuyenMai entity) {
        String sql = "UPDATE KHUYENMAI SET TENKM=?, DIEUKIEN=?, GIATRIGIAM=?, NGAYBATDAU=?, NGAYKETTHUC=?, TRANGTHAI=? WHERE MAKM=?";
        Object[] vlaue = {
            entity.getTenkm(),
            entity.getDieukien(),
            entity.getGiatrigiam(),
            entity.getNgaybatdau(),
            entity.getNgayketthuc(),
            entity.getTRANGTHAI(),
            entity.getMakm()

        };
        return XJdbc.executeUpdate(sql, vlaue);
    }

    public int delete(String MAKM) {
        String sql = "UPDATE KHUYENMAI SET TRANGTHAI = ?,NGAYBATDAU=GETDATE(), NGAYKETTHUC = GETDATE() WHERE MAKM = ?";
        return XJdbc.executeUpdate(sql, new Object[]{3, MAKM});
    }

    public List<KhuyenMai> finbyma(String ma) {
        String sql = "select*from KHUYENMAI where MAKM like ?";
        Object[] values = {
            "%" + ma + "%"
        };
        return XQuery.getBeanList(KhuyenMai.class, sql, values);
    }

    public List<KhuyenMai> finbyngthang(Date ngayBatDau, Date ngayKetThuc) {
        String sql = "SELECT * FROM KHUYENMAI WHERE NGAYBATDAU >= ? AND NGAYKETTHUC <= ?";

        java.sql.Date startDate = new java.sql.Date(ngayBatDau.getTime());
        java.sql.Date endDate = new java.sql.Date(ngayKetThuc.getTime());

        Object[] values = {startDate, endDate};

        return XQuery.getBeanList(KhuyenMai.class, sql, values);
    }

}
