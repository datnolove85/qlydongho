/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package DAO;

import Entity.Seri;
import Entity.SeriDaBan;
import Entity.SeriView;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author datno
 */
public interface SeriDAO extends CrudDAO<Seri, String> {

    public boolean exists(String field, String value, String excluded);

    public List<Seri> findByMaCT(String ma);

    public void deleteById(String maSeri, String maCT);

    public List<Seri> findByIdd(String id);

    public List<SeriView> getSeriList(String ma);

    public List<Seri> getSeri();

    public void delete2(String ma);
    
}
