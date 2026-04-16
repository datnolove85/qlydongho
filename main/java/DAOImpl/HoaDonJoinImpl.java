package DAOImpl;

import Entity.Hoadon;
import Entity.HoadonJoin;
import Util.XQuery;
import java.util.Date;
import java.util.List;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/**
 *
 * @author MSI
 */
public class HoaDonJoinImpl {

    public List<HoadonJoin> getHoaDonjoin() {
    String sql = "SELECT " +
            "hd.MAHD, " +
            "hd.NGAYTAO, " +
            "hd.NGAYTHANHTOAN, " +
            "hd.TIENPHAITRA, " +
            "hd.TRANGTHAI, " +
            "kh.TENKH, " +
            "kh.SDT AS SDT_KH, " +
            "nv.TENNV " +
            "FROM HOADON AS hd " +
            "LEFT JOIN KHACHHANG AS kh ON hd.MAKH = kh.MAKH " +
            "LEFT JOIN NHANVIEN AS nv ON hd.MANV = nv.MANV";
        return XQuery.getBeanList(HoadonJoin.class, sql);
    }

public List<HoadonJoin> findByMahd(String mahd) {
    String sql = "SELECT "
            + "hd.MAHD, "
            + "kh.TENKH, "
            + "nv.TENNV, "
            + "kh.SDT AS SDT_KH, "
            + "hd.NGAYTAO, "
            + "hd.NGAYTHANHTOAN, "
            + "hd.TIENPHAITRA, "
            + "hd.TRANGTHAI "
            + "FROM HOADON hd "
            + "LEFT JOIN KHACHHANG kh ON hd.MAKH = kh.MAKH "
            + "LEFT JOIN NHANVIEN nv ON hd.MANV = nv.MANV "
            + "WHERE hd.MAHD LIKE ? "
            + "ORDER BY hd.NGAYTAO DESC";

    Object[] value = { "%" + mahd + "%" };
    return XQuery.getBeanList(HoadonJoin.class, sql, value);
}



public List<HoadonJoin> finbyngthang(Date ngaytao, Date ngaythanhtoan) {
    String sql = "SELECT "
            + "hd.MAHD, "
            + "kh.TENKH, "
            + "nv.TENNV, "
            + "kh.SDT AS SDT_KH, "
            + "hd.NGAYTAO, "
            + "hd.NGAYTHANHTOAN, "
            + "hd.TIENPHAITRA, "
            + "hd.TRANGTHAI "
            + "FROM HOADON hd "
            + "LEFT JOIN KHACHHANG kh ON hd.MAKH = kh.MAKH "
            + "LEFT JOIN NHANVIEN nv ON hd.MANV = nv.MANV "
            + "WHERE hd.NGAYTAO BETWEEN ? AND ? "
            + "ORDER BY hd.NGAYTAO DESC";

    java.sql.Date startDate = new java.sql.Date(ngaytao.getTime());
    java.sql.Date endDate = new java.sql.Date(ngaythanhtoan.getTime());

    Object[] values = { startDate, endDate };
    return XQuery.getBeanList(HoadonJoin.class, sql, values);
}

}
