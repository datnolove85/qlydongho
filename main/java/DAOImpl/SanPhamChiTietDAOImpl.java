/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAOImpl;

import DAO.SanPhamChiTietDAO;
import Entity.SanPhamChiTiet;
import Entity.Seri;
import UI.SeriAddUI;
import UI.SeriRemoveUI;
import Util.XJdbc;
import Util.XQuery;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

/**
 *
 * @author datno
 */
public class SanPhamChiTietDAOImpl implements SanPhamChiTietDAO {

    public void deleteById(String mact) {
    // 1. Update SERI (ẩn seri)
    String sqlSeri = "UPDATE SERI SET TrangThai = 0 WHERE MACT = ?";
    XJdbc.executeUpdate(sqlSeri, mact);

    // 2. Update chi tiết sản phẩm (ẩn biến thể + số lượng = 0)
    String sqlCT = "UPDATE CHITIETSANPHAM SET Soluong = 0, TrangThai = 0 WHERE MACT = ?";
    XJdbc.executeUpdate(sqlCT, mact);

    // 3. Lấy MASP từ chi tiết sản phẩm
    String sqlGetMaSP = "SELECT MASP FROM CHITIETSANPHAM WHERE MACT = ?";
    String masp = (String) XJdbc.getValue(sqlGetMaSP, mact);

    // 4. Tính tổng số lượng còn lại của các biến thể sản phẩm
    String sqlSum = "SELECT SUM(Soluong) FROM CHITIETSANPHAM WHERE MASP = ?";
    Integer tongSL = (Integer) XJdbc.getValue(sqlSum, masp);
    if (tongSL == null) tongSL = 0;

    // 5. Cập nhật lại số lượng ở bảng SANPHAM
    String sqlUpdateSP = "UPDATE SANPHAM SET Soluong = ? WHERE MASP = ?";
    XJdbc.executeUpdate(sqlUpdateSP, tongSL, masp);
}


    public List<SanPhamChiTiet> findAllByMa(String ma) {
        return XQuery.getBeanList(SanPhamChiTiet.class, findAllByMa, ma);
    }

    public List<SanPhamChiTiet> findByIdd(String id) {
        String findById = "SELECT \n"
                + "    ct.MACT, ct.MASP,\n"
                + "    ct.MADD AS maDayDeo, dd.CHATLIEU AS chatLieuDay,\n"
                + "    ct.MAMAU AS maMau, m.TENMAU AS tenMau,\n"
                + "    ct.SOLUONG, ct.GIABAN, ct.TRANGTHAI\n"
                + "FROM CHITIETSANPHAM ct\n"
                + "JOIN DAYDEO dd ON ct.MADD = dd.MADD\n"
                + "JOIN MAU m ON ct.MAMAU = m.MAMAU\n"
                + "WHERE ct.MACT like ?";
        return XQuery.getBeanList(SanPhamChiTiet.class, findById, "%" + id + "%");
    }

    public List<Seri> findSeriById(String ma) {
        return XQuery.getBeanList(Seri.class, findSeriById, ma);
    }
    String findAll = """
   
       SELECT 
            ct.MACT AS maCT, 
            ct.MASP AS maSP,
            ct.MADD AS maDayDeo,      -- Thêm mã dây đeo để map vào entity
            dd.CHATLIEU AS chatLieuDay, 
            ct.MAMAU AS maMau,        -- Thêm mã màu để map vào entity
            m.TENMAU AS tenMau, 
            ct.SOLUONG AS soLuong, 
            ct.GIABAN AS giaBan, 
            ct.TRANGTHAI AS trangThai
        FROM CHITIETSANPHAM ct
        JOIN DAYDEO dd ON ct.MADD = dd.MADD
        JOIN MAU m ON ct.MAMAU = m.MAMAU
""";

    String findAllByMa = "SELECT \n"
            + "    ct.MACT, ct.MASP,\n"
            + "    ct.MADD AS maDayDeo, dd.CHATLIEU AS chatLieuDay,\n"
            + "    ct.MAMAU AS maMau, m.TENMAU AS tenMau,\n"
            + "    ct.SOLUONG, ct.GIABAN, ct.TRANGTHAI\n"
            + "FROM CHITIETSANPHAM ct\n"
            + "JOIN DAYDEO dd ON ct.MADD = dd.MADD\n"
            + "JOIN MAU m ON ct.MAMAU = m.MAMAU\n"
            + "WHERE ct.MASP = ?";

    String findSeriById = "Select *from Seri where mact=? and trangthai=1";

    public List<SanPhamChiTiet> findAll() {

        return XQuery.getBeanList(SanPhamChiTiet.class, findAll);
    }

    public SanPhamChiTiet create(SanPhamChiTiet entity, String maDay, String maMau) {
        Object[] values = {
            entity.getMaCT(),
            entity.getMaSP(),
            maDay,
            maMau,
            0, // chi tiết mới chưa có seri
            entity.getGiaBan(),
            1
        };
        String sql = "INSERT INTO CHITIETSANPHAM (MACT, MASP, MADD, MAMAU, SOLUONG, GIABAN, TRANGTHAI) VALUES (?, ?, ?, ?, ?, ?, ?)";
        XJdbc.executeUpdate(sql, values);

        return entity;
    }

    public void update(SanPhamChiTiet entity, String maDay, String maMau) {
        Connection conn = null;
        try {
            conn = Util.XJdbc.openConnection();
            conn.setAutoCommit(false); // Bắt đầu transaction

            // 1. Lấy số lượng cũ
            int oldQty = XJdbc.getValue(
                    "SELECT SoLuong FROM CHITIETSANPHAM WHERE MACT = ?",
                    entity.getMaCT()
            );
            int newQty = entity.getSoLuong();
            System.out.println("cũ" + oldQty + "mới" + newQty);
            // 2. Cập nhật chi tiết sản phẩm
            Object[] values = {
                entity.getMaSP(),
                maDay,
                maMau,
                entity.getSoLuong(),
                entity.getGiaBan(),
                entity.isTrangThai(),
                entity.getMaCT()
            };
            XJdbc.executeUpdate(
                    "UPDATE CHITIETSANPHAM "
                    + "SET MASP=?, MADD=?, MAMAU=?, SoLuong=?, GiaBan=?, TrangThai=? "
                    + "WHERE MACT=?",
                    values
            );
            String sqlSeri = "UPDATE SERI SET TRANGTHAI = ? WHERE MACT IN (SELECT MACT FROM CHITIETSANPHAM WHERE MASP = ?)";
            XJdbc.executeUpdate(sqlSeri, entity.isTrangThai(), entity.getMaSP());

//            // 3. Đồng bộ trạng thái seri
//            XJdbc.executeUpdate(
//                    "UPDATE SERI SET TrangThai = ? WHERE MACT = ?",
//                    entity.isTrangThai(), entity.getMaCT()
//            );
            // 4. Nếu số lượng tăng → thêm seri
            if (newQty > oldQty) {
                int soThem = newQty - oldQty;

                SeriAddUI dialog = new SeriAddUI(null, true, entity.getMaCT(), soThem);
                dialog.setVisible(true);
                List<Seri> seriMoi = dialog.getList();

                if (seriMoi.size() != soThem) {
                    JOptionPane.showMessageDialog(null, "Chưa nhập đủ seri, hủy cập nhật!");
                    conn.rollback();
                    return;
                }

                for (Seri seri : seriMoi) {
                    XJdbc.executeUpdate(
                            "INSERT INTO SERI (MASERI, MACT, TrangThai) VALUES (?, ?, ?)",
                            seri.getMaseri(), seri.getMact(), 1
                    );
                }
            } // 5. Nếu số lượng giảm → xóa seri
            else if (newQty < oldQty) {
                int soXoa = oldQty - newQty;

                List<Seri> seriDangCo = new ArrayList<>();
                ResultSet rs = XJdbc.executeQuery(
                        "SELECT MASERI, MACT, TrangThai FROM SERI WHERE MACT = ? AND TrangThai = 1",
                        entity.getMaCT()
                );

                while (rs.next()) {
                    System.out.println("" + rs.getString("maseri"));
                    seriDangCo.add(new Seri(
                            rs.getString("MASERI"),
                            rs.getString("MACT"),
                            rs.getBoolean("TrangThai")
                    ));
                }
                rs.close();

                SeriRemoveUI dialog = new SeriRemoveUI(null, true, seriDangCo, soXoa);
                dialog.setVisible(true);
                List<Seri> seriXoa = dialog.getSelectedSeri();

                if (seriXoa.size() != soXoa) {
                    JOptionPane.showMessageDialog(null, "Chưa chọn đủ seri cần xóa, hủy cập nhật!");
                    conn.rollback();
                    return;
                }

                for (Seri seri : seriXoa) {
                    XJdbc.executeUpdate(
                            "UPDATE SERI SET TrangThai = 0 WHERE MASERI = ?",
                            seri.getMaseri()
                    );
                }
            } else {

            }

            conn.commit(); // 6. Commit transaction

        } catch (Exception e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
            throw new RuntimeException(e);
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public boolean exists(String field, String value, String excluded) {
        String sql;
        Object[] args;
        if (excluded == null) {
            sql = "Select 1 from ChiTietSanPham where " + field + "=?";
            args = new Object[]{
                value
            };
        } else {
            sql = "Select 1 from ChiTietSanPham where " + field + " = ? and mact <>?";
            args = new Object[]{
                value, excluded
            };
        }
        return XJdbc.getValue(sql, args) != null;
    }

    public boolean exists2(String field, String value, String excluded) {
        String sql;
        Object[] args;
        if (excluded == null) {
            sql = "Select 1 from SanPham where " + field + "=?";
            args = new Object[]{
                value
            };
        } else {
            sql = "Select 1 from ChiTietSanPham where " + field + " = ? and mact <>?";
            args = new Object[]{
                value, excluded
            };
        }
        return XJdbc.getValue(sql, args) != null;
    }

    public void syncProductStatus(String masp) {
        String sql = """
        UPDATE SANPHAM
        SET TrangThai = CASE 
            WHEN EXISTS (SELECT 1 FROM CHITIETSANPHAM WHERE MASP = ? AND TrangThai = 1)
            THEN 1 ELSE 0 END
        WHERE MASP = ?
    """;
        XJdbc.executeUpdate(sql, masp, masp);
    }

    public void syncChiTietSanPham(String maSP) {
        String sql = """
        UPDATE CHITIETSANPHAM
        SET TrangThai = CASE 
            WHEN SoLuong > 0 THEN 1 
            ELSE 0 
        END
        WHERE MASP = ?
    """;
        XJdbc.executeUpdate(sql, maSP);
    }

    public void syncProductStatusAndQuantity(String maSP) {
        String sql = "UPDATE SANPHAM "
                + "SET SoLuong = (SELECT ISNULL(SUM(SoLuong),0) FROM CHITIETSANPHAM WHERE MASP = ?), "
                + "    TrangThai = CASE WHEN (SELECT ISNULL(SUM(SoLuong),0) FROM CHITIETSANPHAM WHERE MASP = ?) > 0 THEN 1 ELSE 0 END "
                + "WHERE MASP = ?";

        try {
            int rows = XJdbc.executeUpdate(sql, maSP, maSP, maSP);
            if (rows > 0) {
                System.out.println("✅ Đồng bộ thành công cho sản phẩm: " + maSP + " | Rows affected: " + rows);
            } else {
                System.out.println("⚠️ Không tìm thấy sản phẩm với mã: " + maSP);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public int countActiveSeri(String mact) {
        String sql = "select count(*) from Seri where mact = ? and trangthai = 1";
        Integer count = XJdbc.getValue(sql, mact);
        return count != null ? count : 0;

    }
//------------------------------------------------------Không dùng---------------------------------------------//

    @Override
    public SanPhamChiTiet create(SanPhamChiTiet entity) {
        String create = "Insert into ChiTietSanPham values (?,?,?,?,?,?,?)";

        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void update(SanPhamChiTiet entity) {
        String update = "Update ChiTietSanPham set masp=?,madd=?,mamau=?,soluong=?,giaban=?,trangthai=? where mact=?";
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public SanPhamChiTiet findById(String id) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public void delete(String ma) {
        String delete = "Delete from ChiTietSanPham where mact=?";
        XJdbc.executeUpdate(delete, ma);

    }

}
