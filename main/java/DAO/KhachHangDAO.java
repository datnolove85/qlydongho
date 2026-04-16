/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package DAO;

import Entity.KhachHang;

/**
 *
 * @author datno
 */
public interface KhachHangDAO extends CrudDAO<KhachHang, String> {

    public boolean exists(String field, String value, String excluded);

    public String create1(KhachHang kh);

    public void deleteBySDT(String sdt);
}
