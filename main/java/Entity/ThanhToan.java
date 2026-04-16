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
public class ThanhToan {
    
    private String mact;

    public String getMact() {
        return mact;
    }

    public void setMact(String mact) {
        this.mact = mact;
    }
    private String mahd;
    private String tennv;
    private String sdt;
    private Date ngaytao;
    private double giaban;
    private Date ngaythanhtoan;
    private int giatrigiam;
    private String maseri;
    private String tensp;
    private String tenkh;

    public Date getNgaythanhtoan() {
        return ngaythanhtoan;
    }

    public void setNgaythanhtoan(Date ngaythanhtoan) {
        this.ngaythanhtoan = ngaythanhtoan;
    }

    public String getTenkh() {
        return tenkh;
    }

    public void setTenkh(String tenkh) {
        this.tenkh = tenkh;
    }
    
    public ThanhToan() {
    }

    public String getMahd() {
        return mahd;
    }

    public String getTennv() {
        return tennv;
    }

    public void setTennv(String tennv) {
        this.tennv = tennv;
    }

    public String getSdt() {
        return sdt;
    }

    public void setSdt(String sdt) {
        this.sdt = sdt;
    }

    public Date getNgaytao() {
        return ngaytao;
    }

    public void setNgaytao(Date ngaytao) {
        this.ngaytao = ngaytao;
    }

    public double getGiaban() {
        return giaban;
    }

    public void setGiaban(double giaban) {
        this.giaban = giaban;
    }

    

    public int getGiatrigiam() {
        return giatrigiam;
    }

    public void setGiatrigiam(int giatrigiam) {
        this.giatrigiam = giatrigiam;
    }

    public String getMaseri() {
        return maseri;
    }

    public void setMaseri(String maseri) {
        this.maseri = maseri;
    }

    public void setMahd(String mahd) {
        this.mahd = mahd;
    }

   

    public String getTensp() {
        return tensp;
    }

    public void setTensp(String tensp) {
        this.tensp = tensp;
    }

}
