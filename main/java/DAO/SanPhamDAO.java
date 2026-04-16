/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package DAO;

import Entity.SanPham;
import java.util.List;

/**
 *
 * @author datno
 */
public interface SanPhamDAO extends CrudDAO<SanPham, String> {

    public boolean exists(String field, String value, String excluded);

    public List<SanPham> findByMa(String id);
    
}
