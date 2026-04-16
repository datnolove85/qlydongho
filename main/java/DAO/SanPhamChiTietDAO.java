/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package DAO;

import Entity.SanPhamChiTiet;
import Entity.Seri;
import java.util.List;

/**
 *
 * @author datno
 */
public interface SanPhamChiTietDAO extends CrudDAO<SanPhamChiTiet, String> {

    public List<SanPhamChiTiet> findAllByMa(String ma);

    public boolean exists(String field, String value, String excluded);

    public boolean exists2(String field, String value, String excluded);

    public List<Seri> findSeriById(String ma);

    public void syncProductStatus(String masp);

    public void delete(String ma);

    public int countActiveSeri(String mact);

    public void update(SanPhamChiTiet entity, String maDay, String maMau);

    public SanPhamChiTiet create(SanPhamChiTiet entity, String maDay, String maMau);

    public List<SanPhamChiTiet> findByIdd(String id);

    public void syncProductStatusAndQuantity(String maSP);

    public void syncChiTietSanPham(String maSP);

}
