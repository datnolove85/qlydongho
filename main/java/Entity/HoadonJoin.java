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
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class HoadonJoin {
       private String mahd;
       private String tennv;
       private String tenkh;
       private String  SDT_KH;
       @Builder.Default
       private Date NGAYTAO=new Date();
       private Date NGAYTHANHTOAN;
       private Double tienphaitra;
       private int trangthai;

    public String getMahd() {
        return mahd;
    }

    public void setMahd(String mahd) {
        this.mahd = mahd;
    }

    public String getTennv() {
        return tennv;
    }

    public void setTennv(String tennv) {
        this.tennv = tennv;
    }

    public String getTenkh() {
        return tenkh;
    }

    public void setTenkh(String tenkh) {
        this.tenkh = tenkh;
    }

    public String getSDT_KH() {
        return SDT_KH;
    }

    public void setSDT_KH(String SDT_KH) {
        this.SDT_KH = SDT_KH;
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

    public Double getTienphaitra() {
        return tienphaitra;
    }

    public void setTienphaitra(Double tienphaitra) {
        this.tienphaitra = tienphaitra;
    }

    public int getTrangthai() {
        return trangthai;
    }

    public void setTrangthai(int trangthai) {
        this.trangthai = trangthai;
    }
       
       
       
}
