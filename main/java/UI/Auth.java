/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package UI;

import Entity.NhanVien;

/**
 *
 * @author datno
 */
public class Auth {

    public static NhanVien user = null;

    public static boolean isLogin() {
        return user != null;
    }

    public static boolean isQuanLy() {
        return isLogin() && "Quản lý".equalsIgnoreCase(user.getChucvu());
    }

    public static void clear() {
        user = null;
    }
}
