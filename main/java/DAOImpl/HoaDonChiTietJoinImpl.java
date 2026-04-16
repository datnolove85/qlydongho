/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAOImpl;

import Entity.HoaDonChiTietJoin;
import Util.XQuery;
import java.util.List;

/**
 *
 * @author MSI
 */
public class HoaDonChiTietJoinImpl {

    public List<HoaDonChiTietJoin> getHDCTjoin() {
        String sql = 
                 "    SELECT \n"
                + "        cthd.MACTHD AS macthd,\n"
                + "        sp.TENSP AS tensp,\n"
                + "        m.TENMAU AS tenmau,\n"
                + "        dd.CHATLIEU AS chatlieu,\n"
                + "        cthd.SOLUONG AS soluong,\n"
                + "        cthd.THANHTIEN AS thanhtien,\n"
                + "        ISNULL(km.GIATRIGIAM, 0) AS giatrigiam,\n"
                + "        (cthd.THANHTIEN - ISNULL(km.GIATRIGIAM, 0)) AS tienphaitra,\n"
                + "        CONVERT(VARCHAR, sdb.NGAYBAN, 103) AS ngayban\n"
                + "    FROM CHITIETHOADON cthd\n"
                + "    JOIN CHITIETSANPHAM ctsp ON cthd.MACT = ctsp.MACT\n"
                + "    JOIN SANPHAM sp ON ctsp.MASP = sp.MASP\n"
                + "    JOIN MAU m ON ctsp.MAMAU = m.MAMAU\n"
                + "    JOIN DAYDEO dd ON ctsp.MADD = dd.MADD\n"
                + "    JOIN HOADON hd ON cthd.MAHD = hd.MAHD\n"
                + "    LEFT JOIN KHUYENMAI km ON hd.MAKM = km.MAKM\n"
                + "    LEFT JOIN SERIDABAN sdb ON cthd.MACTHD = sdb.MACTHD\n"
                + "    WHERE cthd.MAHD = ?\n"
                + "\"\"\";";
        return XQuery.getBeanList(HoaDonChiTietJoin.class, sql);
    }

public List<HoaDonChiTietJoin> finbymahd(String mahd) {
    String sql = "SELECT\n" +
                 "    CTHD.MACTHD,\n" +
                 "    SP.TENSP,\n" +
                 "    M.TENMAU,\n" +
                 "    DD.CHATLIEU AS CHATLIEU,\n" + // Lấy từ bảng DAYDEO
                 "    CTHD.SOLUONG,\n" +
                 "    CTHD.THANHTIEN,\n" +
                 "    KM.GIATRIGIAM, \n" + // Lấy từ bảng KHUYENMAI
                 "    HD.TIENPHAITRA, \n" + // Lấy từ bảng HOADON
                 "    HD.NGAYTHANHTOAN AS Ngayban \n" + // Lấy ngày bán từ HOADON, đặt bí danh là Ngayban
                 "FROM CHITIETHOADON AS CTHD\n" +
                 "JOIN CHITIETSANPHAM AS CTSP ON CTHD.MACT = CTSP.MACT\n" + // Kết nối với CHITIETSANPHAM
                 "JOIN SANPHAM AS SP ON CTSP.MASP = SP.MASP\n" + // Kết nối với SANPHAM
                 "JOIN MAU AS M ON CTSP.MAMAU = M.MAMAU\n" + // Kết nối với MAU
                 "JOIN DAYDEO AS DD ON CTSP.MADD = DD.MADD\n" + // Kết nối với DAYDEO để lấy CHATLIEU
                 "JOIN HOADON AS HD ON CTHD.MAHD = HD.MAHD\n" + // Kết nối với HOADON
                 "LEFT JOIN KHUYENMAI AS KM ON HD.MAKM = KM.MAKM\n" + // Kết nối với KHUYENMAI (dùng LEFT JOIN vì hóa đơn có thể không có khuyến mãi)
                 "WHERE CTHD.MAHD LIKE ?;"; // Không cần GROUP BY nếu bạn không dùng hàm tổng hợp và muốn lấy từng dòng chi tiết

    Object[] value = {
        "%" + mahd + "%"
    };

    return XQuery.getBeanList(HoaDonChiTietJoin.class, sql, value);
}
}