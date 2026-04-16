package UI;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
import DAO.SanPhamChiTietDAO;
import DAO.SanPhamDAO;
import DAO.SeriDAO;
import DAOImpl.SanPhamChiTietDAOImpl;
import DAOImpl.SanPhamDAOImpl;
import DAOImpl.SeriDAOImpl;
import Entity.ComboItem;
import Entity.SanPham;
import Entity.SanPhamChiTiet;
import Entity.Seri;
import Util.XJdbc;
import java.awt.Color;
import java.awt.Panel;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import javax.swing.JRadioButton;
import javax.swing.table.DefaultTableCellRenderer;

/**
 *
 * @author datno
 */
public class SanPhamUI extends javax.swing.JPanel {

    SanPhamDAO spp = new SanPhamDAOImpl();
    List<SanPham> lst = List.of();

    SanPhamChiTietDAO spct = new SanPhamChiTietDAOImpl();
    List<SanPhamChiTiet> lst2 = List.of();

    SeriDAO seri = new SeriDAOImpl();
    List<Seri> lstse = List.of();

    public SanPhamUI() {
        initComponents();
        fillToTable();
        filltoTable2();
        fillSeri();
        loadComboBox();
        jRadioButton1.setEnabled(false);
        jRadioButton2.setEnabled(false);
        jRadioButton3.setEnabled(false);
        jRadioButton4.setEnabled(false);
        jRadioButton5.setEnabled(false);
        jRadioButton6.setEnabled(false);
        DecimalFormat df = new DecimalFormat("#,###");

// Tạo renderer định dạng số
        DefaultTableCellRenderer numberRenderer = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                if (value instanceof Number) {
                    setText(df.format(value));
                } else {
                    super.setValue(value);
                }
            }
        };

// Áp dụng renderer cho toàn bộ cột
        for (int i = 0; i < jTable1.getColumnCount(); i++) {
            jTable1.getColumnModel().getColumn(i).setCellRenderer(numberRenderer);
        }
        for (int i = 0; i < jTable2.getColumnCount(); i++) {
            jTable2.getColumnModel().getColumn(i).setCellRenderer(numberRenderer);
        }
    }

    @SuppressWarnings("unchecked")
    //Sản phẩm
    public void fillToTable() {
        Set<String> xuatXu = new HashSet();
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);
        lst = spp.findAll();
        for (SanPham sanPham : lst) {
            xuatXu.add(sanPham.getXuatxu());
            Object[] row = {
                sanPham.getMasp(),
                sanPham.getTensp(),
                sanPham.getThuonghieu(),
                sanPham.getChatlieumat(),
                sanPham.getDuongkinhmat(),
                sanPham.getXuatxu(),
                sanPham.getGianiemyet(),
                sanPham.getSoluong(),
                sanPham.getTrangthai() ? "Còn hàng" : "Hết hàng"
            };
            model.addRow(row);

        }
        jComboBox1.removeAllItems();
        for (String xx : xuatXu) {
            jComboBox1.addItem(xx);
        }
    }

    public void setForm() {
        SanPham sp = lst.get(jTable1.getSelectedRow());
        jTextField5.setText(sp.getMasp());
        jTextField1.setText(sp.getTensp());

        if (sp.getTrangthai()) {
            jRadioButton1.setSelected(true);
        } else {
            jRadioButton2.setSelected(true);
        }

        jComboBox1.setSelectedItem(sp.getXuatxu());
        jTextField3.setText(sp.getChatlieumat());
        jTextField4.setText(sp.getThuonghieu());

        // formatter cho số
        NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));

        jTextField7.setText(nf.format(sp.getGianiemyet()));   // giá niêm yết có dấu phẩy
        jTextField20.setText(nf.format(sp.getDuongkinhmat())); // đường kính
        jTextField21.setText(nf.format(sp.getSoluong()));      // số lượng
    }

    public SanPham getForm() {
        SanPham sp = new SanPham();
        sp.setMasp(jTextField5.getText());
        sp.setTensp(jTextField1.getText());
        sp.setThuonghieu(jTextField4.getText());

        // Trạng thái
        sp.setTrangthai(jRadioButton1.isSelected());

        sp.setXuatxu(jComboBox1.getSelectedItem().toString());
        sp.setChatlieumat(jTextField3.getText());

        // Giá niêm yết (loại bỏ dấu .)
        String giaText = jTextField7.getText().replace(".", "");
        sp.setGianiemyet(Double.parseDouble(giaText));

        // Đường kính mặt (loại bỏ dấu .)
        String dkmText = jTextField20.getText().replace(".", "");
        sp.setDuongkinhmat(Double.parseDouble(dkmText));



        return sp;
    }

    public void clear() {
        jTextField1.setText("");
        jTextField3.setText("");
        jTextField4.setText("");
        jTextField5.setText("");
        jTextField6.setText("");
        jTextField7.setText("");
        jTextField20.setText("");
        jTextField21.setText("");
        jRadioButton1.setSelected(true);
        fillToTable();
    }

    public boolean checkNull(JTextField... field) {
        for (JTextField jTextField : field) {
            if (jTextField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Không để trống dữ liệu!");
                jTextField.requestFocus();
                return false;
            }
        }
        return true;
    }

    public void create() {
        if (!checkNull(jTextField5, jTextField1, jTextField3, jTextField4, jTextField7)) {
            return;
        }

        if (spp.exists("masp", jTextField5.getText(), null)) {
            JOptionPane.showMessageDialog(null, "Mã sản phẩm đã tồn tại!");
            return;
        }
        if (spp.exists("tensp", jTextField1.getText(), null)) {
            if (spp.exists("thuonghieu", jTextField4.getText(), null)) {
                JOptionPane.showMessageDialog(null, "Sản phẩm không phù hợp!");
                return;
            }
        }
        if (!validateForm()) {
            return;
        }
        SanPham sp = this.getForm();
        spp.create(sp);
        fillToTable();
        clear();
    }

    public void update() {
        if (!checkNull(jTextField5, jTextField1, jTextField3, jTextField4, jTextField7)) {
            return;
        }

        if (!spp.exists("masp", jTextField5.getText(), null)) {
            JOptionPane.showMessageDialog(null, "Không có sản phẩm này!");
            return;
        }

        if (spp.exists("tensp", jTextField1.getText(), jTextField5.getText())) {
            if (spp.exists("thuonghieu", jTextField4.getText(), jTextField5.getText())) {
                JOptionPane.showMessageDialog(null, "Sản phẩm không phù hợp!");
                return;
            }
        }
        if (!validateForm()) {
            return;
        }

        SanPham sp = this.getForm();
        spp.update(sp);
        fillToTable();
        clear();
        filltoTable2();
        fillSeri();
    }

    public void delete() {
        if (!checkNull(jTextField5)) {
            return;
        }
        if (!spp.exists("masp", jTextField5.getText(), null)) {
            JOptionPane.showMessageDialog(null, "Không có sản phẩm này!");
            return;
        }
        spp.deleteById(jTextField5.getText());
        fillToTable();
        clear();
        filltoTable2();
        fillSeri();
    }

    public void find() {
        if (!checkNull(jTextField6)) {
            return;
        }

        lst = spp.findByMa(jTextField6.getText());
        if (lst.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Không có sản phẩm này!");
            return;
        }

        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);
        for (SanPham sanPham : lst) {
            Object[] row = {
                sanPham.getMasp(),
                sanPham.getTensp(),
                sanPham.getThuonghieu(),
                sanPham.getChatlieumat(),
                sanPham.getDuongkinhmat(),
                sanPham.getXuatxu(),
                sanPham.getGianiemyet(),
                sanPham.getSoluong(),
                sanPham.getTrangthai() ? "Còn hàng" : "Hết hàng"
            };
            model.addRow(row);
        }
    }

    // ======== Chi tiết sản phẩm ========//
    public void filltoTable2() {
        DefaultTableModel model2 = (DefaultTableModel) jTable2.getModel();
        model2.setRowCount(0);
        lst2 = spct.findAll();

        for (SanPhamChiTiet spctt : lst2) {
            int slthucte = spct.countActiveSeri(spctt.getMaCT());
            Object[] row = {
                spctt.getMaCT(),
                spctt.getMaSP(),
                spctt.getChatLieuDay(),
                spctt.getTenMau(),
                slthucte,
                spctt.getGiaBan(),
                spctt.isTrangThai() ? "Còn hàng" : "Hết hàng"
            };
            model2.addRow(row);
        }

    }

    private void loadComboBox() {
        try {
            // Dây đeo
            jComboBoxDayDeo.removeAllItems();
            ResultSet rs = XJdbc.executeQuery("SELECT MADD, CHATLIEU FROM DAYDEO");
            while (rs.next()) {
                jComboBoxDayDeo.addItem(new ComboItem(rs.getString("MADD"), rs.getString("CHATLIEU")));
            }
            rs.close();

            // Màu
            jComboBoxMau.removeAllItems();
            rs = XJdbc.executeQuery("SELECT MAMAU, TENMAU FROM MAU");
            while (rs.next()) {
                jComboBoxMau.addItem(new ComboItem(rs.getString("MAMAU"), rs.getString("TENMAU")));
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void setForm2() {
        SanPhamChiTiet sp = lst2.get(jTable2.getSelectedRow());
        int sltt = spct.countActiveSeri(sp.getMaCT());
        jTextField2.setText(sp.getMaCT());
        jTextField8.setText(sp.getMaSP());

        // formatter cho số (giống setForm1)
        NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
        jTextField10.setText(nf.format(sp.getGiaBan()));  // giá bán có dấu phẩy

        jTextField15.setText(String.valueOf(sltt));
        if (sp.isTrangThai()) {
            jRadioButton3.setSelected(true);
        } else {
            jRadioButton4.setSelected(true);
        }

        // Set combobox dây đeo
        for (int i = 0; i < jComboBoxDayDeo.getItemCount(); i++) {
            ComboItem item = (ComboItem) jComboBoxDayDeo.getItemAt(i);
            if (item.toString().equals(sp.getChatLieuDay())) {
                jComboBoxDayDeo.setSelectedIndex(i);
                break;
            }
        }

        // Set combobox màu
        for (int i = 0; i < jComboBoxMau.getItemCount(); i++) {
            ComboItem item = (ComboItem) jComboBoxMau.getItemAt(i);
            if (item.toString().equals(sp.getTenMau())) {
                jComboBoxMau.setSelectedIndex(i);
                break;
            }
        }
    }

    public SanPhamChiTiet getForm2() {
        SanPhamChiTiet sp = new SanPhamChiTiet();
        sp.setMaCT(jTextField2.getText());
        sp.setMaSP(jTextField8.getText());

        // ---- xử lý giá bán ----
        String giaText = jTextField10.getText().trim();
        // bỏ dấu chấm ngăn cách nghìn
        giaText = giaText.replace(".", "");
        // đổi dấu phẩy sang dấu chấm (thập phân)
        giaText = giaText.replace(",", ".");
        sp.setGiaBan(Double.parseDouble(giaText));

        sp.setSoLuong(Integer.parseInt(jTextField15.getText()));
        sp.setTrangThai(jRadioButton3.isSelected());

        ComboItem dayDeo = (ComboItem) jComboBoxDayDeo.getSelectedItem();
        sp.setMaDayDeo(dayDeo.getValue());
        sp.setChatLieuDay(dayDeo.toString());

        ComboItem mau = (ComboItem) jComboBoxMau.getSelectedItem();
        sp.setMaMau(mau.getValue());
        sp.setTenMau(mau.toString());

        return sp;
    }

    public void create2() {
        if (!checkNull(jTextField2, jTextField8, jTextField10, jTextField5)) {
            return;
        }
        if (spct.exists("mact", jTextField2.getText(), null)) {
            JOptionPane.showMessageDialog(null, "Mã chi tiết đã tồn tại!");
            return;
        }
        if (!spct.exists2("masp", jTextField8.getText(), null)) {
            JOptionPane.showMessageDialog(null, "Mã sản phẩm này ko tồn tại!");
            return;
        }
        ComboItem dayDeo = (ComboItem) jComboBoxDayDeo.getSelectedItem();
        ComboItem mau = (ComboItem) jComboBoxMau.getSelectedItem();

        SanPhamChiTiet sp = getForm2();
        spct.create(sp, dayDeo.getValue(), mau.getValue()); // Truyền mã, không phải tên

        int choice = JOptionPane.showConfirmDialog(null, "Nhập seri!");
        if (choice == 0) {
            String ma = jTextField2.getText();
            int sl = Integer.parseInt(jTextField15.getText());
            SeriAddUI sr = new SeriAddUI((JFrame) SwingUtilities.getWindowAncestor(this), true, ma, sl);
            sr.setVisible(true);

            List<Seri> listt = sr.getList();
            if (listt.isEmpty()) {
                spct.delete(jTextField2.getText());
                filltoTable2();
                return;
            } else {
                for (Seri seri1 : listt) {
                    seri.create(seri1);
                }
                fillSeri();
            }

        } else {
            spct.delete(jTextField2.getText());
            filltoTable2();
            fillSeri();
            findSeri();

            return;
        }
        spct.syncProductStatusAndQuantity(jTextField8.getText());
        fillToTable();
    }

    public void update2() {
        if (!checkNull(jTextField2, jTextField8, jTextField10)) {
            return;
        }

        if (!spct.exists("mact", jTextField2.getText(), null)) {
            JOptionPane.showMessageDialog(null, "Mã chi tiết không tồn tại!");
            return;
        }
        if (!spct.exists2("masp", jTextField8.getText(), null)) {
            JOptionPane.showMessageDialog(null, "Sản phẩm này ko tồn tại!");
            return;
        }

        ComboItem dayDeo = (ComboItem) jComboBoxDayDeo.getSelectedItem();
        ComboItem mau = (ComboItem) jComboBoxMau.getSelectedItem();

        SanPhamChiTiet sp = getForm2();
        spct.update(sp, dayDeo.getValue(), mau.getValue());

        fillSeri();
        findSeri();
        spct.syncChiTietSanPham(jTextField8.getText());
        spct.syncProductStatusAndQuantity(jTextField8.getText());

    }

    public void delete2() {
        if (!checkNull(jTextField2)) {
            return;
        }
        if (!spct.exists("mact", jTextField2.getText(), null)) {
            JOptionPane.showMessageDialog(null, "Mã chi tiết không tồn tại!");
            return;
        }
        spct.deleteById(jTextField2.getText());
        filltoTable2();
        fillSeri();
        findSeri();
        spct.syncProductStatus(jTextField8.getText());
        fillToTable();
    }

    public void clear2() {
        jTextField2.setText("");
        jTextField8.setText("");
        jTextField10.setText("");

        jTextField15.setText("");
        jRadioButton3.setSelected(true);
        filltoTable2();

    }

    public void findById() {
        if (!checkNull(jTextField16)) {
            return;
        }
        DefaultTableModel model3 = (DefaultTableModel) jTable2.getModel();
        model3.setRowCount(0);
        lst2 = spct.findByIdd(jTextField16.getText());
        if (lst2.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Không có chi tiết sản phẩm này!");
            filltoTable2();
            return;
        } else {
            for (SanPhamChiTiet s : lst2) {
                Object[] row = {
                    s.getMaCT(),
                    s.getMaSP(),
                    s.getChatLieuDay(),
                    s.getTenMau(),
                    s.getSoLuong(),
                    s.getGiaBan(),
                    s.isTrangThai() ? "Còn hàng" : "Hết hàng"
                };
                model3.addRow(row);
            }
        }

    }

    public void doubleclick() {
        DefaultTableModel model3 = (DefaultTableModel) jTable2.getModel();
        model3.setRowCount(0);
        int row = jTable1.getSelectedRow();
        String ma = jTable1.getValueAt(row, 0).toString();
        lst2 = spct.findAllByMa(ma);

        for (SanPhamChiTiet spctt : lst2) {
            int slthucte = spct.countActiveSeri(spctt.getMaCT());
            Object[] roww = {
                spctt.getMaCT(),
                spctt.getMaSP(),
                spctt.getChatLieuDay(),
                spctt.getTenMau(),
                slthucte,
                spctt.getGiaBan(),
                spctt.isTrangThai() ? "Còn hàng" : "Hết hàng"
            };
            model3.addRow(roww);

        }
        jTextField8.setText(ma);

    }

    public void doubleclick2() {
        DefaultTableModel model3 = (DefaultTableModel) jTable2.getModel();
        model3.setRowCount(0);
        String ma = jTextField8.getText();
        lst2 = spct.findAllByMa(ma);
        for (SanPhamChiTiet spctt : lst2) {
            int slthucte = spct.countActiveSeri(spctt.getMaCT());
            Object[] roww = {
                spctt.getMaCT(),
                spctt.getMaSP(),
                spctt.getChatLieuDay(),
                spctt.getTenMau(),
                slthucte,
                spctt.getGiaBan(),
                spctt.isTrangThai() ? "Còn hàng" : "Hết hàng"
            };
            model3.addRow(roww);

        }

    }
    //Seriiiiiiiii

    public void findSeri() {
        int row = jTable2.getSelectedRow();
        if (row < 0) {
            return;
        }
        String ma = jTable2.getValueAt(row, 0).toString();
        lstse = spct.findSeriById(ma);
        DefaultTableModel model = (DefaultTableModel) jTable3.getModel();
        model.setRowCount(0);
        for (Seri seri1 : lstse) {
            Object[] row1 = {
                seri1.getMaseri()
            };
            model.addRow(row1);
        }
    }

    public void fillSeri() {
        DefaultTableModel model = (DefaultTableModel) jTable4.getModel();
        model.setRowCount(0);
        lstse = seri.findAll();
        for (Seri seri1 : lstse) {
            Object[] row = {
                seri1.getMaseri(),
                seri1.getMact(),
                seri1.isTrangthai() ? "Còn hàng" : "Hết hàng",
                seri1.getNgaynhap()
            };
            model.addRow(row);
        }

    }

    public Seri getFormSeri() {
        Seri sr = new Seri();
        sr.setMact(jTextField9.getText());
        sr.setMaseri(jTextField17.getText());
        boolean tt;
        if (jRadioButton5.isSelected()) {
            tt = true;
        } else {
            tt = false;
        }
        sr.setTrangthai(tt);
        return sr;
    }

    public void setFormSeri() {
        Seri sr = lstse.get(jTable4.getSelectedRow());
        jTextField9.setText(sr.getMact());
        jTextField17.setText(sr.getMaseri());
        if (sr.isTrangthai() == true) {
            jRadioButton5.setSelected(true);
        } else {
            jRadioButton6.setSelected(true);
        }
    }

    public void createSeri() {
        if (!checkNull(jTextField9, jTextField17)) {
            return;
        }
        if (seri.exists("maseri", jTextField17.getText(), null)) {
            JOptionPane.showMessageDialog(null, "Seri đã tồn tại!");
            return;
        }
        if (!seri.exists("mact", jTextField9.getText(), null)) {
            JOptionPane.showMessageDialog(null, "Mã chi tiết không tồn tại!");
            return;
        }

        Seri sr = this.getFormSeri();
        seri.create(sr);
        this.fillSeri();
        filltoTable2();
        clear();
        fillToTable();
    }

    public void updateSeri() {
        if (!checkNull(jTextField9, jTextField17)) {
            return;
        }
        if (!seri.exists("maseri", jTextField17.getText(), null)) {
            JOptionPane.showMessageDialog(null, "Seri không tồn tại!");
            return;
        }
        if (!seri.exists("mact", jTextField9.getText(), null)) {
            JOptionPane.showMessageDialog(null, "Mã chi tiết không tồn tại!");
            return;
        }

        Seri sr = this.getFormSeri();
        seri.update(sr);
        this.fillSeri();
        filltoTable2();
        clear();
        fillToTable();
    }

    public void deleteSeri() {
        if (!checkNull(jTextField17)) {
            return;
        }
        if (!seri.exists("maseri", jTextField17.getText(), null)) {
            JOptionPane.showMessageDialog(null, "Seri không tồn tại!");
            return;
        }

        String ma = jTextField17.getText();
        String maCT = jTextField9.getText();
        seri.deleteById(ma, maCT);
        this.fillSeri();
        filltoTable2();
        clear();
        fillToTable();
    }

    public void clearSeri() {
        jTextField9.setText("");
        jTextField17.setText("");
        jTextField18.setText("");
        jTextField19.setText("");
        fillSeri();
    }

    public void findSeriById() {

        if (!checkNull(jTextField19)) {
            return;
        }
        String id = jTextField19.getText();
        lstse = seri.findByIdd(id);
        if (lstse.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Mã seri ko tồn tại!");
            return;
        }

        DefaultTableModel model = (DefaultTableModel) jTable4.getModel();
        model.setRowCount(0);
        for (Seri sr : lstse) {
            Object[] row = {
                sr.getMaseri(),
                sr.getMact(),
                sr.isTrangthai() ? "Chưa bán" : "Đã bán",
                sr.getNgaynhap()
            };
            model.addRow(row);
        }

    }

    public void findSeriByMaCT() {
        if (!checkNull(jTextField18)) {
            return;
        }

        String id = jTextField18.getText();
        lstse = seri.findByMaCT(id);
        if (lstse.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Mã chi tiết ko tồn tại!");
            return;
        }

        DefaultTableModel model = (DefaultTableModel) jTable4.getModel();
        model.setRowCount(0);

        for (Seri seri1 : lstse) {
            Object[] row = {
                seri1.getMaseri(),
                seri1.getMact(),
                seri1.isTrangthai() ? "Chưa bán" : "Đã bán",
                seri1.getNgaynhap()
            };
            model.addRow(row);
        }

    }

    public boolean validateForm() {

        if (!jTextField1.getText().matches("^[A-Za-zÀ-ỹ0-9\\s\\-]+$")) {
            JOptionPane.showMessageDialog(null, "Tên sản phẩm không phù hợp!");
            jTextField1.requestFocus();
            return false;
        }
        if (!jTextField3.getText().matches("^[A-Za-zÀ-ỹ\\s]+$")) {
            JOptionPane.showMessageDialog(null, "Chất liệu kính chỉ chứa chữ!");
            jTextField3.requestFocus();
            return false;
        }

        String giaText = jTextField7.getText().replace(".", "");
        if (!giaText.matches("^\\d+$")) {
            JOptionPane.showMessageDialog(null, "Giá phải là số nguyên!");
            jTextField7.requestFocus();
            return false;
        }

        if (!jTextField20.getText().matches("^\\d+(\\.\\d+)?$")) {
            JOptionPane.showMessageDialog(null, "ĐK mặt kính phải là số!");
            jTextField20.requestFocus();
            return false;
        }
        return true;
    }

    public boolean validatechitietForm() {
        if (!jTextField15.getText().matches("^\\d+$")) {
            JOptionPane.showMessageDialog(null, "Số lượng phải là số nguyên");
            jTextField15.requestFocus();
            return false;
        }
        if (!jTextField10.getText().matches("^\\d+(\\.\\d+)?$")) {
            JOptionPane.showMessageDialog(null, "Giá phải là số nguyên hoặc số thập phân");
            jTextField10.requestFocus();
            return false;
        }

        return true;
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        buttonGroup2 = new javax.swing.ButtonGroup();
        buttonGroup3 = new javax.swing.ButtonGroup();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jTextField3 = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        jTextField4 = new javax.swing.JTextField();
        jTextField5 = new javax.swing.JTextField();
        jTextField6 = new javax.swing.JTextField();
        jButton5 = new javax.swing.JButton();
        jTextField7 = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        jRadioButton1 = new javax.swing.JRadioButton();
        jRadioButton2 = new javax.swing.JRadioButton();
        jLabel23 = new javax.swing.JLabel();
        jTextField20 = new javax.swing.JTextField();
        jLabel24 = new javax.swing.JLabel();
        jTextField21 = new javax.swing.JTextField();
        jPanel2 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jTextField8 = new javax.swing.JTextField();
        jTextField10 = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jTextField15 = new javax.swing.JTextField();
        jRadioButton3 = new javax.swing.JRadioButton();
        jRadioButton4 = new javax.swing.JRadioButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        jButton6 = new javax.swing.JButton();
        jButton7 = new javax.swing.JButton();
        jButton8 = new javax.swing.JButton();
        jButton9 = new javax.swing.JButton();
        jButton10 = new javax.swing.JButton();
        jTextField16 = new javax.swing.JTextField();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable3 = new javax.swing.JTable();
        jTextField2 = new javax.swing.JTextField();
        jComboBoxMau = new javax.swing.JComboBox<>();
        jComboBoxDayDeo = new javax.swing.JComboBox<>();
        jPanel4 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        jTextField9 = new javax.swing.JTextField();
        jTextField17 = new javax.swing.JTextField();
        jLabel22 = new javax.swing.JLabel();
        jRadioButton5 = new javax.swing.JRadioButton();
        jRadioButton6 = new javax.swing.JRadioButton();
        jButton11 = new javax.swing.JButton();
        jTextField18 = new javax.swing.JTextField();
        jButton12 = new javax.swing.JButton();
        jTextField19 = new javax.swing.JTextField();
        jScrollPane4 = new javax.swing.JScrollPane();
        jTable4 = new javax.swing.JTable();
        jButton13 = new javax.swing.JButton();
        jButton14 = new javax.swing.JButton();
        jButton15 = new javax.swing.JButton();
        jButton16 = new javax.swing.JButton();

        setBackground(new java.awt.Color(204, 255, 255));
        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                formComponentShown(evt);
            }
        });
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jTabbedPane1.setBackground(new java.awt.Color(204, 255, 255));

        jPanel1.setBackground(new java.awt.Color(204, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 3, 24)); // NOI18N
        jLabel1.setText("Sản Phẩm");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(325, 12, -1, -1));

        jScrollPane1.setPreferredSize(new java.awt.Dimension(1002, 602));

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Mã sản phẩm", "Tên sản phẩm", "Thương hiệu", "CL Kính", "ĐK mặt kính(mm)", "Xuất xứ", "Giá(VNĐ)", "Số lượng", "Trạng thái"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable1.setMinimumSize(new java.awt.Dimension(75, 0));
        jTable1.setPreferredSize(new java.awt.Dimension(650, 400));
        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable1MouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(jTable1);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 283, 769, 186));

        jLabel2.setText("Mã sản phẩm");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 57, 83, 32));

        jLabel4.setText("Tên sản phẩm");
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 107, 83, 32));
        jPanel1.add(jTextField1, new org.netbeans.lib.awtextra.AbsoluteConstraints(95, 107, 133, 32));

        jLabel8.setText("Giá");
        jPanel1.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(257, 56, 48, 34));

        jLabel6.setText("CL Kính");
        jPanel1.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(257, 106, 48, 34));

        jTextField3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField3ActionPerformed(evt);
            }
        });
        jPanel1.add(jTextField3, new org.netbeans.lib.awtextra.AbsoluteConstraints(315, 106, 170, 34));

        jButton1.setBackground(new java.awt.Color(204, 255, 255));
        jButton1.setText("Thêm");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(11, 220, -1, 30));

        jButton2.setBackground(new java.awt.Color(204, 255, 255));
        jButton2.setText("Xóa");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(99, 220, 80, 30));

        jButton3.setBackground(new java.awt.Color(204, 255, 255));
        jButton3.setText("Sửa");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(197, 220, 80, 30));

        jButton4.setBackground(new java.awt.Color(204, 255, 255));
        jButton4.setText("Làm mới");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton4, new org.netbeans.lib.awtextra.AbsoluteConstraints(295, 220, 90, 30));

        jLabel7.setText("Thương hiệu");
        jPanel1.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 159, 83, 31));

        jTextField4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField4ActionPerformed(evt);
            }
        });
        jPanel1.add(jTextField4, new org.netbeans.lib.awtextra.AbsoluteConstraints(95, 158, 133, 32));

        jTextField5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField5ActionPerformed(evt);
            }
        });
        jPanel1.add(jTextField5, new org.netbeans.lib.awtextra.AbsoluteConstraints(95, 57, 133, 32));

        jTextField6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField6ActionPerformed(evt);
            }
        });
        jPanel1.add(jTextField6, new org.netbeans.lib.awtextra.AbsoluteConstraints(515, 220, 260, 34));

        jButton5.setBackground(new java.awt.Color(204, 255, 255));
        jButton5.setText("Tìm mã");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton5, new org.netbeans.lib.awtextra.AbsoluteConstraints(415, 220, -1, 30));

        jTextField7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField7ActionPerformed(evt);
            }
        });
        jPanel1.add(jTextField7, new org.netbeans.lib.awtextra.AbsoluteConstraints(315, 56, 170, 34));

        jLabel5.setText("Xuất Xứ");
        jPanel1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(257, 158, 52, 32));

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { " " }));
        jPanel1.add(jComboBox1, new org.netbeans.lib.awtextra.AbsoluteConstraints(315, 158, 170, 32));

        jLabel3.setText("Trạng thái");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 158, -1, 34));

        jRadioButton1.setBackground(new java.awt.Color(204, 255, 255));
        buttonGroup1.add(jRadioButton1);
        jRadioButton1.setText("Còn hàng ");
        jPanel1.add(jRadioButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 160, 90, 34));

        jRadioButton2.setBackground(new java.awt.Color(204, 255, 255));
        buttonGroup1.add(jRadioButton2);
        jRadioButton2.setText("Hết hàng");
        jRadioButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jRadioButton2ActionPerformed(evt);
            }
        });
        jPanel1.add(jRadioButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 160, -1, 34));

        jLabel23.setText("ĐK mặt kính");
        jPanel1.add(jLabel23, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 56, -1, 34));
        jPanel1.add(jTextField20, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 56, 170, 34));

        jLabel24.setText("Số lượng");
        jPanel1.add(jLabel24, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 106, -1, 34));

        jTextField21.setEditable(false);
        jPanel1.add(jTextField21, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 106, 170, 34));

        jTabbedPane1.addTab("Sản phẩm", jPanel1);

        jPanel2.setBackground(new java.awt.Color(204, 255, 255));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel9.setFont(new java.awt.Font("Segoe UI", 3, 24)); // NOI18N
        jLabel9.setText("Chi tiết sản phẩm");
        jPanel2.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(294, 0, -1, 45));

        jLabel10.setText("Mã CT");
        jPanel2.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, 40, 20));

        jLabel11.setText("Mã SP");
        jPanel2.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 50, 40, 20));

        jLabel13.setText("Giá");
        jPanel2.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 50, 30, 20));

        jLabel14.setText("Màu");
        jPanel2.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 90, 50, 30));

        jTextField8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField8ActionPerformed(evt);
            }
        });
        jPanel2.add(jTextField8, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 45, 130, 30));
        jPanel2.add(jTextField10, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 45, 130, 30));

        jLabel16.setText("Chất liệu dây");
        jPanel2.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 90, 80, 30));

        jLabel18.setText("Số lượng");
        jPanel2.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 50, 60, 20));

        jLabel19.setText("Trạng thái");
        jPanel2.add(jLabel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 90, 60, 30));
        jPanel2.add(jTextField15, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 45, 80, 30));

        jRadioButton3.setBackground(new java.awt.Color(204, 255, 255));
        buttonGroup2.add(jRadioButton3);
        jRadioButton3.setText("Còn hàng");
        jRadioButton3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jRadioButton3MousePressed(evt);
            }
        });
        jRadioButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jRadioButton3ActionPerformed(evt);
            }
        });
        jPanel2.add(jRadioButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 90, -1, 30));

        jRadioButton4.setBackground(new java.awt.Color(204, 255, 255));
        buttonGroup2.add(jRadioButton4);
        jRadioButton4.setText("Hết hàng");
        jRadioButton4.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jRadioButton4MousePressed(evt);
            }
        });
        jPanel2.add(jRadioButton4, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 90, 80, 30));

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Mã CT", "Mã SP", "Chất liệu dây", "Màu đồng hồ", "Số lượng", "Giá bán(VNĐ)", "Trạng thái"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable2MouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(jTable2);

        jPanel2.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 200, 610, 260));

        jButton6.setBackground(new java.awt.Color(204, 255, 255));
        jButton6.setText("Thêm");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });
        jPanel2.add(jButton6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 150, 70, 30));

        jButton7.setBackground(new java.awt.Color(204, 255, 255));
        jButton7.setText("Sửa");
        jButton7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton7ActionPerformed(evt);
            }
        });
        jPanel2.add(jButton7, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 150, 70, 30));

        jButton8.setBackground(new java.awt.Color(204, 255, 255));
        jButton8.setText("Xóa");
        jButton8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton8ActionPerformed(evt);
            }
        });
        jPanel2.add(jButton8, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 150, -1, 30));

        jButton9.setBackground(new java.awt.Color(204, 255, 255));
        jButton9.setText("Làm mới");
        jButton9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton9ActionPerformed(evt);
            }
        });
        jPanel2.add(jButton9, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 150, 100, 30));

        jButton10.setBackground(new java.awt.Color(204, 255, 255));
        jButton10.setText("Tìm mã");
        jButton10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton10ActionPerformed(evt);
            }
        });
        jPanel2.add(jButton10, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 150, -1, 30));

        jTextField16.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField16ActionPerformed(evt);
            }
        });
        jPanel2.add(jTextField16, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 150, 270, 30));

        jTable3.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null},
                {null},
                {null},
                {null}
            },
            new String [] {
                "Seri"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane3.setViewportView(jTable3);

        jPanel2.add(jScrollPane3, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 200, 150, 260));
        jPanel2.add(jTextField2, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 45, 130, 30));

        jPanel2.add(jComboBoxMau, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 90, 130, 30));

        jPanel2.add(jComboBoxDayDeo, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 90, 130, 30));

        jTabbedPane1.addTab("Chi tiết sản phẩm", jPanel2);

        jPanel4.setBackground(new java.awt.Color(204, 255, 255));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel12.setFont(new java.awt.Font("Segoe UI", 3, 24)); // NOI18N
        jLabel12.setText("Quản lý seri");
        jPanel4.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 0, 150, 30));

        jLabel20.setText("Mã chi tiết");
        jPanel4.add(jLabel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 60, 80, 30));

        jLabel21.setText("Mã Seri");
        jPanel4.add(jLabel21, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 60, 70, 30));

        jTextField9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField9ActionPerformed(evt);
            }
        });
        jPanel4.add(jTextField9, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 60, 90, 30));
        jPanel4.add(jTextField17, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 60, 100, 30));

        jLabel22.setText("Trạng thái");
        jPanel4.add(jLabel22, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 110, -1, 30));

        jRadioButton5.setBackground(new java.awt.Color(204, 255, 255));
        buttonGroup3.add(jRadioButton5);
        jRadioButton5.setText("Còn hàng");
        jRadioButton5.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                jRadioButton5ItemStateChanged(evt);
            }
        });
        jRadioButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jRadioButton5ActionPerformed(evt);
            }
        });
        jPanel4.add(jRadioButton5, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 110, -1, 30));

        jRadioButton6.setBackground(new java.awt.Color(204, 255, 255));
        buttonGroup3.add(jRadioButton6);
        jRadioButton6.setText("Hết hàng");
        jRadioButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jRadioButton6ActionPerformed(evt);
            }
        });
        jPanel4.add(jRadioButton6, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 110, 90, 30));

        jButton11.setBackground(new java.awt.Color(204, 255, 255));
        jButton11.setText("Tìm mã CT");
        jButton11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton11ActionPerformed(evt);
            }
        });
        jPanel4.add(jButton11, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 100, 30));

        jTextField18.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField18ActionPerformed(evt);
            }
        });
        jPanel4.add(jTextField18, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 60, 100, 30));

        jButton12.setBackground(new java.awt.Color(204, 255, 255));
        jButton12.setText("Tìm seri");
        jButton12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton12ActionPerformed(evt);
            }
        });
        jPanel4.add(jButton12, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 60, 90, 30));

        jTextField19.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField19ActionPerformed(evt);
            }
        });
        jPanel4.add(jTextField19, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 60, 90, 30));

        jTable4.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Seri", "Mã chi tiết", "Trạng thái", "Ngày nhập"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable4.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable4MouseClicked(evt);
            }
        });
        jScrollPane4.setViewportView(jTable4);

        jPanel4.add(jScrollPane4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 160, 770, 320));

        jButton13.setBackground(new java.awt.Color(204, 255, 255));
        jButton13.setText("Thêm");
        jButton13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton13ActionPerformed(evt);
            }
        });
        jPanel4.add(jButton13, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 110, 100, 30));

        jButton14.setBackground(new java.awt.Color(204, 255, 255));
        jButton14.setText("Sửa");
        jButton14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton14ActionPerformed(evt);
            }
        });
        jPanel4.add(jButton14, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 110, 100, 30));

        jButton15.setBackground(new java.awt.Color(204, 255, 255));
        jButton15.setText("Xóa");
        jButton15.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton15ActionPerformed(evt);
            }
        });
        jPanel4.add(jButton15, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 110, 90, 30));

        jButton16.setBackground(new java.awt.Color(204, 255, 255));
        jButton16.setText("Làm mới");
        jButton16.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton16ActionPerformed(evt);
            }
        });
        jPanel4.add(jButton16, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 110, 90, 30));

        jTabbedPane1.addTab("Quản lý seri", jPanel4);

        add(jTabbedPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 790, 510));
    }// </editor-fold>//GEN-END:initComponents

    private void formComponentShown(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_formComponentShown
        // TODO add your handling code here:

    }//GEN-LAST:event_formComponentShown

    private void jButton10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton10ActionPerformed
        // TODO add your handling code here:
        findById();
    }//GEN-LAST:event_jButton10ActionPerformed

    private void jButton9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton9ActionPerformed
        // TODO add your handling code here:
        int result = JOptionPane.showConfirmDialog(null, "Xác nhận làm mới!");
        if (result == 0) {
            clear2();
        } else {
            return;
        }
    }//GEN-LAST:event_jButton9ActionPerformed

    private void jButton8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton8ActionPerformed
        // TODO add your handling code here:
        int result = JOptionPane.showConfirmDialog(null, "Xác nhận xóa!");
        if (result == 0) {
            delete2();
            fillToTable();

        } else {
            return;
        }
    }//GEN-LAST:event_jButton8ActionPerformed

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed
        // TODO add your handling code here:
        int result = JOptionPane.showConfirmDialog(null, "Xác nhận sửa!");
        if (result == JOptionPane.YES_OPTION) {
            update2();
            fillToTable();
            filltoTable2();
        }
    }//GEN-LAST:event_jButton7ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        // TODO add your handling code here:

        int result = JOptionPane.showConfirmDialog(null, "Xác nhận thêm!");
        if (result == JOptionPane.YES_OPTION) {
            create2();
            filltoTable2();
        }
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jTable2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable2MouseClicked
        // TODO add your handling code here:
        int index = jTable2.getSelectedRow();
        if (index < 0) {
            return;
        } else {
            setForm2();
            findSeri();
        }

    }//GEN-LAST:event_jTable2MouseClicked

    private void jRadioButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jRadioButton3ActionPerformed
        // TODO add your handling code here:
        jRadioButton3.addActionListener(e -> {
            if (!jRadioButton3.isFocusable()) {
                // chặn người dùng đổi trạng thái
                jRadioButton3.setSelected(!jRadioButton3.isSelected());
            }
        });

// Khi muốn "disable" mà vẫn giữ màu:
        jRadioButton3.setFocusable(false);
    }//GEN-LAST:event_jRadioButton3ActionPerformed

    private void jTextField8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField8ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField8ActionPerformed

    private void jTextField7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField7ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField7ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        // TODO add your handling code here:
        find();
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jTextField5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField5ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField5ActionPerformed

    private void jTextField4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField4ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // TODO add your handling code here:
        int result = JOptionPane.showConfirmDialog(null, "Xác nhận làm mới!");
        if (result == 0) {
            clear();
        } else {
            return;
        }
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
        int result = JOptionPane.showConfirmDialog(null, "Xác nhận sửa!");
        if (result == JOptionPane.YES_OPTION) {

            update(); // Thêm khách hàng

        }
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
        int result = JOptionPane.showConfirmDialog(null, "Xác nhận xóa!");
        if (result == 0) {
            delete();
        } else {
            return;
        }
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:

        int result = JOptionPane.showConfirmDialog(null, "Xác nhận thêm!");
        if (result == JOptionPane.YES_OPTION) {

            create(); // Thêm khách hàng

        }
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jTextField3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField3ActionPerformed

    private void jTable1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable1MouseClicked
        // TODO add your handling code here:
        int index = jTable1.getSelectedRow();
        if (index < 0) {
            return;
        } else {
            setForm();
        }
        if (evt.getClickCount() == 2) {
            jTabbedPane1.setSelectedIndex(1);
            doubleclick();

        }
    }//GEN-LAST:event_jTable1MouseClicked

    private void jRadioButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jRadioButton5ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jRadioButton5ActionPerformed

    private void jRadioButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jRadioButton6ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jRadioButton6ActionPerformed

    private void jButton14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton14ActionPerformed
        // TODO add your handling code here:
        int result = JOptionPane.showConfirmDialog(null, "Xác nhận sửa!");
        if (result == 0) {
            updateSeri();
            fillToTable();
            filltoTable2();
        } else {
            return;
        }
    }//GEN-LAST:event_jButton14ActionPerformed

    private void jTextField9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField9ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField9ActionPerformed

    private void jTable4MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable4MouseClicked
        // TODO add your handling code here:
        int row = jTable4.getSelectedRow();
        if (row < 0) {
            return;
        } else {
            setFormSeri();
        }

    }//GEN-LAST:event_jTable4MouseClicked

    private void jButton13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton13ActionPerformed
        // TODO add your handling code here:
        int result = JOptionPane.showConfirmDialog(null, "Xác nhận thêm!");
        if (result == 0) {
            createSeri();
            fillToTable();
            filltoTable2();
        } else {
            return;
        }
    }//GEN-LAST:event_jButton13ActionPerformed

    private void jButton15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton15ActionPerformed
        // TODO add your handling code here:
        int result = JOptionPane.showConfirmDialog(null, "Xác nhận xóa!");
        if (result == 0) {
            deleteSeri();
            fillToTable();
            filltoTable2();
        } else {
            return;
        }
    }//GEN-LAST:event_jButton15ActionPerformed

    private void jButton16ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton16ActionPerformed
        // TODO add your handling code here:
        int result = JOptionPane.showConfirmDialog(null, "Xác nhận làm mới!");
        if (result == 0) {
            clearSeri();
        } else {
            return;
        }
    }//GEN-LAST:event_jButton16ActionPerformed

    private void jButton12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton12ActionPerformed
        // TODO add your handling code here:
        findSeriById();
    }//GEN-LAST:event_jButton12ActionPerformed

    private void jButton11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton11ActionPerformed
        // TODO add your handling code here:
        findSeriByMaCT();
    }//GEN-LAST:event_jButton11ActionPerformed

    private void jRadioButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jRadioButton2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jRadioButton2ActionPerformed

    private void jTextField6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField6ActionPerformed
        find();        // TODO add your handling code here:

    }//GEN-LAST:event_jTextField6ActionPerformed

    private void jTextField16ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField16ActionPerformed
        // TODO add your handling code here:
        findById();
    }//GEN-LAST:event_jTextField16ActionPerformed

    private void jTextField18ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField18ActionPerformed
        // TODO add your handling code here:
        findSeriByMaCT();
    }//GEN-LAST:event_jTextField18ActionPerformed

    private void jTextField19ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField19ActionPerformed
        // TODO add your handling code here:
        findSeriById();
    }//GEN-LAST:event_jTextField19ActionPerformed

    private void jRadioButton3MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jRadioButton3MousePressed
        // TODO add your handling code here:


    }//GEN-LAST:event_jRadioButton3MousePressed

    private void jRadioButton4MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jRadioButton4MousePressed
        // TODO add your handling code here:


    }//GEN-LAST:event_jRadioButton4MousePressed

    private void jRadioButton5ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_jRadioButton5ItemStateChanged
        // TODO add your handling code here:
        if (!jRadioButton3.isFocusable()) {
            jRadioButton3.setSelected(true); // giữ luôn trạng thái selected
        }

    }//GEN-LAST:event_jRadioButton5ItemStateChanged


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.ButtonGroup buttonGroup2;
    private javax.swing.ButtonGroup buttonGroup3;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton10;
    private javax.swing.JButton jButton11;
    private javax.swing.JButton jButton12;
    private javax.swing.JButton jButton13;
    private javax.swing.JButton jButton14;
    private javax.swing.JButton jButton15;
    private javax.swing.JButton jButton16;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton8;
    private javax.swing.JButton jButton9;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<ComboItem> jComboBoxDayDeo;
    private javax.swing.JComboBox<ComboItem> jComboBoxMau;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JRadioButton jRadioButton1;
    private javax.swing.JRadioButton jRadioButton2;
    private javax.swing.JRadioButton jRadioButton3;
    private javax.swing.JRadioButton jRadioButton4;
    private javax.swing.JRadioButton jRadioButton5;
    private javax.swing.JRadioButton jRadioButton6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private javax.swing.JTable jTable3;
    private javax.swing.JTable jTable4;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField10;
    private javax.swing.JTextField jTextField15;
    private javax.swing.JTextField jTextField16;
    private javax.swing.JTextField jTextField17;
    private javax.swing.JTextField jTextField18;
    private javax.swing.JTextField jTextField19;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField20;
    private javax.swing.JTextField jTextField21;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JTextField jTextField6;
    private javax.swing.JTextField jTextField7;
    private javax.swing.JTextField jTextField8;
    private javax.swing.JTextField jTextField9;
    // End of variables declaration//GEN-END:variables
}
