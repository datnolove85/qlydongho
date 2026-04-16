/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Entity;

/**
 *
 * @author datno
 */
public class SeriView {

    private String maSeri;
    private String maCT;
    private String maSP;
    private String tenSP;
    private double giaban;

    public SeriView() {
    }

    public SeriView(String maSeri, String maCT, String maSP, String tenSP, double giaban) {
        this.maSeri = maSeri;
        this.maCT = maCT;
        this.maSP = maSP;
        this.tenSP = tenSP;
        this.giaban = giaban;
    }

    public String getMaSeri() {
        return maSeri;
    }

    public void setMaSeri(String maSeri) {
        this.maSeri = maSeri;
    }

    public String getMaCT() {
        return maCT;
    }

    public void setMaCT(String maCT) {
        this.maCT = maCT;
    }

    public String getMaSP() {
        return maSP;
    }

    public void setMaSP(String maSP) {
        this.maSP = maSP;
    }

    public String getTenSP() {
        return tenSP;
    }

    public void setTenSP(String tenSP) {
        this.tenSP = tenSP;
    }

    public double getGiaban() {
        return giaban;
    }

    public void setGiaban(double giaban) {
        this.giaban = giaban;
    }

   

}
