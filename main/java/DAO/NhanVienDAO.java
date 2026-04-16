/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package DAO;

import Entity.NhanVien;
import java.util.List;

/**
 *
 * @author datno
 */
public interface NhanVienDAO extends CrudDAO<NhanVien, String> {

    public NhanVien findByName(String name);

    public List<NhanVien> findByTen(String ten);

    public boolean exists(String field, String value, String excludeId);

    public void deactive(String ma);

    public boolean checkRegex(String pattern, String value, String errorMessage);
    
     public NhanVien selectById(String maNV);
     
      public boolean isActive(String manv);
}
