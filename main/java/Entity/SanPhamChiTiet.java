/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Entity;

/**
 *
 * @author datno
 */
public class SanPhamChiTiet {

    private String maCT;
    private String maSP;
    private String maDayDeo;    // MADD (để lưu DB)
    private String chatLieuDay; // Tên dây đeo (để hiển thị)
    private String maMau;       // MAMAU (để lưu DB)
    private String tenMau;      // Tên màu (để hiển thị)
    private int soLuong;
    private double giaBan;
    private boolean trangThai;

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

    public String getMaDayDeo() {
        return maDayDeo;
    }

    public void setMaDayDeo(String maDayDeo) {
        this.maDayDeo = maDayDeo;
    }

    public String getChatLieuDay() {
        return chatLieuDay;
    }

    public void setChatLieuDay(String chatLieuDay) {
        this.chatLieuDay = chatLieuDay;
    }

    public String getMaMau() {
        return maMau;
    }

    public void setMaMau(String maMau) {
        this.maMau = maMau;
    }

    public String getTenMau() {
        return tenMau;
    }

    public void setTenMau(String tenMau) {
        this.tenMau = tenMau;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public double getGiaBan() {
        return giaBan;
    }

    public void setGiaBan(double giaBan) {
        this.giaBan = giaBan;
    }

    public boolean isTrangThai() {
        return trangThai;
    }

    public void setTrangThai(boolean trangThai) {
        this.trangThai = trangThai;
    }

    
}
