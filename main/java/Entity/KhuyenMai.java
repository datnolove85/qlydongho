/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Entity;


import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 * @author MSI
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class KhuyenMai {
    private String makm;
    private String tenkm;
    private int dieukien;
    private int giatrigiam;
    @Builder.Default
    private Date ngaybatdau = new Date();
    private Date ngayketthuc;
    private int TRANGTHAI;

    public KhuyenMai(String makm, String tenkm, int dieukien, int giatrigiam, Date ngayketthuc, int TRANGTHAI) {
        this.makm = makm;
        this.tenkm = tenkm;
        this.dieukien = dieukien;
        this.giatrigiam = giatrigiam;
        this.ngayketthuc = ngayketthuc;
        this.TRANGTHAI = TRANGTHAI;
    }

    public KhuyenMai() {
    }

    public String getMakm() {
        return makm;
    }

    public void setMakm(String makm) {
        this.makm = makm;
    }

    public String getTenkm() {
        return tenkm;
    }

    public void setTenkm(String tenkm) {
        this.tenkm = tenkm;
    }

    public int getDieukien() {
        return dieukien;
    }

    public void setDieukien(int dieukien) {
        this.dieukien = dieukien;
    }

    public int getGiatrigiam() {
        return giatrigiam;
    }

    public void setGiatrigiam(int giatrigiam) {
        this.giatrigiam = giatrigiam;
    }

    public Date getNgaybatdau() {
        return ngaybatdau;
    }

    public void setNgaybatdau(Date ngaybatdau) {
        this.ngaybatdau = ngaybatdau;
    }

    public Date getNgayketthuc() {
        return ngayketthuc;
    }

    public void setNgayketthuc(Date ngayketthuc) {
        this.ngayketthuc = ngayketthuc;
    }

    public int getTRANGTHAI() {
        return TRANGTHAI;
    }

    public void setTRANGTHAI(int TRANGTHAI) {
        this.TRANGTHAI = TRANGTHAI;
    }

   
}
