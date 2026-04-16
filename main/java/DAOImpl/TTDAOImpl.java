package DAOImpl;

import Entity.TT;
import Util.XQuery;
import java.util.List;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/**
 *
 * @author MSI
 */
public class TTDAOImpl {

    public TT getfiby(String id) {
        String sql = "select*from TT where id=?;";
        return XQuery.getSingleBean(TT.class, sql, id);
    }

    public List<TT> getALL() {
        String sql = "select*from TT";
        return XQuery.getBeanList(TT.class, sql);

    }
}
