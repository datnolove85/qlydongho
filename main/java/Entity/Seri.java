/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Entity;

import java.util.Date;

/**
 *
 * @author datno
 */
public class Seri {

    private String maseri;
    private String mact;
    private boolean trangthai;
    private Date ngaynhap = new Date();

    public String getMaseri() {
        return maseri;
    }

    public void setMaseri(String maseri) {
        this.maseri = maseri;
    }

    public String getMact() {
        return mact;
    }

    public void setMact(String mact) {
        this.mact = mact;
    }

    public boolean isTrangthai() {
        return trangthai;
    }

    public void setTrangthai(boolean trangthai) {
        this.trangthai = trangthai;
    }

    public Date getNgaynhap() {
        return ngaynhap;
    }

    public void setNgaynhap(Date ngaynhap) {
        this.ngaynhap = ngaynhap;
    }

    public Seri(String maseri, String mact, boolean trangthai) {
        this.maseri = maseri;
        this.mact = mact;
        this.trangthai = trangthai;
    }

    public Seri() {
    }
    

}
