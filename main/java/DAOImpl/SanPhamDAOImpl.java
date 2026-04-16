/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAOImpl;

import DAO.SanPhamDAO;
import Entity.SanPham;
import Entity.Seri;
import Util.XJdbc;
import Util.XQuery;
import java.util.List;
import javax.swing.JOptionPane;

/**
 *
 * @author datno
 */
public class SanPhamDAOImpl implements SanPhamDAO {

    String create = "Insert into SanPham values(?,?,?,?,?,?,?,?,?)";
    String update = "Update SanPham set tensp=?,thuonghieu=?,chatlieumat=?,duongkinhmat=?,xuatxu=?,gianiemyet=?,soluong=?,trangthai=? where masp=?";
    String delete = "Delete from SanPham where masp=?";
    String findByMaSp = "Select *from SanPham where masp like ?";

    String sql = """
    SELECT sp.MASP, sp.TENSP, sp.THUONGHIEU, sp.CHATLIEUMAT, sp.DUONGKINHMAT,
                    sp.XUATXU, sp.GIANIEMYET, 
                    ISNULL(COUNT(se.MASERI), 0) AS SOLUONG,  -- Đếm seri đang hoạt động
                    sp.TRANGTHAI
             FROM SANPHAM sp
             LEFT JOIN CHITIETSANPHAM ct ON sp.MASP = ct.MASP
             LEFT JOIN SERI se ON ct.MACT = se.MACT AND se.TRANGTHAI = 1
             GROUP BY sp.MASP, sp.TENSP, sp.THUONGHIEU, sp.CHATLIEUMAT, sp.DUONGKINHMAT,
                      sp.XUATXU, sp.GIANIEMYET, sp.TRANGTHAI
""";

    public List<SanPham> findAll() {
        return XQuery.getBeanList(SanPham.class, sql);
    }

    public SanPham create(SanPham sp) {
        Object[] values = {
            sp.getMasp(),
            sp.getTensp(),
            sp.getThuonghieu(),
            sp.getChatlieumat(),
            sp.getDuongkinhmat(),
            sp.getXuatxu(),
            sp.getGianiemyet(),
            0,
            0
        };
        XJdbc.executeUpdate(create, values);
        return sp;
    }

    public void update(SanPham sp) {
        // 0. Kiểm tra số lượng hiện tại trong DB
        String sqlCheck = "SELECT SOLUONG FROM SANPHAM WHERE MASP = ?";
        Integer sl = (Integer) XJdbc.getValue(sqlCheck, sp.getMasp());

        if (sl != null && sl == 0) {
            // ❌ Không cho đổi trạng thái
            Object[] values = {
                sp.getTensp(),
                sp.getThuonghieu(),
                sp.getChatlieumat(),
                sp.getDuongkinhmat(),
                sp.getXuatxu(),
                sp.getGianiemyet(),
                sp.getSoluong(),
                sp.getMasp()
            };
            String sql = """
            UPDATE SANPHAM
            SET Tensp=?, Thuonghieu=?, Chatlieumat=?, Duongkinhmat=?,
                Xuatxu=?, Gianiemyet=?, Soluong=?
            WHERE Masp=?
        """;
            XJdbc.executeUpdate(sql, values);

            JOptionPane.showMessageDialog(null,
                    "Không thể thay đổi trạng thái vì số lượng = 0");
        } else {
            // ✅ Cập nhật đầy đủ (bao gồm trạng thái)
            Object[] values = {
                sp.getTensp(),
                sp.getThuonghieu(),
                sp.getChatlieumat(),
                sp.getDuongkinhmat(),
                sp.getXuatxu(),
                sp.getGianiemyet(),
                sp.getSoluong(),
                sp.getTrangthai(),
                sp.getMasp()
            };
            XJdbc.executeUpdate(update, values);

            String sqlCT = "UPDATE CHITIETSANPHAM SET TRANGTHAI = ? WHERE MASP = ?";
            XJdbc.executeUpdate(sqlCT, sp.getTrangthai(), sp.getMasp());
        }

        // 3. Cập nhật seri theo trạng thái sản phẩm
//        String sqlSeri = "UPDATE SERI SET TRANGTHAI = ? WHERE MACT IN (SELECT MACT FROM CHITIETSANPHAM WHERE MASP = ?)";
//        XJdbc.executeUpdate(sqlSeri, sp.getTrangthai(), sp.getMasp());
    }

    public void deleteById(String masp) {
        // 1. Cập nhật trạng thái sản phẩm
        String sql1 = "UPDATE SANPHAM SET soluong=0, TRANGTHAI = 0 WHERE MASP = ?";
        XJdbc.executeUpdate(sql1, masp);

        // 2. Cập nhật trạng thái chi tiết sản phẩm
        String sql2 = "UPDATE CHITIETSANPHAM SET soluong=0, TRANGTHAI = 0 WHERE MASP = ?";
        XJdbc.executeUpdate(sql2, masp);

        // 3. Cập nhật trạng thái seri
        String sql3 = "UPDATE SERI SET TRANGTHAI = 0 WHERE MACT IN (SELECT MACT FROM CHITIETSANPHAM WHERE MASP = ?)";
        XJdbc.executeUpdate(sql3, masp);

    }

    public List<SanPham> findByMa(String id) {
        return XQuery.getBeanList(SanPham.class, findByMaSp, "%" + id + "%");
    }

    @Override
    public boolean exists(String field, String value, String excluded) {
        String sql;
        Object[] args;
        if (excluded == null) {
            sql = "Select 1 from SanPham where " + field + "=?";
            args = new Object[]{
                value
            };
        } else {
            sql = "Select 1 from SanPham where " + field + "=? and masp <> ?";
            args = new Object[]{
                value, excluded
            };
        }
        return XJdbc.getValue(sql, args) != null;
    }

    @Override
    public SanPham findById(String id) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

}
