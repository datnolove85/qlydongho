/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAOImpl;

import DAO.NhanVienDAO;
import Entity.NhanVien;
import Util.XJdbc;
import Util.XQuery;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;

/**
 *
 * @author datno
 */
public class NhanVienDAOImpl implements NhanVienDAO {

    String create = "Insert into NhanVien values(?,?,?,?,?,?,?,?,?)";
    String update = "Update NhanVien set tennv=?,chucvu=?,email=?,sdt=?,gioitinh=? ,tendangnhap=?,matkhau=?,trangthai=? where manv=?";
    String deleteById = "Delete from NhanVien where manv=?";
    String findByAll = "Select *from NhanVien";
    String findById = "Select *from NhanVien where manv=?";

    public List<NhanVien> findAll() {
        return XQuery.getBeanList(NhanVien.class, findByAll);
    }

    public NhanVien create(NhanVien nv) {
        Object[] values = {
            nv.getManv(),
            nv.getTennv(),
            nv.getChucvu(),
            nv.getEmail(),
            nv.getSdt(),
            nv.isGioitinh(),
            nv.getTendangnhap(),
            nv.getMatkhau(),
            nv.isTrangthai()
        };
        XJdbc.executeUpdate(create, values);
        return nv;
    }

    public void update(NhanVien nv) {
        Object[] values = {
            nv.getTennv(),
            nv.getChucvu(),
            nv.getEmail(),
            nv.getSdt(),
            nv.isGioitinh(),
            nv.getTendangnhap(),
            nv.getMatkhau(),
            nv.isTrangthai(),
            nv.getManv()
        };
        XJdbc.executeUpdate(update, values);
    }

    public void deleteById(String manv) {
        XJdbc.executeUpdate(deleteById, manv);
    }

    //Do oveeride nên cứ để cho có
    public NhanVien findById(String name) {
        return XQuery.getSingleBean(NhanVien.class, findById, name);
    }

    //
    public List<NhanVien> findByTen(String ten) {
        String sql = "Select *from NhanVien where tennv like ?";
        return XQuery.getBeanList(NhanVien.class, sql, "%" + ten + "%");
    }

    //Đây là phần của login
    public NhanVien findByName(String name) {
        String findByName = "Select *from NhanVien where tendangnhap=?";
        ResultSet rs = XJdbc.executeQuery(findByName, name);
        try {
            if (rs.next()) {
//                NhanVien nv = readResultSet(rs);
                NhanVien nv = new NhanVien();
                nv.setManv(rs.getString("manv"));
                nv.setTennv(rs.getString("tennv"));
                nv.setChucvu(rs.getString("chucvu"));
                nv.setEmail(rs.getString("Email"));
                nv.setSdt(rs.getString("Sdt"));
                nv.setTrangthai(rs.getBoolean("Trangthai"));
                nv.setGioitinh(rs.getBoolean("gioitinh"));
                nv.setTendangnhap(rs.getString("tendangnhap"));
                nv.setMatkhau(rs.getString("matkhau"));
                rs.getStatement().getConnection().close();
                return nv;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private NhanVien readResultSet(ResultSet rs) throws SQLException {
        NhanVien nv = new NhanVien();

        return nv;
    }

    @Override
    public boolean exists(String field, String value, String excludeId) {
        String sql;
        Object[] args;
        if (excludeId == null) {
            sql = "Select 1 from NhanVien where " + field + "=?";
            args = new Object[]{
                value
            };
        } else {
            sql = "Select 1 from NhanVien where " + field + "=? and manv <> ?";
            args = new Object[]{
                value, excludeId
            };
        }
        return XJdbc.getValue(sql, args) != null;
    }

    public void deactive(String ma) {
        String sql = "Update NhanVien set trangthai=0 where manv=?";
        XJdbc.executeUpdate(sql, ma);
    }

    public boolean checkRegex(String pattern, String value, String errorMessage) {
        if (!value.matches(pattern)) {
            JOptionPane.showMessageDialog(null, errorMessage);
            return false;
        }
        return true;
    }

    public NhanVien selectById(String maNV) {
        String sql = "SELECT * FROM NhanVien WHERE MaNV = ?";
        List<NhanVien> list = XQuery.getBeanList(NhanVien.class, sql, maNV);
        return list.isEmpty() ? null : list.get(0);
    }

    public boolean isActive(String manv) {
        String sql = "SELECT * FROM NHANVIEN WHERE MANV = ?";
        List<NhanVien> list = XQuery.getBeanList(NhanVien.class, sql, manv);

        if (list == null || list.isEmpty()) {
            return false;
        }

        return list.get(0).isTrangthai();
    }
}
