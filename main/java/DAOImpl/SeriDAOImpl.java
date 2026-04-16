/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAOImpl;

import DAO.SeriDAO;
import Entity.Seri;
import Entity.SeriView;
import Util.XJdbc;
import Util.XQuery;
import java.util.List;

/**
 *
 * @author datno
 */
public class SeriDAOImpl implements SeriDAO {

    String getAll = "Select *from Seri ";
    String create = "Insert into Seri values (?,?,?,?)";
    String update = "Update Seri set mact=?,trangthai=?,ngaynhap=? where maseri=? ";
    String delete = "Update Seri set trangthai=0 where maseri=?";

    public Seri create(Seri seri) {
        Object[] value = {
            seri.getMaseri(),
            seri.getMact(),
            seri.isTrangthai(),
            seri.getNgaynhap()
        };
        XJdbc.executeUpdate(create, value);
        // Tăng số lượng ở bảng chi tiết
        String sqlUpdate = "UPDATE CHITIETSANPHAM SET SoLuong = SoLuong + 1 WHERE MACT = ?";
        XJdbc.executeUpdate(sqlUpdate, seri.getMact());
        return seri;
    }

    public void update(Seri seri) {
        // --- 1) Lấy dữ liệu cũ của SERI ---
        String oldMact = (String) XJdbc.getValue(
                "SELECT MACT FROM SERI WHERE MASERI = ?", seri.getMaseri());
        Boolean oldTrangThai = (Boolean) XJdbc.getValue(
                "SELECT TrangThai FROM SERI WHERE MASERI = ?", seri.getMaseri());

        // Lấy MASP cũ/mới từ MACT cũ/mới
        String oldMasp = oldMact == null ? null
                : (String) XJdbc.getValue("SELECT MASP FROM CHITIETSANPHAM WHERE MACT = ?", oldMact);
        String newMact = seri.getMact();
        String newMasp = newMact == null ? null
                : (String) XJdbc.getValue("SELECT MASP FROM CHITIETSANPHAM WHERE MACT = ?", newMact);

        // --- 2) Update bản ghi SERI như cũ ---
        Object[] value = {
            seri.getMact(),
            seri.isTrangthai(),
            seri.getNgaynhap(),
            seri.getMaseri()
        };
        XJdbc.executeUpdate(update, value);

        boolean newTrangThai = seri.isTrangthai();

        // --- 3) Cập nhật SoLuong cho CHITIETSANPHAM (theo thay đổi MACT/TrangThai) ---
        if (oldMact != null && oldMact.equals(newMact)) {
            // Không đổi MACT, chỉ đổi trạng thái
            if (oldTrangThai != null && oldTrangThai != newTrangThai) {
                int delta = newTrangThai ? +1 : -1;
                XJdbc.executeUpdate("UPDATE CHITIETSANPHAM SET SoLuong = SoLuong + ? WHERE MACT = ?", delta, newMact);
            }
        } else {
            // Đổi sang MACT khác (có thể thuộc sản phẩm khác)
            if (oldTrangThai != null && oldTrangThai) {
                // Seri trước đó đang hoạt động => trừ ở chi tiết cũ
                XJdbc.executeUpdate("UPDATE CHITIETSANPHAM SET SoLuong = SoLuong - 1 WHERE MACT = ?", oldMact);
            }
            if (newTrangThai) {
                // Seri mới đang hoạt động => cộng ở chi tiết mới
                XJdbc.executeUpdate("UPDATE CHITIETSANPHAM SET SoLuong = SoLuong + 1 WHERE MACT = ?", newMact);
            }
        }

        // Đồng bộ trạng thái chi tiết theo số lượng (hết số lượng thì 0)
        if (newMact != null) {
            XJdbc.executeUpdate(
                    "UPDATE CHITIETSANPHAM SET TrangThai = CASE WHEN SoLuong > 0 THEN 1 ELSE 0 END WHERE MACT = ?",
                    newMact
            );
        }
        if (oldMact != null && !oldMact.equals(newMact)) {
            XJdbc.executeUpdate(
                    "UPDATE CHITIETSANPHAM SET TrangThai = CASE WHEN SoLuong > 0 THEN 1 ELSE 0 END WHERE MACT = ?",
                    oldMact
            );
        }

        // --- 4) Cập nhật SoLuong cho SANPHAM = tổng SoLuong các CHITIETSANPHAM ---
        // (Làm theo SUM để luôn đúng dù có tình huống biên)
        if (newMasp != null) {
            XJdbc.executeUpdate(
                    "UPDATE SANPHAM SET SoLuong = (SELECT COALESCE(SUM(SoLuong),0) FROM CHITIETSANPHAM WHERE MASP = ?) WHERE MASP = ?",
                    newMasp, newMasp
            );
            // Sync trạng thái sản phẩm theo chi tiết
            XJdbc.executeUpdate(
                    "UPDATE SANPHAM SET TrangThai = CASE "
                    + "WHEN EXISTS (SELECT 1 FROM CHITIETSANPHAM WHERE MASP = SANPHAM.MASP AND TrangThai = 1) "
                    + "THEN 1 ELSE 0 END WHERE MASP = ?",
                    newMasp
            );
        }
        if (oldMasp != null && (newMasp == null || !oldMasp.equals(newMasp))) {
            XJdbc.executeUpdate(
                    "UPDATE SANPHAM SET SoLuong = (SELECT COALESCE(SUM(SoLuong),0) FROM CHITIETSANPHAM WHERE MASP = ?) WHERE MASP = ?",
                    oldMasp, oldMasp
            );
            XJdbc.executeUpdate(
                    "UPDATE SANPHAM SET TrangThai = CASE "
                    + "WHEN EXISTS (SELECT 1 FROM CHITIETSANPHAM WHERE MASP = SANPHAM.MASP AND TrangThai = 1) "
                    + "THEN 1 ELSE 0 END WHERE MASP = ?",
                    oldMasp
            );
        }
    }

    public void deleteById(String maSeri, String maCT) {
        // 1. Xóa mềm seri
        String sqlDel = "UPDATE SERI SET TrangThai = 0 WHERE MASERI = ?";
        XJdbc.executeUpdate(sqlDel, maSeri);
        System.out.println(">> Seri " + maSeri + " đã set TrangThai=0");

        // 2. Giảm số lượng chi tiết
        String sqlDec = "UPDATE CHITIETSANPHAM SET SoLuong = SoLuong - 1 WHERE MACT = ?";
        XJdbc.executeUpdate(sqlDec, maCT);
        System.out.println(">> ChiTiet " + maCT + " đã giảm 1 số lượng");

        // 3. Đếm seri còn hoạt động
        String sqlCount = "SELECT COUNT(*) FROM SERI WHERE MACT = ? AND TrangThai = 1";
        int count = (int) XJdbc.getValue(sqlCount, maCT);
        System.out.println(">> Seri còn hoạt động cho MACT=" + maCT + " = " + count);

        // 4. Nếu hết seri -> update trạng thái chi tiết
        if (count == 0) {
            String sqlUpdate = "UPDATE CHITIETSANPHAM SET TrangThai = 0 WHERE MACT = ?";
            XJdbc.executeUpdate(sqlUpdate, maCT);
            System.out.println(">> ChiTiet " + maCT + " đã set TrangThai=0");
        }

        // 5. Giảm số lượng sản phẩm (dựa vào MASP của chi tiết)
        String sqlGetMaSP = "SELECT MASP FROM CHITIETSANPHAM WHERE MACT = ?";
        String maSP = (String) XJdbc.getValue(sqlGetMaSP, maCT);
        System.out.println(">> MASP tương ứng = " + maSP);

        if (maSP != null) {
            String sqlDecSP = "UPDATE SANPHAM SET SoLuong = SoLuong - 1 WHERE MASP = ?";
            XJdbc.executeUpdate(sqlDecSP, maSP);
            System.out.println(">> SanPham " + maSP + " đã giảm 1 số lượng");

            // ✅ 6. Nếu số lượng sản phẩm về 0 thì update trạng thái sản phẩm
            String sqlCheckSP = "SELECT SoLuong FROM SANPHAM WHERE MASP = ?";
            int soLuongSP = ((Number) XJdbc.getValue(sqlCheckSP, maSP)).intValue();
            if (soLuongSP == 0) {
                String sqlUpdateSP = "UPDATE SANPHAM SET TrangThai = 0 WHERE MASP = ?";
                XJdbc.executeUpdate(sqlUpdateSP, maSP);
                System.out.println(">> SanPham " + maSP + " đã set TrangThai=0");
            }
        }

    }

    public boolean exists(String field, String value, String excluded) {
        String sql;
        Object[] args;
        if (excluded == null) {
            sql = "Select 1 from Seri where " + field + "=?";
            args = new Object[]{
                value
            };
        } else {
            sql = "Select 1 from Seri where " + field + "=? and maseri <> ?";
            args = new Object[]{
                value, excluded
            };
        }
        return XJdbc.getValue(sql, args) != null;
    }

    public List<Seri> findByIdd(String id) {
        String sql = "Select *from Seri where maseri like ?";
        return XQuery.getBeanList(Seri.class, sql, "%" + id + "%");
    }

    public List<Seri> findByMaCT(String ma) {
        String sql = "Select *from Seri where mact like ? AND TRANGTHAI=1";
        return XQuery.getBeanList(Seri.class, sql, "%" + ma + "%");
    }

    @Override
    public void deleteById(String id) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public List<Seri> findAll() {
        return XQuery.getBeanList(Seri.class, getAll);
    }

    @Override
    public Seri findById(String id) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public List<SeriView> getSeriList(String ma) {
        String sql = """
        SELECT s.MASERI, ct.MACT, sp.MASP, sp.TENSP,ct.giaban
        FROM SERI s
        JOIN CHITIETSANPHAM ct ON s.MACT = ct.MACT
        JOIN SANPHAM sp ON ct.MASP = sp.MASP where s.maseri=?
    """;
        return XQuery.getBeanList(SeriView.class, sql, ma);
    }

    public List<Seri> getSeri() {
        String sql = "SELECT * FROM SERI WHERE TRANGTHAI = 1 ";
        return XQuery.getBeanList(Seri.class, sql);
    }

    public void delete2(String ma) {
        String sql = "Delete from SeriDaBan where mahdct=?";
        XJdbc.executeUpdate(sql, ma);
    }

}
