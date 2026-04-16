/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 * @author MSI
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class HoaDonChiTietJoin {
       private String macthd;
       private String tensp;
       private String tenmau;
       private String chatlieu;
       private int soluong;
       private double thanhtien;
       private double giaban;
       private int  giatrigiam;

    public HoaDonChiTietJoin() {
    }

   
    public String getMacthd() {
        return macthd;
    }

    public void setMacthd(String macthd) {
        this.macthd = macthd;
    }

    public String getTensp() {
        return tensp;
    }

    public void setTensp(String tensp) {
        this.tensp = tensp;
    }

    public String getTenmau() {
        return tenmau;
    }

    public void setTenmau(String tenmau) {
        this.tenmau = tenmau;
    }

    public String getChatlieu() {
        return chatlieu;
    }

    public void setChatlieu(String chatlieu) {
        this.chatlieu = chatlieu;
    }

    public int getSoluong() {
        return soluong;
    }

    public void setSoluong(int soluong) {
        this.soluong = soluong;
    }

    public double getThanhtien() {
        return thanhtien;
    }

    public void setThanhtien(double thanhtien) {
        this.thanhtien = thanhtien;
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


       
}
