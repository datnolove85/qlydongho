/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Entity;

import java.math.BigDecimal;
import java.util.Date;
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
@Data
@Builder
public class Hoadon {
     
    private String MAHD;
    private String MANV;
    private String MAKH;
    private String SDT;
    private String MAKM;
    private Date NGAYTAO=new Date();
    private Date NGAYTHANHTOAN;
    private Double TIENPHAITRA;
    private boolean TRANGTHAI;
    private int GIATRIGIAM; // chỉ dùng khi join KM

    // getter/setter

    public String getMAHD() {
        return MAHD;
    }

    public void setMAHD(String MAHD) {
        this.MAHD = MAHD;
    }

    public String getMANV() {
        return MANV;
    }

    public void setMANV(String MANV) {
        this.MANV = MANV;
    }

    public String getMAKH() {
        return MAKH;
    }

    public void setMAKH(String MAKH) {
        this.MAKH = MAKH;
    }

    public String getSDT() {
        return SDT;
    }

    public void setSDT(String SDT) {
        this.SDT = SDT;
    }

    public String getMAKM() {
        return MAKM;
    }

    public void setMAKM(String MAKM) {
        this.MAKM = MAKM;
    }

    public Date getNGAYTAO() {
        return NGAYTAO;
    }

    public void setNGAYTAO(Date NGAYTAO) {
        this.NGAYTAO = NGAYTAO;
    }

    public Date getNGAYTHANHTOAN() {
        return NGAYTHANHTOAN;
    }

    public void setNGAYTHANHTOAN(Date NGAYTHANHTOAN) {
        this.NGAYTHANHTOAN = NGAYTHANHTOAN;
    }

    public Double getTIENPHAITRA() {
        return TIENPHAITRA;
    }

    public void setTIENPHAITRA(Double TIENPHAITRA) {
        this.TIENPHAITRA = TIENPHAITRA;
    }

    public boolean isTRANGTHAI() {
        return TRANGTHAI;
    }

    public void setTRANGTHAI(boolean TRANGTHAI) {
        this.TRANGTHAI = TRANGTHAI;
    }

    public int getGIATRIGIAM() {
        return GIATRIGIAM;
    }

    public void setGIATRIGIAM(int GIATRIGIAM) {
        this.GIATRIGIAM = GIATRIGIAM;
    }

   
   
    
   
           
}
