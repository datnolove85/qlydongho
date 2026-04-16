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
@Data
@Builder
public class SeriDaBan {
       private String maseri;
       private String macthd;
       private String ngayban;

    public String getMaseri() {
        return maseri;
    }

    public void setMaseri(String maseri) {
        this.maseri = maseri;
    }

    public String getMacthd() {
        return macthd;
    }

    public void setMacthd(String macthd) {
        this.macthd = macthd;
    }

    public String getNgayban() {
        return ngayban;
    }

    public void setNgayban(String ngayban) {
        this.ngayban = ngayban;
    }
       
       
}
